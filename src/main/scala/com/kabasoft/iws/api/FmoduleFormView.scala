package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Fmodule}

object FmoduleFormView:

  def render(m: Fmodule, accounts: List[Account], mode: String = "view"): String =
    val isCreate  = mode == "create"
    val formClass = if mode == "view" then "htmx-grid form-readonly" else "htmx-grid"
    val formId    = "fmodule-form"

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/fmodule"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", m.id.toString)}
       |  ${HtmxFields.hiddenField("modelid", m.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", m.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  ${HtmxFields.textRow(I18n.t("id"), s"$formId-id", "id_display", m.id.toString, readonly = !isCreate)}
       |  ${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", m.name)}
       |
       |  ${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", m.description)}
       |  ${HtmxFields.textRow(I18n.t("parent"), s"$formId-parent", "parent", m.parent)}
       |
       |  ${HtmxFields.textRow(I18n.t("copy.from"), s"$formId-copy", "copyFrom", m.copyFrom)}
       |  ${HtmxFields.accountRow(I18n.t("account"), s"$formId-account", "account", accounts, m.account)}
       |
       |  ${HtmxFields.textRow(I18n.t("acc.filter"), s"$formId-accF", "accFilter", m.accFilter)}
       |  ${HtmxFields.textRow(I18n.t("oacc.filter"), s"$formId-oaccF", "oaccFilter", m.oaccFilter)}
       |
       |  ${HtmxFields.textRow(I18n.t("template.1"), s"$formId-tpl1", "template1", m.template1)}
       |  ${HtmxFields.textRow(I18n.t("template.2"), s"$formId-tpl2", "template2", m.template2)}
       |
       |  ${HtmxFields.checkboxRow(I18n.t("is.debit"), s"$formId-isDebit", "isDebit", m.isDebit)}
       |  <span></span>
       |  <span></span>
       |</form>
       |""".stripMargin