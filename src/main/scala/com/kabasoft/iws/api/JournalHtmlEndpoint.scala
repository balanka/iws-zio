package com.kabasoft.iws.api

import com.kabasoft.iws.domain.*
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository, PacRepository}
import com.kabasoft.iws.service.PacService
import zio.*
import zio.http.*

object JournalHtmlEndpoint:

  private def intOrNeg(s: Option[String]): Int = s.flatMap(_.toIntOption).getOrElse(-1)

  private def queryOf(req: Request): JournalQuery =
    JournalQuery(
      account = req.queryParam("qaccount").getOrElse(""),
      fromPeriod = intOrNeg(req.queryParam("qfromPeriod")),
      toPeriod = intOrNeg(req.queryParam("qtoPeriod")),
      modelid = intOrNeg(req.queryParam("modelid")),
      company = req.queryParam("company").getOrElse(""),
      currency = req.queryParam("currency").getOrElse("EUR"),
      text = req.queryParam("text").getOrElse("")
    )
  
  val routes: Routes[JournalRepository & PacRepository & AccountRepository & PacService, Response] =
    Routes(
      Method.GET / "html" / "journal-list" ->
        handler { (req: Request) =>
          val q = queryOf(req)
          (for
            journals <- JournalQueryHelper.query(q)
            html      = JournalListView.render(
              HtmxTable.Page(journals.take(20), 0, 20, journals.size.toLong),
              q.company, "", Map.empty)
          yield Response.html(html))
            .catchAll(_ => ZIO.succeed(Response.status(Status.InternalServerError)))
        },
//      Method.GET / "html" / "journal-list" ->
//        handler { (req: Request) =>
//          JournalQueryHelper.query(queryOf(req))
//            .map(rows => Response.html(
//              JournalFormView.renderList(rows, target = "#journal-list-placeholder")))
//            .catchAll(_ => ZIO.succeed(Response.status(Status.InternalServerError)))
//        },
      Method.GET / "html" / "journal-list" / string("company") ->
        handler { (company: String, req: Request) =>
          val q = queryOf(req).copy(company = company)
          JournalQueryHelper.query(q)
            .map(rows => Response.html(
              JournalFormView.renderList(rows, target = "#journal-list-placeholder")))
            .catchAll(_ => ZIO.succeed(Response.status(Status.InternalServerError)))
        },
//
//      Method.GET / "html" / "pac-list" ->
//        handler { (req: Request) =>
//          PacQueryHelper.query(queryOf(req))
//            .map(rows => Response.html(
//              PacFormView.renderList(rows, target = "#pac-list-placeholder")))
//            .catchAll(_ => ZIO.succeed(Response.status(Status.InternalServerError)))
//        },
//
//      Method.GET / "html" / "pac-list" / string("company") ->
//        handler { (company: String, req: Request) =>
//          val q = queryOf(req).copy(company = company)
//          PacQueryHelper.query(q)
//            .map(rows => Response.html(
//              PacFormView.renderList(rows, target = "#pac-list-placeholder")))
//            .catchAll(_ => ZIO.succeed(Response.status(Status.InternalServerError)))
//        }
    )