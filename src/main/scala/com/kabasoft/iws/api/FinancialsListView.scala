package com.kabasoft.iws.api

import com.kabasoft.iws.domain.FinancialsTransaction

object FinancialsListView:

  private val columns = List(
    HtmxTable.Column("id", "Id",  Some("40px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("oid", "Oid", Some("40px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("modelid",  "Model", Some("25px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("period", "Period", Some("30px"), filter = HtmxTable.FilterKind.Number,  resizable = true),
    HtmxTable.Column("contact", "Contact", Some("30px"), filter = HtmxTable.FilterKind.Text,  resizable = true),
    HtmxTable.Column("costcenter", "Cost center", Some("30px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("text", "Text", Some("100px"), filter = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("total", "Total", Some("60px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("posted",     "Posted", Some("14px"), filter = HtmxTable.FilterKind.Select,
      filterOptions = List("true" -> "Posted", "false" -> "Draft"), kind = HtmxTable.ColumnKind.Bool)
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