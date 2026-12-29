package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Account

object JournalToolbar:

  /** Server-rendered toolbar for the Journal-family list pages.
   *
   *  Renders a <form> with:
   *    - the account combo (`qaccount`)
   *    - the from/to period inputs (`qfromPeriod`, `qtoPeriod`)
   *    - a Fetch button that triggers the list request
   *
   *  The combo / period inputs only hold values — the Fetch button sends the
   *  request, so we don't depend on Tom Select's change event.
   *
   *  @param formId    the <form> id and prefix for the field ids
   *  @param baseUrl   the list path, e.g. "/html/journal-list" or "/html/pac-list"
   *  @param target    the placeholder to swap the list into
   *  @param company   the company (for the Fetch URL)
   *  @param account   current account value
   *  @param fromPeriod current from-period value
   *  @param toPeriod   current to-period value
   *  @param accounts  the account options
   */
  def render(
              formId:     String,
              baseUrl:    String,
              target:     String,
              company:    String,
              account:    String,
              fromPeriod: Int,
              toPeriod:   Int,
              accounts:   List[Account]
            ): String =
    val accOpts: List[(String, String)] =
      if accounts.nonEmpty then accounts.map(a => a.id -> s"${a.id} ${a.name}")
      else if account.nonEmpty then List(account -> account)
      else List("" -> I18n.t("journal.all.accounts"))

    s"""
       |<form id="$formId" class="htmx-form journal-query-bar"
       |      style="display:flex; align-items:center; gap:12px;
       |             padding:6px 8px; background:#f4f6fd;
       |             border-bottom:1px solid #dde3f0; width:100%; box-sizing:border-box;"
       |      onsubmit="return false;">
       |
       |  ${
      HtmxFields.comboBoxRow(
        labelKey    = "account",
        id          = s"$formId-qaccount",
        name        = "qaccount",
        options     = accOpts,
        value       = account,
        emptyLabel  = I18n.t("journal.all.accounts"),
        placeholder = Some(I18n.t("journal.all.accounts")),
        width       = "260px",
        height      = "20px",
        fontSize    = "11px"
      )
    }
       |
       |  <input id="$formId-qfrom" name="qfromPeriod" type="number"
       |         class="field-input"
       |         style="width:120px; text-align:right; flex:0 0 auto;"
       |         value="$fromPeriod" />
       |
       |  <label class="field-label" for="$formId-qto"
       |         style="margin:0; white-space:nowrap; flex:0 0 auto;">
       |    ${Html.esc(I18n.t("to"))}
       |  </label>
       |
       |  <input id="$formId-qto" name="qtoPeriod" type="number"
       |         class="field-input"
       |         style="width:120px; text-align:right; flex:0 0 auto;"
       |         value="$toPeriod" />
       |
       |  <button type="button" id="$formId-fetch" class="field-btn"
       |          hx-get="${Html.esc(baseUrl)}/${Html.esc(company)}"
       |          hx-include="#$formId"
       |          hx-target="$target"
       |          hx-swap="innerHTML"
       |          style="flex:0 0 auto;">${I18n.t("fetch")}</button>
       |</form>
       |""".stripMargin