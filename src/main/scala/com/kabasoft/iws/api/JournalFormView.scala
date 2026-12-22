package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Journal, PeriodicAccountBalance}
import Html.esc

object JournalFormView:

  private def balanceColumns(accounts: List[Account]): List[HtmxSubGrid.Column] =
    val accOptions = accounts.map(a => a.id -> s"${a.id} ${a.name}")
    List(
      HtmxSubGrid.Column("id",       I18n.t("id"),        "w-16", hidden = true),
      HtmxSubGrid.Column("account",  I18n.t("account"),   "w-40",
        kind    = HtmxSubGrid.CellKind.Select,
        options = accOptions, resizable = true),
      HtmxSubGrid.Column("name",     I18n.t("name"),      "w-40",
        kind = HtmxSubGrid.CellKind.Text, readonly = true, hidden = true),
      HtmxSubGrid.Column("idebit",   I18n.t("idebit"),  "num w-24",
        kind = HtmxSubGrid.CellKind.Money, resizable = true),
      HtmxSubGrid.Column("icredit",  I18n.t("icredit"), "num w-24",
        kind = HtmxSubGrid.CellKind.Money, resizable = true),
      HtmxSubGrid.Column("debit",    I18n.t("debit"),   "num w-24",
        kind = HtmxSubGrid.CellKind.Money, resizable = true),
      HtmxSubGrid.Column("credit",   I18n.t("credit"),  "num w-24",
        kind = HtmxSubGrid.CellKind.Money, resizable = true),
      HtmxSubGrid.Column("bdebit",   I18n.t("bdebit"),  "num w-24",
        kind = HtmxSubGrid.CellKind.Computed, expr = "idebit + debit",
        readonly = true, resizable = true),
      HtmxSubGrid.Column("bcredit",  I18n.t("bcredit"), "num w-24",
        kind = HtmxSubGrid.CellKind.Computed, expr = "icredit + credit",
        readonly = true, resizable = true)
    )

  private def balanceRows(rows: List[PeriodicAccountBalance]): List[HtmxSubGrid.Row] =
    rows.map { r =>
      val bd = r.idebit.add(r.debit)
      val bc = r.icredit.add(r.credit)
      HtmxSubGrid.Row(
        cells = List(
          r.id.toString,
          r.account,
          r.name,
          r.idebit.toString, r.icredit.toString,
          r.debit.toString,  r.credit.toString,
          bd.toString,       bc.toString),
        hidden = Map("currency" -> "EUR"))
    }

  /**
   * Renders the **query form only** (plus optional balances subgrid).
   * The journal list is rendered separately by `JournalListView.render(...)`
   * and passed to `Html.getX(..., formHtml, listHtml, ...)` so it ends up
   * in the list card — same pattern as Financials / Transaction / Account.
   */
  def render(
              query:     JournalQuery,
              accounts:  List[Account],
              balances:  List[PeriodicAccountBalance] = Nil,
              title:     String = "Journal",
              rowLineHeight: Int = 16
            ): String =
    val formId  = "journal-query"
    val company = Html.esc(query.company)
    val accountOptionsHtml: List[(String, String)] = accounts.map(a => a.id -> s"${a.id} ${a.name}")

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
              labelKey = "account",
              id = s"$formId-qaccount",
              name = "qaccount",
              options = accountOptionsHtml,
              value = query.account,
              hxGet = s"/html/journal-list/${Html.esc(company)}",
              hxTarget = "#journal-list-placeholder",
              emptyLabel = I18n.t("journal.all.accounts"),
              placeholder = Some(I18n.t("journal.all.accounts")),
              width       = "260px",
              height      = "20px",
              fontSize    = "11px"
            )}
         |
         |  <input id="$formId-qfrom" name="qfromPeriod" type="number"
         |       class="daisy-input compact-select"
         |       style="width: 120px; height: 28px; font-size: 13px; padding: 0 6px; box-sizing: border-box; text-align: right;"
         |       value="${query.fromPeriod}"
         |       hx-get="/html/journal-list/$company"
         |       hx-target="#journal-list-placeholder"
         |       hx-swap="innerHTML"
         |       hx-include="closest form"
         |       hx-trigger="change" />
         |
         |       <label for="$formId-qto"
         |         style="font-size: 13px; color: #4a4a4a; margin: 0 0 0 8px; white-space: nowrap;">
         |         ${Html.esc(I18n.t("to"))}
         |      </label>
         |   <input id="$formId-qto" name="qtoPeriod" type="number"
         |          class="daisy-input compact-select"
         |          style="width: 120px; height: 28px; font-size: 13px; padding: 0 6px; box-sizing: border-box; text-align: right;"
         |          value="${query.toPeriod}"
         |          hx-get="/html/journal-list/$company"
         |          hx-target="#journal-list-placeholder"
         |          hx-swap="innerHTML"
         |          hx-include="closest form"
         |          hx-trigger="change" />
         |</div>
         |""".stripMargin


    val balanceGrid =
      if balances.nonEmpty then
        s"""<div class="subgrid-block">
           |  ${HtmxSubGrid.render(
          id             = s"$formId-balances",
          prefix         = "balances",
          fkField        = "company",
          fkValue        = query.company,
          columns        = balanceColumns(accounts),
          rows           = balanceRows(balances),
          totalField     = "bdebit",
          currencySymbol = MoneyFmt.symbol(query.currency))}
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
       |$balanceGrid
       |""".stripMargin