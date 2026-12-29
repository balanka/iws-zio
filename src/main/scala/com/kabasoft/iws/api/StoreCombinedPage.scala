package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, Store}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, MasterfileRepository, StoreRepository}
import zio._
import zio.http._

object StoreCombinedPage:

  private val prefix = "store"
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private def blank(company: String): Store =
    Store(
      id = "", name = "", description = "", costcenter = "",
      account = "-1", oaccount = "-1", company = company, stocks = Nil)

  private type Repos = StoreRepository & AccountRepository & MasterfileRepository

  private def buildBody(company: String, lang: String): ZIO[Repos, RepositoryError, String] =
    for {
      all  <- StoreRepository.all((ModelId.STORE.modelid, company))
      accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      ccs  <- MasterfileRepository.all((ModelId.COST_CEMTER.modelid, company))
    } yield {
      I18n.withLocale(lang) {
        val sorted = all.sortBy(_.id)
        val initialSize = 20
        val slice = sorted.take(initialSize)
        val page = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)

        val formHtml = StoreFormView.render(blank(company), accs, ccs, mode = "view")
        val listHtml = StoreListView.render(
          page, company, "",
          rowMode = HtmxTable.RowMode.Fetch("#store-form"),
          detailFn = s => s"/html/store/${s.id}/${s.modelid}/${s.company}")
        Html.getX(prefix, ModelId.STORE.modelid, company, formHtml, listHtml)
      }
    }

  private def render(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => I18n.withLocale(lang) {HtmxResponse.htmlNoCache(HtmxPage.renderRaw("Store", bodyHtml))})
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => I18n.withLocale(lang) {HtmxResponse.htmlNoCache(bodyHtml)})
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[Repos, Response] =
    Method.GET / "store-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) => render(company, langOf(req)) }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "store-combined" / string("company") ->
      handler { (company: String, req: Request) => renderFragment(company, langOf(req)) }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)