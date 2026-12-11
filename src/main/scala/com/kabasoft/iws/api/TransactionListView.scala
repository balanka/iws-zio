package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Transaction

object TransactionListView:

  private val columns = List(
    HtmxTable.Column("id", "Id", Some("30px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("oid", "Oid", Some("20px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("modelid", "Model",   Some("25px"), filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("period",  "Period",  Some("30px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("contact", "Contact", Some("20px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("account", "Account", Some("50px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("store",   "Store",   Some("50px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("text", "Text", Some("160px"), filter    = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("total",   "Total",   Some("50px"), filter    = HtmxTable.FilterKind.Number, cssClass  = "num"),
    HtmxTable.Column("posted",  "Posted",  Some("10px"), filter = HtmxTable.FilterKind.Select,
      filterOptions = List("true" -> "Posted", "false" -> "Draft"), kind          = HtmxTable.ColumnKind.Bool)
  )

  def render(
              page:         HtmxTable.Page[Transaction],
              company:      String,
              modelid:Int,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode: HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#transaction-form")
            ): String =
    HtmxTable.render(
      path         = s"/html/transaction-list",
      columns      = columns,
      p            = page,
      rowCells = t => List(
        t.id.toString,
        t.oid,
        t.modelid.toString,
        t.period.toString,
        t.contact,
        t.account,
        t.store,
        t.text,
        Format.money(
          t.lines.map(_.amount).foldLeft(java.math.BigDecimal.ZERO)(_.add(_)),
          t.lines.headOption.map(_.currency).getOrElse("EUR")
        ),
        t.posted.toString
      ),
      cellClasses = _ => List("", "", "", "", "", "", "", "", "num-cell", ""),
      detailUrl    = t => s"/html/transaction/${t.id}/${t.modelid}/${t.company}",
      query        = query,
      filterValues = filterValues,
      selectable   = true,
      rowId        = (t: Transaction) => t.id.toString,
      rowMode      = rowMode,
      selectionKey = s"transaction:$modelid:$company"
    )
