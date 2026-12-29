package com.kabasoft.iws.api

final case class InventoryJournalQuery(
                                        company:    String,
                                        storeId:    String = "",
                                        artId:      String = "",
                                        fromPeriod: Int    = -1,
                                        toPeriod:   Int    = -1
                                      )