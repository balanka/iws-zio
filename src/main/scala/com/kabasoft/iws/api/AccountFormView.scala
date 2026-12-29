package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Account

object AccountFormView:

  def render(
              acc:       Account,
              accounts:  List[Account],
              mode:      String = "view"
            ): String =
    val isCreate  = mode == "create"
    val formClass =
      if mode == "view" then "htmx-form account-form form-readonly"
      else                     "htmx-form account-form"
    val formId = "account-form"

    // ── Sections ────────────────────────────────────────────────────────

    val summarySection = HtmxCollapsible.section(
      title = I18n.t("summary"),
      id    = s"$formId-sec-summary",
      open  = true,
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("id"),   s"$formId-id",   "id_display", acc.id, readonly = !isCreate)}
           |${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", acc.name)}
           |${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", acc.description)}
           |${HtmxFields.accountRow(I18n.t("parent"), s"$formId-parent", "account", accounts, acc.account)}
           |""".stripMargin)

    val settingsSection = HtmxCollapsible.section(
      title = "Settings",
      id    = s"$formId-sec-settings",
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("currency"), s"$formId-currency", "currency", acc.currency)}
           |${HtmxFields.checkboxRow("isDebit",      s"$formId-debit", "isDebit",      acc.isDebit)}
           |${HtmxFields.checkboxRow(I18n.t("balancesheet"), s"$formId-bs",    "balancesheet", acc.balancesheet)}
           |<span></span>
           |""".stripMargin)

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/account"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", acc.id)}
       |  ${HtmxFields.hiddenField("modelid", acc.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", acc.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  $summarySection
       |  $settingsSection
       |</form>
       |""".stripMargin