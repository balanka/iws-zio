package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Account

object PacFormView:

  def render(
              query:    PacQuery,          // or JournalQuery — whichever you settled on
              accounts: List[Account],
              baseUrl:  String = "/html/pac-list"
            ): String =
    val formId  = "pac-query"
    val company = Html.esc(query.company)
    val accOpts =
      if accounts.nonEmpty then accounts.map(a => a.id -> s"${a.id} ${a.name}")
      else if query.account.nonEmpty then List(query.account -> query.account)
      else List("" -> I18n.t("journal.all.accounts"))
    //val accOpts = accounts.map(a => a.id -> s"${a.id} ${a.name}")

    s"""
       |<form id="$formId" class="htmx-form pac-query-bar"
       |      style="display:flex; align-items:center; gap:12px;
       |             padding:6px 8px; background:#f4f6fd;
       |             border-bottom:1px solid #dde3f0; width:100%; box-sizing:border-box;"
       |      onsubmit="return false;">
       |  ${
      HtmxFields.comboBoxRow(
        labelKey    = "account",
        id          = s"$formId-qaccount",
        name        = "qaccount",
        options     = accOpts,
        value       = query.account,
        hxGet       = s"$baseUrl/${Html.esc(company)}",
        hxTarget    = "#pac-list-placeholder",
        emptyLabel  = I18n.t("journal.all.accounts"),
        placeholder = Some(I18n.t("journal.all.accounts")),
        width       = "260px",
        height      = "20px",
        fontSize    = "11px"
      )
    }
       |  <input id="$formId-qfrom" name="qfromPeriod" type="number"
       |         class="field-input"
       |         style="width:120px; text-align:right; flex:0 0 auto;"
       |         value="${query.fromPeriod}"
       |         hx-get="$baseUrl/$company"
       |         hx-target="#pac-list-placeholder"
       |         hx-swap="innerHTML"
       |         hx-include="closest form"
       |         hx-trigger="change" />
       |  <label class="field-label" for="$formId-qto"
       |         style="margin:0; white-space:nowrap; flex:0 0 auto;">
       |    ${Html.esc(I18n.t("to"))}
       |  </label>
       |  <input id="$formId-qto" name="qtoPeriod" type="number"
       |         class="field-input"
       |         style="width:120px; text-align:right; flex:0 0 auto;"
       |         value="${query.toPeriod}"
       |         hx-get="$baseUrl/$company"
       |         hx-target="#pac-list-placeholder"
       |         hx-swap="innerHTML"
       |         hx-include="closest form"
       |         hx-trigger="change" />
       |</form>
       |""".stripMargin