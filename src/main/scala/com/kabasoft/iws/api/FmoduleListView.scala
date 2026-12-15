package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Fmodule

object FmoduleListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("100px")),
    HtmxTable.Column("name",        I18n.t("name")),
    HtmxTable.Column("parent",      I18n.t("parent"),      Some("100px")),
    HtmxTable.Column("description", I18n.t("description"))
  )

  def render(
              page: HtmxTable.Page[Fmodule], company: String, query: String,
              filterValues: Map[String, String] = Map.empty,
              rowMode: HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#fmodule-form"),
              detailFn: Fmodule => String = m => s"/html/fmodule/${m.id}/${m.modelid}/${m.company}"
            ): String =
    HtmxTable.render(
      path      = s"/html/fmodule-list/$company",
      columns   = columns,
      p         = page,
      rowCells  = m => List(m.id.toString, m.name, m.parent, m.description),
      detailUrl = detailFn,
      query     = query,
      rowMode   = rowMode,
      rowId = (a: Fmodule) => a.id.toString,
      selectionKey = s"fmodule:$company"
    )