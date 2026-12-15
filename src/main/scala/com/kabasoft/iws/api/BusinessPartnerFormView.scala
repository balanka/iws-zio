package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, BusinessPartner, Contact, Employee, Masterfile, Vat}

object BusinessPartnerFormView:

  private def bankColumns(banks: List[Masterfile]): List[HtmxSubGrid.Column] =
    val bicOptions = banks.map(m => m.id -> s"${m.id} ${m.name}")
    List(
      HtmxSubGrid.Column("id",    I18n.t("id"),    "w-24"),
      HtmxSubGrid.Column("bic",   I18n.t("bic"),   "w-40", options = bicOptions),
      HtmxSubGrid.Column("owner", I18n.t("owner"), "w-40"))

  private def bankRows(p: BusinessPartner): List[HtmxSubGrid.Row] =
    p.bankaccounts.map(b => HtmxSubGrid.Row(cells = List(b.id, b.bic, b.owner)))

  def render(
              p:        BusinessPartner,
              accounts: List[Account],
              vats:     List[Vat],
              contacts: List[Contact],
              banks:    List[Masterfile],
              kind:     PartnerKind,
              mode:     String = "view"
            ): String =
    val prefix    = kind.urlPrefix
    val formId    = s"$prefix-form"
    val isCreate  = mode == "create"
    val formClass =
      if mode == "view" then "htmx-form partner-form form-readonly"
      else "htmx-form partner-form"
    val bankGrid = HtmxSubGrid.render(
      id       = s"$formId-banks",
      prefix   = "bankaccounts",
      fkField  = "owner",
      fkValue  = p.id,
      columns  = bankColumns(banks),
      rows     = bankRows(p))

    // ── Sections ────────────────────────────────────────────────────────

    val summarySection = HtmxCollapsible.section(
      title = I18n.t("summary"),
      id    = s"$formId-sec-summary",
      open  = true,
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("id"),   s"$formId-id",   "id_display", p.id, readonly = !isCreate)}
           |${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", p.name)}
           |${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", p.description)}
           |${HtmxFields.contactRow(I18n.t("contact"), s"$formId-contact", "contact", contacts, p.contact)}
           |""".stripMargin)

    val addressSection = HtmxCollapsible.section(
      title = I18n.t("address"),
      id    = s"$formId-sec-address",
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("street"),  s"$formId-street",  "street",  p.street)}
           |${HtmxFields.textRow(I18n.t("zip"),     s"$formId-zip",     "zip",     p.zip)}
           |${HtmxFields.textRow(I18n.t("city"),    s"$formId-city",    "city",    p.city)}
           |${HtmxFields.textRow(I18n.t("state"),   s"$formId-state",   "state",   p.state)}
           |${HtmxFields.textRow(I18n.t("country"), s"$formId-country", "country", p.country)}
           |""".stripMargin)

    val communicationSection = HtmxCollapsible.section(
      title = I18n.t("communication"),
      id    = s"$formId-sec-comm",
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("phone"), s"$formId-phone", "phone", p.phone)}
           |${HtmxFields.textRow(I18n.t("email"), s"$formId-email", "email", p.email)}
           |""".stripMargin)

    val financialSection = HtmxCollapsible.section(
      title = I18n.t("financial"),
      id    = s"$formId-sec-fin",
      content =
        s"""
           |${HtmxFields.currencyRow(I18n.t("currency"), s"$formId-currency", "currency", p.currency)}
           |${HtmxFields.accountRow(I18n.t("account"),   s"$formId-account",  "account",  accounts, p.account)}
           |${HtmxFields.accountRow(I18n.t("oaccount"),  s"$formId-oaccount", "oaccount", accounts, p.oaccount)}
           |${HtmxFields.textRow(I18n.t("tax.code"),     s"$formId-taxCode",  "taxCode",  p.taxCode)}
           |${HtmxFields.vatRow(I18n.t("vat.code"),      s"$formId-vatCode",  "vatCode",  vats, p.vatCode)}
           |""".stripMargin)

    val salarySection =
      if kind.hasSalary then
        val salary = p match
          case e: Employee => e.salary.toString
          case _           => "0.00"
        HtmxCollapsible.section(
          title = I18n.t("salary"),
          id    = s"$formId-sec-salary",
          content = HtmxFields.moneyRow(
            I18n.t("salary"), s"$formId-salary", "salary", salary, p.currency))
      else ""

    val banksSection = HtmxCollapsible.section(
      title = I18n.t("bank.accounts"),
      id    = s"$formId-sec-banks",
      content =
        s"""
           |<div class="subgrid-block">
           |  $bankGrid
           |</div>
           |""".stripMargin)

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/$prefix"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", p.id)}
       |  ${HtmxFields.hiddenField("modelid", p.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", p.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  $summarySection
       |  $addressSection
       |  $communicationSection
       |  $financialSection
       |  $salarySection
       |  $banksSection
       |</form>
       |""".stripMargin