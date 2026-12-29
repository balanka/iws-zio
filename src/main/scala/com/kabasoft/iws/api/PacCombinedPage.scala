package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, ModelId, PeriodicAccountBalance}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, PacRepository}
import com.kabasoft.iws.service.PacService
import zio.*
import zio.http.*

object PacCombinedPage:

  type Repos = AccountRepository & PacRepository & PacService

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def defaultQuery(company: String): PacQuery =
    val ld = java.time.LocalDate.now()
    val p  = ld.getYear * 100 + ld.getMonthValue
    PacQuery(company = company, account = "", fromPeriod = p, toPeriod = p)

  private def queryOf(req: Request, company: String): PacQuery =
    val intOrNeg = (s: Option[String]) => s.flatMap(_.toIntOption).getOrElse(-1)
    PacQuery(
      company    = company,
      account    = req.queryParam("qaccount").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod   = intOrNeg(req.queryParam("qtoPeriod"))
    )

  private def effectiveQuery(req: Request, company: String): PacQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(account = q.account)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )

  /** query bar + #pac-list-placeholder + HtmxTable grid (raw HTML). */
  def buildBody(company: String, lang: String, q: PacQuery)
  : ZIO[Repos, RepositoryError, String] =
    I18n.withLocale(lang) {
      for
        accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
        rows <- PacQueryService.query(q)
      //yield I18n.withLocale(lang) {
      yield {
        val formHtml = JournalToolbar.render(
          formId     = "pac-query",
          baseUrl    = "/html/pac-list",
          target     = "#pac-list-placeholder",
          company    = company,
          account    = q.account,
          fromPeriod = q.fromPeriod,
          toPeriod   = q.toPeriod,
          accounts   = accs
        )
        val gridHtml = PacListView.render(
          page = HtmxTable.Page(rows.take(20), 0, 20, rows.size.toLong),
          company = company,
          query = "",
          filterValues = Map.empty
        )

        val listHtml =
          s"""<div id="pac-list-placeholder" class="htmx-table-wrapper">$gridHtml</div>"""

        s"""<div class="pac-page-body pac-list-page">$formHtml $listHtml</div>"""
      }
    }
  /** Public render used by the endpoint (fragment). */
  def render(q: PacQuery, company: String, lang: String = "en")
  : ZIO[Repos, RepositoryError, String] =
    buildBody(company, lang, q)
  
  private val pageGet: Route[Repos, Response] =
    Method.GET / "pac-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = defaultQuery(company)
        buildBody(company, langOf(req), q)
          .map(body => html(HtmxPage.renderRaw(I18n.t("pac"), body)))
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "pac-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = effectiveQuery(req, company)
        buildBody(company, langOf(req), q)
          .map(html)
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)