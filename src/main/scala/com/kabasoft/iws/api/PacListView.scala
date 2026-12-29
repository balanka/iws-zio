package com.kabasoft.iws.api

import com.kabasoft.iws.domain.PeriodicAccountBalance
import scala.math.BigDecimal.RoundingMode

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

  private def fmt(b: BigDecimal): String =
    b.setScale(2, RoundingMode.HALF_UP).toString

  private def sums(rows: List[PeriodicAccountBalance]) =
    val zero = BigDecimal(0)
    rows.foldLeft((zero, zero, zero, zero, zero, zero)) { (acc, p) =>
      (
        acc._1 + p.idebit,
        acc._2 + p.icredit,
        acc._3 + p.debit,
        acc._4 + p.credit,
        acc._5 + p.bdebit,
        acc._6 + p.bcredit
      )
    }

  /** Summary row as a plain <tr> inside <tbody> — one <td> per column, no colspan. */
  private def summaryRow(rows: List[PeriodicAccountBalance]): String =
    val (siDebit, siCredit, sDebit, sCredit, sbDebit, sbCredit) = sums(rows)
    s"""<tr class="pac-sum-row">
       |  <td class="td-select"></td>
       |  <td></td>
       |  <td></td>
       |  <td class="pac-sum-label">${Html.esc(I18n.t("total"))}</td>
       |  <td class="num-cell">${fmt(siDebit)}</td>
       |  <td class="num-cell">${fmt(siCredit)}</td>
       |  <td class="num-cell">${fmt(sDebit)}</td>
       |  <td class="num-cell">${fmt(sCredit)}</td>
       |  <td class="num-cell">${fmt(sbDebit)}</td>
       |  <td class="num-cell">${fmt(sbCredit)}</td>
       |  <td></td>
       |  <td class="td-settings"></td>
       |</tr>""".stripMargin

  /** Insert the summary <tr> as the last row of <tbody>. */
  private def insertSummaryInBody(tableHtml: String, summaryTr: String): String =
    val idx = tableHtml.lastIndexOf("</tbody>")
    if idx < 0 then tableHtml
    else tableHtml.substring(0, idx) + summaryTr + tableHtml.substring(idx)

  def render(
              page:         HtmxTable.Page[PeriodicAccountBalance],
              company:      String,
              query:        String = "",
              filterValues: Map[String, String] = Map.empty,
              sumRows:      List[PeriodicAccountBalance] = Nil
            ): String =
    val tableHtml = HtmxTable.render(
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

    val rowsForSum = if sumRows.nonEmpty then sumRows else page.rows
    val withSummary = insertSummaryInBody(tableHtml, summaryRow(rowsForSum))
    withSummary