package com.kabasoft.iws.api

import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.domain.{
  FinancialsTransaction, FinancialsTransactionDetails, ModelId
}
import com.kabasoft.iws.repository.{
  AccountRepository, FModuleRepository, FinancialsRepository,
  PartnerRepository, StoreRepository
}
import com.kabasoft.iws.service.FinancialsService
import zio._
import zio.http._
import java.time.{Instant, LocalDate, ZoneId}

object FinancialsHtmlEndpoint:

  type FormEnv =
    AccountRepository & FModuleRepository & FinancialsRepository &
      FinancialsService & PartnerRepository & StoreRepository & FormLists.Cache


  private def bd(s: String, fallback: String = "0"): java.math.BigDecimal =
    Option(s).map(_.trim).filter(v =>
      v.nonEmpty && v != "null" && v != "undefined"
    ) match
      case Some(v) => new java.math.BigDecimal(v)
      case None    => new java.math.BigDecimal(fallback)

  private def applyParams(
                           base:   FinancialsTransaction,
                           params: Map[String, String]
                         ): FinancialsTransaction =
    val transDate: Instant =
      params.get("transdate").filter(_.nonEmpty)
        .map(s => LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault()).toInstant)
        .getOrElse(base.transdate)

    val ld     = transDate.atZone(ZoneId.systemDefault()).toLocalDate
    val period = ld.getYear * 100 + ld.getMonthValue

    val lines: List[FinancialsTransactionDetails] =
      HtmxFormIndex.parseIndexed(params, "lines")
        .filterNot(_.values.forall(v => v == null || v.trim.isEmpty))
        .map { m =>
          val amount = bd(m.getOrElse("amount", "0"))
          val side   = m.get("side").exists(v => v == "true" || v == "1")
          val due: Instant =
            Option(m.getOrElse("duedate", "")).filter(_.nonEmpty)
              .map(s => LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault()).toInstant)
              .getOrElse(transDate)

          FinancialsTransactionDetails(
            id          = m.get("id").map(_.trim).filter(_.nonEmpty).flatMap(_.toLongOption).getOrElse(-1L),
            transid      = bd(m.getOrElse("transid", base.id.toString)).longValue(),
            account      = Option(m.getOrElse("account", "")).getOrElse(""),
            side         = side,
            oaccount     = Option(m.getOrElse("oaccount", "")).getOrElse(""),
            amount       = amount,
            duedate      = due,
            text         = Option(m.getOrElse("text", "")).getOrElse(""),
            currency     = Option(m.getOrElse("currency", "EUR")).getOrElse("EUR"),
            company      = base.company,
            accountName  = Option(m.getOrElse("accountName", "")).getOrElse(""),
            oaccountName = Option(m.getOrElse("oaccountName", "")).getOrElse(""),
            modelid      = base.modelid)
        }

    base.copy(
      id         = params.get("id_display").flatMap(_.toLongOption)
        .orElse(params.get("id").flatMap(_.toLongOption))
        .getOrElse(base.id),
      oid        = params.getOrElse("oid",         base.oid),
      modelid    = base.modelid,
      period     = period,
      transdate  = transDate,
      contact    = params.getOrElse("contact",     base.contact),
      costcenter = params.getOrElse("costcenter",  base.costcenter),
      account    = params.getOrElse("account",     base.account),
      text       = params.getOrElse("text",        base.text),
      footText   = params.getOrElse("footText",    base.footText),
      posted     = params.get("posted").exists(v => v == "true" || v == "on" || v == "1"),
      lines      = lines
    )

  private def blank(company: String, modelid: Int): FinancialsTransaction =
    val ld = LocalDate.now()
    FinancialsTransaction(
      id = -1L, oid = "", contact = "", costcenter = "", account = "-1",
      transdate = Instant.now(), enterdate = Instant.now(), postingdate = Instant.now(),
      period = ld.getYear * 100 + ld.getMonthValue,
      posted = false, modelid = modelid,
      company = company, text = "", footText = "", lines = Nil)

  private def orderingFor(key: String): Option[Ordering[FinancialsTransaction]] =
    key match
      case "id" => Some(Ordering.by(_.id))
      case "oid" => Some(Ordering.by(_.oid))
      case "modelid" => Some(Ordering.by(_.modelid))
      case "period" => Some(Ordering.by(_.period))
      case "costcenter" => Some(Ordering.by(_.costcenter))
      case "contact" => Some(Ordering.by(_.contact))
      case "account" => Some(Ordering.by(_.account))
      case "text" => Some(Ordering.by(_.text))
      case "posted" => Some(Ordering.by(_.posted))
      case _ => None

  private def searchText(t: FinancialsTransaction, q: String): Boolean =
    t.id.toString.contains(q) ||
      t.oid.toLowerCase.contains(q) ||
      t.text.toLowerCase.contains(q)

  private def matches(t: FinancialsTransaction, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id" => t.id.toString.contains(v)
        case "oid" => t.oid.toLowerCase.contains(v)
        case "modelid" => t.modelid.toString.contains(v)
        case "period" => t.period.toString.contains(v)
        case "contact" => t.contact.toLowerCase.contains(v)
        case "costcenter" => t.costcenter.toLowerCase.contains(v)
        case "text" => t.text.toLowerCase.contains(v)
        case "total" =>
          val tot = t.lines.map(_.amount).foldLeft(java.math.BigDecimal.ZERO)(_.add(_))
          tot.toString.contains(v)
        case "posted" => t.posted.toString == value
        case _ => true

  private def loadLists(company: String): ZIO[FormEnv, RepositoryError, FormLists.FormData] =
    FormLists.loadBase(company, ModelId.FINANCIALS.modelid)

  private def loadCandidates(company: String, modelid: Int)
  : ZIO[FinancialsRepository, Nothing, List[FinancialsTransaction]] =
    if modelid <= 0 || company.isEmpty then ZIO.succeed(Nil)
    else
      FinancialsRepository.all((modelid, company))
        .map(_.sortBy(-_.id).take(50))
        .catchAll(_ => ZIO.succeed(Nil))

  private def renderView(
                          t:          FinancialsTransaction,
                          modelid:    Int,
                          company:    String,
                          lang:       String,
                          trigger:    Boolean = true
                        ): ZIO[FormEnv, RepositoryError, Response] =
    for {
      data       <- loadLists(company)
      candidates <- loadCandidates(company, modelid)
    } yield {
      // Wrap in withLocale to guarantee the correct language is used
      val html = I18n.withLocale(lang) {
        FinancialsFormView.render(
          t                  = t,
          fmodules           = data.fmodules,
          stores             = data.stores,
          accounts           = data.accounts,
          contacts           = data.contacts,
          copyFromCandidates = candidates,
          mode               = "view")
      }
      if trigger then HtmxResponse.htmlWithTrigger(html, "iws:list-refresh")
      else HtmxResponse.html(html)
    }

  // ── routes ─────────────────────────────────────────────────────────────

  private val formNew: Route[FormEnv, Response] =
    Method.GET / "html" / "financials" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          data       <- loadLists(company)
          candidates <- loadCandidates(company, modelid)
        } yield HtmxResponse.html(
          I18n.withLocale(lang) {
            FinancialsFormView.render(
              t                  = blank(company, modelid),
              fmodules           = data.fmodules,
              stores             = data.stores,
              accounts           = data.accounts,
              contacts           = data.contacts,
              copyFromCandidates = candidates,
              mode               = "create")
          }))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[FormEnv, Response] =
    Method.GET / "html" / "financials" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t <- FinancialsRepository.getById((lid, modelid, company))
              r <- renderView(t, modelid, company, lang, trigger = false)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None =>
            ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formCopyFrom: Route[FormEnv, Response] =
    Method.GET / "html" / "financials" / "copy-from" ->
      handler { (req: Request) =>
        val lang    = req.cookie("locale").map(_.content).getOrElse("en")
        val srcId   = req.queryParam("copyFrom").flatMap(_.toLongOption)
        val modelid = req.queryParam("record_modelid").flatMap(_.toIntOption).getOrElse(-1)
        val company = req.queryParam("company").getOrElse("")
        (srcId, modelid, company) match
          case (Some(sid), m, c) if m > 0 && c.nonEmpty =>
            (for {
              cloned     <- FinancialsService.copyFrom(sid, m, m, c)
              data       <- loadLists(c)
              candidates <- loadCandidates(c, m)
            } yield HtmxResponse.htmlWithTrigger(
              I18n.withLocale(lang) {
                FinancialsFormView.render(
                  t                  = cloned,
                  fmodules           = data.fmodules,
                  stores             = data.stores,
                  accounts           = data.accounts,
                  contacts           = data.contacts,
                  copyFromCandidates = candidates,
                  mode               = "create")
              },
              "iws:list-refresh"))
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case _ =>
            ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPut: Route[FormEnv, Response] =
    Method.PUT / "html" / "financials" ->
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

          modelid = modelid0.getOrElse(ModelId.FINANCIALS.modelid)
          mode    = if rawMode == "create" || lookupId.isEmpty then "create" else "view"

          existing <- if mode == "create" then ZIO.succeed(blank(company, modelid))
          else
            lookupId match
              case Some(lid) =>
                FinancialsRepository
                  .getById((lid, modelid, company))
                  .catchAll(_ => ZIO.succeed(blank(company, modelid)))
              case None =>
                ZIO.succeed(blank(company, modelid))

          toSave = applyParams(existing, params)

          fresh <- if mode == "create" then FinancialsRepository.create(toSave)
          else
            for {
              _ <- FinancialsRepository.modify(toSave)
              t <- FinancialsRepository
                .getById((toSave.id, modelid, company))
                .catchAll(_ =>
                  ZIO.fail(new RuntimeException(
                    s"Modified financials id=${toSave.id} modelid=$modelid company=$company, but it could not be reloaded")))
            } yield t

          r <- renderView(fresh, modelid, company, lang)
        } yield r)
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formCancel: Route[FormEnv, Response] =
    Method.PUT / "html" / "financials" / "cancel" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t         <- FinancialsRepository.getById((lid, modelid, company))
              cancelled <- FinancialsRepository.create(t.cancel)
              r         <- renderView(cancelled, modelid, company, lang)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None => ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPost: Route[FormEnv, Response] =
    Method.PUT / "html" / "financials" / "post" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              _ <- FinancialsService.postAll(List(lid), modelid, company)
              t <- FinancialsRepository.getById((lid, modelid, company))
              r <- renderView(t, modelid, company, lang)
            } yield r)
              .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
          case None => ZIO.succeed(Response.status(Status.BadRequest))
      }

  private val formPostAll: Route[FormEnv, Response] =
    Method.PUT / "html" / "financials" / "post-all" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          all <- FinancialsRepository.all((modelid, company))
          ids  = all.filterNot(_.posted).map(_.id)
          _   <- if ids.isEmpty then ZIO.unit
          else FinancialsService.postAll(ids, modelid, company)
          r   <- renderView(blank(company, modelid), modelid, company, lang)
        } yield r)
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val listGet: Route[FormEnv, Response] =
    Method.GET / "html" / "financials-list" ->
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
          "contact", "costcenter", "text", "total", "posted")
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        if modelid < 0 || company.isEmpty then
          ZIO.succeed(HtmxResponse.html(
            """<div class="p-4 text-center text-gray-500">Select a financials type above.</div>"""))
        else
          FinancialsRepository.all((modelid, company))
            .map { all =>
              val filtered = ListQuerySupport.applyFilters(
                all, query, filters, searchText, matches)
              val sorted  = ListQuerySupport.applySort(filtered, sort, orderingFor)
              val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
              HtmxResponse.html(
                I18n.withLocale(lang) {
                  FinancialsListView.render(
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
    Method.GET / "html" / "financials" / "print" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        id.toLongOption match
          case Some(lid) =>
            (for {
              t    <- FinancialsRepository.getById((lid, modelid, company))
              data <- loadLists(company)
            } yield {
              val fmoduleName = data.fmodules.find(_.id == t.modelid).map(_.name).getOrElse("Financials")
              val docTitle = s"$company/$fmoduleName"
              HtmxResponse.html(
                I18n.withLocale(lang) {
                  HtmxPrintPage.render(
                    docTitle,
                    FinancialsFormView.render(
                      t = t,
                      fmodules = data.fmodules,
                      stores = data.stores,
                      accounts = data.accounts,
                      contacts = data.contacts,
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