package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{
  Account, Contact, FinancialsTransaction, FinancialsTransactionDetails, Fmodule, Store
}
import HtmxFields.{comboRow, fmtDate}

object FinancialsFormView:

  private def lineColumns(accounts: List[Account]): List[HtmxSubGrid.Column] =
    val accountOptions    = accounts.map(a => a.id -> s"${a.id} ${a.name}")
    val accountOptionData = accounts.map(a => a.id -> Map("name" -> a.name)).toMap

    List(
      HtmxSubGrid.Column("id",           I18n.t("id"),       "w-16", printHidden = true, hidden   = true),
      HtmxSubGrid.Column("account",      I18n.t("account"),  "w-40",
        kind       = HtmxSubGrid.CellKind.Select,
        options    = accountOptions,
        optionData = accountOptionData,
        resizable  = true),
      HtmxSubGrid.Column("accountName",  I18n.t("account.name"), "w-40",
        kind     = HtmxSubGrid.CellKind.Text, hidden   = true),
      HtmxSubGrid.Column("side",         I18n.t("side"),     "w-40",
        kind    = HtmxSubGrid.CellKind.Select,
        options = List("false" -> "Debit", "true" -> "Credit"), hidden  = true),
      HtmxSubGrid.Column("oaccount",     I18n.t("oaccount"), "w-40",
        kind       = HtmxSubGrid.CellKind.Select,
        options    = accountOptions,
        optionData = accountOptionData,
        resizable  = true),
      HtmxSubGrid.Column("oaccountName", I18n.t("oaccount.name"), "w-40",
        kind     = HtmxSubGrid.CellKind.Text, hidden   = true),
      HtmxSubGrid.Column("amount",       I18n.t("amount"),   "num w-24",
        kind      = HtmxSubGrid.CellKind.Money,
        resizable = true),
      HtmxSubGrid.Column("duedate",      I18n.t("duedate"), "w-32",
        kind      = HtmxSubGrid.CellKind.Date,
        resizable = true, printHidden = true),
      HtmxSubGrid.Column("text",         I18n.t("text"),     "w-100",
        resizable = true)
    )

  private def lineRows(t: FinancialsTransaction): List[HtmxSubGrid.Row] =
    t.lines.map { l =>
      HtmxSubGrid.Row(
        cells = List(
          l.id.toString,
          l.account,
          l.accountName,
          l.side.toString,
          l.oaccount,
          l.oaccountName,
          l.amount.toString,
          HtmxFields.fmtDate(l.duedate),
          l.text),
        hidden = Map("currency" -> l.currency))
    }

  private def headerTotal(t: FinancialsTransaction): java.math.BigDecimal =
    t.lines
      .map(_.amount)
      .foldLeft(java.math.BigDecimal.ZERO)(_.add(_))

 
  // ── Main render ─────────────────────────────────────────────────────────

  def render(
              t:                  FinancialsTransaction,
              fmodules:           List[Fmodule],
              stores:             List[Store],
              accounts:           List[Account],
              contacts:           List[Contact],
              copyFromCandidates: List[FinancialsTransaction] = Nil,
              mode:               String = "view",
              title:              String = "Header"
            ): String =
    val isCreate = mode == "create"
    val formId   = "financials-form"
    val formClass =
      if  t.posted then "htmx-form financials-form form-readonly"
      else "htmx-form financials-form"

    val currencyCode =
      t.lines.headOption.map(_.currency).filter(_.nonEmpty).getOrElse("EUR")
    val currencySymbol = MoneyFmt.symbol(currencyCode)

    val total = headerTotal(t)

    // Footer: Total only — no VAT on Financials.
    // Visible columns: 1:id  2:account  3:oaccount  4:amount  5:duedate  6:text
    val totalCell =
      s"""<span class="subgrid-foot-daisy-label">${I18n.t("total")} </span>""" +
        s"""<span class="calc-total num">${total.toString}</span>""" +
        s"""<span class="currency-suffix">${Html.esc(currencySymbol)}</span>"""

    val footers = List(
      HtmxSubGrid.FooterCell(4, "", ""),                          // empty, plain background
      HtmxSubGrid.FooterCell(2, totalCell, "num subgrid-sum-cell") // total, 2 cols wide
    )

    val lineGrid = HtmxSubGrid.render(
      id             = s"$formId-lines",
      prefix         = "lines",
      fkField        = "transid",
      fkValue        = t.id.toString,
      columns        = lineColumns(accounts),
      rows           = lineRows(t),
      totalField     = "amount",
      currencySymbol = currencySymbol,
      footers        = footers)

    // ── Copy-from combo ────────────────────────────────────────────────
    val copyFromOptions: List[(String, String)] =
      if copyFromCandidates.isEmpty then Nil
      else
        ("" -> "— Copy from —") ::
          copyFromCandidates.map { c =>
            val label = s"${c.id}  ${c.period}  ${c.text.take(30)}".trim
            c.id.toString -> label
          }

    val copyFromCell =
      if copyFromOptions.isEmpty then
        s"""<span></span>
           |<span></span>""".stripMargin
      else
        HtmxFields.comboBoxRow(
          labelKey  = "copy.from",
          id        = s"$formId-copyFrom",
          name      = "copyFrom",
          options   = copyFromOptions,
          value     = t.modelid.toString,
          hxGet     = "/html/financials/copy-from",
          hxTarget  = "#$formId",
          hxInclude = s"#$formId [name='record_modelid'], #$formId [name='company']",
          hxTrigger = "change",
          hxSwap     = "outerHTML",
          width     = "260px",
          height      = "16px",
          fontSize  = "11px",
          dropdownZ = "9000",
          disabled   = t.posted,
          extraClass = "daisy-select compact-select filter-select",
        )

    val linesBlock =
      s"""
         |<div class="subgrid-block">
         |  $lineGrid
         |</div>
         |""".stripMargin

    // ── Header section ─────────────────────────────────────────────────
    val fmoduleOptions: List[(String, String)] = fmodules.map(f => f.id.toString -> s"${f.id} ${f.name}")
    val storeOptions = HtmxFields.withCurrentOption(stores.map(s => s.id -> s"${s.id} ${s.name}"), t.costcenter)
    val accountOptions = HtmxFields.withCurrentOption(accounts.map(a => a.id -> s"${a.id} ${a.name}"), t.account)
    val contactOptions = HtmxFields.withCurrentOption(contacts.map(c => c.id -> s"${c.id} ${c.name}"), t.contact)

   //<input id="$formId-td" name="transdate" type="date" class="daisy-input"
   // style="box-sizing: border-box; text-align: right;"
   // value="${fmtDate(t.transdate)}" />

    val headerSection = HtmxCollapsible.section(
      title   = title,
      titleId = "financials-title",     // ← new: stable id for JS updates
      id      = s"$formId-sec-header",
      open    = true,
      content =
        s"""
           |${HtmxFields.numberRowA(I18n.t("id"), s"$formId-id", "id_display", t.id.toString, width = "30%", readonly = !isCreate)}
           |${HtmxFields.comboBoxRow(
                 labelKey  = "financials",
                 id        = s"$formId-fmodule",
                 name      = "modelid",
                 options   = fmoduleOptions,
                 value     = t.modelid.toString,
                 hxGet     = "/html/financials-list",
                 hxTarget  = "#financials-list-placeholder",
                 hxInclude = s"#$formId [name='company']",
                 hxTrigger = "change",
                 //extraClass= "filter-select",
                 width     = "260px",
                 height      = "16px",
                 fontSize  = "11px",
                  dropdownZ = "9000",
                  disabled   = t.posted,
                 extraClass = "daisy-select compact-select filter-select",
               )}
           |${HtmxFields.numberRowA(I18n.t("oid"),  s"$formId-id",  "oid", t.id.toString, width ="30%", readonly =t.posted)}
           |$copyFromCell
           |${HtmxFields.comboBoxRow(
             labelKey = "costcenter",
             id = s"$formId-cc",
             name = "costcenter",
             options = storeOptions,
             value = t.costcenter,
             width     = "260px",
             height    = "16px",
             fontSize  = "11px",
             dropdownZ = "9000",
             disabled   = t.posted,
              )}

           |${HtmxFields.numberRowA(I18n.t("period"),  s"$formId-id",  "Period", t.period.toString,  width ="20%", readonly= !isCreate)}
           |${HtmxFields.comboBoxRow(
             labelKey = "account",
             id = s"$formId-account",
             name = "account",
             options = accountOptions,
             value = t.account,
             width     = "260px",
             height    = "16px",
             fontSize  = "11px",
             dropdownZ = "9000",
             disabled   = t.posted
              )}
           | <label class="label" for="$formId-td">${I18n.t("transdate")}</label>
           | <input id="$formId-td" name="transdate" type="date" class="daisy-input"
           | style="max-width: 240px; width: 30%; box-sizing: border-box;"
           |  value="${fmtDate(t.transdate)}" />
           |  
           |${HtmxFields.comboBoxRow(
             labelKey = "contact",
             id = s"$formId-contact",
             name = "contact",
             options = contactOptions,
             value = t.contact,
             width     = "260px",
             height    = "16px",
             fontSize  = "11px",
             dropdownZ = "9000",
             disabled   = t.posted
              )}
           |${HtmxFields.checkboxRow(I18n.t("posted"), s"$formId-posted", "posted", t.posted)}
           |
           |<label class="label print-foot-daisy-label" for="$formId-text">${I18n.t("text")}</label>

           |
           |""".stripMargin)
    //<textarea id="$formId-text" name="text" class="daisy-textarea span-value"
    // style="max-width: 640px; width: 100%; box-sizing: border-box;">${Html.esc(t.text)}</textarea>
    val footTextPrintBlock =
      s"""
         |<div class="print-foot-grid">
         |  <label class="daisy-label">${I18n.t("foot.text")}</label>
         |  <div class="print-foot-box">${Html.esc(t.footText)}</div>
         |</div>
         |""".stripMargin

    // ── Title update on fmodule change ─────────────────────────────────
    // Event delegation on the <form>: only fires when #$formId-fmodule changes.
    val titleUpdate = HtmxTitleUpdates.fmoduleTitleUpdate(
      formId  = formId,
      titleId = "financials-title",
      cardId  = "financials-card-title",
      company = t.company
    )

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/financials"
       |      hx-target="#$formId" hx-swap="outerHTML"
       |      hx-on:change="$titleUpdate"
       |      hx-on::after-request="if(event.detail.requestConfig.verb === 'put' && event.detail.successful){
       |       var c=document.getElementById('$formId-fmodule'); if(c) htmx.trigger(c,'change');
       |       }">
       |
       |  ${HtmxFields.hiddenField("id", t.id.toString)}
       |  ${HtmxFields.hiddenField("company", t.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |  ${HtmxFields.hiddenField("record_modelid", t.modelid.toString)}
       |
       |  $headerSection
       |  $linesBlock
       |  $footTextPrintBlock
       |</form>
       |""".stripMargin