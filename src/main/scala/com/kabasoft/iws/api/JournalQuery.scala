package com.kabasoft.iws.api

import java.time.Instant

final case class JournalQuery(
                               account:    String  = "",   // "" means all accounts
                               fromPeriod: Int     = -1,
                               toPeriod:   Int     = -1,
                               modelid:    Int     = -1,
                               company:    String  = "",
                               currency:   String  = "EUR",
                               text:       String  = ""
                             )