package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Article

object ArticleListView:

  private def columns = List(
    HtmxTable.Column("id",             I18n.t("id"),             Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",           I18n.t("name"),           Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description",    I18n.t("description"),    Some("100px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("pprice",         I18n.t("purchase.price"), Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("sprice",         I18n.t("sales.price"),    Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("avgPrice",       I18n.t("average.price"),  Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Number),
    HtmxTable.Column("quantityUnit",   I18n.t("quantity.unit"),  Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("packUnit",       I18n.t("pack.unit"),      Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("account",        I18n.t("stock.account"),  Some("30px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("oaccount",       I18n.t("expense.account"), Some("30px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("revenueAccount", I18n.t("revenue.account"), Some("30px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("vat",            I18n.t("vat.code"),       Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("stocked",        I18n.t("stocked"),        Some("20px"),
      kind   = HtmxTable.ColumnKind.Bool,
      filter = HtmxTable.FilterKind.Select,
      filterOptions = List("true" -> I18n.t("posted"), "false" -> I18n.t("draft")))
  )

  def render(
              page:         HtmxTable.Page[Article],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#article-form"),
              detailFn:     Article => String = a => s"/html/article/${a.id}/${a.modelid}/${a.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/article-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = a => List(a.id, a.name, a.description, Format.money(a.pprice, a.currency),
                          Format.money(a.sprice, a.currency), Format.money(a.avgPrice, a.currency),
                          a.quantityUnit, a.packUnit, a.account, a.oaccount, a.revenueAccount, a.vatCode,
                          a.stocked.toString),  
      cellClasses  = _ => List("", "", "", "num-cell", "num-cell", "num-cell", "", "", "", "", "", "", "bool-cell"),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (a: Article) => a.id,
      selectionKey = s"article:$company"
    )