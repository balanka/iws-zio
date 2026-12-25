package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Asset, ModelId}
import com.kabasoft.iws.repository.{AccountRepository, AssetRepository, MasterfileRepository}
import zio._
import zio.http._
import java.math.BigDecimal

object AssetHtmlEndpoint:
  private def langOf(req: Request): String = req.cookie("locale").map(_.content).getOrElse("en")
  private def blank(company: String): Asset =
    Asset(
      id = "", name = "", description = "",
      company = company, account = "-1", oaccount = "-1",
      scrapValue = BigDecimal("1.00"), lifeSpan = 1, depMethod = 1,
      amount = BigDecimal("0.00"), rate = BigDecimal("0.00"),
      frequency = 1, currency = "EUR")

  private def applyParams(base: Asset, params: Map[String, String]): Asset =
    base.copy(
      id          = params.getOrElse("id_display", base.id),
      name        = params.getOrElse("name",        base.name),
      description = params.getOrElse("description", base.description),
      account     = params.getOrElse("account",     base.account),
      oaccount    = params.getOrElse("oaccount",    base.oaccount),
      currency    = params.getOrElse("currency",    base.currency),
      scrapValue  = BigDecimal(params.getOrElse("scrapValue", base.scrapValue.toString)),
      amount      = BigDecimal(params.getOrElse("amount",     base.amount.toString)),
      rate        = BigDecimal(params.getOrElse("rate",       base.rate.toString)),
      lifeSpan    = params.get("lifeSpan").flatMap(_.toIntOption).getOrElse(base.lifeSpan),
      depMethod   = params.get("depMethod").flatMap(_.toIntOption).getOrElse(base.depMethod),
      frequency   = params.get("frequency").flatMap(_.toIntOption).getOrElse(base.frequency)
    )

  // ── List View ──────────────────────────────────────────────────────────
  private val filterKeys: List[String] = List("id", "name", "description", 
  "account", "oaccount", "currency", "scrapValue", "amount","rate", "lifeSpan", "depMethod", "frequency")

  private def orderingFor(key: String): Option[Ordering[Asset]] =
    key match
      case "id"          => Some(Ordering.by(_.id))
      case "name"        => Some(Ordering.by(_.name))
      case "description" => Some(Ordering.by(_.description))
      case "account"      => Some(Ordering.by(_.account))
      case "oaccount"          => Some(Ordering.by(_.oaccount))
      case "currency"        => Some(Ordering.by(_.currency))
      case "scrapValue" => Some(Ordering.by(_.scrapValue))
      case "amount"      => Some(Ordering.by(_.amount))
      case "rate"          => Some(Ordering.by(_.rate))
      case "lifeSpan"        => Some(Ordering.by(_.lifeSpan))
      case "depMethod" => Some(Ordering.by(_.depMethod))
      case "frequency"      => Some(Ordering.by(_.frequency))
      case _             => None

  private def matches(a: Asset, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"          => a.id.toLowerCase.contains(v)
        case "name"        => a.name.toLowerCase.contains(v)
        case "description" => a.description.toLowerCase.contains(v)
        case "account"      => a.account.toLowerCase.contains(v)
        case "oaccount"         => a.oaccount.toLowerCase.contains(v)
        case "currency"       => a.currency.toLowerCase.contains(v)
        case "scrapValue"    => a.scrapValue.toString.contains(v)
        case "amount"       => a.amount.toString.contains(v)
        case "rate"          => a.rate.toString.contains(v)
        case "lifeSpan"        => a.lifeSpan.toString.contains(v)
        case "depMethod" => a.depMethod.toString.contains(v)
        case "frequency"      => a.frequency.toString.contains(v)
        case _             => true

  private def searchText(a: Asset, q: String): Boolean =
    a.id.contains(q) || a.name.toLowerCase.contains(q.toLowerCase)

  
  private val listGet: Route[AssetRepository, Response] =
    Method.GET / "html" / "asset-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        val page    = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query   = req.queryParam("q").getOrElse("")
        val size    = req.queryParam("size").flatMap(_.toIntOption).filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort    = req.queryParam("sort").map(HtmxTable.Page.parseSort).filter(_.nonEmpty).getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        AssetRepository.all((ModelId.ASSET.modelid, company))
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
              AssetListView.render(HtmxTable.Page(slice, page, size, total, sort), company, query, filterValues = filters)
              }
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formNew: Route[AccountRepository & MasterfileRepository, Response] =
    Method.GET / "html" / "asset" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          currencies <- MasterfileRepository.all((ModelId.CURRENCY.modelid, company))
        } yield HtmxResponse.html(I18n.withLocale(lang) {AssetFormView.render(blank(company), accs, currencies, mode = "create")}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[AssetRepository & AccountRepository & MasterfileRepository, Response] =
    Method.GET / "html" / "asset" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          a    <- AssetRepository.getById((id, modelid, company))
          accs <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          currencies <- MasterfileRepository.all((ModelId.CURRENCY.modelid, company))
        } yield HtmxResponse.html(I18n.withLocale(lang) {AssetFormView.render(a, accs, currencies )}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[AssetRepository & AccountRepository& MasterfileRepository, Response] =
    Method.PUT / "html" / "asset" ->
      handler { (req: Request) =>
        val lang = req.cookie("locale").map(_.content).getOrElse("en")
        (for {
          body     <- req.body.asString
          params    = HtmxResponse.parseForm(body)
          mode      = params.getOrElse("mode", "view")
          company   = params.getOrElse("company", "")
          modelid   = params.get("modelid").flatMap(_.toIntOption).getOrElse(ModelId.ASSET.modelid)
          existing <- if mode == "create" then ZIO.succeed(blank(company)) else AssetRepository.getById((params.getOrElse("id", ""), modelid, company))
          toSave    = applyParams(existing, params)
          _        <- if mode == "create" then AssetRepository.create(toSave) else AssetRepository.modify(toSave)
          fresh    <- AssetRepository.getById((toSave.id, modelid, company))
          accs     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
          currencies <- MasterfileRepository.all((ModelId.CURRENCY.modelid, company))
        } yield HtmxResponse.html(I18n.withLocale(lang) {AssetFormView.render(fresh, accs, currencies)}))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[AssetRepository & AccountRepository & MasterfileRepository, Response] =
    Routes(listGet, formNew, formGet, formPut) @@ Middleware.debug