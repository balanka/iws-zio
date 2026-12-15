package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Contact, ModelId}
import com.kabasoft.iws.repository.PartnerRepository
import zio._
import zio.http._

object ContactHtmlEndpoint:

  type Repos = PartnerRepository

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Contact =
    Contact(
      id = "", name = "", description = "", street = "", zip = "",
      city = "", state = "", country = "", phone = "", email = "",
      company = company)

  private def applyParams(existing: Contact, params: Map[String, String]): Contact =
    existing.copy(
      id          = params.getOrElse("id_display", existing.id),
      name        = params.getOrElse("name", existing.name),
      description = params.getOrElse("description", existing.description),
      street      = params.getOrElse("street", existing.street),
      zip         = params.getOrElse("zip", existing.zip),
      city        = params.getOrElse("city", existing.city),
      state       = params.getOrElse("state", existing.state),
      country     = params.getOrElse("country", existing.country),
      phone       = params.getOrElse("phone", existing.phone),
      email       = params.getOrElse("email", existing.email))

  // ── List Sorting/Filtering Helpers ──────────────────────────────────────
  private def orderingFor(key: String): Option[Ordering[Contact]] =
    key match
      case "id"      => Some(Ordering.by(_.id))
      case "name"    => Some(Ordering.by(_.name))
      case "street"  => Some(Ordering.by(_.street))
      case "zip"     => Some(Ordering.by(_.zip))
      case "city"    => Some(Ordering.by(_.city))
      case "state"   => Some(Ordering.by(_.state))
      case "country" => Some(Ordering.by(_.country))
      case "phone"   => Some(Ordering.by(_.phone))
      case "email"   => Some(Ordering.by(_.email))
      case _         => None

  private def searchText(c: Contact, q: String): Boolean =
    c.id.contains(q) || c.name.toLowerCase.contains(q.toLowerCase) || c.city.toLowerCase.contains(q.toLowerCase)

  private val filterKeys: List[String] =
    List("id", "name", "street", "zip", "city", "state", "country", "phone", "email", "description")

  private def matches(c: Contact, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id" => c.id.toLowerCase.contains(v)
        case "name" => c.name.toLowerCase.contains(v)
        case "zip" => c.zip.toLowerCase.contains(v)
        case "street" => c.street.toLowerCase.contains(v)
        case "city" => c.city.toLowerCase.contains(v)
        case "country" => c.country.toLowerCase.contains(v)
        case "state" => c.state.toLowerCase.contains(v)
        case "phone" => c.phone.toLowerCase.contains(v)
        case "email" => c.email.toLowerCase.contains(v)
        case "description" => c.description.toLowerCase.contains(v)
        case _ => true

  private val listGet: Route[PartnerRepository, Response] =
    Method.GET / "html" / "contact-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang    = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filterKeys = List("id", "name", "street", "zip", "city", "state", "country", "phone", "email")
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        PartnerRepository.all((ModelId.CONTACT.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
                ContactListView.render(
                  HtmxTable.Page(slice, page, size, total, sort),
                  company,
                  query,
                  filterValues = filters
                )
              }
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[Any, Response] =
    Method.GET / "html" / "contact" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        ZIO.succeed(HtmxResponse.html(
          I18n.withLocale(lang) {
            ContactFormView.render(blank(company), mode = "create")
          }))
      }

  private val formGet: Route[Repos, Response] =
    Method.GET / "html" / "contact" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          c <- PartnerRepository.getById((id, modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            ContactFormView.render(c)
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[Repos, Response] =
    Method.PUT / "html" / "contact" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        (for {
          body    <- req.body.asString
          params   = HtmxResponse.parseForm(body)
          mode     = params.getOrElse("mode", "view")
          id       = params.getOrElse("id", "")
          modelid  = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.CONTACT.modelid)
          company  = params.getOrElse("company", "")
          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else PartnerRepository.getById((id, modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then PartnerRepository.create(toSave).unit
          else PartnerRepository.modify(toSave).unit
          fresh    <- PartnerRepository.getById((toSave.id, modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            ContactFormView.render(fresh)
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[Repos, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug