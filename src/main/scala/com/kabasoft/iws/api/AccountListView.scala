package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Account

object AccountListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), Some("200px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("currency",    I18n.t("currency"),    Some("80px"),  resizable = true, filter = HtmxTable.FilterKind.Text)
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
      cellClasses  = _ => List("", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (a: Account) => a.id,
      selectionKey = s"account:$company"
    )