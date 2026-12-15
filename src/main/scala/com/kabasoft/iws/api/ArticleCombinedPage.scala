package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Article, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, ArticleRepository, MasterfileRepository, VatRepository}
import zio.*
import zio.http.*

import java.math.BigDecimal

object ArticleCombinedPage:

  private val prefix = "article"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private type Repos = ArticleRepository & AccountRepository & VatRepository & MasterfileRepository

  private def blank(company: String): Article =
    Article(
      id             = "",
      name           = "",
      description    = "",
      parent         = "",
      sprice         = BigDecimal("0.00"),
      pprice         = BigDecimal("0.00"),
      avgPrice       = BigDecimal("0.00"),
      currency       = "EUR",
      stocked        = false,
      quantityUnit   = "",
      packUnit       = "",
      account        = "-1",
      oaccount       = "-1",
      revenueAccount = "-1",
      vatCode        = "-1",
      company        = company
    )

  private def buildBody(company: String, lang: String): ZIO[Repos, RepositoryError, String] =
    for {
      all   <- ArticleRepository.all((ModelId.ARTICLE.modelid, company))
      accs  <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      vats  <- VatRepository.all((ModelId.VAT.modelid, company))
      units <- MasterfileRepository.all((ModelId.QUANTITY_UNIT.modelid, company))
    } yield I18n.withLocale(lang) {
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
      val formHtml = ArticleFormView.render(blank(company), accs, vats, units)
      val listHtml = ArticleListView.render(
        page, company, "",
        rowMode  = HtmxTable.RowMode.Fetch("#article-form"),
        detailFn = a => s"/html/article/${a.id}/${a.modelid}/${a.company}"
      )
      Html.getX(prefix, ModelId.ARTICLE.modelid, company, formHtml, listHtml)
    }

  private def render(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("article"), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(bodyHtml)
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[Repos, Response] =
    Method.GET / "article-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>render(company, langOf(req))}

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "article-combined" / string("company") ->
      handler { (company: String, req: Request) =>renderFragment(company, langOf(req))}

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)