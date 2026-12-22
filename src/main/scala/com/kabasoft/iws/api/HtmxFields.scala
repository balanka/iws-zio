package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, Contact, Masterfile, Vat}
import Html.esc

/**
 * Reusable field renderers for the forms.
 * Every dropdown option list starts with a "— none —" entry.
 */
object HtmxFields:

  // ── Low-level: option list ─────────────────────────────────────────────

  private def options[A](
                          items:    List[A],
                          selected: String,
                          value:    A => String,
                          label:    A => String
                        ): String =
    val noneSel = if selected == "-1" || selected.isEmpty then " selected" else ""
    val none    = s"""<option value="-1"$noneSel>— none —</option>"""
    val rest = items.map { it =>
      val sel = if value(it) == selected then " selected" else ""
      s"""<option value="${esc(value(it))}"$sel>${esc(label(it))}</option>"""
    }.mkString
    none + rest

  def withCurrentOption(options: List[(String, String)], current: String): List[(String, String)] =
    if current.isEmpty || options.exists(_._1 == current) then options else (current -> current) :: options

  // ── Accounts ───────────────────────────────────────────────────────────

  def accountOptions(accounts: List[Account], selected: String): String =
    options(accounts, selected, _.id, a => s"${a.id} ${a.name}")

  /**
   * Generic combobox with:
   *   - label + <select>, wrapped in a single <div class="combo-cell">
   *     so Tom Select's injected <div class="ts-wrapper"> does not become
   *     an extra grid child and shift the grid alignment
   *   - optional Tom Select class (`compact-select` by default)
   *   - hx-get/hx-target/hx-swap/hx-include/hx-trigger
   *   - configurable id, name, value, options, width
   *
   * Uses `I18n.t` for the label, so pass a key.
   */
  def comboBoxRow(
                   labelKey:     String,
                   id:           String,
                   name:         String,
                   options:      List[(String, String)],
                   value:        String,
                   hxGet:        String         = "",
                   hxTarget:     String         = "",
                   hxSwap:       String         = "innerHTML",
                   hxInclude:    String         = "closest form",
                   hxTrigger:    String         = "change",
                   width:        String         = "360px",
                   height:       String         = "28px",
                   fontSize:     String         = "13px",
                   placeholder:  Option[String] = None,
                   extraClass:   String         = "daisy-select compact-select",
                   emptyOption:  Boolean        = true,
                   emptyLabel:   String         = "",
                   dropdownZ:    String         = "9000",
                   disabled:     Boolean        = false
                 ): String =
    val zStyle = if dropdownZ.nonEmpty then s" --ts-dropdown-z: $dropdownZ;" else ""
    val dis = if disabled then " disabled" else ""

    // Tom Select's visible control height is `--ts-control-height` (CSS var) —
    // the inline `height` on the hidden <select> is ignored by Tom Select.
    // Derive the CSS vars from `height` so the control matches the requested size:
    //   --ts-control-height   = height
    //   --ts-item-line-height = height − 2px  (inner text/input line)
    val heightPx: Int =
      if height.endsWith("px") then height.stripSuffix("px").toIntOption.getOrElse(28)
      else 28
    val itemLineH: String = s"${math.max(10, heightPx - 2)}px"
    val controlH:  String = height

    // The CSS vars go on .combo-cell so they inherit into the .ts-wrapper
    // (Tom Select's wrapper is a sibling of the hidden <select>, so inline
    //  style on the <select> does NOT cascade into the wrapper).
    val cellStyle: String =
      s"--ts-control-height: $controlH; --ts-item-line-height: $itemLineH;$zStyle"

    val optsHtml =
      (if emptyOption then
        s"""<option value="">${Html.esc(if emptyLabel.nonEmpty then emptyLabel else I18n.t("select"))}</option>"""
      else "") +
        options.map { case (v, l) =>
          val sel = if v == value then " selected" else ""
          s"""<option value="${Html.esc(v)}"$sel>${Html.esc(l)}</option>"""
        }.mkString

    val phAttr = placeholder.map(p => s""" data-placeholder="${Html.esc(p)}"""").getOrElse("")

    // Hide the original <select> when Tom Select will wrap it (compact-select).
    // Server-side hide → the native select never appears next to the Tom Select
    // control, regardless of whether the `tomselected` class / `display:none` JS
    // succeeded.
    val hideOriginal: String =
      if extraClass.contains("compact-select") then " display: none !important;"
      else ""

    // Only emit hx-* attributes when they were supplied
    val hxAttrs =
      (if hxGet.nonEmpty    then s""" hx-get="${Html.esc(hxGet)}""""         else "") +
        (if hxTarget.nonEmpty then s""" hx-target="${Html.esc(hxTarget)}""""   else "") +
        (if hxGet.nonEmpty || hxTarget.nonEmpty then
          s""" hx-swap="${Html.esc(hxSwap)}" hx-include="${Html.esc(hxInclude)}" hx-trigger="${Html.esc(hxTrigger)}""""
        else "")

    s"""
       |<label for="$id"
       |       style="font-size: 13px; color: #4a4a4a; margin: 0; white-space: nowrap;">
       |  ${Html.esc(I18n.t(labelKey))}
       |</label>
       |<div class="combo-cell" style="$cellStyle">
       |  <select id="$id" name="${Html.esc(name)}" $dis class="$extraClass"
       |          $phAttr
       |          style="width: $width; max-width: $width; height: $height;
       |                 font-size: $fontSize; padding: 0 6px; box-sizing: border-box;$hideOriginal"$hxAttrs>
       |    $optsHtml
       |  </select>
       |</div>
       |""".stripMargin

  def accountSelect(
                     id:       String,
                     name:     String,
                     accounts: List[Account],
                     selected: String,
                     disabled: Boolean = false
                   ): String =
    val dis = if disabled then " disabled" else ""
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"$dis>
       |  ${accountOptions(accounts, selected)}
       |</select>""".stripMargin

  def accountRow(
                  labelTitle: String,
                  id:         String,
                  name:       String,
                  accounts:   List[Account],
                  selected:   String,
                  disabled:   Boolean = false
                ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"${if disabled then " disabled" else ""}>
       |  ${accountOptions(accounts, selected)}
       |</select>""".stripMargin

  // ── VAT ────────────────────────────────────────────────────────────────

  def vatOptions(vats: List[Vat], selected: String): String =
    options(vats, selected, _.id, v => s"${v.id} ${v.name}")

  def vatSelect(
                 id:       String,
                 name:     String,
                 vats:     List[Vat],
                 selected: String,
                 disabled: Boolean = false
               ): String =
    val dis = if disabled then " disabled" else ""
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"$dis>
       |  ${vatOptions(vats, selected)}
       |</select>""".stripMargin

  def vatRow(
              labelTitle: String,
              id:         String,
              name:       String,
              vats:       List[Vat],
              selected:   String,
              disabled:   Boolean = false
            ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"${if disabled then " disabled" else ""}>
       |  ${vatOptions(vats, selected)}
       |</select>""".stripMargin

  def hiddenField(name: String, value: String): String =
    s"""<input type="hidden" name="$name" value="${esc(value)}" />"""

  // ── Contacts ───────────────────────────────────────────────────────────

  def contactOptions(contacts: List[Contact], selected: String): String =
    options(contacts, selected, _.id, c => s"${c.id} ${c.name}")

  def contactSelect(
                     id:       String,
                     name:     String,
                     contacts: List[Contact],
                     selected: String,
                     disabled: Boolean = false
                   ): String =
    val dis = if disabled then " disabled" else ""
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"$dis>
       |  ${contactOptions(contacts, selected)}
       |</select>""".stripMargin

  def contactRow(
                  labelTitle: String,
                  id:         String,
                  name:       String,
                  contacts:   List[Contact],
                  selected:   String,
                  disabled:   Boolean = false
                ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"${if disabled then " disabled" else ""}>
       |  ${contactOptions(contacts, selected)}
       |</select>""".stripMargin

  // ── Currency ───────────────────────────────────────────────────────────

  private val commonCurrencies: List[String] =
    List("EUR", "USD", "GBP", "CHF", "GNF", "XOF", "XAF", "MAD", "DZD", "TND", "CAD", "JPY")

  def currencyOptions(selected: String): String =
    if selected.isEmpty then ""
    else
      val hasSel = commonCurrencies.contains(selected)
      val head =
        if hasSel then ""
        else s"""<option value="${esc(selected)}" selected>${esc(selected)}</option>"""
      val rest = commonCurrencies.map { c =>
        val sel = if c == selected then " selected" else ""
        s"""<option value="$c"$sel>$c</option>"""
      }.mkString
      head + rest

  def currencySelect(
                      id:       String,
                      name:     String,
                      selected: String,
                      disabled: Boolean = false
                    ): String =
    val dis = if disabled then " disabled" else ""
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"$dis>
       |  ${currencyOptions(selected)}
       |</select>""".stripMargin

  def currencyRow(
                   labelTitle: String,
                   id:         String,
                   name:       String,
                   selected:   String,
                   disabled:   Boolean = false
                 ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"${if disabled then " disabled" else ""}>
       |  ${currencyOptions(selected)}
       |</select>""".stripMargin

  // ── Money input with currency suffix ───────────────────────────────────

  def moneyInput(
                  id:       String,
                  name:     String,
                  value:    String,
                  currency: String
                ): String =
    val sym = Format.symbol(currency)
    s"""<div class="daisy-input-money">
       |  <input id="$id" class="daisy-input daisy-input-xs num" name="$name"
       |         type="number" step="0.01" value="$value" />
       |  <span class="currency-suffix">${esc(sym)}</span>
       |</div>""".stripMargin

  def moneyRow(
                labelTitle: String,
                id:         String,
                name:       String,
                value:      String,
                currency:   String
              ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |${moneyInput(id, name, value, currency)}""".stripMargin

  def numberRow(
                 labelTitle: String,
                 id: String,
                 name: String,
                 value: String
               ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<input id="$id" class="daisy-input daisy-input-accent num" name="$name"
       |       type="number" step="0.01" value="$value" />""".stripMargin

  def numberRowA(
                  labelTitle: String,
                  id: String,
                  name: String,
                  value: String,
                  width: String = "100%",
                  height: String = "20px",
                  fontSize:String ="11px",
                  readonly: Boolean = false
                ): String =
    val ro = if readonly then " readonly" else ""
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<input id="$id" class="daisy-input daisy-input-accent num" name="$name"
       |       type="number" step="0.01"  style="width: $width; box-sizing: border-box;  height:$height;
       |        font-size:$fontSize;, text-align: right;"
       |       value="$value"$ro />""".stripMargin

  // ── Text / textarea / checkbox ─────────────────────────────────────────

  def textInput(
                 id:       String,
                 name:     String,
                 value:    String,
                 readonly: Boolean = false
               ): String =
    val ro = if readonly then " readonly" else ""
    s"""<input id="$id" class="daisy-input daisy-input-xs w-full" name="$name" value="${esc(value)}"$ro />"""

  def textRow(
               labelTitle: String,
               id:         String,
               name:       String,
               value:      String,
               readonly:   Boolean = false
             ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |${textInput(id, name, value, readonly)}""".stripMargin

  def textRowA(
                labelTitle: String,
                id: String,
                name: String,
                value: String,
                readonly: Boolean = false
              ): String =
    val ro = if readonly then " readonly" else ""
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       | <input id="$id-td" name=$name type="number" readonly class="daisy-input"
       |      style="width: 100%; box-sizing: border-box;  text-align: right;"
       |      value="${esc(value)}"$ro />"""

  def dateRow(
               label: String,
               id: String,
               name: String,
               value: String,
               readonly: Boolean = false
             ): String =
    val ro = if readonly then " readonly" else ""
    s"""<label class="daisy-label" for="${Html.esc(id)}">${Html.esc(label)}</label>
       |<input id="${Html.esc(id)}" name="${Html.esc(name)}"
       |       type="date" class="daisy-input"
       |       value="${Html.esc(value)}"$ro />""".stripMargin

  def textarea(
                id:    String,
                name:  String,
                value: String
              ): String =
    s"""<textarea id="$id" class="daisy-textarea daisy-textarea-xs w-full" name="$name">${esc(value)}</textarea>"""

  def textareaRow(
                   labelTitle: String,
                   id:         String,
                   name:       String,
                   value:      String
                 ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |${textarea(id, name, value)}""".stripMargin

  def checkbox(
                id:      String,
                name:    String,
                checked: Boolean
              ): String =
    val ck = if checked then " checked" else ""
    s"""<input id="$id" type="checkbox" class="daisy-checkbox checkbox-xs" name="$name"$ck />"""

  def checkboxRow(
                   labelTitle: String,
                   id:         String,
                   name:       String,
                   checked:    Boolean
                 ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |${checkbox(id, name, checked)}""".stripMargin

  // ── Button ─────────────────────────────────────────────────────────────

  def saveRow: String =
    s"""<span></span>
       |<button type="submit" class="daisy-btn btn-primary daisy-btn-xs justify-self-start">Save</button>
       |<span></span>
       |<span></span>""".stripMargin

  def masterfileOptions(items: List[Masterfile], selected: String): String =
    options(items, selected, _.id, m => s"${m.id} ${m.name}")

  def masterfileSelect(
                        id: String,
                        name: String,
                        items: List[Masterfile],
                        selected: String,
                        disabled: Boolean = false
                      ): String =
    val dis = if disabled then " disabled" else ""
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"$dis>
       |  ${masterfileOptions(items, selected)}
       |</select>""".stripMargin

  def masterfileRow(
                     labelTitle: String,
                     id: String,
                     name: String,
                     items: List[Masterfile],
                     selected: String,
                     disabled: Boolean = false
                   ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name"${if disabled then " disabled" else ""}>
       |  ${masterfileOptions(items, selected)}
       |</select>""".stripMargin

  def choiceOptions(choices: List[(String, String)], selected: String): String =
    choices.map { case (value, label) =>
      val sel = if value == selected then " selected" else ""
      s"""<option value="${esc(value)}"$sel>${esc(label)}</option>"""
    }.mkString

  def choiceSelect(
                    id: String,
                    name: String,
                    choices: List[(String, String)],
                    selected: String
                  ): String =
    s"""<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name">
       |  ${choiceOptions(choices, selected)}
       |</select>""".stripMargin

  def choiceRow(
                 labelTitle: String,
                 id: String,
                 name: String,
                 choices: List[(String, String)],
                 selected: String
               ): String =
    s"""<label class="daisy-label" for="$id">${esc(labelTitle)}</label>
       |<select id="$id" class="daisy-select daisy-select-xs w-full" name="$name">
       |  ${choiceOptions(choices, selected)}
       |</select>""".stripMargin

  /** The permission right codes used across the app. */
  val permissionRights: List[(String, String)] = List(
    ("", "— none —"),
    ("r", "r — read"),
    ("w", "w — write"),
    ("p", "p — print"),
    ("t", "t — transmit"),
    ("+", "+ — add"),
    ("-", "- — delete")
  )

  // ── Date helper ────────────────────────────────────────────────────────

  private val isoDateFmt =
    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")

  def fmtDate(i: java.time.Instant): String =
    if i == null then ""
    else isoDateFmt.format(i.atZone(java.time.ZoneId.systemDefault()))

  // ── Generic combobox (legacy style — kept for existing callers) ────────

  def comboRow(
                label: String,
                id: String,
                name: String,
                options: List[(String, String)],
                value: String,
                hxGet: String = "",
                hxTarget: String = "",
                hxInclude: String = "",
                hxTrigger: String = "change",
                hxSwap: String = "innerHTML",
                extraClass: String = "",
                disabled: Boolean = false
              ): String =
    val opts = options.map { case (v, lbl) =>
      val sel = if v == value then " selected" else ""
      s"""<option value="${Html.esc(v)}"$sel  style="width: 100%;">${Html.esc(lbl)}</option>"""
    }.mkString

    val htmxAttrs =
      val parts = List(
        if hxGet.nonEmpty then s"""hx-get="${Html.esc(hxGet)}"""" else "",
        if hxTarget.nonEmpty then s"""hx-target="${Html.esc(hxTarget)}"""" else "",
        if hxInclude.nonEmpty then s"""hx-include="${Html.esc(hxInclude)}"""" else "",
        if hxGet.nonEmpty then s"""hx-trigger="${Html.esc(hxTrigger)}"""" else "",
        if hxGet.nonEmpty then s"""hx-swap="${Html.esc(hxSwap)}"""" else ""
      ).filter(_.nonEmpty)
      if parts.isEmpty then "" else " " + parts.mkString(" ")

    val cls = List("select", extraClass).filter(_.nonEmpty).mkString(" ")
    val dis = if disabled then " disabled" else ""

    s"""<label class="daisy-label" for="${Html.esc(id)}">${Html.esc(label)}</label>
       |<select id="${Html.esc(id)}" name="${Html.esc(name)}" class="${Html.esc(cls)}"$htmxAttrs$dis>
       |  $opts
       |</select>""".stripMargin

  // ── Toolbar button ─────────────────────────────────────────────────────

  def toolbarButton(
                     tooltip:  String,
                     action:   String,
                     iconHtml: String,
                     disabled: Boolean = false
                   ): String =
    s"""<span class="toolbar-btn-wrap" title="${esc(tooltip)}">
       |  <button type="button" class="toolbar-btn${if disabled then " disabled" else ""}"
       |          $action ${if disabled then "disabled" else ""}>
       |    $iconHtml
       |  </button>
       |</span>
       |""".stripMargin