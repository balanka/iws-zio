package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Transaction

object TransactionListView:

  private def columns = List(
    HtmxTable.Column("id", I18n.t("id"), Some("30px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("oid", I18n.t("oid"), Some("20px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("modelid", I18n.t("modelid"),   Some("25px"), filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("period",  I18n.t("period"),  Some("30px"), filter = HtmxTable.FilterKind.Number, resizable = true),
    HtmxTable.Column("contact", I18n.t("contact"), Some("20px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("account", I18n.t("account"), Some("50px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("store",   I18n.t("store"),   Some("50px"), filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("text", I18n.t("text"), Some("160px"), filter    = HtmxTable.FilterKind.Text, resizable = true),
    HtmxTable.Column("total",   I18n.t("total"),   Some("50px"), filter    = HtmxTable.FilterKind.Number, cssClass  = "num"),
    HtmxTable.Column("posted",  I18n.t("posted"),  Some("10px"), filter = HtmxTable.FilterKind.Select,
      filterOptions = List("true" -> I18n.t("posted"), "false" -> "Draft"), kind          = HtmxTable.ColumnKind.Bool)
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
