package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, Permission}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.PermissionRepository
import zio._
import zio.http._

object PermissionCombinedPage:
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private val prefix = "permission"

  private def blank(company: String): Permission =
    Permission(id = -1, name = "", description = "", short = "",
      modelid = ModelId.PERMISSION.modelid, company = company)

  private def buildBody(company: String, lang: String): ZIO[PermissionRepository, RepositoryError, String] =
    PermissionRepository.all((ModelId.PERMISSION.modelid, company)).map { all =>
      I18n.withLocale(lang) {
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
      val formHtml = PermissionFormView.render(blank(company), mode = "view")
      val listHtml = PermissionListView.render(
        page, company, "",
        rowMode  = HtmxTable.RowMode.Fetch("#permission-form"),
        detailFn = p => s"/html/permission/${p.id}/${p.modelid}/${p.company}")
        Html.getX(prefix, ModelId.PERMISSION.modelid, company, formHtml, listHtml)
      }
    }

  private def render(company: String, lang: String): ZIO[PermissionRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => I18n.withLocale(lang) {HtmxResponse.htmlNoCache(HtmxPage.renderRaw("Permission", bodyHtml))})
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String): ZIO[PermissionRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => I18n.withLocale(lang) {HtmxResponse.htmlNoCache(bodyHtml)})
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[PermissionRepository, Response] =
    Method.GET / "permission-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) => render(company, langOf(req)) }

  private val fragmentGet: Route[PermissionRepository, Response] =
    Method.GET / "html" / "permission-combined" / string("company") ->
      handler { (company: String, req: Request) => renderFragment(company, langOf(req)) }

  val routes: Routes[PermissionRepository, Response] = Routes(pageGet, fragmentGet)