package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Asset, Masterfile}

object AssetFormView:

  def render(a: Asset, accounts: List[Account], currencies: List[Masterfile], mode: String = "view"): String =
    val isCreate  = mode == "create"
    val formClass =
      if mode == "view" then "htmx-form partner-form form-readonly"
      else "htmx-form partner-form"

    val formId    = "asset-form"
    val summarySection = HtmxCollapsible.section(
      title = I18n.t("summary"),
      id = s"$formId-sec-summary",
      content =
        s"""
           |  ${HtmxFields.textRow(I18n.t("id"), s"$formId-id", "id_display", a.id, readonly = !isCreate)}
           |  ${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", a.name)}
           |
           |  ${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", a.description)}
           |  ${HtmxFields.masterfileRow(I18n.t("currency"), s"$formId-ccy", "currency", currencies,  a.currency)}
           |  ${HtmxFields.moneyRow(I18n.t("amount"), s"$formId-amount", "amount", a.amount.toString, a.currency)}
           |  ${HtmxFields.moneyRow(I18n.t("scrap.value"), s"$formId-scrap", "scrapValue", a.scrapValue.toString, a.currency)}
           |
           |  ${HtmxFields.moneyRow(I18n.t("life.span"), s"$formId-life",  "lifeSpan", a.lifeSpan.toString, "")}
           |  ${HtmxFields.moneyRow(I18n.t("frequency"), s"$formId-freq",  "frequency", a.frequency.toString, "")}
           |  ${HtmxFields.moneyRow(I18n.t("rate"), s"$formId-rate",  "rate", a.rate.toString, "")}
           |  ${HtmxFields.moneyRow(I18n.t("dep.method"), s"$formId-dep", "depMethod", a.depMethod.toString, "")}
           |
           |  ${HtmxFields.accountRow(I18n.t("account"), s"$formId-account", "account", accounts, a.account)}
           |  ${HtmxFields.accountRow(I18n.t("oaccount"), s"$formId-oaccount", "oaccount", accounts, a.oaccount)}
           |
           |  <span></span>
           |  <span></span>

           |""".stripMargin
    )
    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/asset"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", a.id)}
       |  ${HtmxFields.hiddenField("modelid", a.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", a.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  $summarySection

       |</form>
       |""".stripMargin