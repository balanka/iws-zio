package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{ModelId, Permission}
import com.kabasoft.iws.repository.PermissionRepository
import zio._
import zio.http._

object PermissionHtmlEndpoint:

  type Repos = PermissionRepository
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private def blank(company: String): Permission =
    Permission(
      id = -1, name = "", description = "", short = "",
      modelid = ModelId.PERMISSION.modelid,
      company = company)

  private def renderPermission(p: Permission, mode: String = "view")
  : ZIO[Any, Nothing, String] = ZIO.succeed(PermissionFormView.render(p, mode))

  private def applyParams(existing: Permission, params: Map[String, String]): Permission =
    existing.copy(
      id          = params.get("id_display").flatMap(_.toIntOption).getOrElse(existing.id),
      name        = params.getOrElse("name", existing.name),
      description = params.getOrElse("description", existing.description),
      short       = params.getOrElse("short", existing.short))

  private def orderingFor(key: String): Option[Ordering[Permission]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "short"       => Some(Ordering.by(_.short))
      case "description" => Some(Ordering.by(_.description))
      case _             => None

  private def searchText(p: Permission, q: String): Boolean =
    p.id.toString.contains(q) || p.name.toLowerCase.contains(q.toLowerCase)

  private def matches(p: Permission, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => p.id.toString.contains(v)
        case "name"        => p.name.toLowerCase.contains(v)
        case "short"       => p.short.toLowerCase.contains(v)
        case "description" => p.description.toLowerCase.contains(v)
        case _             => true

  private val listGet: Route[PermissionRepository, Response] =
    Method.GET / "html" / "permission-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(List("id", "name", "short", "description"), req.queryParam)

        PermissionRepository.all((ModelId.PERMISSION.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              PermissionListView.render(
                HtmxTable.Page(slice, page, size, total, sort),
                company,
                query,
                filterValues = filters
              )
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[Any, Response] =
    Method.GET / "html" / "permission" / "new" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, _: Request) =>
        ZIO.succeed(HtmxResponse.html(
          PermissionFormView.render(blank(company), mode = "create")))
      }

  private val formGet: Route[Repos, Response] =
    Method.GET / "html" / "permission" / int("id") / int("modelid") / string("company") ->
      handler { (id: Int, modelid: Int, company: String, _: Request) =>
        (for {
          p    <- PermissionRepository.getById((id, modelid, company))
          html <- renderPermission(p)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[Repos, Response] =
    Method.PUT / "html" / "permission" ->
      handler { (req: Request) =>
        (for {
          body    <- req.body.asString
          params   = HtmxResponse.parseForm(body)
          mode     = params.getOrElse("mode", "view")
          id       = params.get("id").flatMap(_.toIntOption).getOrElse(-1)
          modelid  = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.PERMISSION.modelid)
          company  = params.getOrElse("company", "")
          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else PermissionRepository.getById((id, modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then PermissionRepository.create(toSave).unit
          else PermissionRepository.modify(toSave).unit
          fresh    <- PermissionRepository.getById((toSave.id, modelid, company))
          html     <- renderPermission(fresh)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[Repos, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug