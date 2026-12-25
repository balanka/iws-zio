package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Journal

object JournalListView:

  private val columns: List[HtmxTable.Column] =
    List(
      HtmxTable.Column("id",        I18n.t("id"),        Some("8px"),  filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("transid",   I18n.t("transid"),   Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("oid",       I18n.t("oid"),       Some("10px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("account",   I18n.t("account"),   Some("20px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("oaccount",  I18n.t("oaccount"),  Some("20px"), filter = HtmxTable.FilterKind.Text,   resizable = true),
      HtmxTable.Column("transdate", I18n.t("transdate"), Some("20px"), filter = HtmxTable.FilterKind.Date,   resizable = true),
      HtmxTable.Column("period",    I18n.t("period"),    Some("10px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("amount",    I18n.t("amount"),    Some("20px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("debit",     I18n.t("debit"),     Some("20px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("credit",    I18n.t("credit"),    Some("20px"), filter = HtmxTable.FilterKind.Number, resizable = true),
      HtmxTable.Column("text",      I18n.t("text"),      Some("60px"), filter = HtmxTable.FilterKind.Text,   resizable = true)
    )

  private def rowCells(j: Journal): List[String] =
    List(
      j.id.toString,
      j.transid.toString,
      j.oid,
      j.account,
      j.oaccount,
      HtmxFields.fmtDate(j.transdate),
      j.period.toString,
      Option(j.amount).map(_.toString).getOrElse(""),
      Option(j.debit).map(_.toString).getOrElse(""),
      Option(j.credit).map(_.toString).getOrElse(""),
      j.text
    )

  def render(
              page:         HtmxTable.Page[Journal],
              company:      String,
              query:        String = "",
              filterValues: Map[String, String] = Map.empty
            ): String =
    HtmxTable.render(
      path         = s"/html/journal-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = rowCells,
      cellClasses  = _ => List("num-cell", "num-cell", "", "", "", "", "", "num-cell", "num-cell", "num-cell", ""),
      detailUrl    = j => s"/html/journal/${j.id}/${j.modelid}/${j.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch("#journal-query"),
      rowId        = j => j.id.toString,
      selectionKey = s"journal:$company"
    )