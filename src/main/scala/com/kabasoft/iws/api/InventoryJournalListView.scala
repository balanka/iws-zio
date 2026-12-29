package com.kabasoft.iws.api

import com.kabasoft.iws.domain.TransactionLog

object InventoryJournalListView:

  private val columns: List[HtmxTable.Column] =
    List(
      HtmxTable.Column("id",        I18n.t("id"),        Some("8px"),  filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("transid",   I18n.t("transid"),   Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("oid",       I18n.t("oid"),       Some("10px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("contact",   I18n.t("contact"),   Some("16px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("store",     I18n.t("store"),     Some("16px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("article",   I18n.t("article"),   Some("16px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("quantity",  I18n.t("quantity"),  Some("12px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("stock",     I18n.t("stock"),     Some("12px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("wholeStock",I18n.t("wholeStock"),Some("12px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("unit",      I18n.t("unit"),      Some("8px"),  filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("price",     I18n.t("price"),     Some("14px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("avgPrice",  I18n.t("avgPrice"),  Some("14px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("currency",  I18n.t("currency"),  Some("8px"),  filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("transdate", I18n.t("transdate"), Some("18px"), filter = HtmxTable.FilterKind.Date,   resizable = true),
      HtmxTable.Column("period",    I18n.t("period"),    Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("modelid",    I18n.t("modelid"),    Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("text",      I18n.t("text"),      Some("60px"), filter = HtmxTable.FilterKind.Text,   resizable = true)
    )

  private def rowCells(t: TransactionLog): List[String] =
    List(
      t.id.toString,
      t.transid.toString,
      t.oid,
      t.contact,
      t.store,
      t.article,
      t.quantity.toString,
      t.stock.toString,
      t.wholeStock.toString,
      t.unit,
      t.price.toString,
      t.avgPrice.toString,
      t.currency,
      HtmxFields.fmtDate(t.transdate),
      t.period.toString,
      t.modelid.toString,
      t.text
    )

  def render(
              page:         HtmxTable.Page[TransactionLog],
              company:      String,
              query:        String = "",
              filterValues: Map[String, String] = Map.empty
            ): String =
    HtmxTable.render(
      path         = s"/html/ijournal-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = rowCells,
      cellClasses  = _ => List("num-cell","num-cell","","","","","num-cell","num-cell","num-cell","","num-cell"
                                ,"num-cell","","","num-cell", "num-cell"),
      detailUrl    = t => s"/html/ijournal/${t.id}/${t.modelid}/${t.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch("#ijournal-query"),
      rowId        = t => t.id.toString,
      selectionKey = s"ijournal:$company"
    )