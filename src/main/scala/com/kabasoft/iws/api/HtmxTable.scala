package com.kabasoft.iws.api

import Html.esc

object HtmxTable:

  enum FilterKind:
    case None, Text, Number, Date, Select

  enum ColumnKind:
    case Text, Bool

  case class Column(
                     key: String,
                     label: String,
                     width: Option[String] = None,
                     filter: FilterKind = FilterKind.None,
                     filterOptions: List[(String, String)] = Nil,
                     kind: ColumnKind = ColumnKind.Text,
                     resizable: Boolean = false,
                     cssClass: String = "",
                     hidden: Boolean = false
                   )
  case class Page[A](
                      rows:     List[A],
                      page:     Int,
                      pageSize: Int,
                      total:    Long,
                      sort:     List[(String, String)] = Page.defaultSort
                    ):
    def totalPages: Int = math.max(1, ((total + pageSize - 1) / pageSize).toInt)
    def encodedSort: String = sort.map((k, d) => s"$k:$d").mkString(",")

  object Page:
    val defaultSort: List[(String, String)] = List(("id", "asc"))

    def parseSort(raw: String): List[(String, String)] =
      raw.split(",").toList.filter(_.nonEmpty).flatMap { part =>
        val i = part.indexOf(':')
        if i < 0 then Some(part.trim -> "asc")
        else
          val k = part.substring(0, i).trim
          val d = part.substring(i + 1).trim
          if k.isEmpty then None
          else Some(k -> (if d == "desc" then "desc" else "asc"))
      }

  enum RowMode:
    case Navigate
    case Fetch(target: String)

  val pageSizes: List[Int] = List(10, 20, 40, 80, 120)

  private val carryAll: String =
    "closest .htmx-daisy-table-wrapper, " +
      "[name='modelid'], [name='company'], [name='qaccount'], [name='qfromPeriod'], [name='qtoPeriod']"

//  private val carryAll: String =
//    "closest .htmx-daisy-table-wrapper, [name='modelid'], [name='company']"

  private val carryExceptSize: String = carryAll

  private def keyFragment(path: String): String =
    path.replaceAll("[^a-zA-Z0-9]", "-")

  // ── main render ────────────────────────────────────────────────────────

  def render[A](
                 path:         String,
                 columns:      List[Column],
                 p:            Page[A],
                 rowCells:     A => List[String],
                 detailUrl:    A => String,
                 cellClasses:  A => List[String] = (_: A) => Nil,
                 query:        String = "",
                 rowMode:      RowMode = RowMode.Navigate,
                 maxHeight:    String = "calc(100vh - 500px)",
                 filterValues: Map[String, String] = Map.empty,
                 selectable:   Boolean = true,
                 rowId:        A => String = null,
                 selectionKey: String = ""
               ): String =
    val hasFilters   = columns.exists(_.filter != FilterKind.None)
    val hasResizable = columns.exists(_.resizable)

    val rowIdFn: A => String =
      if rowId == null then (_: A) => "" else rowId
    val effSelectionKey: String =
      if selectionKey.isEmpty then path else selectionKey

    val frag     = keyFragment(path)
    val searchId = s"table-search-$frag"
    val syncSel  = s"closest .htmx-daisy-table-wrapper"
    val popoverId = s"col-popover-$frag"

    // Build the column toggles
    val columnToggles = columns.map { c =>
      val isChecked = if (c.hidden) "" else "checked"
      val js = s"document.querySelectorAll('[data-col-key=&quot;${c.key}&quot;]').forEach(el => el.style.display = this.checked ? '' : 'none')"
      s"""<li style="padding: 4px 8px;"><label style="display: flex; align-items: center; gap: 8px; cursor: pointer; white-space: nowrap;">
         |  <input type="checkbox" $isChecked onchange="$js" style="cursor: pointer;" />
         |  <span>${esc(c.label)}</span>
         |</label></li>""".stripMargin
    }.mkString

    // Gear icon in its own header column
    val settingsHeader =
      s"""<th class="th-settings" style="width: 40px; text-align: center; vertical-align: middle; padding: 0;">
         |  <button type="button" popovertarget="$popoverId" style="cursor: pointer; font-size: 1.1rem; padding: 4px;
         |  background: none; border: none; color: inherit;" title="Show/Hide Columns">⚙️</button>
         |</th>""".stripMargin

    val selectAllHeader =
      if selectable then
        """<th class="th-select" style="width:32px">
          |  <input type="checkbox" class="row-select-all"
          |         title="Select all on this page" />
          |</th>""".stripMargin
      else ""

    // Add an empty <th> at the end to match the settings column
    val filterRow =
      if hasFilters then
        val selectEmpty = if selectable then "<th></th>" else ""
        s"""<tr class="daisy-table-filter-row">$selectEmpty${columns.map(c => filterCell(path, c, filterValues)).mkString}<th></th></tr>"""
      else ""

    val tableCls =
      if hasResizable then "daisy-table daisy-table-zebra htmx-table-fixed"
      else "daisy-table daisy-table-zebra"

    val headerCells =
      selectAllHeader + columns.map(c => headerCell(path, c, p)).mkString + settingsHeader

    val bodyRows =
      p.rows
        .map(r =>
          row(r, columns, rowCells, cellClasses, detailUrl, rowMode,
            selectable, rowIdFn))
        .mkString

    s"""
       |<div class="htmx-daisy-table-wrapper" data-table-key="$path"
       |     data-selection-key="${esc(effSelectionKey)}">
       |  <div class="daisy-table-toolbar" style="display: flex; justify-content: space-between; align-items: center; width: 100%; margin-bottom: 0.5rem;">
       |    <div style="display: flex; align-items: center; gap: 1rem;">
       |      <input type="hidden" name="sort" value="${esc(p.encodedSort)}" />
       |      <div id="daisy-table-search-wrapper" class="daisy-table-search-wrapper hidden">
       |        <input type="search"
       |          id="$searchId"
       |          class="daisy-input input-xs daisy-input-bordered w-full max-w-xs"
       |          name="q"
       |          value="${esc(query)}"
       |          placeholder="Search…"
       |          hx-get="$path"
       |          hx-trigger="input changed delay:300ms, search"
       |          hx-target="closest .htmx-daisy-table-wrapper"
       |          hx-swap="outerHTML"
       |          hx-sync="$syncSel:replace"
       |          hx-include="$carryAll" />
       |      </div>
       |    </div>
       |  </div>
       |
       |  <div class="daisy-table-scroll" style="max-height: $maxHeight; overflow-y: auto;">
       |    <table class="$tableCls" data-table-key="$path"
       |           data-selection-key="${esc(effSelectionKey)}">
       |      <thead>
       |        <tr>$headerCells</tr>
       |        $filterRow
       |      </thead>
       |      <tbody>
       |        $bodyRows
       |      </tbody>
       |    </table>
       |  </div>
       |
       |  <!-- Native HTML Popover (Rendered outside the scroll container to avoid clipping) c7e6ac #E7F9FE -->
       |  <div id="$popoverId" popover style="position: fixed; inset: 0; width: 250px; height: max-content;
       |    margin: auto; padding: 16px; border: 1px solid #ccc; border-radius: 8px;
       |    box-shadow: 0 10px 25px rgba(0,0,0,0.2); background:#8FE3FA ; color: black; z-index: 9999;">
       |    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;
       |    border-bottom: 1px solid #eee; padding-bottom: 8px;">
       |      <h4 style="font-weight: bold; margin: 0;">Columns</h4>
       |      <button type="button" popovertarget="$popoverId" popovertargetaction="hide" style="cursor: pointer;
       |      background: none; border: none; font-size: 1.0rem;">✕</button>
       |    </div>
       |    <ul style="list-style: none; padding: 0; margin: 0;">$columnToggles</ul>
       |  </div>
       |
       |  ${pager(path, p)}
       |</div>
       |""".stripMargin

  // ── filter row cell ────────────────────────────────────────────────────

  private def filterCell(path: String, c: Column, values: Map[String, String]): String =
    val cur   = values.getOrElse(c.key, "")

    val displayStyle = if (c.hidden) "display: none;" else ""
    val widthStyle = c.width.map(w => s"width:$w;").getOrElse("")
    val style = s"""style="$widthStyle $displayStyle""""

    val fid   = s"filter-${keyFragment(path)}-${c.key}"

    val common =
      s"""data-filter-input
         |id="$fid"
         |name="${esc(c.key)}"
         |hx-get="$path"
         |hx-target="closest .htmx-daisy-table-wrapper"
         |hx-swap="outerHTML"
         |hx-sync="closest .htmx-daisy-table-wrapper:replace"
         |hx-include="$carryAll"
         |""".stripMargin

    val inner =
      c.filter match
        case FilterKind.None => ""

        case FilterKind.Text =>
          s"""<input type="search"
             |       class="daisy-input daisy-input-xs daisy-table-filter-input"
             |       $common
             |       value="${esc(cur)}"
             |       placeholder="…"
             |       hx-trigger="input changed delay:400ms, search" />""".stripMargin

        case FilterKind.Number =>
          s"""<input type="number"
             |       class="daisy-input daisy-input-xs daisy-table-filter-input num"
             |       $common
             |       value="${esc(cur)}"
             |       placeholder="…"
             |       hx-trigger="input changed delay:500ms, change, search" />""".stripMargin

        case FilterKind.Date =>
          s"""<input type="date"
             |       class="daisy-input daisy-input-xs daisy-table-filter-input"
             |       $common
             |       value="${esc(cur)}"
             |       hx-trigger="change" />""".stripMargin

        case FilterKind.Select =>
          val opts = (("" -> "Any") :: c.filterOptions).map { case (v, l) =>
            val sel = if v == cur then " selected" else ""
            s"""<option value="${esc(v)}"$sel>${esc(l)}</option>"""
          }.mkString
          s"""<select class="daisy-select daisy-select-xs daisy-table-filter-input"
             |        $common
             |        hx-trigger="change">
             |  $opts
             |</select>""".stripMargin

    s"""<th class="daisy-table-filter-cell" data-col-key="${esc(c.key)}" $style>$inner</th>"""

  // ── header cell ────────────────────────────────────────────────────────

  private def sizeOption(size: Int, current: Int): String =
    val sel = if size == current then " selected" else ""
    s"""<option value="$size"$sel>$size</option>"""

  private def headerCell[A](path: String, c: Column, p: Page[A]): String =
    val sortIdx = p.sort.indexWhere(_._1 == c.key)
    val arrow =
      if sortIdx < 0 then ""
      else
        val (_, dir) = p.sort(sortIdx)
        val glyph = if dir == "asc" then "▲" else "▼"
        if p.sort.length == 1 then s" $glyph"
        else s" ${sortIdx + 1}$glyph"

    val displayStyle = if (c.hidden) "display: none;" else ""
    val widthStyle = c.width.map(w => s"width:$w;").getOrElse("")
    val style = s"""style="$widthStyle $displayStyle""""

    val resiz = if c.resizable then " resizable-th" else ""
    val handle =
      if c.resizable then
        s"""<span class="col-resizer" data-col-key="${esc(c.key)}" title="Drag to resize"></span>"""
      else ""
    s"""<th class="th-${esc(c.key)}$resiz" data-col-key="${esc(c.key)}" $style>
       |  <a class="daisy-table-sort"
       |     data-sort-key="${esc(c.key)}"
       |     data-table-path="$path"
       |     title="Click to sort. Shift+click to add to sort."
       |     style="cursor:pointer;">${esc(c.label)}$arrow</a>
       |  $handle
       |</th>""".stripMargin

  // ── body row ───────────────────────────────────────────────────────────

  private def row[A](
                      r:           A,
                      columns:     List[Column],
                      rowCells:    A => List[String],
                      cellClasses: A => List[String],
                      detailUrl:   A => String,
                      mode:        RowMode,
                      selectable:  Boolean,
                      rowIdFn:     A => String
                    ): String =
    val attrs = mode match
      case RowMode.Navigate =>
        s"""onclick="window.location.href='${detailUrl(r)}'" style="cursor:pointer;" """
      case RowMode.Fetch(target) =>
        s"""hx-get="${detailUrl(r)}" hx-target="$target" hx-swap="outerHTML" style="cursor:pointer;" """

    val id   = rowIdFn(r)
    val cls  = cellClasses(r)
    val dataId = if id.nonEmpty then s"""data-row-id="${esc(id)}" """ else ""

    val selectCell =
      if !selectable then ""
      else if id.isEmpty then """<td class="td-select"></td>"""
      else
        s"""<td class="td-select">
           |  <input type="checkbox" class="row-select" data-row-id="${esc(id)}" />
           |</td>""".stripMargin

    val bodyCells =
      rowCells(r).zipWithIndex.map { case (c, i) =>
        val userCls = cls.lift(i).getOrElse("")
        val col     = columns.lift(i)
        val colCss  = col.map(_.cssClass).getOrElse("")
        val combinedCls = (userCls + " " + colCss).trim

        val isHidden = col.exists(_.hidden)
        val hideStyle = if (isHidden) """style="display: none;"""" else ""

        val (cellCls, inner) = col.map(_.kind).getOrElse(ColumnKind.Text) match
          case ColumnKind.Bool =>
            val checked = if c == "true" then " checked" else ""
            ((combinedCls + " bool-cell").trim,
              s"""<input type="checkbox" tabindex="-1" aria-readonly="true"$checked />""")
          case ColumnKind.Text =>
            (combinedCls, esc(c))

        s"""<td class="$cellCls" data-col-key="${esc(col.map(_.key).getOrElse(""))}" $hideStyle>$inner</td>"""
      }.mkString

    // Append the empty settings cell at the end to match the header
    s"""<tr class="daisy-table-row" $dataId$attrs>
       |  $selectCell$bodyCells<td class="td-settings" style="padding: 0; border: none;"></td>
       |</tr>""".stripMargin

  // ── pager ──────────────────────────────────────────────────────────────

  private def pager[A](path: String, p: Page[A]): String =
    val prev = math.max(0, p.page - 1)
    val next = math.min(p.totalPages - 1, p.page + 1)
    val disabledPrev = if p.page == 0 then "disabled" else ""
    val disabledNext = if p.page >= p.totalPages - 1 then "disabled" else ""

    s"""
       |<div class="daisy-table-pager">
       |  <div class="pager-left">
       |    <label class="page-size">
       |      <span>Show</span>
       |      <select class="daisy-select daisy-select-xs"
       |              name="size"
       |              hx-get="$path"
       |              hx-trigger="change"
       |              hx-target="closest .htmx-daisy-table-wrapper"
       |              hx-swap="outerHTML"
       |              hx-include="$carryExceptSize">
       |        ${pageSizes.map(s => sizeOption(s, p.pageSize)).mkString}
       |      </select>
       |      <span>rows</span>
       |    </label>
       |  </div>
       |  <div class="pager-center">
       |    <button class="daisy-btn $disabledPrev"
       |            hx-get="$path?page=$prev"
       |            hx-include="$carryAll"
       |            hx-target="closest .htmx-daisy-table-wrapper"
       |            hx-swap="outerHTML"
       |            hx-push-url="true">‹ Prev</button>
       |    <span class="page-info">Page ${p.page + 1} of ${p.totalPages} (${p.total} rows)</span>
       |    <button class="daisy-btn $disabledNext"
       |            hx-get="$path?page=$next"
       |            hx-include="$carryAll"
       |            hx-target="closest .htmx-daisy-table-wrapper"
       |            hx-swap="outerHTML"
       |            hx-push-url="true">Next ›</button>
       |  </div>
       |  <div class="pager-right"></div>
       |</div>
       |""".stripMargin