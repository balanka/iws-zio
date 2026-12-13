package com.kabasoft.iws.api

import com.kabasoft.iws.domain.FinancialsTransaction

object FinancialsListView:

  private def columns = List(
    HtmxTable.Column("id", I18n.t("id"),  Some("40px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("oid", I18n.t("oid"), Some("40px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("modelid",  I18n.t("modelid"), Some("25px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("period", I18n.t("period"), Some("30px"), filter = HtmxTable.FilterKind.Number,  resizable = true),
    HtmxTable.Column("contact", I18n.t("contact"), Some("30px"), filter = HtmxTable.FilterKind.Text,  resizable = true),
    HtmxTable.Column("costcenter", I18n.t("costcenter"), Some("30px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("text", I18n.t("text"), Some("100px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("total", I18n.t("total"), Some("60px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("posted", I18n.t("posted"), Some("14px"), filter = HtmxTable.FilterKind.Select,
      filterOptions = List("true" -> I18n.t("posted"), "false" -> "Draft"), kind = HtmxTable.ColumnKind.Bool)
  )
  
  def render(
              page:         HtmxTable.Page[FinancialsTransaction],
              company:      String, modelid:      Int, query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode: HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#financials-form"),
            ): String =
    HtmxTable.render(
      path         = s"/html/financials-list",
      columns      = columns,
      p            = page,
      rowCells     = t => List(
        t.id.toString,
        t.oid,
        t.modelid.toString,
        t.period.toString,
        t.contact,
        t.costcenter,
        t.text,
        Format.money(
          t.lines.map(_.amount).foldLeft(java.math.BigDecimal.ZERO)(_.add(_)),
          t.lines.headOption.map(_.currency).getOrElse("EUR")
        ),
        t.posted.toString
      ),
      // 9 classes matching the 9 columns (Total is num-cell)
      cellClasses  = _ => List("", "", "", "", "", "", "", "num-cell", ""),
      detailUrl    = t => s"/html/financials/${t.id}/${t.modelid}/${t.company}",
      query        = query,
      filterValues = filterValues,
      selectable   = true,
      rowId        = (t: FinancialsTransaction) => t.id.toString,
      rowMode      = rowMode,
      selectionKey = s"financials:$modelid:$company"
    )