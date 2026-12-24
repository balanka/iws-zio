package com.kabasoft.iws.api

import com.kabasoft.iws.domain.PeriodicAccountBalance

object PacListView:

  private val columns: List[HtmxTable.Column] =
    List(
      HtmxTable.Column("account",  I18n.t("account"),      Some("16px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("name",     I18n.t("account.name"), Some("30px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("period",   I18n.t("period"),       Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("idebit",   I18n.t("idebit"),       Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("icredit",  I18n.t("icredit"),      Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("debit",    I18n.t("debit"),        Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("credit",   I18n.t("credit"),       Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("bdebit",   I18n.t("bdebit"),       Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("bcredit",  I18n.t("bcredit"),      Some("16px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("currency", I18n.t("currency"),     Some("8px"),  filter = HtmxTable.FilterKind.Text,   resizable = true)
    )

  private def rowCells(p: PeriodicAccountBalance): List[String] =
    List(
      p.account,
      p.name,
      p.period.toString,
      p.idebit.toString,
      p.icredit.toString,
      p.debit.toString,
      p.credit.toString,
      p.bdebit.toString,
      p.bcredit.toString,
      p.currency
    )

  def render(
              page:         HtmxTable.Page[PeriodicAccountBalance],
              company:      String,
              query:        String = "",
              filterValues: Map[String, String] = Map.empty
            ): String =
    HtmxTable.render(
      path         = s"/html/pac-list/$company",      
      columns      = columns,
      p            = page,
      rowCells     = rowCells,
      cellClasses  = _ => List("", "", "num-cell", "num-cell", "num-cell", "num-cell", "num-cell", "num-cell", "num-cell", ""),
      detailUrl    = p => s"/html/pac-detail/${p.id}/${p.period}/${p.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch("#pac-query"),
      rowId        = p => p.id,
      selectionKey = s"pac:$company"
    )