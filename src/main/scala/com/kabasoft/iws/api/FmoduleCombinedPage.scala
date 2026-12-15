package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Fmodule, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, FModuleRepository}
import zio._
import zio.http._

object FmoduleCombinedPage:

  private val prefix = "fmodule"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Fmodule =
    Fmodule(
      id = -1, name = "", description = "", parent = "", copyFrom = "",
      account = "-1", isDebit = false,
      accFilter = "", oaccFilter = "",
      template1 = "", template2 = "",
      modelid = ModelId.FMODULE.modelid,
      company = company)

  private type Repos = FModuleRepository & AccountRepository

  private def buildBody(company: String, lang: String): ZIO[Repos, RepositoryError, String] =
    for {
      all  <- FModuleRepository.all((ModelId.FMODULE.modelid, company))
      accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
    } yield I18n.withLocale(lang) {
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)

      val formHtml = FmoduleFormView.render(blank(company), accs, mode = "view")
      val listHtml = FmoduleListView.render(
        page, company, "",
        rowMode  = HtmxTable.RowMode.Fetch("#fmodule-form"),
        detailFn = m => s"/html/fmodule/${m.id}/${m.modelid}/${m.company}")
      Html.getX(prefix, ModelId.FMODULE.modelid, company, formHtml, listHtml)
    }

  private def render(company: String, lang: String): ZIO[Repos, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("fmodule"), bodyHtml))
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
    Method.GET / "fmodule-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(company, langOf(req))
      }

  private val fragmentGet: Route[Repos, Response] =
    Method.GET / "html" / "fmodule-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(company, langOf(req))
      }

  val routes: Routes[Repos, Response] = Routes(pageGet, fragmentGet)