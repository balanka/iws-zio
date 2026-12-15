package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Contact, ModelId}
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.PartnerRepository
import zio._
import zio.http._

object ContactCombinedPage:

  private val prefix = "contact"

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def blank(company: String): Contact =
    Contact(
      id = "", name = "", description = "", street = "", zip = "",
      city = "", state = "", country = "", phone = "", email = "",
      company = company)

  private def buildBody(company: String, lang: String)
  : ZIO[PartnerRepository, RepositoryError, String] =
    PartnerRepository.all((ModelId.CONTACT.modelid, company)).map { all =>
      I18n.withLocale(lang) {
        val sorted      = all.sortBy(_.id)
        val initialSize = 20
        val slice       = sorted.take(initialSize)
        val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)

        val formHtml = ContactFormView.render(blank(company), mode = "view")
        val listHtml = ContactListView.render(
          page, company, "",
          rowMode  = HtmxTable.RowMode.Fetch("#contact-form"),
          detailFn = c => s"/html/contact/${c.id}/${c.modelid}/${c.company}")
        Html.getX(prefix, ModelId.CONTACT.modelid, company, formHtml, listHtml)
      }
    }

  private def render(company: String, lang: String)
  : ZIO[PartnerRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t("contact"), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(company: String, lang: String)
  : ZIO[PartnerRepository, Nothing, Response] =
    buildBody(company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(bodyHtml)
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val pageGet: Route[PartnerRepository, Response] =
    Method.GET / "contact-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(company, langOf(req))
      }

  private val fragmentGet: Route[PartnerRepository, Response] =
    Method.GET / "html" / "contact-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(company, langOf(req))
      }

  val routes: Routes[PartnerRepository, Response] = Routes(pageGet, fragmentGet)