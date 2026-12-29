package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Journal
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio.*
import zio.http.*

object JournalHtmxEndpoint:

  type Repos = JournalRepository & AccountRepository

  private def intOrNeg(s: Option[String]): Int = s.flatMap(_.toIntOption).getOrElse(-1)

  private def queryOf(req: Request, company: String): JournalQuery =
    JournalQuery(
      company    = company,
      account    = req.queryParam("qaccount").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod   = intOrNeg(req.queryParam("qtoPeriod")),
      currency   = "EUR"
    )

  private def defaultQuery(company: String): JournalQuery =
    val ld = java.time.LocalDate.now()
    val p  = ld.getYear * 100 + ld.getMonthValue
    JournalQuery(company = company, account = "", fromPeriod = p, toPeriod = p, currency = "EUR")

  private def effectiveQuery(req: Request, company: String): JournalQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(account = q.account)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )
  private def sortRows(rows: List[Journal], sort: List[(String, String)]): List[Journal] =
    sort.foldRight(rows) { case ((key, dir), acc) =>
      val ordered = key match
        case "id" => acc.sortBy(_.id)
        case "transid" => acc.sortBy(_.transid)
        case "oid" => acc.sortBy(_.oid)
        case "account" => acc.sortBy(_.account)
        case "oaccount" => acc.sortBy(_.oaccount)
        case "transdate" => acc.sortBy(_.transdate)
        case "period" => acc.sortBy(_.period)
        case "amount" => acc.sortBy(_.amount)
        case "idebit" => acc.sortBy(_.idebit)
        case "icredit" => acc.sortBy(_.icredit)
        case "debit" => acc.sortBy(_.debit)
        case "credit" => acc.sortBy(_.credit)
        case "text" => acc.sortBy(_.text)
        case _ => acc.sortBy(_.id)
      if dir == "desc" then ordered.reverse else ordered
    }

  private val listGet: Route[Repos, Response] =
    Method.GET / "html" / "journal-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val q = effectiveQuery(req, company)
        val sort = HtmxTable.Page.parseSort(req.queryParam("sort").getOrElse("id:asc"))
        (for
          rows <- JournalQueryService.query(q)
          sorted = sortRows(rows, sort)
          grid = JournalListView.render(
            page = HtmxTable.Page(sorted.take(20), 0, 20, sorted.size.toLong, sort),
            company = company,
            query = "",
            filterValues = Map.empty
          )
        yield html(grid))
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }

  val routes: Routes[Repos, Response] = Routes(listGet)