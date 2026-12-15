package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Asset, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, AssetRepository, MasterfileRepository}
import zio._
import zio.http._
import java.math.BigDecimal

object AssetCombinedPage:

  private val prefix = "asset"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Asset =
    Asset(
      id = "", name = "", description = "",
      company = company, account = "-1", oaccount = "-1",
      scrapValue = BigDecimal("1.00"), lifeSpan = 1, depMethod = 1,
      amount = BigDecimal("0.00"), rate = BigDecimal("0.00"),
      frequency = 1, currency = "EUR")

  private type Repos = AssetRepository & AccountRepository & MasterfileRepository

  private def buildBody(company: String, lang: String): ZIO[Repos, RepositoryError, String] =
    for {
      all        <- AssetRepository.all((ModelId.ASSET.modelid, company))
      accs       <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      currencies <- MasterfileRepository.all((ModelId.CURRENCY.modelid, company))
    } yield I18n.withLocale(lang) {
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
      val formHtml = AssetFormView.render(blank(company), accs, currencies)
      val listHtml = AssetListView.render(
        page, company, "",
        rowMode  = HtmxTable.RowMode.Fetch("#asset-form"),
        detailFn = a => s"/html/asset/${a.id}/${a.modelid}/${a.company}")
        Html.getX(prefix, ModelId.ASSET.modelid, company, formHtml, listHtml)
    }

  private def render(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("asset"), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {HtmxResponse.htmlNoCache(bodyHtml)})
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[Repos, Response] =
    Method.GET / "asset-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>render(company, langOf(req))}

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "asset-combined" / string("company") ->
      handler { (company: String, req: Request) =>renderFragment(company, langOf(req))}

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)