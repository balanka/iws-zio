package com.kabasoft.iws.api

import com.kabasoft.iws.domain.ModelId
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{
  AccountRepository,
  MasterfileRepository,
  PartnerRepository,
  VatRepository
}
import zio._
import zio.http._

object BusinessPartnerCombinedPage:

  type Repos = PartnerKind.Env & AccountRepository & VatRepository &
    PartnerRepository & MasterfileRepository

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private def buildBody(kind: PartnerKind, company: String, lang: String)
  : ZIO[Repos, RepositoryError, String] =
    val prefix = kind.urlPrefix
    for {
      all      <- PartnerKind.loadAll(kind, company)
      accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
      vats     <- VatRepository.all((ModelId.VAT.modelid, company))
      contacts <- PartnerRepository.all((ModelId.CONTACT.modelid, company))
      banks    <- MasterfileRepository.all((ModelId.BANK.modelid, company))
    } yield I18n.withLocale(lang) {
      val sorted      = all.sortBy(_.id)
      val initialSize = 20
      val slice       = sorted.take(initialSize)
      val page        = HtmxTable.Page(slice, 0, initialSize, sorted.size.toLong)

      val formHtml = BusinessPartnerFormView.render(
        PartnerKind.blank(kind, company), accs, vats, contacts, banks, kind, mode = "view")
      val listHtml = BusinessPartnerListView.render(page, company, "", kind)
      Html.getX(prefix, kind.modelid, company, formHtml, listHtml)
    }

  private def render(kind: PartnerKind, company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(kind, company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(HtmxPage.renderRaw(I18n.t(kind.title.toLowerCase), bodyHtml))
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def renderFragment(kind: PartnerKind, company: String, lang: String)
  : ZIO[Repos, Nothing, Response] =
    buildBody(kind, company, lang)
      .map(bodyHtml =>
        I18n.withLocale(lang) {
          HtmxResponse.htmlNoCache(bodyHtml)
        })
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private val customerPage: Route[Repos, Response] =
    Method.GET / "customer-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(PartnerKind.Customer, company, langOf(req))
      }

  private val supplierPage: Route[Repos, Response] =
    Method.GET / "supplier-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(PartnerKind.Supplier, company, langOf(req))
      }

  private val employeePage: Route[Repos, Response] =
    Method.GET / "employee-combined-htmx" / string("company") ->
      handler { (company: String, req: Request) =>
        render(PartnerKind.Employee, company, langOf(req))
      }

  private val customerFragment: Route[Repos, Response] =
    Method.GET / "html" / "customer-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(PartnerKind.Customer, company, langOf(req))
      }

  private val supplierFragment: Route[Repos, Response] =
    Method.GET / "html" / "supplier-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(PartnerKind.Supplier, company, langOf(req))
      }

  private val employeeFragment: Route[Repos, Response] =
    Method.GET / "html" / "employee-combined" / string("company") ->
      handler { (company: String, req: Request) =>
        renderFragment(PartnerKind.Employee, company, langOf(req))
      }

  val routes: Routes[Repos, Response] =
    Routes(customerPage, supplierPage, employeePage,
      customerFragment, supplierFragment, employeeFragment)