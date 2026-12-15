package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Fmodule

object FmoduleListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("100px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        None,          filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("parent",      I18n.t("parent"),      Some("100px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), None,          filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[Fmodule],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#fmodule-form"),
              detailFn:     Fmodule => String = m => s"/html/fmodule/${m.id}/${m.modelid}/${m.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/fmodule-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = m => List(m.id.toString, m.name, m.parent, m.description),
      cellClasses  = _ => List("", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (m: Fmodule) => m.id.toString,
      selectionKey = s"fmodule:$company"
    )