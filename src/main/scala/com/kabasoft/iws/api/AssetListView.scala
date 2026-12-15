package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Asset

object AssetListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        Some("100px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), Some("200px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    //HtmxTable.Column("amount",      I18n.t("amount"),      Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("account", I18n.t("account"), Some("20px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("oaccount",      I18n.t("oaccount"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("currency",      I18n.t("currency"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("scrapValue",      I18n.t("scrapValue"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("amount",      I18n.t("amount"),      Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("rate",      I18n.t("rate"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("lifeSpan",      I18n.t("lifeSpan"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("depMethod",      I18n.t("depMethod"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("frequency",      I18n.t("frequency"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Number)
  )

  def render(
              page:         HtmxTable.Page[Asset],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#asset-form"),
              detailFn:     Asset => String = a => s"/html/asset/${a.id}/${a.modelid}/${a.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/asset-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = a => List(a.id, a.name, a.description,  a.account, a.oaccount, a.currency
                              , a.scrapValue.toString, a.amount.toString, a.rate.toString, a.lifeSpan.toString
                              , a.depMethod.toString, a.frequency.toString),
      cellClasses  = _ => List("", "", "", "", "", "", "num-cell", "num-cell","num-cell","num-cell","num-cell","num-cell"),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (a: Asset) => a.id,
      selectionKey = s"asset:$company"
    )