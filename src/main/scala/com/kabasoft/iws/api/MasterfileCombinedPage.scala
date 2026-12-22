package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Masterfile, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.MasterfileRepository
import zio._
import zio.http._

object MasterfileCombinedPage:

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  private def titleFor(prefix: String, lang: String): String =
      I18n.withLocale(lang) {
        // Try the exact key first; if missing, fall back to a capitalized prefix
        val key = prefix.toLowerCase
        val t   = I18n.t(key)
        if t == key then prefix.capitalize else t
      }

  private val masterfilePrefixes: Set[String] =
    Set( "units", "bank", "currency", "accountclass", "accountgroup", "cc")
  // Map the URL prefix to the correct modelid
  private def modelIdFor(prefix: String): Int = prefix match
    case "units"         => ModelId.QUANTITY_UNIT.modelid
    case "bank"         => ModelId.BANK.modelid
    case "currency"     => ModelId.CURRENCY.modelid
    case "accountClass" => ModelId.ACCOUNT_CLASS.modelid
    case "accountGroup" => ModelId.ACCOUNT_GROUP.modelid
    case "cc"           => ModelId.COST_CEMTER.modelid
    case "app"          => ModelId.APARTMENT.modelid
    case "room"         => ModelId.ROOM.modelid
    case _              => -1

  private def buildBody(
                         modelid: Int,
                         company: String,
                         title:   String,
                         lang:    String
                       ): ZIO[MasterfileRepository, RepositoryError, String] =
    MasterfileRepository.all((modelid, company)).map { all =>
      I18n.withLocale(lang) {
        val sorted      = all.sortBy(_.id)
        val initialSize = 20
        val slice       = sorted.take(initialSize)
        val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)
        val formHtml = MasterfileFormView.render(
          Masterfile(id = "", modelid = modelid, company = company))
        val listHtml = MasterfileListView.render(page, modelid, company, "")
        Html.getX(
          prefix   = title,
          modelid  = modelid,
          company  = company,
          formHtml = formHtml,
          listHtml = listHtml
        )
      }
    }

  private def render(modelid: Int, company: String, title: String, lang: String)
  : ZIO[MasterfileRepository, Nothing, Response] =
    buildBody(modelid, company, title, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(title, bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(modelid: Int, company: String, title: String, lang: String)
  : ZIO[MasterfileRepository, Nothing, Response] =
    buildBody(modelid, company, title, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(bodyHtml)
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[MasterfileRepository, Response] =
    Method.GET / string("prefixCombinedHtmx") / string("company") ->
      handler { (prefixCombinedHtmx: String, company: String, req: Request) =>
        val prefix = prefixCombinedHtmx.stripSuffix("-combined-htmx").toLowerCase
        if !masterfilePrefixes.contains(prefix) then
          ZIO.succeed(Response.status(Status.NotFound))
        else
          val modelid = modelIdFor(prefix)
          val lang = langOf(req)
          val title = I18n.withLocale(lang) {
            I18n.t(prefix)
          }
          render(modelid, company, title, lang)
      }

  private val fragmentGet: Route[MasterfileRepository, Response] =
    Method.GET / "html" / string("prefixCombined") / string("company") ->
      handler { (prefixCombined: String, company: String, req: Request) =>
        val prefix = prefixCombined.stripSuffix("-combined").toLowerCase
        if !masterfilePrefixes.contains(prefix) then
          ZIO.succeed(Response.status(Status.NotFound))
        else
          val modelid = modelIdFor(prefix)
          val lang = langOf(req)
          val title = I18n.withLocale(lang) {
            I18n.t(prefix)
          }
          renderFragment(modelid, company, title, lang)
      }

  val routes: Routes[MasterfileRepository, Response] = Routes(pageGet, fragmentGet)