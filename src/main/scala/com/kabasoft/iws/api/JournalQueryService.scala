package com.kabasoft.iws.api

import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.domain.{Journal, ModelId}
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import zio._

object JournalQueryService:
  def query(q: JournalQuery)
  : ZIO[JournalRepository & AccountRepository, RepositoryError, List[Journal]] =
    val accounts = q.account.split(",").toList.map(_.trim).filter(_.nonEmpty)
    val hasAccount = accounts.nonEmpty
    val hasFrom = q.fromPeriod > 0
    val hasTo = q.toPeriod > 0

    if hasAccount && hasFrom && hasTo then
      for {
        _ <- ZIO.logInfo(s"query: account=${accounts.mkString(",")} from=${q.fromPeriod} to=${q.toPeriod} company=${q.company}")
        direct <- JournalRepository.find4AccountPeriod(accounts.head, q.fromPeriod, q.toPeriod, q.company)
        _ <- ZIO.logInfo(s"direct=${direct.size}")
        entries <-
          if direct.nonEmpty then ZIO.succeed(direct)
          else
            for {
              subs <- AccountRepository.getByParentId(accounts.head, ModelId.ACCOUNT.modelid, q.company)
              _ <- ZIO.logInfo(s"subs=${subs.size}")
              res <-
                if subs.isEmpty then ZIO.succeed(Nil: List[Journal])
                else JournalRepository.find4Period(subs.map(_.id), q.fromPeriod, q.toPeriod, q.company).map(_.toList)
              _ <- ZIO.logInfo(s"subs result=${res.size}")
            } yield res
      } yield entries
    else if hasFrom && hasTo then
      ZIO.logInfo(s"query (no account): from=${q.fromPeriod} to=${q.toPeriod} company=${q.company}") *>
        JournalRepository.getFromPeriod2Period(q.fromPeriod, q.toPeriod, q.company)
    else if hasTo then
      ZIO.logInfo(s"query (to only): to=${q.toPeriod} company=${q.company}") *>
        JournalRepository.getByPeriod(q.toPeriod, q.company)
    else
      ZIO.logInfo(s"query (no params): returning Nil") *>
        ZIO.succeed(Nil)