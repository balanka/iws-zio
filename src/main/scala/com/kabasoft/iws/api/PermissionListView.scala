package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Permission

object PermissionListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("100px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        None,          filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("short",       I18n.t("short"),       Some("90px"),  filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), None,          filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[Permission],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#permission-form"),
              detailFn:     Permission => String = p => s"/html/permission/${p.id}/${p.modelid}/${p.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/permission-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = p => List(p.id.toString, p.name, p.short, p.description),
      cellClasses  = _ => List("", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (p: Permission) => p.id.toString,
      selectionKey = s"permission:$company"
    )