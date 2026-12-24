package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Journal, PeriodicAccountBalance}
import Html.esc

object JournalFormView:

  // ── list (used by /html/journal-list) ────────────────────────────────
  def renderList(
                  rows:   List[Journal],
                  target: String = "#journal-list-placeholder",
                  baseUrl: String = "/html/journal-list"
                ): String =
    JournalListView.render(
      page         = HtmxTable.Page(rows, 0, 20, rows.size.toLong),
      company      = rows.headOption.map(_.company).getOrElse(""),
      query        = "",
      filterValues = Map.empty
    )

  // ── full page (used by JournalCombinedPage) ──────────────────────────
  def render(
              query:         JournalQuery,
              accounts:      List[Account]               = Nil,
              balances:      List[Journal]               = Nil,
              title:         String                      = "Journal",
              journals:      List[Journal]               = Nil,
              baseUrl:       String                      = "/html/journal",
              rowLineHeight: Int                         = 16
            ): String =
    val formId  = "journal-query"
    val company = Html.esc(query.company)
    val accountOptionsHtml: List[(String, String)] =
      accounts.map(a => a.id -> s"${a.id} ${a.name}")

    val queryBar =
      s"""
         |<div class="journal-query-bar"
         |     style="display: flex; align-items: center; gap: 16px;
         |            padding: 6px 8px; background: #f4f6fd;
         |            border-bottom: 1px solid #dde3f0;
         |            --ts-option-line-height: ${rowLineHeight}px;
         |            --ts-max-height: ${rowLineHeight * 20 + 4}px;">
         |
         |  ${HtmxFields.comboBoxRow(
        labelKey    = "account",
        id          = s"$formId-qaccount",
        name        = "qaccount",
        options     = accountOptionsHtml,
        value       = query.account,
        hxGet       = s"/html/journal-list/${Html.esc(company)}",
        hxTarget    = "#journal-list-placeholder",
        emptyLabel  = I18n.t("journal.all.accounts"),
        placeholder = Some(I18n.t("journal.all.accounts")),
        width       = "260px",
        height      = "20px",
        fontSize    = "11px"
      )}
         |
         |  <input id="$formId-qfrom" name="qfromPeriod" type="number"
         |         class="daisy-input compact-select"
         |         style="width: 120px; height: 28px; font-size: 13px; padding: 0 6px; box-sizing: border-box; text-align: right;"
         |         value="${query.fromPeriod}"
         |         hx-get="/html/journal-list/$company"
         |         hx-target="#journal-list-placeholder"
         |         hx-swap="innerHTML"
         |         hx-include="closest form"
         |         hx-trigger="change" />
         |
         |  <label for="$formId-qto"
         |         style="font-size: 13px; color: #4a4a4a; margin: 0 0 0 8px; white-space: nowrap;">
         |    ${Html.esc(I18n.t("to"))}
         |  </label>
         |  <input id="$formId-qto" name="qtoPeriod" type="number"
         |         class="daisy-input compact-select"
         |         style="width: 120px; height: 28px; font-size: 13px; padding: 0 6px; box-sizing: border-box; text-align: right;"
         |         value="${query.toPeriod}"
         |         hx-get="/html/journal-list/$company"
         |         hx-target="#journal-list-placeholder"
         |         hx-swap="innerHTML"
         |         hx-include="closest form"
         |         hx-trigger="change" />
         |</div>
         |""".stripMargin

    val journalGrid =
      if journals.nonEmpty then
        s"""<div class="subgrid-block">
           |  ${JournalListView.render(
          page         = HtmxTable.Page(journals, 0, 20, journals.size.toLong),
          company      = query.company,
          query        = "",
          filterValues = Map.empty)}
           |</div>""".stripMargin
      else ""

    s"""
       |<form id="$formId" class="htmx-form" onsubmit="return false;">
       |  ${HtmxFields.hiddenField("company", query.company)}
       |  ${HtmxFields.hiddenField("modelid", query.modelid.toString)}
       |  ${HtmxFields.hiddenField("currency", query.currency)}
       |  $queryBar
       |</form>
       |
       |$journalGrid
       |""".stripMargin