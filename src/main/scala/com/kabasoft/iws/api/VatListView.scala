package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Vat

object VatListView:

  // Changed 'val' -> 'def' so headers re-translate per request
  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("100px"), resizable = true),
    HtmxTable.Column("name",        I18n.t("name"),        None,          resizable = true),
    HtmxTable.Column("description", I18n.t("description"), None,          resizable = true),
    HtmxTable.Column("percent",     I18n.t("percent"),     Some("90px"),  resizable = true)
  )

  def render(
              page:         HtmxTable.Page[Vat],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#vat-form"),
              detailFn:     Vat => String = v => s"/html/vat/${v.id}/${v.modelid}/${v.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/vat-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = v => List(v.id, v.name, v.description, v.percent.toString),
      cellClasses  = _ => List("", "", "", "num-cell"),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (v: Vat) => v.id,
      selectionKey = s"vat:$company"
    )