package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Account

object AccountListView:

  private val columns = List(
    HtmxTable.Column("id",          "Id",          Some("20px"), resizable = true),
    HtmxTable.Column("name",        "Name",        Some("50px"),          resizable = true),
    HtmxTable.Column("description", "Description", Some("200px"),          resizable = true),
    HtmxTable.Column("currency",    "Currency",    Some("80px"),  resizable = true)
  )

  def render(
              page:         HtmxTable.Page[Account],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#account-form"),
              detailFn:     Account => String = a => s"/html/account/${a.id}/${a.modelid}/${a.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/account-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = a => List(a.id, a.name, a.description, a.currency),
      cellClasses  = _ => List("", "", "", "num-cell"),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues, 
      rowMode      = rowMode,
      rowId        = (a: Account) => a.id,
      selectionKey = s"account:$company"
    )