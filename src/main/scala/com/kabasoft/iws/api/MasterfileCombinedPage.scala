package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Masterfile, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.MasterfileRepository
import zio._
import zio.http._

object MasterfileCombinedPage:

  // Map the URL prefix to the correct modelid
  private def modelIdFor(prefix: String): Int = prefix match
    case "qty"          => ModelId.QUANTITY_UNIT.modelid
    case "bank"         => ModelId.BANK.modelid
    case "currency"     => ModelId.CURRENCY.modelid
    case "accountClass" => ModelId.ACCOUNT_CLASS.modelid
    case "accountGroup" => ModelId.ACCOUNT_GROUP.modelid
    case "cc" => ModelId.COST_CEMTER.modelid
    // Add other masterfile prefixes here as needed
    case _              => -1

  private def buildBody(
                         modelid: Int,
                         company: String,
                         title:   String
                       ): ZIO[MasterfileRepository, RepositoryError, String] =
    MasterfileRepository.all((modelid, company)).map { all =>
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)

      val formHtml = MasterfileFormView.render(
        Masterfile(id = "", modelid = modelid, company = company))

      val listHtml = MasterfileListView.render(page, modelid, company, "")

      Html.getX("masterfile", modelid, company, formHtml, listHtml)
    }

  private def render(modelid: Int, company: String, title: String)
  : ZIO[MasterfileRepository, Nothing, Response] =
    buildBody(modelid, company, title)
      .map(bodyHtml => HtmxResponse.htmlNoCache(HtmxPage.renderRaw(title, bodyHtml)))
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(modelid: Int, company: String, title: String)
  : ZIO[MasterfileRepository, Nothing, Response] =
    buildBody(modelid, company, title)
      .map(bodyHtml => HtmxResponse.htmlNoCache(bodyHtml))
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  // ✅ Matches: /qty-combined-htmx/1000
  private val pageGet: Route[MasterfileRepository, Response] =
    Method.GET / string("prefixCombinedHtmx") / string("company") ->
      handler { (prefixCombinedHtmx: String, company: String, req: Request) =>
        val prefix  = prefixCombinedHtmx.stripSuffix("-combined-htmx")
        val modelid = modelIdFor(prefix)
        val lang  = Messages.langFrom(req.rawHeader("accept-language"))
        val title = Messages.masterfileTitle(modelid, lang)
        render(modelid, company, title)
      }

  // ✅ Matches: /html/qty-combined/1000
  private val fragmentGet: Route[MasterfileRepository, Response] =
    Method.GET / "html" / string("prefixCombined") / string("company") ->
      handler { (prefixCombined: String, company: String, req: Request) =>
        val prefix  = prefixCombined.stripSuffix("-combined")
        val modelid = modelIdFor(prefix)
        val lang  = Messages.langFrom(req.rawHeader("accept-language"))
        val title = Messages.masterfileTitle(modelid, lang)
        renderFragment(modelid, company, title)
      }

  val routes: Routes[MasterfileRepository, Response] = Routes(pageGet, fragmentGet)