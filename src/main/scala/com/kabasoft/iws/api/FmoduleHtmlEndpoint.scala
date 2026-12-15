package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Fmodule, ModelId}
import com.kabasoft.iws.repository.{AccountRepository, FModuleRepository}
import zio._
import zio.http._

object FmoduleHtmlEndpoint:

  type Repos = FModuleRepository & AccountRepository

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Fmodule =
    Fmodule(id = -1, name = "", description = "", parent = "", copyFrom = "",
      account = "-1", isDebit = false, accFilter = "", oaccFilter = "", template1 = "", template2 = "",
      modelid = ModelId.FMODULE.modelid, company = company)

  private def renderFmodule(m: Fmodule, lang: String, mode: String = "view")
  : ZIO[AccountRepository, com.kabasoft.iws.domain.AppError.RepositoryError, String] =
    AccountRepository.all((ModelId.ACCOUNT.modelid, m.company))
      .map(accounts =>
        I18n.withLocale(lang) {
          FmoduleFormView.render(m, accounts, mode)
        })

  private def applyParams(existing: Fmodule, params: Map[String, String]): Fmodule =
    existing.copy(
      id          = params.get("id_display").flatMap(_.toIntOption).getOrElse(existing.id),
      name        = params.getOrElse("name", existing.name),
      description = params.getOrElse("description", existing.description),
      parent      = params.getOrElse("parent", existing.parent),
      copyFrom    = params.getOrElse("copyFrom", existing.copyFrom),
      account     = params.getOrElse("account", existing.account),
      accFilter   = params.getOrElse("accFilter", existing.accFilter),
      oaccFilter  = params.getOrElse("oaccFilter", existing.oaccFilter),
      template1   = params.getOrElse("template1", existing.template1),
      template2   = params.getOrElse("template2", existing.template2),
      isDebit     = params.contains("isDebit"))

  private def orderingFor(key: String): Option[Ordering[Fmodule]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "parent"      => Some(Ordering.by(_.parent))
      case "description" => Some(Ordering.by(_.description))
      case _             => None

  private def searchText(m: Fmodule, q: String): Boolean =
    m.id.toString.contains(q) || m.name.toLowerCase.contains(q.toLowerCase)

  private def matches(m: Fmodule, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => m.id.toString.contains(v)
        case "name"        => m.name.toLowerCase.contains(v)
        case "parent"      => m.parent.toLowerCase.contains(v)
        case "description" => m.description.toLowerCase.contains(v)
        case _             => true

  private val listGet: Route[FModuleRepository, Response] =
    Method.GET / "html" / "fmodule-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang    = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(List("id", "name", "parent", "description"), req.queryParam)

        FModuleRepository.all((ModelId.FMODULE.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
                FmoduleListView.render(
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

  private val formNew: Route[AccountRepository, Response] =
    Method.GET / "html" / "fmodule" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          .map(accs => HtmxResponse.html(
            I18n.withLocale(lang) {
              FmoduleFormView.render(blank(company), accs, mode = "create")
            }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[Repos, Response] =
    Method.GET / "html" / "fmodule" / int("id") / int("modelid") / string("company") ->
      handler { (id: Int, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          m    <- FModuleRepository.getById((id, modelid, company))
          html <- renderFmodule(m, lang)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[Repos, Response] =
    Method.PUT / "html" / "fmodule" ->
      handler { (req: Request) =>
        val lang = langOf(req)
        (for {
          body    <- req.body.asString
          params   = HtmxResponse.parseForm(body)
          mode     = params.getOrElse("mode", "view")
          id       = params.get("id").flatMap(_.toIntOption).getOrElse(-1)
          modelid  = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.FMODULE.modelid)
          company  = params.getOrElse("company", "")
          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else FModuleRepository.getById((id, modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then FModuleRepository.create(toSave).unit
          else FModuleRepository.modify(toSave).unit
          fresh    <- FModuleRepository.getById((toSave.id, modelid, company))
          html     <- renderFmodule(fresh, lang)
        } yield HtmxResponse.html(html))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[Repos, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug