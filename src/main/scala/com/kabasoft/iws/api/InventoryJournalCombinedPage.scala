package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Article, ModelId, Store, TransactionLog}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{ArticleRepository, StoreRepository, TransactionLogRepository}
import zio.*
import zio.http.*

object InventoryJournalCombinedPage:

  type Repos = TransactionLogRepository & StoreRepository & ArticleRepository

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def queryOf(req: Request, company: String): InventoryJournalQuery =
    val intOrNeg = (s: Option[String]) => s.flatMap(_.toIntOption).getOrElse(-1)
    InventoryJournalQuery(
      company = company,
      storeId = req.queryParam("qstore").getOrElse(""),
      artId = req.queryParam("qarticle").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod = intOrNeg(req.queryParam("qtoPeriod"))
    )

  private def effectiveQuery(req: Request, company: String): InventoryJournalQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(storeId = q.storeId, artId = q.artId)

  private def defaultQuery(company: String): InventoryJournalQuery =
    val ld = java.time.LocalDate.now()
    val p = ld.getYear * 100 + ld.getMonthValue
    InventoryJournalQuery(company = company, storeId = "", artId = "", fromPeriod = p, toPeriod = p)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )

  private def buildBody(company: String, lang: String, q: InventoryJournalQuery)
  : ZIO[Repos, RepositoryError, String] =
    for
      stores   <- StoreRepository.all((ModelId.STORE.modelid, company))
      articles <- ArticleRepository.all((ModelId.ARTICLE.modelid, company))
      logs     <- InventoryJournalQueryHelper.query(q)
    yield I18n.withLocale(lang) {
      val formHtml = InventoryJournalToolbar.render(
        formId = "ijournal-query",
        baseUrl = "/html/jiournal-list",
        target = "#ijournal-list-placeholder",
        company = company,
        storeId = q.storeId,
        artId = q.artId ,
        fromPeriod = q.fromPeriod,
        toPeriod = q.toPeriod,
        stores   = stores,
        articles = articles
      )

      val gridHtml = InventoryJournalListView.render(
        page         = HtmxTable.Page(logs.take(20), 0, 20, logs.size.toLong),
        company      = company,
        query        = "",
        filterValues = Map.empty
      )

      val listHtml =
        s"""<div id="ijournal-list-placeholder" class="htmx-table-wrapper">$gridHtml</div>"""

      s"""<div class="ijournal-page-body ijournal-list-page">$formHtml $listHtml</div>"""
    }

  private val pageGet: Route[Repos, Response] =
    Method.GET / "ijournal-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = defaultQuery(company)
        buildBody(company, langOf(req), q)
          .map(body => html(HtmxPage.renderRaw(I18n.t("ijournal"), body)))
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "ijournal-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = effectiveQuery(req, company)
        buildBody(company, langOf(req), q)
          .map(html)
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)