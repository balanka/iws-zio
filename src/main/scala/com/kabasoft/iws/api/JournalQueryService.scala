package com.kabasoft.iws.api

import zio.*
import com.kabasoft.iws.domain.*
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{JournalRepository, AccountRepository}

object JournalQueryService:

  /** Backwards-compatible single-arg entry point for JournalCombinedPage.
   *  Returns List[Journal] (Journal variant). */
  def query(q: JournalQuery)
  : ZIO[JournalRepository & AccountRepository, RepositoryError, List[Journal]] =
    JournalQueryHelper.query(q)

  /** Generic query — the fallback and the result type `A` are supplied by the caller.
   *
   *  Journal: A = Journal
   *  PAC:     A = PeriodicAccountBalance
   */
  def query[Env, A](
                     q:              JournalQuery,
                     findDirect:     (String, Int, Int, String) => ZIO[Env, RepositoryError, List[A]],
                     findFallback:   (String, Int, Int, String) => ZIO[Env, RepositoryError, List[A]],
                     findPeriodOnly: (Int, Int, String)         => ZIO[Env, RepositoryError, List[A]]
                   ): ZIO[Env, RepositoryError, List[A]] =
    val accounts   = q.account.split(",").toList.map(_.trim).filter(_.nonEmpty)
    val hasAccount = accounts.nonEmpty
    val hasFrom    = q.fromPeriod > 0
    val hasTo      = q.toPeriod   > 0

    if hasAccount && hasFrom && hasTo then
      for
        _      <- ZIO.logInfo(s"query: account=${accounts.mkString(",")} from=${q.fromPeriod} to=${q.toPeriod} company=${q.company}")
        direct <- findDirect(accounts.head, q.fromPeriod, q.toPeriod, q.company)
        _      <- ZIO.logInfo(s"direct=$direct")
        entries <-
          if direct.nonEmpty then ZIO.succeed(direct)
          else findFallback(accounts.head, q.fromPeriod, q.toPeriod, q.company)
      yield entries
    else if hasFrom && hasTo then
      findPeriodOnly(q.fromPeriod, q.toPeriod, q.company)
    else
      ZIO.succeed(Nil)