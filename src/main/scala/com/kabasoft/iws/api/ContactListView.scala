package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Contact

object ContactListView:

  private def columns = List(
    HtmxTable.Column("id",          I18n.t("id"),          Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",        I18n.t("name"),        Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("street",      I18n.t("street"),      Some("40px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("zip",         I18n.t("zip"),         Some("10px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("city",        I18n.t("city"),        Some("30px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("state",       I18n.t("state"),       Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("country",     I18n.t("country"),     Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("phone",       I18n.t("phone"),       Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("email",       I18n.t("email"),       Some("20px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("description", I18n.t("description"), Some("50px"),  resizable = true, filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[Contact],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#contact-form"),
              detailFn:     Contact => String = c => s"/html/contact/${c.id}/${c.modelid}/${c.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/contact-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = c => List(c.id, c.name, c.street, c.zip, c.city, c.state, c.country, c.phone, c.email, c.description),
      cellClasses  = _ => List("", "", "", "", "", "", "", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (c: Contact) => c.id,
      selectionKey = s"contact:$company"
    )