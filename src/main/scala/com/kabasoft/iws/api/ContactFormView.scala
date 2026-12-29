package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Contact

object ContactFormView:

  def render(c: Contact, mode: String = "view"): String =
    val isCreate  = mode == "create"
    val formClass = if mode == "view" then "htmx-grid form-readonly" else "htmx-grid"
    val formId    = "contact-form"

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/contact"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", c.id)}
       |  ${HtmxFields.hiddenField("modelid", c.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", c.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  ${HtmxFields.textRow(I18n.t("id"), s"$formId-id", "id_display", c.id, readonly = !isCreate)}
       |  ${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", c.name)}
       |
       |  ${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", c.description)}
       |  ${HtmxFields.textRow(I18n.t("street"), s"$formId-street", "street", c.street)}
       |
       |  ${HtmxFields.textRow(I18n.t("zip"), s"$formId-zip", "zip", c.zip)}
       |  ${HtmxFields.textRow(I18n.t("city"), s"$formId-city", "city", c.city)}
       |
       |  ${HtmxFields.textRow(I18n.t("state"), s"$formId-state", "state", c.state)}
       |  ${HtmxFields.textRow(I18n.t("country"), s"$formId-country", "country", c.country)}
       |
       |  ${HtmxFields.textRow(I18n.t("phone"), s"$formId-phone", "phone", c.phone)}
       |  ${HtmxFields.textRow(I18n.t("email"), s"$formId-email", "email", c.email)}
       |
       |  <span></span>
       |  <span></span>
       |</form>
       |""".stripMargin