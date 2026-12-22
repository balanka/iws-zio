package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Article, Contact, Fmodule, Store, Transaction, Vat, ModelId}
import HtmxFields.{comboRow, fmtDate}

object TransactionFormView:

  private def lineColumns(articles:List[Article], vats:List[Vat], modelid:Int): List[HtmxSubGrid.Column] =
    val isSales = Set(
      ModelId.SALES_ORDER.modelid,
      ModelId.SALES_INVOICE.modelid,
      ModelId.SALES_QUOTATION.modelid,
      ModelId.SALES_CONTRACT.modelid,
      ModelId.BILL_OF_DELIVERY.modelid
    ).contains(modelid)

    val articleOptions: List[(String, String)] = articles.map(a => a.id -> s"${a.id} ${a.name}")

    val articleOptionData: Map[String, Map[String, String]] =
      articles.map { a =>
        val price = if isSales then a.sprice else a.pprice
        a.id -> Map(
          "name"    -> a.name,
          "unit"    -> a.quantityUnit,
          "price"   -> price.toString,
          "vatcode" -> a.vatCode
        )
      }.toMap

    val vatOptionData: Map[String, Map[String, String]] =
      vats.map(v => v.id -> Map("rate" -> v.percent.toString)).toMap

    List(
      HtmxSubGrid.Column("id",          I18n.t("id"),       "w-16", printHidden = true, hidden = true),
      HtmxSubGrid.Column("article",     I18n.t("article"),  "w-40",
        kind       = HtmxSubGrid.CellKind.Select,
        options    = articleOptions,
        optionData = articleOptionData,
        resizable  = true),
      HtmxSubGrid.Column("articleName", I18n.t("articleName"),     "",
        kind     = HtmxSubGrid.CellKind.Text,
        readonly = true,
        hidden   = true),
      HtmxSubGrid.Column("quantity",    I18n.t("quantity"),      "num w-16",
        kind      = HtmxSubGrid.CellKind.Number,
        resizable = true),
      HtmxSubGrid.Column("unit",        I18n.t("unit"),     "w-8",
        kind      = HtmxSubGrid.CellKind.Text,
        readonly  = true,
        resizable = true),
      HtmxSubGrid.Column("price",       I18n.t("price"),    "num w-22",
        kind      = HtmxSubGrid.CellKind.Money,
        resizable = true),
      HtmxSubGrid.Column("amount",      I18n.t("amount"),   "num w-22",
        kind      = HtmxSubGrid.CellKind.Computed,
        expr      = "quantity * price",
        readonly  = true,
        resizable = true),
      HtmxSubGrid.Column("vatCode",     I18n.t("vat"),      "w-20",
        kind       = HtmxSubGrid.CellKind.Select,
        options    = vats.map(v => v.id -> s"${v.id} ${v.name}"),
        optionData = vatOptionData,
        resizable  = true),
      HtmxSubGrid.Column("vat",         I18n.t("vat.amount"),  "num w-20",
        kind      = HtmxSubGrid.CellKind.Computed,
        expr      = "quantity * price * vatRate",
        readonly  = true,
        resizable = true),
      HtmxSubGrid.Column("duedate",      I18n.t("duedate"), "w-22",
        kind      = HtmxSubGrid.CellKind.Date,
        resizable = true, printHidden = true),
      HtmxSubGrid.Column("text",        I18n.t("text"),     "",
        resizable = true)
    )

  private def lineRows(t: Transaction): List[HtmxSubGrid.Row] =
    t.lines.map { l =>
      val amount = l.quantity.multiply(l.price)
      HtmxSubGrid.Row(
        cells = List(
          l.id.toString,
          l.article,
          l.articleName,
          l.quantity.toString,
          l.unit,
          l.price.toString,
          amount.toString,
          l.vatCode,
          l.vat.toString,
          HtmxFields.fmtDate(l.duedate),
          l.text),
        hidden = Map("currency" -> l.currency))
    }

  private def headerTotal(t: Transaction): java.math.BigDecimal =
    t.lines
      .map(l => l.quantity.multiply(l.price).add(l.vat))
      .foldLeft(java.math.BigDecimal.ZERO)(_.add(_))

  private def vatTotal(t: Transaction): java.math.BigDecimal =
    t.lines
      .map(_.vat)
      .foldLeft(java.math.BigDecimal.ZERO)(_.add(_))

  def render(
              t:                  Transaction,
              fmodules:           List[Fmodule],
              stores:             List[Store],
              accounts:           List[Account],
              articles:           List[Article],
              vats:               List[Vat],
              contacts:           List[Contact],
              copyFromCandidates: List[Transaction] = Nil,
              mode:               String = "view",
              title:              String = "Header"
            ): String =
    val isCreate = mode == "create"
    val formId   = "transaction-form"
    val formClass =
      if t.posted then "htmx-form transaction-form form-readonly"
      else             "htmx-form transaction-form"

    val currencyCode =
      t.lines.headOption.map(_.currency).filter(_.nonEmpty).getOrElse("EUR")
    val currencySymbol = MoneyFmt.symbol(currencyCode)

    val vatSum = vatTotal(t)
    val total  = headerTotal(t)
    
    val vatSumCell =
      s"""<span class="subgrid-foot-daisy-label">${I18n.t("vat.amount")} </span>""" +
        s"""<span class="calc-vat-total num">${vatSum.toString}</span>""" +
        s"""<span class="currency-suffix">${Html.esc(currencySymbol)}</span>"""

    val totalCell =
      s"""<span class="subgrid-foot-daisy-label">${I18n.t("total")}</span>""" +
        s"""<span class="calc-total num">${total.toString}</span>""" +
        s"""<span class="currency-suffix">${Html.esc(currencySymbol)}</span>"""
    
    val footers = List(
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell print-hide"), // id
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // article
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // articleName
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // quantity
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // unit
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // price
      HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // amount
     // HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell"), // vatCode
      HtmxSubGrid.FooterCell(2, vatSumCell, "num subgrid-sum-cell"), // vat
      HtmxSubGrid.FooterCell(2, totalCell, "num subgrid-sum-cell"),
     // HtmxSubGrid.FooterCell(1, "", "subgrid-sum-cell print-hide"), // duedate
      //HtmxSubGrid.FooterCell(1, totalCell, "num subgrid-sum-cell") // text
    )

    val lineGrid = HtmxSubGrid.render(
      id             = s"$formId-lines",
      prefix         = "lines",
      fkField        = "transid",
      fkValue        = t.id.toString,
      columns        = lineColumns(articles, vats, t.modelid),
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
          hxGet     = "/html/transaction/copy-from",
          hxTarget  = "#$formId",
          hxInclude = s"#$formId [name='record_modelid'], #$formId [name='company']",
          hxTrigger = "change",
          hxSwap     = "outerHTML",
          width     = "280px",
          height      = "16px",
          fontSize  = "11px",
          dropdownZ = "9000",
          disabled   = t.posted,
          extraClass = "daisy-select compact-select filter-select",
        )

    // ── Initial title: company/fmodule.name ───────────────────────────
    val initialTitle =
      fmodules.find(_.id == t.modelid) match
        case Some(f) => s"${t.company}/${f.id} ${f.name}"
        case None    => title

    // ── Header section ─────────────────────────────────────────────────
    val fmoduleOptions: List[(String, String)] = fmodules.map(f => f.id.toString -> s"${f.id} ${f.name}")
    val storeOptions = HtmxFields.withCurrentOption(stores.map(s => s.id -> s"${s.id} ${s.name}"), t.store)
    val accountOptions = HtmxFields.withCurrentOption(accounts.map(a => a.id -> s"${a.id} ${a.name}"), t.account)
    val contactOptions = HtmxFields.withCurrentOption(contacts.map(c => c.id -> s"${c.id} ${c.name}"), t.contact)
    val headerSection = HtmxCollapsible.section(
      title   = initialTitle,
      titleId = "transaction-title",
      id      = s"$formId-sec-header",
      open    = true,
      content =
        s"""
           |${HtmxFields.numberRowA(I18n.t("id"),  s"$formId-id",  "id_display", t.id.toString, width ="30%", readonly = !isCreate)}
           |${HtmxFields.comboBoxRow(
             labelKey = "transaction",
             id = s"$formId-fmodule",
             name = "modelid",
             options = fmoduleOptions,
             value = t.modelid.toString,
             hxGet = "/html/transaction-list",
             hxTarget = "#transaction-list-placeholder",
             hxInclude = s"#$formId [name='company']",
             hxTrigger = "change",
             width = "280px",
             height = "16px",
             fontSize = "11px",
             dropdownZ = "9000",
             disabled   = t.posted,
             extraClass = "daisy-select compact-select filter-select"
              )}
           |${HtmxFields.numberRowA(I18n.t("oid"),  s"$formId-oid",  I18n.t("oid"), t.oid.toString, width ="30%", readonly = !isCreate)}
           |$copyFromCell
           |${HtmxFields.comboBoxRow(
             labelKey = "store",
             id = s"$formId-store",
             name = "store",
             options = storeOptions,
             value = t.store,
             width = "280px",
             height = "16px",
             fontSize = "11px",
             dropdownZ = "9000",
             disabled   = t.posted
              )}
           |${HtmxFields.numberRowA(I18n.t("period"),  s"$formId-id",  "Period", t.period.toString,  width ="20%", readonly= !isCreate)}
           |${HtmxFields.comboBoxRow(
             labelKey = "account",
             id = s"$formId-account",
             name = "account",
             options = accountOptions,
             value = t.account,
             width = "280px",
             height = "16px",
             fontSize = "11px",
             dropdownZ = "9000",
             disabled   = t.posted
              )}
           |
           |<label class="label" for="$formId-td">${I18n.t("transdate")}</label>
           |<span class="date-cell">
           |  <input id="$formId-td" name="transdate" type="date" class="daisy-input"
           |  style="box-sizing: border-box; width ="20%"; text-align: right;" value="${fmtDate(t.transdate)}" />
           |</span>
           |
           |${HtmxFields.comboBoxRow(
            labelKey = "contact",
            id = s"$formId-contact",
            name = "contact",
            options = contactOptions,
            value = t.contact,
            width     = "280px",
            height    = "16px",
            fontSize  = "11px",
            dropdownZ = "9000",
            disabled   = t.posted
          )}

           |${HtmxFields.checkboxRow(I18n.t("posted"), s"$formId-posted", I18n.t("posted"), t.posted)}
           |<label class="label print-foot-daisy-label" for="$formId-text">${I18n.t("text")}</label>
           |<textarea id="$formId-text" name="text" class="daisy-textarea span-value"
           | style="max-width: 640px; width: 100%; box-sizing: border-box;">${Html.esc(t.text)}</textarea>
           |
           |<label class="label print-foot-daisy-label" for="$formId-foot">${I18n.t("foot.text")}</label>
           |<textarea id="$formId-foot" name="footText" class="daisy-textarea span-value print-foot-daisy-label"
           | style="max-width: 640px; width: 100%; height:30; box-sizing: border-box;">${Html.esc(t.footText)}</textarea>
           |""".stripMargin)
    val linesBlock =
      s"""
         |<div class="subgrid-block">
         |  $lineGrid
         |</div>
         |""".stripMargin

    val footTextPrintBlock =
      s"""
         |<div class="print-foot-grid">
         |<textarea id="$formId-text" name="text" class="daisy-textarea span-value"
         | style="max-width: 640px; width: 100%; box-sizing: border-box;">${Html.esc(t.footText)}</textarea>
         |</div>
         |""".stripMargin

    // ── Title update on fmodule change ────────────────────────────────
    val titleUpdate = HtmxTitleUpdates.fmoduleTitleUpdate(
      formId  = formId,
      titleId = "transaction-title",
      cardId  = "transaction-card-title",
      company = t.company
    )

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/transaction"
       |      hx-target="#$formId" hx-swap="outerHTML"
       |      hx-on:change="$titleUpdate"
       |      hx-on::after-request="if(event.detail.requestConfig.verb === 'put' && event.detail.successful){ var c=document.getElementById('$formId-fmodule'); if(c) htmx.trigger(c,'change'); }">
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