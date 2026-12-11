package com.kabasoft.iws.api

import com.kabasoft.iws.domain.BusinessPartner

object BusinessPartnerListView:

  private val columns = List(
    HtmxTable.Column("id",       "Id",       Some("30px"), resizable = true),
    HtmxTable.Column("name",     "Name",     Some("50px"), resizable = true),
    HtmxTable.Column("street",     "street",     Some("50px"), resizable = true),
    HtmxTable.Column("zip",     "zip",     Some("10px"), resizable = true),
    HtmxTable.Column("city",     "City",     Some("50px"), resizable = true),
    HtmxTable.Column("phone",    "Phone",    Some("50px"), resizable = true),
    HtmxTable.Column("email",    "Email",    Some("50px"), resizable = true),
    HtmxTable.Column("account",  "Account",  Some("50px"), resizable = true),
    HtmxTable.Column("oaccount", "OAccount", Some("50px"), resizable = true),
    HtmxTable.Column("vat",      "Vat",      Some("20px"), resizable = true)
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
      rowCells     = p => List(p.id, p.name, p.city, p.phone, p.email, p.account, p.oaccount, p.vatCode),
      detailUrl    = (p: BusinessPartner) => s"/html/$prefix/${p.id}/${p.modelid}/${p.company}",
      query        = query,
      filterValues = filterValues,
      // ✅ This dynamically generates #customer-form, #supplier-form, or #employee-form
      rowMode      = HtmxTable.RowMode.Fetch(s"#$prefix-form"),
      rowId        = (p: BusinessPartner) => p.id,
      selectionKey = s"$prefix:$company"
    )