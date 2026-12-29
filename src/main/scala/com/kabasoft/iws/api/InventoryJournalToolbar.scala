package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Article, Store}

object InventoryJournalToolbar:

  def render(
              formId:     String,
              baseUrl:    String,       // "/html/ijournal-list"
              target:     String,       // "#ijournal-list-placeholder"
              company:    String,
              storeId:    String,
              artId:      String,
              fromPeriod: Int,
              toPeriod:   Int,
              stores:     List[Store],
              articles:   List[Article]
            ): String =
    val storeOpts: List[(String, String)] =
      if stores.nonEmpty then stores.map(s => s.id -> s"${s.id} ${s.name}")
      else if storeId.nonEmpty then List(storeId -> storeId)
      else List("" -> I18n.t("ijournal.all.stores"))

    val articleOpts: List[(String, String)] =
      if articles.nonEmpty then articles.map(a => a.id -> s"${a.id} ${a.name}")
      else if artId.nonEmpty then List(artId -> artId)
      else List("" -> I18n.t("ijournal.all.articles"))

    s"""
       |<form id="$formId" class="htmx-form journal-query-bar"
       |      style="display:flex; align-items:center; gap:12px;
       |             padding:6px 8px; background:#f4f6fd;
       |             border-bottom:1px solid #dde3f0; width:100%; box-sizing:border-box;"
       |      onsubmit="return false;">
       |
       |  ${
      HtmxFields.comboBoxRow(
        labelKey    = "store",
        id          = s"$formId-qstore",
        name        = "qstore",
        options     = storeOpts,
        value       = storeId,
        emptyLabel  = I18n.t("ijournal.all.stores"),
        placeholder = Some(I18n.t("ijournal.all.stores")),
        width       = "220px",
        height      = "20px",
        fontSize    = "11px"
      )
    }
       |
       |  ${
      HtmxFields.comboBoxRow(
        labelKey    = "article",
        id          = s"$formId-qarticle",
        name        = "qarticle",
        options     = articleOpts,
        value       = artId,
        emptyLabel  = I18n.t("ijournal.all.articles"),
        placeholder = Some(I18n.t("ijournal.all.articles")),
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
       |        hx-get="/html/ijournal-list/${company}"
       |        hx-include="#$formId"
       |        hx-target="#ijournal-list-placeholder"
       |        hx-swap="innerHTML">${I18n.t("fetch")}</button>
       |</form>
       |""".stripMargin