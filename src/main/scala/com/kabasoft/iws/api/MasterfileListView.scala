package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Masterfile

object MasterfileListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        Some("100px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), Some("200px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("parent",      I18n.t("parent"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("modelid",     I18n.t("modelid"),     Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number)
  )

  def render(
              page:         HtmxTable.Page[Masterfile],
              modelid:      Int,
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty
            ): String =
    HtmxTable.render(
      path         = s"/html/masterfile-list/$modelid/$company",
      columns      = columns,
      p            = page,
      rowCells     = m => List(m.id, m.name, m.description, m.parent, m.modelid.toString),
      cellClasses  = _ => List("", "", "", "", ""),
      detailUrl    = (m: Masterfile) => s"/html/masterfile/${m.id}/${m.modelid}/${m.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch("#masterfile-form"),
      rowId        = (m: Masterfile) => m.id,
      selectionKey = s"masterfile:$modelid:$company"
    )