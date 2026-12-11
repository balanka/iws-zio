package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Asset, Masterfile}

object AssetFormView:

  def render(a: Asset, accounts: List[Account], currencies: List[Masterfile], mode: String = "view"): String =
    val isCreate  = mode == "create"
    val formClass =
      if mode == "view" then "htmx-form partner-form form-readonly"
      else "htmx-form partner-form"

    //val formClass = if mode == "view" then "htmx-grid form-readonly" else "htmx-grid"
    val formId    = "asset-form"
    val summarySection = HtmxCollapsible.section(
      title = "Summary",
      id = s"$formId-sec-summary",
      content =
      s"""
         |  ${HtmxFields.textRow("Id", s"$formId-id", "id_display", a.id, readonly = !isCreate)}
         |  ${HtmxFields.textRow("Name", s"$formId-name", "name", a.name)}
         |
         |  ${HtmxFields.textareaRow("Description", s"$formId-desc", "description", a.description)}
         |  ${HtmxFields.masterfileRow("Currency", s"$formId-ccy", "currency", currencies,  a.currency)}
         |  ${HtmxFields.moneyRow("Amount", s"$formId-amount", "amount", a.amount.toString, a.currency)}
         |  ${HtmxFields.moneyRow("Scrap value", s"$formId-scrap", "scrapValue", a.scrapValue.toString, a.currency)}
         |
         |  ${HtmxFields.moneyRow("Life span (months)", s"$formId-life",  "lifeSpan", a.lifeSpan.toString, "")}
         |  ${HtmxFields.moneyRow("Frequency", s"$formId-freq",  "frequency", a.frequency.toString, "")}
         |  ${HtmxFields.moneyRow("Rate", s"$formId-rate",  "rate", a.rate.toString, "")}
         |  ${HtmxFields.moneyRow("Dep. method", s"$formId-dep", "depMethod", a.depMethod.toString, "")}
         |
         |  ${HtmxFields.accountRow("Account", s"$formId-account", "account", accounts, a.account)}
         |  ${HtmxFields.accountRow("Oaccount", s"$formId-oaccount", "oaccount", accounts, a.oaccount)}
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
