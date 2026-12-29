package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, Vat}
import com.kabasoft.iws.repository.{AccountRepository, VatRepository}
import zio._
import zio.http._

object VatHtmlEndpoint:

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def renderVat(vat: Vat, lang: String): ZIO[AccountRepository, com.kabasoft.iws.domain.AppError.RepositoryError, String] =
    AccountRepository.all((ModelId.ACCOUNT.modelid, vat.company))
      .map(accs =>
        I18n.withLocale(lang) {
          VatFormView.render(vat, accs)
        })

  // ── List View ──────────────────────────────────────────────────────────
  private def orderingFor(key: String): Option[Ordering[Vat]] =
    key match
      case "id"      => Some(Ordering.by(_.id))
      case "name"    => Some(Ordering.by(_.name))
      case "percent" => Some(Ordering.by(_.percent))
      case _         => None

  private def searchText(v: Vat, q: String): Boolean =
    v.id.contains(q) || v.name.toLowerCase.contains(q.toLowerCase)

  private def matches(v: Vat, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val s = value.trim.toLowerCase
      key match
        case "id"   => v.id.contains(s)
        case "name" => v.name.toLowerCase.contains(s)
        case _      => true

  private val listGet: Route[VatRepository, Response] =
    Method.GET / "html" / "vat-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang    = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(List("id", "name"), req.queryParam)

        VatRepository.all((ModelId.VAT.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
                VatListView.render(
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

  private val formGet: Route[VatRepository & AccountRepository, Response] =
    Method.GET / "html" / "vat" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        HtmxEndpoint.loadForm(
          id, modelid, company,
          load   = (id, modelid, company) => VatRepository.getById((id, modelid, company)),
          render = (vat: Vat) => renderVat(vat, lang)
        )
      }

  private val formPut: Route[VatRepository & AccountRepository, Response] =
    Method.PUT / "html" / "vat" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        HtmxEndpoint.saveForm(
          req,
          load   = (id, modelid, company) => VatRepository.getById((id, modelid, company)),
          update = (existing: Vat, params) => existing.copy(
            name             = params.getOrElse("name", existing.name),
            description      = params.getOrElse("description", existing.description),
            percent          = java.math.BigDecimal(params.getOrElse("percent", existing.percent.toString)),
            inputVatAccount  = params.getOrElse("inputVatAccount", existing.inputVatAccount),
            outputVatAccount = params.getOrElse("outputVatAccount", existing.outputVatAccount)
          ),
          save   = (vat: Vat) => VatRepository.modify(vat),
          render = (vat: Vat) => renderVat(vat, lang)
        )
      }

  val routes: Routes[VatRepository & AccountRepository, Response] =
    Routes(listGet, formGet, formPut) @@ Middleware.debug