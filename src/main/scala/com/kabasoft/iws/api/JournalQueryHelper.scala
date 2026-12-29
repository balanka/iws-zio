package com.kabasoft.iws.api

import zio.*
import com.kabasoft.iws.domain.Journal
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.{AccountRepository, JournalRepository}
import com.kabasoft.iws.domain.ModelId

object JournalQueryHelper:

  def query(q0: JournalQuery)
  : ZIO[JournalRepository & AccountRepository, RepositoryError, List[Journal]] =
    // normalise reversed range (never 500, never empty-on-typo)
    val q =
      if q0.fromPeriod > 0 && q0.toPeriod > 0 && q0.fromPeriod > q0.toPeriod then
        q0.copy(fromPeriod = q0.toPeriod, toPeriod = q0.fromPeriod)
      else q0

    val accounts   = q.account.split(",").toList.map(_.trim).filter(_.nonEmpty)
    val hasAccount = accounts.nonEmpty
    val hasFrom    = q.fromPeriod > 0
    val hasTo      = q.toPeriod   > 0

    if !(hasFrom && hasTo) then ZIO.succeed(Nil)
    else if hasAccount then
      for
        direct <- JournalRepository.find4AccountPeriod(accounts.head, q.fromPeriod, q.toPeriod, q.company)
        rows   <-
          if direct.nonEmpty then ZIO.succeed(direct)
          else for
            subs   <- AccountRepository.getByParentId(accounts.head, ModelId.ACCOUNT.modelid, q.company)
            result <- JournalRepository.find4Period(subs.map(_.id), q.fromPeriod, q.toPeriod, q.company)
          yield result
      yield rows
    else
      JournalRepository.getFromPeriod2Period(q.fromPeriod, q.toPeriod, q.company)
