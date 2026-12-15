package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Masterfile
import com.kabasoft.iws.repository.MasterfileRepository
import zio._
import zio.http._

object MasterfileHtmlEndpoint:

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(modelid: Int, company: String): Masterfile =
    Masterfile(id = "", modelid = modelid, company = company)

  // Single source of truth for filterable columns — must match the filter-enabled columns
  // in MasterfileListView (id, name, description, parent, modelid)
  private val filterKeys: List[String] =
    List("id", "name", "description", "parent", "modelid")

  private def applyParams(existing: Masterfile, params: Map[String, String]): Masterfile =
    existing.copy(
      id          = params.getOrElse("id_display", existing.id),
      name        = params.getOrElse("name", existing.name),
      description = params.getOrElse("description", existing.description),
      parent      = params.getOrElse("parent", existing.parent))

  // ── Sorting/Filtering Helpers ──────────────────────────────────────────
  private def orderingFor(key: String): Option[Ordering[Masterfile]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "description" => Some(Ordering.by(_.description))
      case "parent"      => Some(Ordering.by(_.parent))
      case "modelid"     => Some(Ordering.by(_.modelid))
      case _             => None

  private def searchText(m: Masterfile, q: String): Boolean =
    val ql = q.toLowerCase
    m.id.toLowerCase.contains(ql) ||
      m.name.toLowerCase.contains(ql) ||
      m.description.toLowerCase.contains(ql) ||
      m.parent.toLowerCase.contains(ql)

  private def matches(m: Masterfile, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => m.id.toLowerCase.contains(v)
        case "name"        => m.name.toLowerCase.contains(v)
        case "description" => m.description.toLowerCase.contains(v)
        case "parent"      => m.parent.toLowerCase.contains(v)
        case "modelid"     => m.modelid.toString.contains(v)
        case _             => true

  private val listGet: Route[MasterfileRepository, Response] =
    Method.GET / "html" / "masterfile-list" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang    = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption)
          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort")
          .map(HtmxTable.Page.parseSort)
          .filter(_.nonEmpty)
          .getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        MasterfileRepository.all((modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)

            HtmxResponse.html(
              I18n.withLocale(lang) {
                MasterfileListView.render(
                  HtmxTable.Page(slice, page, size, total, sort),
                  modelid,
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
    Method.GET / "html" / "masterfile" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        ZIO.succeed(HtmxResponse.html(
          I18n.withLocale(lang) {
            MasterfileFormView.render(blank(modelid, company), mode = "create")
          }))
      }

  private val formGet: Route[MasterfileRepository, Response] =
    Method.GET / "html" / "masterfile" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        MasterfileRepository.getById((id, modelid, company))
          .map(m =>
            HtmxResponse.html(
              I18n.withLocale(lang) {
                MasterfileFormView.render(m)
              }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[MasterfileRepository, Response] =
    Method.PUT / "html" / "masterfile" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        (for {
          body     <- req.body.asString
          params    = HtmxResponse.parseForm(body)
          mode      = params.getOrElse("mode", "view")
          id        = params.getOrElse("id", "")
          modelid   = params.get("modelid").flatMap(_.toIntOption).getOrElse(-1)
          company   = params.getOrElse("company", "")
          existing <- if mode == "create" then ZIO.succeed(blank(modelid, company))
          else MasterfileRepository.getById((id, modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then MasterfileRepository.create(toSave).unit
          else MasterfileRepository.modify(toSave).unit
          fresh    <- MasterfileRepository.getById((toSave.id, modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            MasterfileFormView.render(fresh)
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[MasterfileRepository, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug