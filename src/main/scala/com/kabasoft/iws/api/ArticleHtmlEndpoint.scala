package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Article, ModelId}
import com.kabasoft.iws.repository.{AccountRepository, ArticleRepository, MasterfileRepository, VatRepository}
import zio.*
import zio.http.*

object ArticleHtmlEndpoint:

  private def blank(company: String): Article = Article.dummy.copy(company = company)

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private def applyParams(base: Article, params: Map[String, String]): Article =
    base.copy(
      id             = params.getOrElse("id_display",   base.id),
      name           = params.getOrElse("name",         base.name),
      description    = params.getOrElse("description",  base.description),
      parent         = params.getOrElse("parent",       base.parent),
      sprice         = java.math.BigDecimal(params.getOrElse("sprice",   base.sprice.toString)),
      pprice         = java.math.BigDecimal(params.getOrElse("pprice",   base.pprice.toString)),
      avgPrice       = java.math.BigDecimal(params.getOrElse("avgPrice", base.avgPrice.toString)),
      currency       = params.getOrElse("currency",     base.currency),
      stocked        = params.get("stocked").exists(v => v == "true" || v == "on" || v == "1"),
      quantityUnit   = params.getOrElse("quantityUnit", base.quantityUnit),
      packUnit       = params.getOrElse("packUnit",     base.packUnit),
      account        = params.getOrElse("account",      base.account),
      oaccount       = params.getOrElse("oaccount",     base.oaccount),
      revenueAccount = params.getOrElse("revenueAccount", base.revenueAccount),
      vatCode        = params.getOrElse("vatCode",      base.vatCode),
      company        = params.getOrElse("company",      base.company)
    )

  // ── List View (Sorting / Filtering) ────────────────────────────────────
  private def orderingFor(key: String): Option[Ordering[Article]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "description" => Some(Ordering.by(_.description))
      case "sprice"      => Some(Ordering.by(_.sprice))
      case "pprice"      => Some(Ordering.by(_.pprice))
      case _             => None

  private def searchText(a: Article, q: String): Boolean =
    a.id.contains(q) || a.name.toLowerCase.contains(q.toLowerCase) || a.description.toLowerCase.contains(q.toLowerCase)

  private def matches(a: Article, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => a.id.contains(v)
        case "name"        => a.name.toLowerCase.contains(v)
        case "description" => a.description.toLowerCase.contains(v)
        case _             => true

  private val listGet: Route[ArticleRepository, Response] =
    Method.GET / "html" / "article-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)

        val filterKeys = List("id", "name", "description")
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)
        ArticleRepository.all((ModelId.ARTICLE.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
              ArticleListView.render(HtmxTable.Page(slice, page, size, total, sort), company, query
                , filterValues = filters)}
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[AccountRepository & VatRepository &MasterfileRepository, Response] =
    Method.GET / "html" / "article" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          vats <- VatRepository.all((ModelId.VAT.modelid, company))
          units <- MasterfileRepository.all((ModelId.QUANTITY_UNIT.modelid, company))
        } yield HtmxResponse.html( I18n.withLocale(lang) {ArticleFormView.render(blank(company), accs, vats, units, mode = "create")}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[ArticleRepository & AccountRepository & VatRepository & MasterfileRepository, Response] =
    Method.GET / "html" / "article" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          a    <- ArticleRepository.getById((id, modelid, company))
          accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          vats <- VatRepository.all((ModelId.VAT.modelid, company))
          units <- MasterfileRepository.all((ModelId.QUANTITY_UNIT.modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
          ArticleFormView.render(a, accs, vats, units)}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[ArticleRepository & AccountRepository & VatRepository& MasterfileRepository, Response] =
    Method.PUT / "html" / "article" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        (for {
          body     <- req.body.asString
          params    = HtmxResponse.parseForm(body)
          mode      = params.getOrElse("mode", "view")
          company   = params.getOrElse("company", "")
          modelid   = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.ARTICLE.modelid)
          existing <- if mode == "create" then ZIO.succeed(blank(company)) else ArticleRepository.getById((params.getOrElse("id", ""), modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then ArticleRepository.create(toSave) else ArticleRepository.modify(toSave)
          fresh    <- ArticleRepository.getById((toSave.id, modelid, company))
          accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          vats     <- VatRepository.all((ModelId.VAT.modelid, company))
          units <- MasterfileRepository.all((ModelId.QUANTITY_UNIT.modelid, company))
        } yield HtmxResponse.html( I18n.withLocale(lang) {ArticleFormView.render(fresh, accs, vats, units)}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[ArticleRepository & AccountRepository & VatRepository&MasterfileRepository, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug