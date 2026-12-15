package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Contact
import com.kabasoft.iws.repository.PartnerRepository
import zio._
import zio.http._

object PartnerHtmlEndpoint:

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private def orderingFor(key: String): Option[Ordering[Contact]] =
    key match
      case "id"    => Some(Ordering.by(_.id))
      case "name"  => Some(Ordering.by(_.name))
      case "city"  => Some(Ordering.by(_.city))
      case "email" => Some(Ordering.by(_.email))
      case _       => None

  private def searchText(c: Contact, q: String): Boolean =
    c.id.contains(q) || c.name.toLowerCase.contains(q.toLowerCase)

  private def matches(c: Contact, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"    => c.id.contains(v)
        case "name"  => c.name.toLowerCase.contains(v)
        case "city"  => c.city.toLowerCase.contains(v)
        case "email" => c.email.toLowerCase.contains(v)
        case _       => true

  private val listGet: Route[PartnerRepository, Response] =
    Method.GET / "html" / "partner-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(List("id", "name", "city", "email"), req.queryParam)

        PartnerRepository.all((com.kabasoft.iws.domain.ModelId.CONTACT.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              ContactListView.render(
                HtmxTable.Page(slice, page, size, total, sort),
                company,
                query,
                filterValues = filters
              )
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[PartnerRepository, Response] =
    Method.GET / "html" / "partner" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, _: Request) =>
        HtmxEndpoint.loadForm(
          id, modelid, company,
          load   = (id, modelid, company) => PartnerRepository.getById((id, modelid, company)),
          render = (p: Contact) => ZIO.succeed(PartnerFormView.render(p))
        )
      }

  private val formPut: Route[PartnerRepository, Response] =
    Method.PUT / "html" / "partner" ->
      handler { (req: Request) =>
        HtmxEndpoint.saveForm(
          req,
          load   = (id, modelid, company) => PartnerRepository.getById((id, modelid, company)),
          update = (existing: Contact, params) => existing.copy(
            name        = params.getOrElse("name", existing.name),
            description = params.getOrElse("description", existing.description),
            street      = params.getOrElse("street", existing.street),
            zip         = params.getOrElse("zip", existing.zip),
            city        = params.getOrElse("city", existing.city),
            state       = params.getOrElse("state", existing.state),
            country     = params.getOrElse("country", existing.country),
            phone       = params.getOrElse("phone", existing.phone),
            email       = params.getOrElse("email", existing.email)
          ),
          save   = (p: Contact) => PartnerRepository.modify(p),
          render = (p: Contact) => ZIO.succeed(PartnerFormView.render(p))
        )
      }

  val routes: Routes[PartnerRepository, Response] =
    Routes(listGet, formGet, formPut) @@ Middleware.debug