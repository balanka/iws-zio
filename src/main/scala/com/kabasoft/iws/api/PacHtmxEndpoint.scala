package com.kabasoft.iws.api

import com.kabasoft.iws.domain.PeriodicAccountBalance
import com.kabasoft.iws.repository.{AccountRepository, PacRepository}
import com.kabasoft.iws.service.PacService
import zio.*
import zio.http.*

object PacHtmxEndpoint:

  type Repos = PacRepository & AccountRepository & PacService

  private def intOrNeg(s: Option[String]): Int =
    s.flatMap(_.toIntOption).getOrElse(-1)

  private def queryOf(req: Request, company: String): PacQuery =
    PacQuery(
      company    = company,
      account    = req.queryParam("qaccount").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod   = intOrNeg(req.queryParam("qtoPeriod"))
    )

  private def defaultQuery(company: String): PacQuery =
    val ld = java.time.LocalDate.now()
    val p  = ld.getYear * 100 + ld.getMonthValue
    PacQuery(company = company, account = "", fromPeriod = p, toPeriod = p)

  private def effectiveQuery(req: Request, company: String): PacQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(account = q.account)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )
  
  private def sortRows(rows: List[PeriodicAccountBalance], sort: List[(String, String)]): List[PeriodicAccountBalance] =
    sort.foldRight(rows) { case ((key, dir), acc) =>
      val ordered = key match
        case "account" => acc.sortBy(_.account)
        case "name" => acc.sortBy(_.name)
        case "currency" => acc.sortBy(_.currency)
        case "period" => acc.sortBy(_.period)
        case "idebit" => acc.sortBy(_.idebit)
        case "icredit" => acc.sortBy(_.icredit)
        case "debit" => acc.sortBy(_.debit)
        case "credit" => acc.sortBy(_.credit)
        case "bdebit" => acc.sortBy(_.bdebit)
        case "bcredit" => acc.sortBy(_.bcredit)
        case _ => acc.sortBy(_.account)
      if dir == "desc" then ordered.reverse else ordered
    }
  private val listGet: Route[Repos, Response] =
    Method.GET / "html" / "pac-list" / string("company") ->
    handler { (company: String, req: Request) =>
      val q    = effectiveQuery(req, company)
      val sort = HtmxTable.Page.parseSort(req.queryParam("sort").getOrElse("id:asc"))
      (for
        rows <- PacQueryService.query(q)
        sorted = sortRows(rows, sort)                 // ← apply the sort
        grid   = PacListView.render(
          page         = HtmxTable.Page(sorted.take(20), 0, 20, sorted.size.toLong, sort),
          company      = company,
          query        = "",
          filterValues = Map.empty
        )
      yield html(grid))
        .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
    }

  val routes: Routes[Repos, Response] = Routes(listGet)