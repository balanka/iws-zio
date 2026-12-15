package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Asset

object AssetListView:

  // Changed 'val' to 'def' to prevent caching
  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),  Some("50px"), resizable = true),
    HtmxTable.Column("name",        I18n.t("name"), Some("100px"), resizable = true),
    HtmxTable.Column("description", I18n.t("description"), Some("200px"), resizable = true),
    HtmxTable.Column("amount",      I18n.t("amount"),      Some("50px"), resizable = true)
  )

  def render(
              page: HtmxTable.Page[Asset], company: String, query: String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#asset-form"),
              detailFn:     Asset => String = a => s"/html/asset/${a.id}/${a.modelid}/${a.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/asset-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = a => List(a.id, a.name, a.description, a.amount.toString),
      cellClasses  = _ => List("", "", "", "num-cell"),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (a: Asset) => a.id,
      selectionKey = s"asset:$company"
    )