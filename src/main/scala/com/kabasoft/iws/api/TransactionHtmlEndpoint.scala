package com.kabasoft.iws.api

import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.domain.{ModelId, Transaction, TransactionDetails, Vat}
import com.kabasoft.iws.repository.{
  AccountRepository, ArticleRepository, FModuleRepository,
  PartnerRepository, StoreRepository, TransactionRepository, VatRepository
}
import com.kabasoft.iws.service.TransactionService
import zio._
import zio.http._
import java.time.{Instant, LocalDate, ZoneId}

object TransactionHtmlEndpoint:

  type FormEnv =
    AccountRepository & ArticleRepository & FModuleRepository &
      PartnerRepository & StoreRepository & TransactionRepository &
      TransactionService & VatRepository & FormLists.Cache

  private def orderingFor(key: String): Option[Ordering[Transaction]] =
    key match
      case "id" => Some(Ordering.by(_.id.toLong))
      case "oid" => Some(Ordering.by(_.oid))
      case "modelid" => Some(Ordering.by(_.modelid))
      case "period" => Some(Ordering.by(_.period))
      case "contact" => Some(Ordering.by(_.contact))
      case "account" => Some(Ordering.by(_.account))
      case "store" => Some(Ordering.by(_.store))
      case "text" => Some(Ordering.by(_.text))
      case "total" =>
        Some(Ordering.by((t: Transaction) =>
          t.lines.map(_.amount).foldLeft(java.math.BigDecimal.ZERO)(_.add(_))))
      case "posted" => Some(Ordering.by(_.posted))
      case _ => None

  private def searchText(t: Transaction, q: String): Boolean =
    t.id.toString.contains(q) ||
      t.oid.toLowerCase.contains(q) ||
      t.text.toLowerCase.contains(q)

  private def matches(t: Transaction, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id" => t.id.toString.contains(v)
        case "oid" => t.oid.toLowerCase.contains(v)
        case "modelid" => t.modelid.toString.contains(v)
        case "period" => t.period.toString.contains(v)
        case "contact" => t.contact.toLowerCase.contains(v)
        case "account" => t.account.toLowerCase.contains(v)
        case "store" => t.store.toLowerCase.contains(v)
        case "text" => t.text.toLowerCase.contains(v)
        case "total" =>
          val tot = t.lines.map(_.amount).foldLeft(java.math.BigDecimal.ZERO)(_.add(_))
          tot.toString.contains(v)
        case "posted" => t.posted.toString == value
        case _ => true

  private def applyParams(
                           base:   Transaction,
                           params: Map[String, String],
                           vats:   List[Vat]
                         ): Transaction =
    val transDate: Instant =
      params.get("transdate").filter(_.nonEmpty)
        .map(s => LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault()).toInstant)
        .getOrElse(base.transdate)

    val ld     = transDate.atZone(ZoneId.systemDefault()).toLocalDate
    val period = ld.getYear * 100 + ld.getMonthValue

    def rateFor(vatCode: String): java.math.BigDecimal =
      vats.find(_.id == vatCode).map(_.percent).getOrElse(java.math.BigDecimal.ZERO)

    val lines: List[TransactionDetails] =
      HtmxFormIndex.parseIndexed(params, "lines").map { m =>
        val qty   = new java.math.BigDecimal(m.getOrElse("quantity", "0"))
        val price = new java.math.BigDecimal(m.getOrElse("price",    "0"))
        val code  = m.getOrElse("vatCode", "-1")
        val rate  = rateFor(code)
        val vat   = qty.multiply(price).multiply(rate)
        val due: Instant =
          m.get("duedate").filter(_.nonEmpty)
            .map(s => LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault()).toInstant)
            .getOrElse(transDate)

        TransactionDetails(
          id          = m.getOrElse("id", "-1").toLong,
          transid     = m.getOrElse("transid", base.id.toString).toLong,
          article     = m.getOrElse("article",     ""),
          articleName = m.getOrElse("articleName", ""),
          quantity    = qty,
          unit        = m.getOrElse("unit",        ""),
          price       = price,
          currency    = m.getOrElse("currency",    "EUR"),
          duedate     = due,
          vatCode     = code,
          vat         = vat,
          text        = m.getOrElse("text",        ""),
          company     = base.company,
          modelid     = base.modelid)
      }

    base.copy(
      id        = params.get("id_display").flatMap(_.toLongOption)
        .orElse(params.get("id").flatMap(_.toLongOption))
        .getOrElse(base.id),
      oid       = params.getOrElse("oid",      base.oid),
      modelid   = base.modelid,
      period    = period,
      transdate = transDate,
      store     = params.getOrElse("store",    base.store),
      account   = params.getOrElse("account",  base.account),
      contact   = params.getOrElse("contact",  base.contact),
      text      = params.getOrElse("text",     base.text),
      footText  = params.getOrElse("footText", base.footText),
      posted    = params.get("posted").exists(v => v == "true" || v == "on" || v == "1"),
      lines     = lines
    )

  private def blank(company: String, modelid: Int): Transaction =
    val ld = LocalDate.now()
    Transaction(
      id = -1L, oid = "", contact = "", store = "", account = "-1",
      transdate = Instant.now(), enterdate = Instant.now(), postingdate = Instant.now(),
      period = ld.getYear * 100 + ld.getMonthValue,
      posted = false, modelid = modelid,
      company = company, text = "", footText = "", lines = Nil)

  private def loadLists(company: String): ZIO[FormEnv, RepositoryError, FormLists.FormData] =
    FormLists.loadWithArticlesAndVats(company, ModelId.TRANSACTION.modelid)

  private def loadCandidates(company: String, modelid: Int)
  : ZIO[TransactionRepository, Nothing, List[Transaction]] =
    if modelid <= 0 || company.isEmpty then ZIO.succeed(Nil)
    else
      TransactionRepository.all((modelid, company))
        .map(_.sortBy(-_.id).take(50))
        .catchAll(_ => ZIO.succeed(Nil))

  private def renderView(
                          t:          Transaction,
                          modelid:    Int,
                          company:    String,
                          lang:       String,
                          trigger:    Boolean = true
                        ): ZIO[FormEnv, RepositoryError, Response] =
    for {
      data       <- loadLists(company)
      candidates <- loadCandidates(company, modelid)
    } yield {
      val html = I18n.withLocale(lang) {
        TransactionFormView.render(
          t                  = t,
          fmodules           = data.fmodules,
          stores             = data.stores,
          accounts           = data.accounts,
          articles           = data.articles,
          vats               = data.vats,
          contacts           = data.contacts,
          copyFromCandidates = candidates,
          mode               = "view",
          title              = "Transaction")
      }
      if trigger then HtmxResponse.htmlWithTrigger(html, "iws:list-refresh")
      else HtmxResponse.html(html)
    }

  private val formNew: Route[FormEnv, Response] =
    Method.GET / "html" / "transaction" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          data       <- loadLists(company)
          candidates <- loadCandidates(company, modelid)
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            TransactionFormView.render(
              t                  = blank(company, modelid),
              fmodules           = data.fmodules,
              stores             = data.stores,
              accounts           = data.accounts,
              articles           = data.articles,
              vats               = data.vats,
              contacts           = data.contacts,
              copyFromCandidates = candidates,
              mode               = "create",
              title              = "Transaction")
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[FormEnv, Response] =
    Method.GET / "html" / "transaction" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t <- TransactionRepository.getById((lid, modelid, company))
              r <- renderView(t, modelid, company, lang, trigger = false)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None => ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formCopyFrom: Route[FormEnv, Response] =
    Method.GET / "html" / "transaction" / "copy-from" ->
      handler { (req: Request) =>
        val lang    = req.cookie("locale").map(_.content).getOrElse("en")
        val srcId   = req.queryParam("copyFrom").flatMap(_.toLongOption)
        val modelid = req.queryParam("record_modelid").flatMap(_.toIntOption).getOrElse(-1)
        val company = req.queryParam("company").getOrElse("")
        (srcId, modelid, company) match
          case (Some(sid), m, c) if m > 0 && c.nonEmpty =>
            (for {
              cloned     <- TransactionService.copyFrom(sid, m, m, c)
              data       <- loadLists(c)
              candidates <- loadCandidates(c, m)
            } yield HtmxResponse.htmlWithTrigger(
              I18n.withLocale(lang) {
                TransactionFormView.render(
                  t                  = cloned,
                  fmodules           = data.fmodules,
                  stores             = data.stores,
                  accounts           = data.accounts,
                  articles           = data.articles,
                  vats               = data.vats,
                  contacts           = data.contacts,
                  copyFromCandidates = candidates,
                  mode               = "create",
                  title              = "Transaction")
              },
              "iws:list-refresh"))
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case _ =>
            ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPut: Route[FormEnv, Response] =
    Method.PUT / "html" / "transaction" ->
      handler { (req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          body   <- req.body.asString
          params  = HtmxResponse.parseForm(body)

          rawMode = params.getOrElse("mode", "view")
          company = params.getOrElse("company", "").trim

          _ <- if company.isEmpty then
            ZIO.fail(new RuntimeException("Missing 'company' in form submission"))
          else ZIO.unit

          lookupId =
            params.get("id_display").flatMap(_.toLongOption).filter(_ > 0)
              .orElse(params.get("id").flatMap(_.toLongOption).filter(_ > 0))

          modelid0 =
            params.get("record_modelid").flatMap(_.toIntOption).filter(_ > 0)
              .orElse(params.get("modelid").flatMap(_.toIntOption).filter(_ > 0))

          modelid = modelid0.getOrElse(ModelId.TRANSACTION.modelid)
          mode    = if rawMode == "create" || lookupId.isEmpty then "create" else "view"

          data <- loadLists(company)

          existing <- if mode == "create" then ZIO.succeed(blank(company, modelid))
          else
            lookupId match
              case Some(lid) =>
                TransactionRepository
                  .getById((lid, modelid, company))
                  .catchAll(_ => ZIO.succeed(blank(company, modelid)))
              case None =>
                ZIO.succeed(blank(company, modelid))

          toSave = applyParams(existing, params, data.vats)

          fresh <- if mode == "create" then TransactionRepository.create(toSave)
          else
            for {
              _ <- TransactionRepository.modify(toSave)
              t <- TransactionRepository
                .getById((toSave.id, modelid, company))
                .catchAll(_ =>
                  ZIO.fail(new RuntimeException(
                    s"Modified transaction id=${toSave.id} modelid=$modelid company=$company, but it could not be reloaded")))
            } yield t

          r <- renderView(fresh, modelid, company, lang)
        } yield r)
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formCancel: Route[FormEnv, Response] =
    Method.PUT / "html" / "transaction" / "cancel" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t         <- TransactionRepository.getById((lid, modelid, company))
              cancelled <- TransactionRepository.create(t.cancel)
              r         <- renderView(cancelled, modelid, company, lang)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None => ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPost: Route[FormEnv, Response] =
    Method.PUT / "html" / "transaction" / "post" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              _ <- TransactionService.postAll(List((lid, modelid)), company)
              t <- TransactionRepository.getById((lid, modelid, company))
              r <- renderView(t, modelid, company, lang)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None => ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPostAll: Route[FormEnv, Response] =
    Method.PUT / "html" / "transaction" / "post-all" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          all <- TransactionRepository.all((modelid, company))
          ids  = all.filterNot(_.posted).map(t => (t.id, modelid))
          _   <- if ids.isEmpty then ZIO.unit
          else TransactionService.postAll(ids, company)
          r   <- renderView(blank(company, modelid), modelid, company, lang)
        } yield r)
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val listGet: Route[FormEnv, Response] =
    Method.GET / "html" / "transaction-list" ->
      handler { (req: Request) =>
        val lang    = req.cookie("locale").map(_.content).getOrElse("en")
        val modelid = req.queryParam("modelid").flatMap(_.toIntOption).getOrElse(-1)
        val company = req.queryParam("company").getOrElse("")
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption)
          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort")
          .map(HtmxTable.Page.parseSort)
          .filter(_.nonEmpty)
          .getOrElse(HtmxTable.Page.defaultSort)

        val filterKeys = List(
          "id", "oid", "modelid", "period",
          "contact", "account", "store", "text", "total", "posted")
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        if modelid < 0 || company.isEmpty then
          ZIO.succeed(HtmxResponse.html(
            """<div class="p-4 text-center text-gray-500">Select a transaction type above.</div>"""))
        else
          TransactionRepository.all((modelid, company))
            .map { all =>
              val filtered = ListQuerySupport.applyFilters(
                all, query, filters, searchText, matches)
              val sorted  = ListQuerySupport.applySort(filtered, sort, orderingFor)
              val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
              HtmxResponse.html(
                I18n.withLocale(lang) {
                  TransactionListView.render(
                    page         = HtmxTable.Page(slice, page, size, total, sort),
                    company      = company,
                    modelid      = modelid,
                    query        = query,
                    filterValues = filters)
                })
            }
            .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPrint: Route[FormEnv, Response] =
    Method.GET / "html" / "transaction" / "print" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t    <- TransactionRepository.getById((lid, modelid, company))
              data <- loadLists(company)
            } yield {
              val fmoduleName = data.fmodules.find(_.id == t.modelid).map(_.name).getOrElse("Transaction")
              val docTitle = s"$company/$fmoduleName"
              HtmxResponse.html(
                I18n.withLocale(lang) {
                  HtmxPrintPage.render(
                    docTitle,
                    TransactionFormView.render(
                      t = t,
                      fmodules = data.fmodules,
                      stores = data.stores,
                      accounts = data.accounts,
                      articles = data.articles,
                      vats = data.vats,
                      contacts = data.contacts,
                      copyFromCandidates = Nil,
                      mode = "view",
                      title = docTitle))
                })
            })
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None =>
            ZIO.succeed(Response.status(Status.BadRequest))
      }

  val routes: Routes[FormEnv, Response] =
    Routes(
      formNew,
      formGet,
      formCopyFrom,
      formPut,
      formCancel,
      formPost,
      formPostAll,
      listGet,
      formPrint
    ) @@ Middleware.debug