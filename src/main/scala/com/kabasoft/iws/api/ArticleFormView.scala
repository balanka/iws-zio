package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Article, Masterfile, Vat}
import java.math.BigDecimal

object ArticleFormView:

  // Changed 'val' to 'def' to prevent caching
  private def stockColumns = List(
    HtmxSubGrid.Column("id",       I18n.t("id"),     "w-24"),
    HtmxSubGrid.Column("store",    I18n.t("store"),  "w-28"),
    HtmxSubGrid.Column("quantity", I18n.t("quantity"),    "num w-20"),
    HtmxSubGrid.Column("price",    I18n.t("price"),  "num w-24"),
    HtmxSubGrid.Column("charge",   I18n.t("charge"), "w-20"),
  )

  private def stockRows(a: Article): List[HtmxSubGrid.Row] =
    a.stocks.map(s => HtmxSubGrid.Row(
      cells = List(
        s.id,
        s.store,
        s.quantity.toString,
        s.price.toString,
        s.charge)))

  def render(
              a:        Article,
              accounts: List[Account],
              vats:     List[Vat],
              units:    List[Masterfile],
              mode:     String = "view"
            ): String =
    val isCreate  = mode == "create"
    val formClass =
      if mode == "view" then "htmx-form article-form form-readonly"
      else                     "htmx-form article-form"
    val formId = "article-form"

    val stockGrid = HtmxSubGrid.render(
      id       = s"$formId-stocks",
      prefix   = "stocks",
      fkField  = "article",
      fkValue  = a.id,
      columns  = stockColumns,
      rows     = stockRows(a),
      readonly = true)

    // ── Sections ────────────────────────────────────────────────────────

    val summarySection = HtmxCollapsible.section(
      title = I18n.t("summary"),
      id    = s"$formId-sec-summary",
      open  = true,
      content =
        s"""
           |${HtmxFields.textRow(I18n.t("id"),   s"$formId-id",   "id_display", a.id, readonly = !isCreate)}
           |${HtmxFields.textRow(I18n.t("name"), s"$formId-name", "name", a.name)}
           |${HtmxFields.textareaRow(I18n.t("description"), s"$formId-desc", "description", a.description)}
           |${HtmxFields.textRow(I18n.t("parent"), s"$formId-parent", "parent", a.parent)}
           |""".stripMargin)

    val pricingSection = HtmxCollapsible.section(
      title = I18n.t("pricing"),
      id    = s"$formId-sec-pricing",
      content =
        s"""
           |${HtmxFields.moneyRow(I18n.t("sales.price"),    s"$formId-sprice",   "sprice",   a.sprice.toString,   a.currency)}
           |${HtmxFields.moneyRow(I18n.t("purchase.price"), s"$formId-pprice",   "pprice",   a.pprice.toString,   a.currency)}
           |${HtmxFields.moneyRow(I18n.t("average.price"),  s"$formId-avgPrice", "avgPrice", a.avgPrice.toString, a.currency)}
           |${HtmxFields.currencyRow(I18n.t("currency"),    s"$formId-currency", "currency", a.currency)}
           |""".stripMargin)

    val unitsSection = HtmxCollapsible.section(
      title = I18n.t("units"),
      id    = s"$formId-sec-units",
      content =
        s"""
           |${HtmxFields.masterfileRow(I18n.t("quantity.unit"), s"$formId-qtyUnit", "quantityUnit", units, a.quantityUnit)}
           |${HtmxFields.masterfileRow(I18n.t("pack.unit"), s"$formId-qtyUnit", "packUnit", units, a.quantityUnit)}
           |${HtmxFields.checkboxRow(I18n.t("stocked"),   s"$formId-stocked",  "stocked",      a.stocked)}
           |<span></span>
           |""".stripMargin)

    val accountsSection = HtmxCollapsible.section(
      title = I18n.t("accounts"),
      id    = s"$formId-sec-accounts",
      content =
        s"""
           |${HtmxFields.accountRow(I18n.t("stock.account"),   s"$formId-account", "account",        accounts, a.account)}
           |${HtmxFields.accountRow(I18n.t("expense.account"), s"$formId-oaccount","oaccount",       accounts, a.oaccount)}
           |${HtmxFields.accountRow(I18n.t("revenue.account"), s"$formId-revenue", "revenueAccount", accounts, a.revenueAccount)}
           |${HtmxFields.vatRow(I18n.t("vat"),            s"$formId-vatCode", "vatCode",        vats,     a.vatCode)}
           |""".stripMargin)

    val stocksSection = HtmxCollapsible.section(
      title = I18n.t("stocks"),
      id    = s"$formId-sec-stocks",
      content =
        s"""
           |<div class="subgrid-block">
           |  $stockGrid
           |</div>
           |""".stripMargin)

    s"""
       |<form id="$formId" class="$formClass"
       |      hx-put="/html/article"
       |      hx-target="#$formId" hx-swap="outerHTML">
       |
       |  ${HtmxFields.hiddenField("id", a.id)}
       |  ${HtmxFields.hiddenField("modelid", a.modelid.toString)}
       |  ${HtmxFields.hiddenField("company", a.company)}
       |  ${HtmxFields.hiddenField("mode", mode)}
       |
       |  $summarySection
       |  $pricingSection
       |  $unitsSection
       |  $accountsSection
       |  $stocksSection
       |</form>
       |""".stripMargin