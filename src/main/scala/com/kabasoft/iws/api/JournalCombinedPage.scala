package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Journal, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio._
import zio.http._

object JournalCombinedPage:

  type Repos = AccountRepository & JournalRepository

  private val prefix = "journal"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def defaultQuery(company: String): JournalQuery =
    val ld = java.time.LocalDate.now()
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
   * Builds the fragment:
   *   - formHtml → query bar (+ optional balances subgrid)  → goes into the form card
   *   - listHtml → journal list wrapped in #journal-list-placeholder → list card
   *
   * The journal list is rendered separately from `JournalFormView` and passed
   * to `Html.getX` as `listHtml`, so `.htmx-page-wrapper` (flex-column) stacks
   * the form card and the list card vertically.
   */
  private def buildBody(company: String, lang: String, query: JournalQuery)
  : ZIO[Repos, RepositoryError, String] =
    for {
      accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      journals <- JournalQueryService.query(query.copy(company = company))
    } yield I18n.withLocale(lang) {
      val formHtml = JournalFormView.render(
        query    = query.copy(company = company),
        accounts = accs,
        balances = Nil,
        title    = I18n.t("journal")
      )

      val journalGrid = JournalListView.render(
        page         = HtmxTable.Page(journals.take(20), 0, 20, journals.size.toLong),
        company      = company,
        query        = "",
        filterValues = Map.empty
      )

      val listHtml =
        s"""<div id="journal-list-placeholder">
           |  $journalGrid
           |</div>""".stripMargin

      Html.getX(prefix, -1, company, formHtml, listHtml, "max-w-5xl")
    }

  private def render(company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(company, lang, defaultQuery(company))
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("journal"), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(company, lang, defaultQuery(company))
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(bodyHtml)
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