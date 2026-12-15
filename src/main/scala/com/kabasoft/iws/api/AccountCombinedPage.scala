package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.AccountRepository
import zio._
import zio.http._

object AccountCombinedPage:

  private val prefix = "account"

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Account =
    Account(
      id           = "",
      name         = "",
      description  = "",
      company      = company,
      account      = "-1",
      isDebit      = false,
      balancesheet = false,
      currency     = ""
    )

  private def buildBody(company: String, lang: String): ZIO[AccountRepository, RepositoryError, String] =
    AccountRepository.all((ModelId.ACCOUNT.modelid, company)).map { all =>
      I18n.withLocale(lang) {
        val sorted = all.sortBy(_.id)
        val initialSize = 20
        val slice = sorted.take(initialSize)
        val page = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
        val formHtml = AccountFormView.render(blank(company), all)
        val listHtml = AccountListView.render(
          page, company, "",
          rowMode = HtmxTable.RowMode.Fetch("#account-form"),
          detailFn = a => s"/html/account/${a.id}/${a.modelid}/${a.company}"
        )
        Html.getX(prefix, ModelId.ACCOUNT.modelid, company, formHtml, listHtml)
      }
    }

  private def render(company: String, lang: String): ZIO[AccountRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("account"), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))


  private def renderFragment(company: String, lang: String): ZIO[AccountRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(s"<style>${HtmxCss.grid}</style>$bodyHtml")
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))



  private val pageGet: Route[AccountRepository, Response] =
    Method.GET / "account-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) => render(company, langOf(req)) }

  private val fragmentGet: Route[AccountRepository, Response] =
    Method.GET / "html" / "account-combined" / string("company") ->
      handler { (company: String, req: Request) => renderFragment(company, langOf(req) ) }

  val routes: Routes[AccountRepository, Response] = Routes(pageGet, fragmentGet)