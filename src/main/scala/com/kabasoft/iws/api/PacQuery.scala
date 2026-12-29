package com.kabasoft.iws.api
final case class PacQuery(
                               account:    String  = "",
                               fromPeriod: Int     = -1,
                               toPeriod:   Int     = -1,
                               modelid:    Int     = -1,
                               company:    String  = "",
                               currency:   String  = "EUR",
                               text:       String  = ""
                             )