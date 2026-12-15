package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Company, Masterfile}

object CompanyFormView:

  private def bankColumns(banks: List[Masterfile]): List[HtmxSubGrid.Column] =
    val bicOptions = banks.map(m => m.id -> s"${m.id} ${m.name}")
    List(
      HtmxSubGrid.Column("id",    I18n.t("id"),    "w-24"),
      HtmxSubGrid.Column("bic",   I18n.t("bic"),   "w-40", options = bicOptions),
      HtmxSubGrid.Column("owner", I18n.t("owner"), "w-40", readonly = true))

  private def bankRows(c: Company): List[HtmxSubGrid.Row] =
    c.bankaccounts.map(b => HtmxSubGrid.Row(cells = List(b.id, b.bic, b.owner)))

  def render(
              c:        Company,
              accounts: List[Account],
              banks:    List[Masterfile],
              mode:     String = "view"
            ): String =
    val isCreate  = mode == "create"
    val formClass = if mode == "view" then "htmx-form form-readonly" else "htmx-form"
    val formId    = "company-form"

    val bankGrid = HtmxSubGrid.render(
      id       = s"$formId-banks",
      prefix   = "bankaccounts",
      fkField  = "owner",
      fkValue  = c.id,
      columns  = bankColumns(banks),
      rows     = bankRows(c))

    // ── Sections ────────────────────────────────────────────────────────

    val summarySection = HtmxCollapsible.section(
      title = I18n.t("summary"),
      id    = s"$formId-sec-summary",
      open  = true,
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("id"),   s"$formId-id",   "id_display", c.id, readonly = !isCreate)}
           |${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", c.name)}
           |${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", c.description)}
           |${HtmxFields.textRow(I18n.t("contact"), s"$formId-contact", "contact", c.contact)}
           |""".stripMargin)

    val addressSection = HtmxCollapsible.section(
      title = I18n.t("address"),
      id    = s"$formId-sec-address",
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("street"),  s"$formId-street",  "street",  c.street)}
           |${HtmxFields.textRow(I18n.t("zip"),     s"$formId-zip",     "zip",     c.zip)}
           |${HtmxFields.textRow(I18n.t("city"),    s"$formId-city",    "city",    c.city)}
           |${HtmxFields.textRow(I18n.t("state"),   s"$formId-state",   "state",   c.state)}
           |${HtmxFields.textRow(I18n.t("country"), s"$formId-country", "country", c.country)}
           |""".stripMargin)

    val communicationSection = HtmxCollapsible.section(
      title = I18n.t("communication"),
      id    = s"$formId-sec-comm",
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("phone"), s"$formId-phone", "phone", c.phone)}
           |${HtmxFields.textRow(I18n.t("email"), s"$formId-email", "email", c.email)}
           |""".stripMargin)

    val localeTaxSection = HtmxCollapsible.section(
      title = I18n.t("locale.tax"),
      id    = s"$formId-sec-locale",
      content =
        s"""
           |${HtmxFields.currencyRow(I18n.t("currency"), s"$formId-currency", "currency", c.currency)}
           |${HtmxFields.textRow(I18n.t("locale"),        s"$formId-locale",  "locale",   c.locale)}
           |${HtmxFields.textRow(I18n.t("tax.code"),      s"$formId-tax",     "taxCode",  c.taxCode)}
           |${HtmxFields.textRow(I18n.t("vat.code"),      s"$formId-vat",     "vatCode",  c.vatCode)}
           |${HtmxFields.textRow(I18n.t("bank.account"),  s"$formId-bankAcc", "bankAcc",  c.bankAcc)}
           |""".stripMargin)

    val chartSection = HtmxCollapsible.section(
      title = I18n.t("chart.accounts"),
      id    = s"$formId-sec-chart",
      content =
        s"""
           |${HtmxFields.accountRow(I18n.t("account"),           s"$formId-account",  "account",         accounts, c.account)}
           |${HtmxFields.accountRow(I18n.t("oaccount"),          s"$formId-oaccount", "oaccount",        accounts, c.oaccount)}
           |${HtmxFields.accountRow(I18n.t("balance.sheet.acc"), s"$formId-bsAcc",    "balanceSheetAcc", accounts, c.balanceSheetAcc)}
           |${HtmxFields.accountRow(I18n.t("income.stmt.acc"),   s"$formId-isAcc",    "incomeStmtAcc",   accounts, c.incomeStmtAcc)}
           |""".stripMargin)

    val clearingSection = HtmxCollapsible.section(
      title = I18n.t("clearing.cash"),
      id    = s"$formId-sec-clearing",
      content =
        s"""
           |${HtmxFields.accountRow(I18n.t("purchasing.clearing"), s"$formId-pcAcc",   "purchasingClearingAcc", accounts, c.purchasingClearingAcc)}
           |${HtmxFields.accountRow(I18n.t("sales.clearing"),      s"$formId-scAcc",   "salesClearingAcc",      accounts, c.salesClearingAcc)}
           |${HtmxFields.accountRow(I18n.t("cash.acc"),            s"$formId-cashAcc", "cashAcc",               accounts, c.cashAcc)}
           |""".stripMargin)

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
       |      hx-put="/html/company"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", c.id)}
       |  ${HtmxFields.hiddenField("modelid", c.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", c.id)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  $summarySection
       |  $addressSection
       |  $communicationSection
       |  $localeTaxSection
       |  $chartSection
       |  $clearingSection
       |  $banksSection
       |</form>
       |""".stripMargin