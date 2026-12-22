package com.kabasoft.iws.api

import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.domain.{Journal, ModelId, PeriodicAccountBalance}
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio.*
import zio.http.*

import java.time.Instant

object JournalHtmlEndpoint:

  private def langOf(req: Request): String =
    req.cookie("locale").map(_.content).getOrElse("en")

  private val filterKeys: List[String] =
    List("id", "transid", "oid", "account", "oaccount",
      "transdate", "period", "amount", "debit", "credit", "text")

  private def searchText(j: Journal, q: String): Boolean =
    val ql = q.toLowerCase
    j.oid.toLowerCase.contains(ql) ||
      j.text.toLowerCase.contains(ql) ||
      j.account.toLowerCase.contains(ql)

  private def matches(j: Journal, key: String, value: String): Boolean =
    if value.isEmpty then true
    else
      val v = value.trim.toLowerCase
      key match
        case "id"        => j.id.toString.contains(v)
        case "transid"   => j.transid.toString.contains(v)
        case "oid"       => j.oid.toLowerCase.contains(v)
        case "account"   => j.account.toLowerCase.contains(v)
        case "oaccount"  => j.oaccount.toLowerCase.contains(v)
        case "period"    => j.period.toString.contains(v)
        case "amount"    => Option(j.amount).exists(_.toString.contains(v))
        case "debit"     => Option(j.debit).exists(_.toString.contains(v))
        case "credit"    => Option(j.credit).exists(_.toString.contains(v))
        case "text"      => j.text.toLowerCase.contains(v)
        case _           => true

  private def orderingFor(key: String): Option[Ordering[Journal]] =
    key match
      case "id"        => Some(Ordering.by(_.id))
      case "transid"   => Some(Ordering.by(_.transid))
      case "period"    => Some(Ordering.by(_.period))
      case "amount"    => Some(Ordering.by(j => Option(j.amount).getOrElse(java.math.BigDecimal.ZERO)))
      case "debit"     => Some(Ordering.by(j => Option(j.debit).getOrElse(java.math.BigDecimal.ZERO)))
      case "credit"    => Some(Ordering.by(j => Option(j.credit).getOrElse(java.math.BigDecimal.ZERO)))
      case _           => None

  // ── /html/journal-list/:company ──────────────────────────────────────
  private val listGet: Route[JournalRepository & AccountRepository, Response] =
    Method.GET / "html" / "journal-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val lang = langOf(req)

        // Query-form fields (renamed qaccount/qfromPeriod/qtoPeriod)
        val qAccount = req.queryParam("qaccount").orElse(req.queryParam("account")).getOrElse("")
        val qFromPeriod = req.queryParam("qfromPeriod").flatMap(_.toIntOption)
          .orElse(req.queryParam("fromPeriod").flatMap(_.toIntOption))
          .getOrElse(-1)
        val qToPeriod = req.queryParam("qtoPeriod").flatMap(_.toIntOption)
          .orElse(req.queryParam("toPeriod").flatMap(_.toIntOption))
          .getOrElse(-1)

        val page = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
        val query = req.queryParam("q").getOrElse("")
        val size = req.queryParam("size").flatMap(_.toIntOption)
          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
        val sort = req.queryParam("sort")
          .map(HtmxTable.Page.parseSort)
          .filter(_.nonEmpty)
          .getOrElse(HtmxTable.Page.defaultSort)
        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)

        val jq = JournalQuery(
          account = qAccount,
          fromPeriod = qFromPeriod,
          toPeriod = qToPeriod,
          modelid = -1,
          company = company,
          currency = req.queryParam("currency").getOrElse("EUR")
        )

        JournalQueryService.query(jq)
          .map { all =>
            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
            val sorted = ListQuerySupport.applySort(filtered, sort, orderingFor)
            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
            HtmxResponse.html(
              I18n.withLocale(lang) {
                JournalListView.render(
                  HtmxTable.Page(slice, page, size, total, sort),
                  company, query,
                  filterValues = filters
                )
              }
            )
          }
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }
//  private val listGet: Route[JournalRepository & AccountRepository, Response] =
//    Method.GET / "html" / "journal-list" / string("company") ->
//      handler { (company: String, req: Request) =>
//        val lang = langOf(req)
//        val q = JournalQuery(
//          account = req.queryParam("account").getOrElse(""),
//          fromPeriod = req.queryParam("fromPeriod").flatMap(_.toIntOption).getOrElse(-1),
//          toPeriod = req.queryParam("toPeriod").flatMap(_.toIntOption).getOrElse(-1),
//          modelid = -1,
//          company = company,
//          currency = req.queryParam("currency").getOrElse("EUR")
//        )
//        val page = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
//        val query = req.queryParam("q").getOrElse("")
//        val size = req.queryParam("size").flatMap(_.toIntOption)
//          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
//        val sort = req.queryParam("sort")
//          .map(HtmxTable.Page.parseSort).filter(_.nonEmpty)
//          .getOrElse(HtmxTable.Page.defaultSort)
//        val filters = ListQuerySupport.filterValues(filterKeys, req.queryParam)
//
//        JournalQueryService.query(q)
//          .map { all =>
//            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
//            val sorted = ListQuerySupport.applySort(filtered, sort, orderingFor)
//            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
//            HtmxResponse.html(
//              I18n.withLocale(lang) {
//                JournalListView.render(
//                  HtmxTable.Page(slice, page, size, total, sort),
//                  company, query,
//                  filterValues = filters
//                )
//              }
//            )
//          }
//          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
//      }
//  private val listGet: Route[JournalRepository & AccountRepository, Response] =
//    Method.GET / "html" / "journal-list" / string("company") ->
//      handler { (company: String, req: Request) =>
//        val lang       = langOf(req)
//        val account:List[String]    = req.queryParam("account").getOrElse("").split(",").toList
//        val fromPeriod = req.queryParam("fromPeriod").flatMap(_.toIntOption).getOrElse(-1)
//        val toPeriod   = req.queryParam("toPeriod").flatMap(_.toIntOption).getOrElse(-1)
//        val page       = req.queryParam("page").flatMap(_.toIntOption).getOrElse(0)
//        val query      = req.queryParam("q").getOrElse("")
//        val size       = req.queryParam("size").flatMap(_.toIntOption)
//          .filter(HtmxTable.pageSizes.contains).getOrElse(20)
//        val sort       = req.queryParam("sort")
//          .map(HtmxTable.Page.parseSort)
//          .filter(_.nonEmpty)
//          .getOrElse(HtmxTable.Page.defaultSort)
//        val filters    = ListQuerySupport.filterValues(filterKeys, req.queryParam)
//
//        val data: ZIO[JournalRepository & AccountRepository, RepositoryError, List[Journal]] =
//          if account.nonEmpty && fromPeriod > 0 && toPeriod > 0 then
//            // Same logic as JournalEndpoint.journalByAccountFromToRoute
//            for {
//              //direct <- JournalRepository.find4AccountPeriod(account, fromPeriod, toPeriod, company)
//              _<- ZIO.logInfo(s"parameters: account=${account} from=${fromPeriod} to=${toPeriod} company=${company}")
//              direct <- JournalRepository.find4Period(account, fromPeriod, toPeriod, company)
//              _<- ZIO.logInfo(s"direct=${direct} ")
//              entries <- if direct.nonEmpty then ZIO.succeed(direct)
//              else for {
//                sub <- AccountRepository.getByParentId(account.headOption.getOrElse("-1"), ModelId.ACCOUNT.modelid, company)
//                _<- ZIO.logInfo(s"sub=${sub} ")
//                result   <- JournalRepository.find4Period(sub.map(_.id), fromPeriod, toPeriod, company)
//                _<- ZIO.logInfo(s"result=${result} ")
//              } yield result
//            } yield entries
//          else if fromPeriod > 0 && toPeriod > 0 then
//            JournalRepository.getFromPeriod2Period(fromPeriod, toPeriod, company)
//          else if toPeriod > 0 then
//            JournalRepository.getByPeriod(toPeriod, company)
//          else
//            ZIO.succeed(Nil)
//
//        data
//          .map { all =>
//            val filtered = ListQuerySupport.applyFilters(all, query, filters, searchText, matches)
//            val sorted   = ListQuerySupport.applySort(filtered, sort, orderingFor)
//            val (slice, total) = ListQuerySupport.paginate(sorted, page, size)
//            HtmxResponse.html(
//              I18n.withLocale(lang) {
//                JournalListView.render(
//                  HtmxTable.Page(slice, page, size, total, sort),
//                  company, query,
//                  filterValues = filters
//                )
//              }
//            )
//          }
//          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
//      }

  val routes: Routes[JournalRepository & AccountRepository, Response] =
    Routes(listGet) @@ Middleware.debug