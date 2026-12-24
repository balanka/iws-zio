package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Journal, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio.*
import zio.http.*

object JournalCombinedPage:

  type Repos = AccountRepository & JournalRepository

  private val prefix = "journal"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def defaultQuery(company: String): JournalQuery =
    val ld     = java.time.LocalDate.now()
    val period = ld.getYear * 100 + ld.getMonthValue
    JournalQuery(
      account    = "",
      fromPeriod = period,
      toPeriod   = period,
      modelid    = -1,
      company    = company,
      currency   = "EUR"
    )

  /**
   * Builds the page fragment:
   *   - formHtml  → query bar (+ optional balances subgrid)
   *   - listHtml  → HtmxTable (JournalListView.render), wrapped in #journal-list-placeholder
   *
   * All fragments are concatenated RAW — do not use Html.getX / Html.esc here,
   * otherwise the grid markup is shown as text.
   */
  private def buildBody(company: String, lang: String, query: JournalQuery)
  : ZIO[Repos, RepositoryError, String] =
    for
      accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      journals <- JournalQueryService.query(query.copy(company = company))
    yield I18n.withLocale(lang) {
      val formHtml = JournalFormView.render(
        query    = query.copy(company = company),
        accounts = accs,
        journals = Nil,
        title    = I18n.t("journal")
      )

      val journalGrid = JournalListView.render(
        page         = HtmxTable.Page(journals.take(20), 0, 20, journals.size.toLong),
        company      = company,
        query        = "",
        filterValues = Map.empty
      )
      val marker = "ZZZ-NEW-BUILD-1"
      val listHtml =
        s"""<div id="journal-list-placeholder" class="htmx-table-wrapper">$journalGrid</div>"""

      s"""<div class="max-w-5xl">$formHtml $listHtml
         | |<!-- $marker -->
         |</div>""".stripMargin
    }

  private def render(company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(company, lang, defaultQuery(company))
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          val page = HtmxPage.renderRaw(I18n.t("journal"), bodyHtml)
          Response(
            status = Status.Ok,
            headers = Headers(Header.ContentType(MediaType.text.html)),
            body = Body.fromString(page)
          )
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(company, lang, defaultQuery(company))
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          Response(
            status = Status.Ok,
            headers = Headers(Header.ContentType(MediaType.text.html)),
            body = Body.fromString(bodyHtml)
          )
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[Repos, Response] =
    Method.GET / "journal-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(company, langOf(req))
      }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "journal-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(company, langOf(req))
      }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)