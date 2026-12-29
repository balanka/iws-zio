package com.kabasoft.iws.api

import com.kabasoft.iws.domain.TransactionLog
import com.kabasoft.iws.repository.TransactionLogRepository
import zio.*
import zio.http.*

object InventoryJournalHtmxEndpoint:

  type Repos = TransactionLogRepository

  private def intOrNeg(s: Option[String]): Int =
    s.flatMap(_.toIntOption).getOrElse(-1)

  private def queryOf(req: Request, company: String): InventoryJournalQuery =
    InventoryJournalQuery(
      company = company,
      storeId = req.queryParam("qstore").getOrElse(""),
      artId = req.queryParam("qarticle").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod = intOrNeg(req.queryParam("qtoPeriod"))
    )

  private def defaultQuery(company: String): InventoryJournalQuery =
    val ld = java.time.LocalDate.now()
    val p  = ld.getYear * 100 + ld.getMonthValue
    InventoryJournalQuery(company = company, fromPeriod = p, toPeriod = p)

  private def effectiveQuery(req: Request, company: String): InventoryJournalQuery =
    val q = queryOf(req, company)
    if q.fromPeriod > 0 && q.toPeriod > 0 then q
    else defaultQuery(company).copy(storeId = q.storeId, artId = q.artId)

  private def html(body: String): Response =
    Response(
      status  = Status.Ok,
      headers = Headers(Header.ContentType(MediaType.text.html)),
      body    = Body.fromString(body)
    )

  private def sortRows(rows: List[TransactionLog], sort: List[(String, String)]): List[TransactionLog] =
    sort.foldRight(rows) { case ((key, dir), acc) =>
      val ordered = key match
        case "id"         => acc.sortBy(_.id)
        case "transid"    => acc.sortBy(_.transid)
        case "oid"        => acc.sortBy(_.oid)
        case "contact"    => acc.sortBy(_.contact)
        case "store"      => acc.sortBy(_.store)
        case "article"    => acc.sortBy(_.article)
        case "quantity"   => acc.sortBy(_.quantity)
        case "stock"      => acc.sortBy(_.stock)
        case "wholeStock" => acc.sortBy(_.wholeStock)
        case "unit"       => acc.sortBy(_.unit)
        case "price"      => acc.sortBy(_.price)
        case "avgPrice"   => acc.sortBy(_.avgPrice)
        case "currency"   => acc.sortBy(_.currency)
        case "transdate"  => acc.sortBy(_.transdate)
        case "period"     => acc.sortBy(_.period)
        case "text"       => acc.sortBy(_.text)
        case _            => acc.sortBy(_.id)
      if dir == "desc" then ordered.reverse else ordered
    }

  private val listGet: Route[Repos, Response] =
    Method.GET / "html" / "ijournal-list" / string("company") ->
      handler { (company: String, req: Request) =>
        val q    = effectiveQuery(req, company)
        val sort = HtmxTable.Page.parseSort(req.queryParam("sort").getOrElse("id:asc"))
        (for
          rows   <- InventoryJournalQueryHelper.query(q)
          sorted  = sortRows(rows, sort)
          grid    = InventoryJournalListView.render(
            page         = HtmxTable.Page(sorted.take(20), 0, 20, sorted.size.toLong, sort),
            company      = company,
            query        = "",
            filterValues = Map.empty
          )
        yield html(grid))
          .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
      }
      //private val findByKeyGet: Route[Repos, Response] =
  //  Method.GET / "ijournal" / string("company") / string("storeId") / string("artId") / int("from") / int("to") ->
  //    handler { (company: String, storeId: String, artId: String, from: Int, to: Int, req: Request) =>
  //      val q = InventoryJournalQuery(company, storeId, artId, from, to)
  //      (for
  //         rows <- InventoryJournalQueryHelper.query(q)
  //         grid  = InventoryJournalListView.render(
  //                   page = HtmxTable.Page(rows.take(20), 0, 20, rows.size.toLong),
  //                   company = company)
  //       yield html(grid))
  //        .catchAll(e => ZIO.succeed(HtmxResponse.errorHtml(e.toString)))
  //    }

  val routes: Routes[Repos, Response] = Routes(listGet)