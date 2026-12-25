package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Masterfile

object MasterfileFormView:

  def render(m: Masterfile, mode: String = "view"): String =
    val isCreate  = mode == "create"
    val formClass = if mode == "view" then "htmx-grid form-readonly" else "htmx-grid"
    val formId    = "masterfile-form"

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/masterfile"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", m.id)}
       |  ${HtmxFields.hiddenField("modelid", m.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", m.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  ${HtmxFields.textRow(I18n.t("id"), s"$formId-id", "id_display", m.id, readonly = !isCreate)}
       |  ${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", m.name)}
       |
       |  ${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", m.description)}
       |  ${HtmxFields.textRow(I18n.t("parent"), s"$formId-parent", "parent", m.parent)}
       |
       |  <span></span>
       |  <span></span>
       |</form>
       |""".stripMargin