package com.kabasoft.iws.api

import zio.*
import com.kabasoft.iws.domain.PeriodicAccountBalance
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.PacRepository
import com.kabasoft.iws.service.PacService

object PacQueryService:

  def query(q0: PacQuery)
  : ZIO[PacRepository & PacService, RepositoryError, List[PeriodicAccountBalance]] =
    // from > to → swap (never 500)
    val q =
      if q0.fromPeriod > 0 && q0.toPeriod > 0 && q0.fromPeriod > q0.toPeriod then
        q0.copy(fromPeriod = q0.toPeriod, toPeriod = q0.fromPeriod)
      else q0

    val hasFrom = q.fromPeriod > 0
    val hasTo   = q.toPeriod   > 0

    if !(hasFrom && hasTo) then ZIO.succeed(Nil)
    else
      val acc = q.account.trim
      if acc.nonEmpty then
        for
          direct <- PacRepository.find4AccountPeriod(acc, q.fromPeriod, q.toPeriod, q.company)
          rows   <-
            if direct.nonEmpty then ZIO.succeed(direct)
            else PacService.getBalance4Parent(acc, q.fromPeriod, q.toPeriod, q.company)
        yield rows.toList
      else
        PacService.getBalance4Parent("", q.fromPeriod, q.toPeriod, q.company).map(_.toList)