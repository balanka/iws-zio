package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Journal, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio.*
import zio.http.*

object JournalCombinedPage:

  type Repos = AccountRepository & JournalRepository

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def defaultQuery(company: String): JournalQuery =
    val ld = java.time.LocalDate.now()
    val p  = ld.getYear * 100 + ld.getMonthValue
    JournalQuery(company = company, account = "", fromPeriod = p, toPeriod = p, currency = "EUR")

  private def queryOf(req: Request, company: String): JournalQuery =
    val intOrNeg = (s: Option[String]) => s.flatMap(_.toIntOption).getOrElse(-1)
    JournalQuery(
      company    = company,
      account    = req.queryParam("qaccount").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod   = intOrNeg(req.queryParam("qtoPeriod")),
      currency   = "EUR"
    )

  private def effectiveQuery(req: Request, company: String): JournalQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(account = q.account)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )

  /** query bar + #journal-list-placeholder + HtmxTable grid (raw HTML). */
  private def buildBody(company: String, lang: String, q: JournalQuery)
  : ZIO[Repos, RepositoryError, String] =
    for
      accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      journals <- JournalQueryService.query(q)
    yield I18n.withLocale(lang) {
      val formHtml = JournalToolbar.render(
        formId     = "journal-query",
        baseUrl    = "/html/journal-list",
        target     = "#journal-list-placeholder",
        company    = company,
        account    = q.account,
        fromPeriod = q.fromPeriod,
        toPeriod   = q.toPeriod,
        accounts   = accs
      )

      val gridHtml = JournalListView.render(
        page         = HtmxTable.Page(journals.take(20), 0, 20, journals.size.toLong),
        company      = company,
        query        = "",
        filterValues = Map.empty
      )

      val listHtml =
        s"""<div id="journal-list-placeholder" class="htmx-table-wrapper">$gridHtml</div>"""

      s"""<div class="journal-page-body journal-list-page">$formHtml $listHtml</div>"""
    }

//    /** Server-rendered query bar + Fetch button for the Journal list page. */
//  def render(
//                query: JournalQuery,
//                accounts: List[Account],
//                baseUrl: String = "/html/journal-list"
//              ): String =
//      JournalToolbar.render(
//        formId = "journal-query",
//        baseUrl = baseUrl,
//        target = "#journal-list-placeholder",
//        company = query.company,
//        account = query.account,
//        fromPeriod = query.fromPeriod,
//        toPeriod = query.toPeriod,
//        accounts = accounts
//      )
  private val pageGet: Route[Repos, Response] =
    Method.GET / "journal-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = defaultQuery(company)
        buildBody(company, langOf(req), q)
          .map(body => html(HtmxPage.renderRaw(I18n.t("journal"), body)))
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "journal-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = effectiveQuery(req, company)
        buildBody(company, langOf(req), q)
          .map(html)
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)