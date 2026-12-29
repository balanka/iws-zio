package com.kabasoft.iws.api

import com.kabasoft.iws.domain.BusinessPartner

object BusinessPartnerListView:

  private def columns = List(
    HtmxTable.Column("id",       I18n.t("id"),       Some("30px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("name",     I18n.t("name"),     Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("street",   I18n.t("street"),   Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("zip",      I18n.t("zip"),      Some("10px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("city",     I18n.t("city"),     Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("phone",    I18n.t("phone"),    Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("email",    I18n.t("email"),    Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("account",  I18n.t("account"),  Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("oaccount", I18n.t("oaccount"), Some("50px"), resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("vat",      I18n.t("vat"),      Some("20px"), resizable = true, filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[BusinessPartner],
              company:      String,
              query:        String,
              kind:         PartnerKind,
              filterValues: Map[String, String] = Map.empty
            ): String =
    val prefix = kind.urlPrefix
    HtmxTable.render(
      path         = s"/html/$prefix-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = p => List(p.id, p.name, p.street, p.zip, p.city, p.phone, p.email, p.account, p.oaccount, p.vatCode),
      cellClasses  = _ => List("", "", "", "", "", "", "", "", "", ""),
      detailUrl    = (p: BusinessPartner) => s"/html/$prefix/${p.id}/${p.modelid}/${p.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch(s"#$prefix-form"),
      rowId        = (p: BusinessPartner) => p.id,
      selectionKey = s"$prefix:$company"
    )