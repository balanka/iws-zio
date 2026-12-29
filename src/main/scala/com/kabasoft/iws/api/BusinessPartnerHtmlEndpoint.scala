package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{BankAccount, BusinessPartner, Customer, Employee, ModelId, Supplier}
import com.kabasoft.iws.repository.{
  AccountRepository, BankAccountRepository, CustomerRepository,
  EmployeeRepository, MasterfileRepository, PartnerRepository,
  SupplierRepository, VatRepository
}
import zio._
import zio.http._

object BusinessPartnerHtmlEndpoint:

  type FormEnv = AccountRepository & VatRepository & PartnerRepository &
    BankAccountRepository & MasterfileRepository
  type Repos   = PartnerKind.Env & FormEnv

  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")

  // ── Params → entity ─────────────────────────────────────────────────────
  private def applyParams(existing: BusinessPartner, kind: PartnerKind, params: Map[String, String]): BusinessPartner =
    val parentId = params.getOrElse("id_display", existing.id)

    val name        = params.getOrElse("name",        existing.name)
    val description = params.getOrElse("description", existing.description)
    val street      = params.getOrElse("street",      existing.street)
    val zip         = params.getOrElse("zip",         existing.zip)
    val city        = params.getOrElse("city",        existing.city)
    val state       = params.getOrElse("state",       existing.state)
    val country     = params.getOrElse("country",     existing.country)
    val phone       = params.getOrElse("phone",       existing.phone)
    val email       = params.getOrElse("email",       existing.email)
    val account     = params.getOrElse("account",     existing.account)
    val oaccount    = params.getOrElse("oaccount",    existing.oaccount)
    val taxCode     = params.getOrElse("taxCode",     existing.taxCode)
    val vatCode     = params.getOrElse("vatCode",     existing.vatCode)
    val currency    = params.getOrElse("currency",    existing.currency)
    val contact     = params.getOrElse("contact",     existing.contact)

    val bankAccounts: List[BankAccount] =
      HtmxFormIndex.parseIndexed(params, "bankaccounts").map { m =>
        BankAccount(
          id      = m.getOrElse("id", ""),
          bic     = m.getOrElse("bic", ""),
          owner   = parentId,
          company = existing.company,
          modelid = ModelId.BANK_ACCOUNT.modelid)
      }

    (kind, existing) match
      case (Customer, c: Customer) =>
        c.copy(id = parentId, name = name, description = description,
          street = street, zip = zip, city = city, state = state,
          country = country, phone = phone, email = email,
          account = account, oaccount = oaccount,
          taxCode = taxCode, vatCode = vatCode, currency = currency,
          contact = contact, bankaccounts = bankAccounts)

      case (Supplier, s: Supplier) =>
        s.copy(id = parentId, name = name, description = description,
          street = street, zip = zip, city = city, state = state,
          country = country, phone = phone, email = email,
          account = account, oaccount = oaccount,
          taxCode = taxCode, vatCode = vatCode, currency = currency,
          contact = contact, bankaccounts = bankAccounts)

      case (Employee, e: Employee) =>
        val salary = java.math.BigDecimal(params.getOrElse("salary", e.salary.toString))
        e.copy(id = parentId, name = name, description = description,
          street = street, zip = zip, city = city, state = state,
          country = country, phone = phone, email = email,
          account = account, oaccount = oaccount,
          taxCode = taxCode, vatCode = vatCode, currency = currency,
          contact = contact, bankaccounts = bankAccounts, salary = salary)

      case _ => existing

  // ── Form renderer ───────────────────────────────────────────────────────
  private def renderForm(kind: PartnerKind, lang: String)(p: BusinessPartner, mode: String = "view")
  : ZIO[FormEnv, com.kabasoft.iws.domain.AppError.RepositoryError, String] =
    for {
      accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, p.company))
      vats     <- VatRepository.all((ModelId.VAT.modelid, p.company))
      contacts <- PartnerRepository.all((ModelId.CONTACT.modelid, p.company))
      bankAccs <- BankAccountRepository.getByOwner(
        p.id,
        ModelId.BANK_ACCOUNT.modelid,
        p.company)
      bankMf   <- MasterfileRepository.all((ModelId.BANK.modelid, p.company))
      withBanks = p match
        case c: Customer => c.copy(bankaccounts = bankAccs)
        case s: Supplier => s.copy(bankaccounts = bankAccs)
        case e: Employee => e.copy(bankaccounts = bankAccs)
        case _           => p
    } yield I18n.withLocale(lang) {
      BusinessPartnerFormView.render(withBanks, accs, vats, contacts, bankMf, kind, mode)
    }

  // ── List Sorting/Filtering Helpers ──────────────────────────────────────


  private def searchText(p: BusinessPartner, q: String): Boolean =
    p.id.contains(q) ||
      p.name.toLowerCase.contains(q.toLowerCase) ||
      p.city.toLowerCase.contains(q.toLowerCase)

  private val filterKeys: List[String] =
      List("id", "name", "street", "zip", "city", "state", "country", "phone", "email", "account", "oaccount", "vat")

  private def orderingFor(key: String): Option[Ordering[BusinessPartner]] =
    key match
      case "id"       => Some(Ordering.by(_.id))
      case "name"     => Some(Ordering.by(_.name))
      case "street"   => Some(Ordering.by(_.street))
      case "zip"      => Some(Ordering.by(_.zip))
      case "city"     => Some(Ordering.by(_.city))
      case "state"     => Some(Ordering.by(_.state))
      case "country"     => Some(Ordering.by(_.country))
      case "phone"    => Some(Ordering.by(_.phone))
      case "email"    => Some(Ordering.by(_.email))
      case "account"  => Some(Ordering.by(_.account))
      case "oaccount" => Some(Ordering.by(_.oaccount))
      case "vat"      => Some(Ordering.by(_.vatCode))
      case _          => None

  private def matches(p: BusinessPartner, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"       => p.id.toLowerCase.contains(v)
        case "name"     => p.name.toLowerCase.contains(v)
        case "street"   => p.street.toLowerCase.contains(v)
        case "zip"      => p.zip.toLowerCase.contains(v)
        case "city"     => p.city.toLowerCase.contains(v)
        case "state"     => p.state.toLowerCase.contains(v)
        case "country"     => p.country.toLowerCase.contains(v)
        case "phone"    => p.phone.toLowerCase.contains(v)
        case "email"    => p.email.toLowerCase.contains(v)
        case "account"  => p.account.toLowerCase.contains(v)
        case "oaccount" => p.oaccount.toLowerCase.contains(v)
        case "vat"      => p.vatCode.toLowerCase.contains(v)
        case _          => true

  // ── List handler ────────────────────────────────────────────────────────
  private def handleList(kind: PartnerKind, company: String, req: Request)
  : ZIO[PartnerKind.Env, Nothing, Response] =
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

    PartnerKind
      .loadAll(kind, company)
      .map { all =>
        val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
        val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
        val (slice, total) = ListQuerySupport.paginate(sorted, page, size)

        HtmxResponse.html(
          I18n.withLocale(lang) {
            BusinessPartnerListView.render(
              HtmxTable.Page(slice, page, size, total, sort),
              company,
              query,
              kind,
              filterValues = filters
            )
          }
        )
      }
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  // ── New (blank form in create mode) ─────────────────────────────────────
  private val formNew
  : Route[AccountRepository & VatRepository & PartnerRepository & MasterfileRepository, Response] =
    Method.GET / "html" / string("prefix") / "new-form" / int("modelid") / string("company") ->
      handler { (prefix: String, modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        PartnerKind.fromPrefix(prefix) match
          case Some(kind) =>
            (for {
              accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
              vats <- VatRepository.all((ModelId.VAT.modelid, company))
              contacts <- PartnerRepository.all((ModelId.CONTACT.modelid, company))
              bankMf <- MasterfileRepository.all((ModelId.BANK.modelid, company))
            } yield HtmxResponse.html(
              I18n.withLocale(lang) {
                BusinessPartnerFormView.render(
                  PartnerKind.blank(kind, company), accs, vats, contacts, bankMf, kind,
                  mode = "create")
              }))
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None =>
            ZIO.succeed(Response.status(Status.NotFound))
      }

  // ── Form handlers ───────────────────────────────────────────────────────
  private def handleFormGet(kind: PartnerKind, lang: String)(id: String, modelid: Int, company: String)
  : ZIO[Repos, Nothing, Response] =
    (for {
      p    <- PartnerKind.load(kind, id, modelid, company)
      html <- renderForm(kind, lang)(p)
    } yield HtmxResponse.html(html))
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  private def handleFormPut(kind: PartnerKind, req: Request)
  : ZIO[Repos, Nothing, Response] =
    val lang = langOf(req)
    (for {
      body     <- req.body.asString
      params    = HtmxResponse.parseForm(body)
      mode      = params.getOrElse("mode", "view")
      id        = params.getOrElse("id", "")
      modelid   = params.get("modelid").flatMap(_.toIntOption).getOrElse(kind.modelid)
      company   = params.getOrElse("company", "")
      existing <- if mode == "create" then ZIO.succeed(PartnerKind.blank(kind, company))
      else PartnerKind.load(kind, id, modelid, company)
      toSave    = PartnerKind.applyUpdate(existing, kind, params)
      _        <- if mode == "create" then PartnerKind.create(kind, toSave)
      else PartnerKind.save(toSave)
      fresh    <- PartnerKind.load(kind, toSave.id, modelid, company)
      html     <- renderForm(kind, lang)(fresh)
    } yield HtmxResponse.html(html))
      .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))

  // ── Routes ──────────────────────────────────────────────────────────────
  private val customerList: Route[PartnerKind.Env, Response] =
    Method.GET / "html" / "customer-list" / string("company") ->
      handler { (company: String, req: Request) => handleList(PartnerKind.Customer, company, req) }

  private val supplierList: Route[PartnerKind.Env, Response] =
    Method.GET / "html" / "supplier-list" / string("company") ->
      handler { (company: String, req: Request) => handleList(PartnerKind.Supplier, company, req) }

  private val employeeList: Route[PartnerKind.Env, Response] =
    Method.GET / "html" / "employee-list" / string("company") ->
      handler { (company: String, req: Request) => handleList(PartnerKind.Employee, company, req) }

  private val customerGet: Route[Repos, Response] =
    Method.GET / "html" / "customer" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        handleFormGet(PartnerKind.Customer, langOf(req))(id, modelid, company) }

  private val supplierGet: Route[Repos, Response] =
    Method.GET / "html" / "supplier" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        handleFormGet(PartnerKind.Supplier, langOf(req))(id, modelid, company) }

  private val employeeGet: Route[Repos, Response] =
    Method.GET / "html" / "employee" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        handleFormGet(PartnerKind.Employee, langOf(req))(id, modelid, company) }

  private val customerPut: Route[Repos, Response] =
    Method.PUT / "html" / "customer" ->
      handler { (req: Request) => handleFormPut(PartnerKind.Customer, req) }

  private val supplierPut: Route[Repos, Response] =
    Method.PUT / "html" / "supplier" ->
      handler { (req: Request) => handleFormPut(PartnerKind.Supplier, req) }

  private val employeePut: Route[Repos, Response] =
    Method.PUT / "html" / "employee" ->
      handler { (req: Request) => handleFormPut(PartnerKind.Employee, req) }

  // ── Assembly ────────────────────────────────────────────────────────────
  private def newRouteFor(kind: PartnerKind, prefix: String)
  : Route[AccountRepository & VatRepository & PartnerRepository & MasterfileRepository, Response] =
    Method.GET / "html" / prefix / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = langOf(req)
        (for {
          accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          vats <- VatRepository.all((ModelId.VAT.modelid, company))
          contacts <- PartnerRepository.all((ModelId.CONTACT.modelid, company))
          bankMf <- MasterfileRepository.all((ModelId.BANK.modelid, company))
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            BusinessPartnerFormView.render(
              PartnerKind.blank(kind, company), accs, vats, contacts, bankMf, kind,
              mode = "create")
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val customerNew = newRouteFor(PartnerKind.Customer, "customer")
  private val supplierNew = newRouteFor(PartnerKind.Supplier, "supplier")
  private val employeeNew = newRouteFor(PartnerKind.Employee, "employee")

  val routes: Routes[Repos, Response] =
    Routes(
      customerList, supplierList, employeeList,
      customerNew, supplierNew, employeeNew,
      customerGet, supplierGet, employeeGet,
      customerPut, supplierPut, employeePut
    ) @@ Middleware.debug