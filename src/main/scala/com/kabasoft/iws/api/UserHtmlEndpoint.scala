package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, User}
import com.kabasoft.iws.repository.UserRepository
import zio._
import zio.http._

object UserHtmlEndpoint:

  type Repos = UserRepository

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): User =
    User(
      id = -1, userName = "", firstName = "", lastName = "",
      hash = "", phone = "", email = "", department = "", menu = "",
      company = company, modelid = ModelId.USER.modelid,
      roles = Nil, rights = Nil, modules = Nil)

  private def renderUser(u: User, lang: String, mode: String = "view")
  : ZIO[Any, Nothing, String] =
    ZIO.succeed(
      I18n.withLocale(lang) {
        UserFormView.render(u, mode)
      })

  private def applyParams(existing: User, params: Map[String, String]): User =
    existing.copy(
      userName   = params.getOrElse("userName", existing.userName),
      firstName  = params.getOrElse("firstName", existing.firstName),
      lastName   = params.getOrElse("lastName", existing.lastName),
      email      = params.getOrElse("email", existing.email),
      phone      = params.getOrElse("phone", existing.phone),
      department = params.getOrElse("department", existing.department),
      menu       = params.getOrElse("menu", existing.menu))

  private def orderingFor(key: String): Option[Ordering[User]] =
    key match
      case "id"        => Some(Ordering.by(_.id))
      case "userName"  => Some(Ordering.by(_.userName))
      case "firstName" => Some(Ordering.by(_.firstName))
      case "lastName"  => Some(Ordering.by(_.lastName))
      case "email"     => Some(Ordering.by(_.email))
      case _           => None

  private def searchText(u: User, q: String): Boolean =
    u.userName.toLowerCase.contains(q.toLowerCase) || u.lastName.toLowerCase.contains(q.toLowerCase)

  private def matches(u: User, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"        => u.id.toString.contains(v)
        case "userName"  => u.userName.toLowerCase.contains(v)
        case "firstName" => u.firstName.toLowerCase.contains(v)
        case "lastName"  => u.lastName.toLowerCase.contains(v)
        case "email"     => u.email.toLowerCase.contains(v)
        case _           => true

  private val listGet: Route[UserRepository, Response] =
    Method.GET / "html" / "user-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang    = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(List("id", "userName", "firstName", "lastName", "email"), req.queryParam)

        UserRepository.all((ModelId.USER.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
                UserListView.render(
                  HtmxTable.Page(slice, page, size, total, sort),
                  company,
                  query,
                  filterValues = filters
                )
              }
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[Any, Response] =
    Method.GET / "html" / "user" / "new" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        ZIO.succeed(HtmxResponse.html(
          I18n.withLocale(lang) {
            UserFormView.render(blank(company), mode = "create")
          }))
      }

  private val formGet: Route[Repos, Response] =
    Method.GET / "html" / "user" / int("id") / int("modelid") / string("company") ->
      handler { (id: Int, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          u    <- UserRepository.getById((id, modelid, company))
          html <- renderUser(u, lang)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[Repos, Response] =
    Method.PUT / "html" / "user" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        (for {
          body    <- req.body.asString
          params   = HtmxResponse.parseForm(body)
          mode     = params.getOrElse("mode", "view")
          id       = params.get("id").flatMap(_.toIntOption).getOrElse(-1)
          modelid  = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.USER.modelid)
          company  = params.getOrElse("company", "")
          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else UserRepository.getById((id, modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then UserRepository.create(toSave).unit
          else UserRepository.modify(toSave).unit
          fresh    <- UserRepository.getById((toSave.id, modelid, company))
          html     <- renderUser(fresh, lang)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[Repos, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug