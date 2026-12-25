package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, ModelId}
import com.kabasoft.iws.repository.AccountRepository
import zio._
import zio.http._

object AccountHtmlEndpoint:
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private val filterKeys = List("id", "name", "description", "currency", "isDebit", "balancesheet")
  private def blank(company: String): Account =
    Account(
      id           = "",
      name         = "",
      description  = "",
      company      = company,
      account      = "-1",
      isDebit      = false,
      balancesheet = false,
      currency     = ""
    )

  private def applyParams(base: Account, params: Map[String, String]): Account =
    base.copy(
      name         = params.getOrElse("name",         base.name),
      description  = params.getOrElse("description",  base.description),
      account      = params.getOrElse("account",      base.account),
      currency     = params.getOrElse("currency",     base.currency),
      isDebit      = params.get("isDebit").exists(v => v == "true" || v == "on" || v == "1"),
      balancesheet = params.get("balancesheet").exists(v => v == "true" || v == "on" || v == "1"),
      company      = params.getOrElse("company",      base.company)
    )

  // ── Sorting/Filtering Helpers ───────────────────────────────────────────
  private def orderingFor(key: String): Option[Ordering[Account]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "description" => Some(Ordering.by(_.description))
      case "currency"    => Some(Ordering.by(_.currency))
      case "isDebit" => Some(Ordering.by(_.isDebit))
      case "balancesheet"    => Some(Ordering.by(_.balancesheet))
      case _             => None

  private def searchText(a: Account, q: String): Boolean =
    a.id.contains(q) || a.name.toLowerCase.contains(q.toLowerCase) || a.description.toLowerCase.contains(q.toLowerCase)

  private def matches(a: Account, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => a.id.contains(v)
        case "name"        => a.name.toLowerCase.contains(v)
        case "description" => a.description.toLowerCase.contains(v)
        case "currency"    => a.currency.toLowerCase.contains(v)
        case "isDebit" => a.isDebit.toString.contains(v)
        case "balancesheet"    => a.balancesheet.toString.contains(v)
        case _             => true

  // ── Routes ─────────────────────────────────────────────────────────────

  private val listGet: Route[AccountRepository, Response] =
    Method.GET / "html" / "account-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang = langOf(req)
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption)
          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort")
          .map(HtmxTable.Page.parseSort)
          .filter(_.nonEmpty)
          .getOrElse(HtmxTable.Page.defaultSort)

       
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)

            HtmxResponse.html(
              I18n.withLocale(lang) {
                AccountListView.render(
                  page = HtmxTable.Page(slice, page, size, total, sort),
                  company = company,
                  query = query,
                  filterValues = filters
                )
              })
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[AccountRepository, Response] =
    Method.GET / "html" / "account" / "new-form" / int("modelid") / string("company") ->
      handler { (_: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        AccountRepository
          .all((ModelId.ACCOUNT.modelid, company))
          .map(all => HtmxResponse.html(
            I18n.withLocale(lang) {
              AccountFormView.render(blank(company), all, mode = "create")
            }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[AccountRepository, Response] =
    Method.GET / "html" / "account" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          acc <- AccountRepository.getById((id, modelid, company))
          all <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            AccountFormView.render(acc, all, mode = "view")
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[AccountRepository, Response] =
    Method.PUT / "html" / "account" ->
      handler { (req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          body     <- req.body.asString
          params    = HtmxResponse.parseForm(body)
          mode      = params.getOrElse("mode", "view")
          company   = params.getOrElse("company", "")
          modelid   = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.ACCOUNT.modelid)
          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else AccountRepository.getById((params.getOrElse("id", ""), modelid, company))
          toSave   = applyParams(existing, params)
          _       <- if mode == "create" then AccountRepository.create(toSave)
          else AccountRepository.modify(toSave)

          fresh   <- AccountRepository.getById((toSave.id, modelid, company))
          all     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            AccountFormView.render(fresh, all, mode = "view")
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  // Add listGet to the routes!
  val routes: Routes[AccountRepository, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug