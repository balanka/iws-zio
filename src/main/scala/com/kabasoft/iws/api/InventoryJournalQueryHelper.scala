package com.kabasoft.iws.api

import com.kabasoft.iws.domain.TransactionLog
import com.kabasoft.iws.domain.AppError.RepositoryError
import com.kabasoft.iws.repository.TransactionLogRepository
import zio.*

object InventoryJournalQueryHelper:

  /** Fetch TransactionLog rows for the given company / store / article / period range.
   *
   *  Same branching as TransactionLogRepository.find4StoreArticlePeriod:
   *    store empty & article empty → find4Period
   *    store empty               → find4ArticlePeriod
   *    article empty             → find4StorePeriod
   *    both present              → find4StoreArticlePeriod
   */
  def query(q0: InventoryJournalQuery)
  : ZIO[TransactionLogRepository, RepositoryError, List[TransactionLog]] =
    val q =
      if q0.fromPeriod > 0 && q0.toPeriod > 0 && q0.fromPeriod > q0.toPeriod then
        q0.copy(fromPeriod = q0.toPeriod, toPeriod = q0.fromPeriod)
      else q0

    val hasFrom = q.fromPeriod > 0
    val hasTo   = q.toPeriod   > 0
    if !(hasFrom && hasTo) then ZIO.succeed(Nil)
    else
      val store   = q.storeId.trim
      val article = q.artId.trim
      (store.isEmpty, article.isEmpty) match
        case (true, true)   => TransactionLogRepository.find4Period(q.fromPeriod, q.toPeriod, q.company)
        case (true, false)  => TransactionLogRepository.find4ArticlePeriod(article, q.fromPeriod, q.toPeriod, q.company)
        case (false, true)  => TransactionLogRepository.find4StorePeriod(store, q.fromPeriod, q.toPeriod, q.company)
        case (false, false) => TransactionLogRepository.find4StoreArticlePeriod(store, article, q.fromPeriod, q.toPeriod, q.company)