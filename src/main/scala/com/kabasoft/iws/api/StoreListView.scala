package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Store

object StoreListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("100px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        None,          filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), None,          filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("costcenter",  I18n.t("costcenter"),  Some("110px"), filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[Store],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#store-form"),
              detailFn:     Store => String = s => s"/html/store/${s.id}/${s.modelid}/${s.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/store-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = s => List(s.id, s.name, s.description, s.costcenter),
      cellClasses  = _ => List("", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (s: Store) => s.id,
      selectionKey = s"store:$company"
    )