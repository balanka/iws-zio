package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Company

object CompanyListView:

  private def columns = List(
    HtmxTable.Column("id",       I18n.t("id"),       Some("100px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",     I18n.t("name"),     Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("city",     I18n.t("city"),     Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("country",  I18n.t("country"),  Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("phone",    I18n.t("phone"),    Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("email",    I18n.t("email"),    Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("account",  I18n.t("account"),  Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("oaccount", I18n.t("oaccount"), Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("vat",      I18n.t("vat"),      Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[Company],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#company-form"),
              detailFn:     Company => String = c => s"/html/company/${c.id}/${c.modelid}/${c.id}"
            ): String =
    HtmxTable.render(
      path         = s"/html/company-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = c => List(c.id, c.name, c.city, c.country, c.phone, c.email, c.account, c.oaccount, c.vatCode),
      cellClasses  = _ => List("", "", "", "", "", "", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (c: Company) => c.id,
      selectionKey = s"company:$company"
    )