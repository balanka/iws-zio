package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, User}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.UserRepository
import zio.*
import zio.http.*

object UserCombinedPage:

  private val prefix = "user"
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): User =
    User(
      id = -1, userName = "", firstName = "", lastName = "",
      hash = "", phone = "", email = "", department = "", menu = "",
      company = company, modelid = ModelId.USER.modelid,
      roles = Nil, rights = Nil, modules = Nil)

  private def buildBody(company: String, lang: String): ZIO[UserRepository, RepositoryError, String] =
    UserRepository.all((ModelId.USER.modelid, company)).map { all =>
      I18n.withLocale(lang) {
        val sorted = all.sortBy(_.id)
        val initialSize = 20
        val slice = sorted.take(initialSize)
        val page = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
        val formHtml = UserFormView.render(blank(company), mode = "view")
        val listHtml = UserListView.render(
          page, company, "",
          rowMode = HtmxTable.RowMode.Fetch("#user-form"),
          detailFn = u => s"/html/user/${u.id}/${u.modelid}/${u.company}")
        Html.getX(prefix, ModelId.USER.modelid, company, formHtml, listHtml)
      }
    }

  private def render(company: String, lang: String): ZIO[UserRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => HtmxResponse.htmlNoCache(HtmxPage.renderRaw("User", bodyHtml)))
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String): ZIO[UserRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml => I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw("User", bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[UserRepository, Response] =
    Method.GET / "user-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) => render(company , langOf(req)) }

  private val fragmentGet: Route[UserRepository, Response] =
    Method.GET / "html" / "user-combined" / string("company") ->
      handler { (company: String, req: Request) => renderFragment(company , langOf(req)) }

  val routes: Routes[UserRepository, Response] = Routes(pageGet, fragmentGet)