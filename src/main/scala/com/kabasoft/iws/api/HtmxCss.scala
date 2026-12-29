package com.kabasoft.iws.api

object HtmxCss:

  val grid: String =
    """
      |    /* ==========================================
      |       Density variables
      |       ========================================== */
      |    :root {
      |      --ts-dropdown-z:     1000;
      |      --grid-row-gap:      2px;
      |      --grid-col-gap:      8px;
      |      --grid-label-size:   12px;
      |      --grid-input-height: 20px;
      |      --grid-textarea-min: 22px;
      |      --card-pad:          8px 10px;
      |      --card-title-size:   13px;
      |      --card-title-mb:     6px;
      |      --table-cell-pad:    2px 6px;
      |      --table-font:        11px;
      |      --toolbar-gap:       6px;
      |      --pager-gap:         8px;
      |      --pager-mt:          4px;
      |      --btn-height:        24px;
      |      --btn-pad:           0 10px;
      |      --btn-font:          10px;
      |      --wrapper-spacing:   0.5rem;
      |      --wrapper-pad:       0.75rem;
      |      --subgrid-max-height: 620px;
      |      --subgrid-head-height: 22px;
      |      --subgrid-foot-height: 26px;
      |      --ts-control-height:      16px;
      |      --ts-item-line-height:    14px;
      |      --ts-option-line-height:  14px;
      |      --ts-option-padding-y:    1px;
      |      --ts-max-height:          440px;
      |      --table-scroll-max: calc(100vh - 260px);      /* global default calc(100vh - 800px); */
      |    }
      |
      |    html[data-density="xdense"] {
      |      --grid-row-gap:      1px;
      |      --grid-col-gap:      5px;
      |      --grid-label-size:   11px;
      |      --grid-input-height: 22px;
      |      --grid-textarea-min: 28px;
      |      --card-pad:          4px 8px;
      |      --card-title-size:   13px;
      |      --card-title-mb:     3px;
      |      --table-cell-pad:    1px 4px;
      |      --table-font:        11px;
      |      --toolbar-gap:       4px;
      |      --pager-gap:         6px;
      |      --pager-mt:          2px;
      |      --btn-height:        20px;
      |      --btn-pad:           0 8px;
      |      --btn-font:          11px;
      |      --wrapper-spacing:   0.25rem;
      |      --wrapper-pad:       0.5rem;
      |      --subgrid-max-height: 240px;
      |      --subgrid-foot-height: 26px;
      |    }
      |
      |    html[data-density="normal"] {
      |      --grid-row-gap:      3px;
      |      --grid-col-gap:      12px;
      |      --grid-label-size:   13px;
      |      --grid-input-height: 30px;
      |      --grid-textarea-min: 50px;
      |      --card-pad:          12px 16px;
      |      --card-title-size:   17px;
      |      --card-title-mb:     10px;
      |      --table-cell-pad:    4px 8px;
      |      --table-font:        10px;
      |      --toolbar-gap:       8px;
      |      --pager-gap:         12px;
      |      --pager-mt:          8px;
      |      --btn-height:        28px;
      |      --btn-pad:           0 12px;
      |      --btn-font:          9px;
      |      --wrapper-spacing:   0.75rem;
      |      --wrapper-pad:       1rem;
      |      --subgrid-max-height: 400px;
      |    }
      |
      |    html[data-density="spacious"] {
      |      --grid-row-gap:      6px;
      |      --grid-col-gap:      16px;
      |      --grid-label-size:   14px;
      |      --grid-input-height: 36px;
      |      --grid-textarea-min: 72px;
      |      --card-pad:          16px 20px;
      |      --card-title-size:   18px;
      |      --card-title-mb:     14px;
      |      --table-cell-pad:    6px 10px;
      |      --table-font:        14px;
      |      --toolbar-gap:       10px;
      |      --pager-gap:         14px;
      |      --pager-mt:          12px;
      |      --btn-height:        32px;
      |      --btn-pad:           0 14px;
      |      --btn-font:          14px;
      |      --wrapper-spacing:   1rem;
      |      --wrapper-pad:       1.5rem;
      |      --subgrid-max-height: 480px;
      |    }
      |
      |   .pac-list-page       { --table-scroll-max: calc(100vh - 120px); }
      |   .journal-list-page   { --table-scroll-max: calc(100vh - 260px); }
      |   .article-list-page   { --table-scroll-max: calc(100vh - 260px); }
      |   .vat-list-page       { --table-scroll-max: calc(100vh - 260px); }
      |
      |    /* Page wrapper */
      |    .htmx-page-wrapper {
      |      display: flex;
      |      flex-direction: column;
      |      gap: var(--wrapper-spacing);
      |      padding: var(--wrapper-pad);
      |    }
      |
      |    /* Form grid — 4 columns */
      |    .htmx-grid {
      |      display: grid;
      |      grid-template-columns: max-content 1fr max-content 1fr;
      |      column-gap: var(--grid-col-gap);
      |      row-gap:    var(--grid-row-gap);
      |      align-items: center;
      |      background: #fafafa;
      |      padding: 8px;
      |      border-radius: 6px;
      |    }
      |    .htmx-grid > input[type="hidden"] { display: none; }
      |    .htmx-grid > .label {
      |      white-space: nowrap;
      |      justify-self: start;
      |      padding: 0;
      |      font-size: var(--grid-label-size);
      |      line-height: 1.2;
      |    }
      |    .htmx-grid > textarea { min-height: var(--grid-textarea-min); resize: vertical; }
      |
      |    .htmx-grid > .input,
      |    .htmx-grid > .select,
      |    .htmx-grid > .textarea {
      |      height: var(--grid-input-height);
      |      padding: 2px 6px;
      |      font-size: var(--grid-label-size);
      |    }
      |    .htmx-grid > .textarea { height: auto; }
      |    .htmx-grid > .btn {
      |      height: var(--grid-input-height);
      |      min-height: var(--grid-input-height);
      |      padding: var(--btn-pad);
      |      font-size: var(--grid-label-size);
      |    }
      |    .htmx-grid > .checkbox { height: 16px; width: 16px; }
      |
      |    /* Numeric alignment */
      |    .num { text-align: right; font-variant-numeric: tabular-nums; }
      |    .num-cell {
      |      text-align: right;
      |      font-variant-numeric: tabular-nums;
      |      padding-right: 8px !important;
      |    }
      |
      |    /* Money fields — symbol overlaid */
      |    .input-money {
      |      position: relative;
      |      display: block;
      |      width: 100%;
      |    }
      |    .input-money > .input,
      |    .input-money > .calc-cell {
      |      width: 100%;
      |      padding-right: 32px;
      |      text-align: right;
      |      box-sizing: border-box;
      |    }
      |    .input-money > .currency-suffix {
      |      position: absolute;
      |      right: 8px;
      |      top: 50%;
      |      transform: translateY(-50%);
      |      pointer-events: none;
      |      user-select: none;
      |      font-size: var(--grid-label-size);
      |      line-height: 1;
      |      color: #666;
      |      white-space: nowrap;
      |    }
      |
      |    /* Toolbar */
      |    .htmx-toolbar {
      |      display: flex;
      |      flex-wrap: wrap;
      |      align-items: center;
      |      gap: var(--toolbar-gap);
      |    }
      |    .htmx-toolbar .btn { min-width: 100px; justify-content: center; }
      |    .htmx-toolbar .density-select { width: auto; min-width: 100px; }
      |    .toolbar-sep {
      |      display: inline-block;
      |      width: 1px;
      |      height: 18px;
      |      background: #ddd;
      |      margin: 0 4px;
      |    }
      |
      |    /* Collapsible cards */
      |    .card-header-row {
      |      display: flex; justify-content: space-between; align-items: center;
      |      margin-bottom: var(--card-title-mb);
      |    }
      |    .card-header-row .card-title {
      |      margin: 0;
      |      font-size: var(--card-title-size);
      |      line-height: 1.2;
      |    }
      |    .card.collapsed > .card-body > *:not(.card-header-row) { display: none; }
      |    .card.collapsed .card-header-row { margin-bottom: 0; }
      |    .toggle-arrow { font-size: 12px; color: #666; display: inline-block; width: 10px; }
      |    .card-body.compact { padding: var(--card-pad); }
      |
      |    /* Table wrapper */
      |    .htmx-table-wrapper { width: 100%; }
      |    body.hide-search .table-search-wrapper { display: none; }
      |
      |    .table-scroll {
      |      border: 1px solid #e5e7eb;
      |      border-radius: 4px;
      |      background: white;
      |    }
      |    .table-scroll table { margin: 0; }
      |    .table-scroll table td,
      |    .table-scroll table th {
      |      padding: var(--table-cell-pad);
      |      font-size: var(--table-font);
      |      line-height: 1.3;
      |    }
      |    .table-scroll thead th {
      |      position: sticky; top: 0; z-index: 2;
      |      background: var(--color-base-100, #fff);
      |      box-shadow: inset 0 -1px 0 #e5e7eb;
      |      font-size: var(--table-font);
      |    }
      |
      |    .table-row { cursor: pointer; }
      |    .table-row:hover { background-color: #e3f2fd !important; }
      |    .table-sort { color: inherit; text-decoration: none; }
      |    .table-sort:hover { color: #1976d2; }
      |
      |    /* Resizable columns */
      |    table.htmx-table-fixed {
      |      table-layout: fixed;
      |      width: 100%;
      |    }
      |    table.htmx-table-fixed th {
      |      overflow: hidden;
      |      text-overflow: ellipsis;
      |      white-space: nowrap;
      |    }
      |    table.htmx-table-fixed td {
      |      overflow: hidden;
      |    }
      |    table.htmx-table-fixed td input,
      |    table.htmx-table-fixed td select {
      |      min-width: 0;
      |      width: 100%;
      |    }
      |
      |    .col-resizer {
      |      position: absolute;
      |      top: 0;
      |      right: -3px;
      |      width: 7px;
      |      height: 100%;
      |      cursor: col-resize;
      |      user-select: none;
      |      z-index: 3;
      |      background: transparent;
      |    }
      |    .col-resizer::after {
      |      content: "";
      |      position: absolute;
      |      top: 15%;
      |      bottom: 15%;
      |      right: 3px;
      |      width: 1px;
      |      background: #d0d0d0;
      |    }
      |    .col-resizer:hover::after,
      |    .col-resizer.active::after {
      |      background: #1976d2;
      |      width: 2px;
      |    }
      |    th.resizable-th { position: relative; }
      |    body.col-resizing,
      |    body.col-resizing * {
      |      cursor: col-resize !important;
      |      user-select: none !important;
      |    }
      |
      |    /* Boolean cells — checkbox */
      |    .table-scroll td.bool-cell {
      |      text-align: center;
      |      vertical-align: middle;
      |    }
      |    .table-scroll td.bool-cell input[type="checkbox"] {
      |      pointer-events: none;
      |      margin: 0;
      |      vertical-align: middle;
      |      width: 14px;
      |      height: 14px;
      |      accent-color: #1976d2;
      |    }
      |
      |    /* Table toolbar + filters */
      |    .table-toolbar {
      |      display: flex;
      |      flex-wrap: wrap;
      |      align-items: center;
      |      gap: 8px;
      |      margin-bottom: 6px;
      |    }
      |    .table-search-wrapper { flex: 0 1 240px; }
      |
      |    .table-filter-row > th.table-filter-cell {
      |      position: sticky;
      |      top: calc(var(--table-font) + var(--table-cell-pad) * 2 + 6px);
      |      z-index: 2;
      |      background: var(--color-base-100, #fff);
      |      box-shadow: inset 0 -1px 0 #e5e7eb;
      |      padding: 2px 4px;
      |      vertical-align: middle;
      |    }
      |    .table-filter-input {
      |      width: 100%;
      |      height: calc(var(--grid-input-height) - 4px);
      |      padding: 1px 6px;
      |      font-size: var(--table-font);
      |      border: 1px solid #e5e7eb;
      |      border-radius: 3px;
      |      background: #fafafa;
      |    }
      |    .table-filter-input:focus {
      |      background: #fff;
      |      outline: none;
      |      border-color: #bcd9f5;
      |    }
      |    .table-filter-input.num { text-align: right; }
      |    .table-filter-cell select.table-filter-input {
      |      min-width: 0;
      |      width: 100%;
      |    }
      |
      |    /* Pager */
      |    .table-pager {
      |      display: grid;
      |      grid-template-columns: 1fr auto 1fr;
      |      align-items: center;
      |      gap: var(--pager-gap);
      |      margin-top: var(--pager-mt);
      |    }
      |    .pager-left  { justify-self: start; }
      |    .pager-right { justify-self: end; }
      |    .pager-center {
      |      display: flex; align-items: center; gap: var(--pager-gap);
      |      justify-self: center;
      |    }
      |    .page-size {
      |      display: flex; align-items: center; gap: 4px;
      |      font-size: var(--table-font); color: #666;
      |    }
      |    .page-size select {
      |      width: auto; min-width: 60px;
      |      height: var(--btn-height);
      |      padding: 0 4px;
      |      font-size: var(--table-font);
      |    }
      |    .page-info { font-size: var(--table-font); color: #666; }
      |    .table-pager .btn {
      |      height: var(--btn-height);
      |      min-height: var(--btn-height);
      |      padding: var(--btn-pad);
      |      font-size: var(--btn-font);
      |    }
      |
      |    /* ────────────────────────────────────────────────
      |       Sub-grid
      |       ──────────────────────────────────────────────── */
      |
      |    /* Base wrapper — overflow MUST stay visible so sticky headers work
      |       and so the .subgrid-block scroll container can own both axes. */
      |    .htmx-subgrid {
      |      width: 100%;
      |      border: 1px solid #e5e7eb;
      |      border-radius: 4px;
      |      background: white;
      |      overflow: visible;
      |    }
      |    .htmx-subgrid table { margin: 0; }
      |    .htmx-subgrid th,
      |    .htmx-subgrid td {
      |      padding: var(--table-cell-pad);
      |      font-size: var(--table-font);
      |      line-height: 1.3;
      |    }
      |    .htmx-subgrid thead th {
      |      background: var(--color-base-100, #fff);
      |      font-size: var(--table-font);
      |    }
      |
      |    /* Base sizing for any input inside a subgrid (fallback) */
      |    .htmx-subgrid input.input-xs,
      |    .htmx-subgrid select.select-xs {
      |      height: var(--grid-input-height);
      |      width: 100%;
      |      padding: 2px 6px;
      |      font-size: var(--grid-label-size);
      |    }
      |    .htmx-subgrid .input-money > .input,
      |    .htmx-subgrid .input-money > .calc-cell {
      |      padding-right: 14px;
      |    }
      |    .htmx-subgrid .input-money > .currency-suffix {
      |      right: 3px;
      |      font-size: 10px;
      |      color: #888;
      |    }
      |    .htmx-subgrid input.fk-cell {
      |      color: #666;
      |      cursor: not-allowed;
      |    }
      |    .htmx-subgrid input.fk-cell:focus {
      |      outline: none;
      |      box-shadow: none;
      |    }
      |    .htmx-subgrid .subgrid-actions {
      |      width: calc(var(--btn-height) + 8px);
      |      text-align: center;
      |      vertical-align: middle;
      |      padding: 2px !important;
      |    }
      |    .htmx-subgrid .subgrid-actions .btn {
      |      height: var(--btn-height);
      |      min-height: var(--btn-height);
      |      padding: var(--btn-pad);
      |      font-size: var(--btn-font);
      |    }
      |    .htmx-subgrid > button {
      |      height: var(--btn-height);
      |      min-height: var(--btn-height);
      |      padding: var(--btn-pad);
      |      font-size: var(--btn-font);
      |      margin-top: 4px;
      |    }
      |    .htmx-subgrid .num { text-align: right; }
      |    .htmx-subgrid-readonly td {
      |      color: #444;
      |      background: transparent;
      |    }
      |    .htmx-subgrid-readonly .subgrid-empty {
      |      text-align: center;
      |      color: #999;
      |      font-style: italic;
      |    }
      |
      |    /* Sub-grid footer (tfoot) */
      |    .htmx-subgrid tfoot .subgrid-foot-row > td {
      |      padding: var(--table-cell-pad);
      |      font-size: var(--table-font);
      |      font-weight: 600;
      |      background: #fafafa;
      |      border-top: 1.5px solid #d0d0d0;
      |      vertical-align: middle;
      |      white-space: nowrap;
      |                /* was var(--table-cell-pad) = 2px 6px  padding: 5px 6px;*/
      |     min-height: 26px;          /* row at least 26px */
      |    }
      |    .htmx-subgrid tfoot .subgrid-foot-row > td.num {
      |      text-align: right;
      |      font-variant-numeric: tabular-nums;
      |      padding-right: 8px;
      |    }
      |    .htmx-subgrid tfoot .subgrid-foot-label {
      |      font-weight: 600;
      |      color: #444;
      |      margin-right: 2px;
      |      white-space: nowrap;
      |    }
      |    .htmx-subgrid tfoot .calc-vat-total,
      |    .htmx-subgrid tfoot .calc-total,
      |    .htmx-subgrid tfoot .currency-suffix {
      |      white-space: nowrap;
      |    }
      |
      |    /* ────────────────────────────────────────────────
      |       Subgrid — visual match with XXXListView
      |       ──────────────────────────────────────────────── */
      |
      |    .htmx-subgrid .htmx-subgrid-table {
      |      margin: 0;
      |      width: 100%;
      |      table-layout: auto;
      |      border-collapse: collapse;
      |      border-spacing: 0;
      |    }
      |
      |    .htmx-subgrid .htmx-subgrid-table th,
      |    .htmx-subgrid .htmx-subgrid-table td {
      |      padding: var(--table-cell-pad);
      |      font-size: var(--table-font);
      |      line-height: 1.3;
      |      vertical-align: middle;
      |    }
      |
      |    /* Sticky headers + subtle shadow exactly like the ListView */
      |    .htmx-subgrid .htmx-subgrid-table thead th {
      |      position: sticky;
      |      top: 0;
      |      z-index: 2;
      |      background: var(--color-base-100, #fff);
      |      box-shadow: inset 0 -1px 0 #e5e7eb;
      |      font-size: var(--table-font);
      |      font-weight: 600;
      |      text-align: center;
      |    }
      |
      |    /* Zebra stripes — explicit so daisyUI's :where() rule cannot lose */
      |    .htmx-subgrid .htmx-subgrid-table tbody > tr:nth-child(even) > td {
      |       background-color: var(--color-base-200, #f2f2f2);
      |     }
      |
      |    /* Hover wins over zebra */
      |    .htmx-subgrid .htmx-subgrid-table tbody > tr:hover > td {
      |      background-color: #e3f2fd !important;
      |    }
      |
      |    /* Inputs: sizing + transparent so zebra shows through, white on focus */
      |    .htmx-subgrid .htmx-subgrid-table input.input-xs,
      |    .htmx-subgrid .htmx-subgrid-table select.select-xs {
      |      height: var(--grid-input-height);
      |      width: 100%;
      |      padding: 2px 6px;
      |      font-size: var(--grid-label-size);
      |      border: 1px solid #d8dde3;
      |      border-radius: 3px;
      |      background-color: #fff;
      |      transition: background-color 0.1s ease;
      |    }
      |    .htmx-subgrid .htmx-subgrid-table input.input-xs:focus,
      |    .htmx-subgrid .htmx-subgrid-table select.select-xs:focus {
      |      background-color: #fff;
      |      border-color: #1976d2;
      |      outline: none;
      |    }
      |
      |    /* Keep computed cells (calc-money) neutral so they don't fight zebra */
      |    .htmx-subgrid .htmx-subgrid-table .calc-cell {
      |      background-color: transparent;
      |    }
      |
      |    /* Read-only cells (accountName, etc.) — transparent so zebra shows */
      |    .htmx-subgrid .htmx-subgrid-table input.fk-cell {
      |      background-color: transparent;
      |    }
      |
      |    /* ────────────────────────────────────────────────
      |       Sub-grid scroll container
      |       ──────────────────────────────────────────────── */
      |   /* Target all readonly inputs and computed cells inside the SubGrid */
      |   .subgrid-block input[readonly],
      |   .subgrid-block textarea[readonly],
      |   .subgrid-block select[disabled],
      |   .subgrid-block .readonly,
      |   .subgrid-block .computed,
      |   .subgrid-block .cell-readonly,
      |   .subgrid-block .cell-computed {
      |       background-color: transparent !important;
      |       background-image: none !important;
      |       box-shadow: none !important;
      |   }
      |
      |   /* If the background is on the <td> itself */
      |   .subgrid-block td.readonly,
      |   .subgrid-block td.computed {
      |        background-color: transparent !important;
      |   }
      |
      |/* 1. Remove all padding from the table cells */
      |   .subgrid-block table th,
      |   .subgrid-block table td {
      |       padding: 0 !important;
      |       border-spacing: 0 !important;
      |   }
      |
      |   /* 2. Remove margins, force inputs to stretch 100%, and keep a tiny inner padding */
      |    .subgrid-block table td input,
      |    .subgrid-block table td select,
      |    .subgrid-block table td textarea,
      |    .subgrid-block table td {
      |       margin: 0 !important;
      |       width: 100% !important;
      |       box-sizing: border-box !important;
      |         /* Keeps a tiny 4px padding inside the input so text doesn't touch the border */
      |       padding-left: 4px !important;
      |       padding-right: 4px !important;
      |       border-radius: 0 !important; /* Optional: makes inputs square to fit flush */
      |   }
      |
      |   .subgrid-block .input-money {
      |  position: relative;
      |  display: block;
      |  width: 100%;
      |  min-width: 0;
      |}
      |.subgrid-block .input-money > .input,
      |.subgrid-block .input-money > .calc-cell {
      |  width: 100% !important;
      |  box-sizing: border-box !important;
      |  padding-right: 22px !important;     /* room for the suffix */
      |  text-align: right;
      |}
      | .subgrid-block .input-money > .currency-suffix {
      |   position: absolute !important;
      |   right: 4px !important;
      |   top: 50%;
      |   transform: translateY(-50%);
      |   width: auto !important;             /* ← critical: undo the 100% */
      |   margin: 0 !important;
      |   padding: 0 !important;
      |   pointer-events: none;
      |   user-select: none;
      |   font-size: 10px;
      |   line-height: 1;
      |   color: #888;
      |   white-space: nowrap;
      | }
      |
      |   /* 3. If there's a wrapper div inside the cell, remove its padding too */
      |   .subgrid-block table td > div,
      |   .subgrid-block table td > wrapper {
      |     padding: 0 !important;
      |   }
      |   /* Target all inputs, selects, and textareas inside the subgrid */
      |  .subgrid-block table td input,
      |  .subgrid-block table td select,
      |  .subgrid-block table td textarea {
      |    background-color: #e6f7ff  !important; /* #f8f9fa Change this to your desired color */
      |    border-color: #d1d5db !important;     /* Optional: adjust border to match */
      |}
      |
      |   /* Even rows (2nd, 4th, etc.) */
      |   .subgrid-block tr:nth-child(even) input,
      |   .subgrid-block tr:nth-child(even) select,
      |   .subgrid-block tr:nth-child(even) textarea {
      |    background-color: #e5e7eb !important; /* Darker grey so you can clearly see it */
      |    color: #000000 !important;
      |   }
      |
      |   /* Odd rows (1st, 3rd, etc.) */
      |   .subgrid-block tr:nth-child(odd) input,
      |   .subgrid-block tr:nth-child(odd) select,
      |   .subgrid-block tr:nth-child(odd) textarea {
      |     background-color: #ffffff !important;
      |     color: #000000 !important;
      |   }
      |   /* Target the computed cells and their inner inputs */
      |   .subgrid-block td.computed,
      |   .subgrid-block td.readonly,
      |   .subgrid-block .cell-computed,
      |   .subgrid-block .cell-readonly {
      |     background-color: #e5e7eb !important;
      |   }
      |
      |   .subgrid-block .computed input,
      |   .subgrid-block .readonly input {
      |     background-color: transparent !important; /* Let the td background show */
      |   }
      |
      |/* If HtmxSubGrid uses a wrapper div around the input */
      |.subgrid-block tr:nth-child(even) td > * {
      |    background-color: #e5e7eb !important;
      |}
      |.subgrid-block tr:nth-child(odd) td > * {
      |    background-color: #ffffff !important;
      |}
      |
      |  /* If your SubGrid wraps inputs in a div that has the background, target that too */
      |   .subgrid-block table td > div {
      |     background-color: #e6f7ff !important; /* #f8f9fa #fffae5 light yellow */
      |   }
      |
      |   .subgrid-block {
      |     grid-column: 1 / -1;
      |     margin-top: 0;
      |     padding-top: 0;
      |     border-top: none;            /* ← was 1px solid #e5e7eb */
      |     border-radius: 4px;
      |     max-width: 100%;
      |     min-width: 0;
      |     box-sizing: border-box;
      |     max-height: var(--subgrid-max-height, 320px);
      |     overflow-y: auto;
      |     overflow-x: auto;
      |   }
      |
      |    .subgrid-block .htmx-subgrid,
      |    .subgrid-block table {
      |      width: 100%;
      |      min-width: 900px;   /* lets the table be wider than the parent, then scroll */
      |      table-layout: auto;
      |      box-sizing: border-box;
      |    }
      |
      |    .subgrid-block table th,
      |    .subgrid-block table td {
      |      overflow: hidden;
      |      text-overflow: ellipsis;
      |    }
      |   .subgrid-block table td.num,
      |   .subgrid-block table td:has(.input-money) {
      |       min-width: 72px;          /* price / amount columns need room */
      |    }
      |    .transaction-form .htmx-subgrid tfoot .subgrid-foot-row > td {
      |      background: #f6f1fd;
      |      border-top-color: #cdb8ec;
      |      padding: 5px 6px;
      |      height: 22px;
      |      min-height: 20px;
      |      line-height: 20px;
      |    }
      |    .financials-form .htmx-subgrid tfoot .subgrid-foot-row > td {
      |      background: #fef8ec;
      |      border-top-color: #f0d3a0;
      |      padding: 5px 6px;
      |      height: 22px;
      |      min-height: 20px;
      |      line-height: 20px;
      |    }
      |
      |    .form-subgrid {
      |      margin-top: 12px;
      |      padding-top: 10px;
      |      border-top: 1px solid #e5e7eb;
      |    }
      |    .form-subgrid > .label {
      |      display: block;
      |      margin-bottom: 4px;
      |      font-weight: 500;
      |      color: #555;
      |      font-size: var(--grid-label-size);
      |    }
      |
      |   .transaction-form .collapsible-content > .label,
      |   .financials-form .collapsible-content > .label {
      |     display: flex;
      |     align-items: center;
      |     padding: 0;
      |     margin: 0;
      |     min-height: 0;
      |     height: auto;
      |     font-size: 11px;
      |     line-height: 1;          /* 11px tall, matches the control */
      |     white-space: nowrap;
      |   }
      |
      |   /* 1. Let the field column shrink below the date input's intrinsic width */
      |   .transaction-form .collapsible-content,
      |   .financials-form .collapsible-content {
      |       align-content: start;
      |       grid-template-columns: max-content minmax(0, 1fr) max-content minmax(0, 1fr) !important;
      |   }
      |
      |   .transaction-form .collapsible-content input[type="date"],
      |   .financials-form .collapsible-content input[type="date"],
      |   #transaction-form-td,
      |   #financials-form-td {
      |     width: fit-content !important;      /* shrink to the date text */
      |     max-width: 12em !important;         /* hard cap, ~"08/23/2015" + icon */
      |     min-width: 0 !important;
      |     justify-self: start !important;     /* grid item must NOT stretch to the 1fr track */
      |     box-sizing: border-box;
      |   }
      |
      |   input[type="date"]::-webkit-datetime-edit {
      |     flex: 0 0 auto;                     /* the value must not grow */
      |     padding: 0;
      |   }
      |
      |   input[type="date"]::-webkit-calendar-picker-indicator {
      |     flex: 0 0 auto;
      |     margin: 0 0 0 2px;
      |     padding: 0;
      |     cursor: pointer;
      |   }
      |
      |   .transaction-form .collapsible-content > textarea,
      |   .financials-form .collapsible-content > textarea {
      |     min-height: 18px;
      |     height: 18px;
      |     padding: 0 4px;
      |     line-height: 18px;
      |     resize: vertical;      /* still resizable if needed */
      |   }
      |
      |   .transaction-form .collapsible-content input[type="date"],
      |   .financials-form .collapsible-content input[type="date"] {
      |     height: 18px;
      |     font-size: var(--grid-label-size);
      |   }
      |
      |   .transaction-form .collapsible-content > .input,
      |   .financials-form .collapsible-content > .input,
      |   .transaction-form .collapsible-content input[type="date"],
      |   .financials-form .collapsible-content input[type="date"] {
      |     height: 16px;
      |     padding: 0 4px;
      |     border-width: 1px;
      |     line-height: 14px !important;
      |     font-size: 11px;
      |   }
      |
      |   .transaction-form .collapsible-content > .combo,
      |   .transaction-form .collapsible-content > .combo .combo-trigger {
      |       width: 100%;
      |       max-width: 240px;
      |       min-width: 0;
      |       box-sizing: border-box;
      |       row-gap: 1px;
      |       padding: 4px 8px;
      |       align-content: start;   /* don't stretch rows to fill the container */
      |   }
      |
      |    /* Constrain the transaction and financials forms inside the viewport */
      |    #transaction-combined-htmx-mount,
      |    #transaction-combined-htmx-mount .htmx-page-wrapper,
      |    #transaction-combined-htmx-mount .daisy-card,
      |    #transaction-combined-htmx-mount .daisy-card-body,
      |    #transaction-combined-htmx-mount .daisy-card-content,
      |    #transaction-form,
      |    #financials-combined-htmx-mount,
      |    #financials-combined-htmx-mount .htmx-page-wrapper,
      |    #financials-combined-htmx-mount .daisy-card,
      |    #financials-combined-htmx-mount .daisy-card-body,
      |    #financials-combined-htmx-mount .daisy-card-content,
      |
      |
      |    #financials-form,
      |    #financials-form .collapsible-section {
      |      max-width: 100% !important;
      |      min-width: 0 !important;
      |      box-sizing: border-box !important;
      |      overflow: visible !important;      /* dropdowns inside must NOT be clipped */
      |    }
      |
      |    table.htmx-table-fixed th.subgrid-actions {
      |      width: calc(var(--btn-height) + 8px);
      |      text-align: center;
      |    }
      |
      |    /* Header fields — uniform max width */
      |    .collapsible-content > textarea.span-value {
      |      grid-column: 2 / -1;
      |      width: 100%;
      |    }
      |
      |
      |    .collapsible-content > .input,
      |    .collapsible-content > .select {
      |      width: 100%;
      |      max-width: 240px;
      |    }
      |    .collapsible-content > .input-money { max-width: 240px; }
      |
      |    /* Read-only form mode */
      |    .form-readonly input:not([type="hidden"]):not([type="checkbox"]),
      |    .form-readonly select,
      |    .form-readonly textarea {
      |      pointer-events: none;
      |      background: #f5f5f5 !important;
      |      color: #666 !important;
      |      border-color: #e5e7eb !important;
      |      cursor: not-allowed;
      |    }
      |    .form-readonly input[type="checkbox"] {
      |      pointer-events: none;
      |      opacity: 0.55;
      |    }
      |    .form-readonly .htmx-subgrid .btn {
      |      pointer-events: none;
      |      opacity: 0.5;
      |    }
      |
      |
      |    /* Computed cells — inert */
      |    .calc-cell-wrap,
      |    .calc-cell {
      |      pointer-events: none;
      |      user-select: none;
      |      -webkit-user-select: none;
      |      cursor: default;
      |      outline: none;
      |    }
      |    .calc-cell-wrap:focus,
      |    .calc-cell:focus,
      |    .calc-cell-wrap:focus-within {
      |      outline: none;
      |      box-shadow: none;
      |    }
      |    .calc-cell {
      |      display: block;
      |      height: var(--grid-input-height);
      |      line-height: var(--grid-input-height);
      |      padding: 0 6px;
      |      background: #f5f5f5;
      |      color: #333;
      |      border: 1px solid #e5e7eb;
      |      border-radius: 4px;
      |      font-variant-numeric: tabular-nums;
      |      text-align: right;
      |    }
      |
      |    /* Custom combobox */
      |    .combo { position: relative; width: 100%; }
      |    .combo-trigger {
      |      width: 100%; text-align: left;
      |      padding: 6px 10px; font-size: 14px;
      |      border: 1px solid #ccc; border-radius: 4px;
      |      background: white; cursor: pointer;
      |      display: flex; justify-content: space-between; align-items: center;
      |      font-family: inherit;
      |    }
      |    .combo-trigger:hover { border-color: #999; }
      |    .combo-arrow { color: #888; font-size: 12px; }
      |    .combo-list {
      |      position: absolute; top: 100%; left: 0; right: 0;
      |      max-height: 260px; overflow-y: auto;
      |      margin: 4px 0 0; padding: 0; list-style: none;
      |      background: white; border: 1px solid #ccc; border-radius: 4px;
      |      box-shadow: 0 4px 12px rgba(0,0,0,0.1);
      |      z-index: 100;
      |    }
      |    .combo-item {
      |      padding: 5px 10px; cursor: pointer;
      |      font-size: 14px; white-space: nowrap;
      |      overflow: hidden; text-overflow: ellipsis;
      |    }
      |    .combo-item.opt-odd  { background-color: #ffffff; }
      |    .combo-item.opt-even { background-color: #eef4fb; }
      |    .combo-item:hover    { background-color: #e3f2fd; }
      |    .combo-item.opt-selected { font-weight: 600; color: #1976d2; }
      |
      |    /* Collapsible form sections */
      |    .htmx-form { display: block; }

      |    .collapsible-section + .collapsible-section { margin-top: 2px; }
      |    .collapsible-summary {
      |      display: flex;
      |      align-items: center;
      |      gap: 6px;
      |      cursor: pointer;
      |      user-select: none;
      |      padding: 4px 10px;
      |      font-size: var(--card-title-size);
      |      font-weight: 600;
      |      line-height: 1.3;
      |      background: #f7f8fa;
      |      border-bottom: 1px solid transparent;
      |      list-style: none;
      |    }
      |    .collapsible-summary::-webkit-details-marker { display: none; }
      |    .collapsible-section[open] > .collapsible-summary {
      |      border-bottom-color: #e5e7eb;
      |    }
      |    .collapsible-summary:hover { background: #eef4fb; }
      |    .collapsible-arrow {
      |      display: inline-block;
      |      width: 10px;
      |      font-size: 12px;
      |      color: #666;
      |      transition: transform 0.12s ease;
      |    }
      |    .collapsible-arrow::before { content: "▸"; }
      |    .collapsible-section[open] > .collapsible-summary .collapsible-arrow::before {
      |      content: "▾";
      |    }
      |    .collapsible-content {
      |      display: grid;
      |      grid-template-columns: max-content 1fr max-content 1fr;
      |      column-gap: var(--grid-col-gap);
      |      row-gap:    var(--grid-row-gap);
      |      align-items: center;
      |      background: #fafafa;
      |      padding: 4px 8px;
      |      border-radius: 0;
      |    }
      |    .collapsible-content > input[type="hidden"] { display: none; }
      |    .collapsible-content > .label {
      |      white-space: nowrap;
      |      justify-self: start;
      |      padding: 0;
      |      font-size: var(--grid-label-size);
      |      line-height: 1.2;
      |    }
      |    .collapsible-content > textarea {
      |      min-height: var(--grid-textarea-min);
      |      resize: vertical;
      |    }
      |    .collapsible-content > .input,
      |    .collapsible-content > .select,
      |    .collapsible-content > .textarea {
      |      height: var(--grid-input-height);
      |      padding: 2px 6px;
      |      font-size: var(--grid-label-size);
      |    }
      |    .collapsible-content > .textarea { height: auto; }
      |    .collapsible-content > .btn {
      |      height: var(--grid-input-height);
      |      min-height: var(--grid-input-height);
      |      padding: var(--btn-pad);
      |      font-size: var(--grid-label-size);
      |    }
      |    .collapsible-content > .checkbox { height: 16px; width: 16px; }
      |    .form-readonly .collapsible-summary { pointer-events: auto; }
      |
      |
      |    /* ==========================================
      |       Account form — layout + tint
      |       ========================================== */
      |
      |    /* Every ancestor respects the viewport width */
      |    #account-combined-htmx-mount,
      |    #account-combined-htmx-mount > div,
      |    #account-combined-htmx-mount .htmx-page-wrapper,
      |    #account-combined-htmx-mount .daisy-card,
      |    #account-combined-htmx-mount .daisy-card-body,
      |    #account-combined-htmx-mount .daisy-card-content,
      |    #account-combined-htmx-mount .container,
      |    #account-form,
      |    #account-form .collapsible-section {
      |      max-width: 100% !important;
      |      min-width: 0 !important;
      |      overflow: hidden !important;
      |      box-sizing: border-box !important;
      |    }
      |
      |    /* The grid: columns must be able to shrink */
      |    .account-form .collapsible-content {
      |      display: grid !important;
      |      grid-template-columns: max-content minmax(0, 1fr) max-content minmax(0, 1fr) !important;
      |      width: 100% !important;
      |      max-width: 100% !important;
      |      overflow: hidden !important;
      |      box-sizing: border-box !important;
      |    }
      |    .account-form .collapsible-content > * {
      |      min-width: 0 !important;
      |    }
      |    .account-form .collapsible-content select {
      |      min-width: 0 !important;
      |      max-width: 100% !important;
      |      width: 100% !important;
      |    }
      |
      |    /* Tint — must come after the layout rules */
      |    .account-form .collapsible-section {
      |      border-color: #c3e6cb !important;
      |      box-shadow: 0 1px 2px rgba(140, 100, 0, 0.05);
      |    }
      |    .account-form .collapsible-summary {
      |      background: #d4edda !important;
      |      color: #2d5a3d !important;
      |    }
      |    .account-form .collapsible-summary:hover {
      |      background: #c3e6cb !important;
      |    }
      |    .account-form .collapsible-content {
      |      background: #eaf7ee !important;
      |    }
      |
      |    /* ==========================================
      |   Financials form — layout + light-blue tint
      |   ========================================== */
      |   .financials-form .collapsible-section {
      |     border-color: #bcd9f5;
      |     background: #f4f9ff;             /* section body = light blue base */
      |     box-shadow: 0 1px 2px rgba(30, 78, 122, 0.05);
      |   }
      |   .financials-form .collapsible-summary {
      |      background: linear-gradient(135deg, #e6f2fc 0%, #d6e9fb 100%);  /* header row */
      |     color: #1e4e7a;
      |     border-bottom: 1px solid #bcd9f5;
      |   }
      |   .financials-form .collapsible-summary:hover {
      |      background: linear-gradient(135deg, #d6e9fb 0%, #c6e0f8 100%);
      |   }
      |   .financials-form .collapsible-content {
      |     background: #eaf4fe;             /* grid content = slightly lighter blue */
      |   }
      |
      |    /* ==========================================
      |       Transaction form — layout + tint
      |       ========================================== */
      |    .transaction-form .collapsible-section {
      |      border-color: #cdb8ec;
      |      box-shadow: 0 1px 2px rgba(90, 50, 140, 0.05);
      |      overflow: visible !important;
      |    }
      |    .transaction-form .collapsible-summary {
      |      background: linear-gradient(135deg, #ece2fa 0%, #e0d0f7 100%);
      |      color: #4a2b7a;
      |    }
      |    .transaction-form .collapsible-summary:hover {
      |      background: linear-gradient(135deg, #e0d0f7 0%, #d4bef4 100%);
      |    }
      |    .transaction-form .collapsible-content { background: #f6f1fd; }
      |    .transaction-form .htmx-subgrid input[type="number"] {
      |      text-align: right;
      |      font-variant-numeric: tabular-nums;
      |      -moz-appearance: textfield;
      |    }
      |    .transaction-form .htmx-subgrid input[type="number"]::-webkit-outer-spin-button,
      |    .transaction-form .htmx-subgrid input[type="number"]::-webkit-inner-spin-button {
      |      -webkit-appearance: none;
      |      margin: 0;
      |    }
      |    .transaction-form .htmx-subgrid input[type="date"] {
      |      font-size: var(--grid-label-size);
      |      height: var(--grid-input-height);
      |    }
      |

      |
      |    /* Form tints */
      |    .partner-form .collapsible-section { border-color: #bcd9f5; }
      |    .partner-form .collapsible-summary { background: #d6e9fb; }
      |    .partner-form .collapsible-summary:hover { background: #c6e0f8; }
      |    .partner-form .collapsible-content { background: #eaf4fe; }
      |
      |    .article-form .collapsible-section { border-color: #c3e6cb; }
      |    .article-form .collapsible-summary { background: #d4edda; }
      |    .article-form .collapsible-summary:hover { background: #c3e6cb; }
      |    .article-form .collapsible-content { background: #eaf7ee; }
      |
      |    /* Selection column */
      |    .daisy-table .th-select,
      |    .daisy-table .td-select {
      |      text-align: left !important;
      |      vertical-align: middle;
      |      padding: 2px 1px 2px 2px !important;
      |      width: 22px;
      |    }
      |    .daisy-table input.row-select,
      |    .daisy-table input.row-select-all {
      |      margin: 0;
      |      cursor: pointer;
      |      accent-color: #1976d2;
      |      width: 14px;
      |      height: 14px;
      |      vertical-align: middle;
      |    }
      |    .daisy-table tr.daisy-table-row.row-selected {
      |      background: #e3f2fd !important;
      |    }
      |    .daisy-table tr.daisy-table-row.row-selected:hover {
      |      background: #bbdefb !important;
      |    }
      |   .form-grid { display: grid; gap: .25rem .75rem; align-items: start; }
      |   .fg-cell   { display: flex; flex-direction: column; min-width: 0; }
      |   .fg-cell.span-2   { grid-column: span 2; }
      |   .fg-cell.span-all { grid-column: 1 / -1; }
      |
      |   [popover]::backdrop {
      |     background-color: rgba(0, 0, 0, 0.1);
      |    }
      |
      |    .compact-select { height: 24px; font-size: 11px; padding: 0 4px; }
      |    #journal-query select.daisy-select,
      |   #journal-query .filter-select {
      |     height: 24px;
      |     font-size: 11px;
      |     padding: 0 4px;
      |     min-height: 0;
      |     line-height: 24px;
      |   }
      |
      |   #journal-query .label {
      |     font-size: 11px;
      |     line-height: 12px;
      |     margin-bottom: 0;
      |   }
      |
      |   /* ~20 rows visible */
      |   .ts-dropdown-content {
      |     max-height: 440px;
      |     overflow-y: auto;
      |   }
      |   /* ────────────────────────────────────────────────
      |   Tom Select (account combobox and other compact selects)
      |   ──────────────────────────────────────────────── */
      |
      |
      |   /* zebra #cceeff #e3f2fd #cceeff */
      |   .ts-dropdown .option:nth-child(even) { background-color: #e3f2fd  !important; }
      |   .ts-dropdown .option:nth-child(odd)  { background-color: #ffffff !important; }
      |
      |   .ts-dropdown .option:hover,
      |   .ts-dropdown .option.active          { background-color: #F3F5EF  !important; color: #1976d2; }
      |   .ts-dropdown .option.selected        { font-weight: 600; color: #1976d2; }
      |
      |
      |   .ts-dropdown-content {
      |     max-height: var(--ts-max-height);
      |     overflow-y: auto;
      |   }
      |   .ts-dropdown .option {
      |     padding: var(--ts-option-padding-y) 0px;
      |     font-size: 11px;
      |     line-height: var(--ts-option-line-height);
      |   }
      |
      |     /* Zebra striping for the Tom Select dropdown items */
      |    .ts-dropdown .option:nth-child(even) {
      |      background-color: #eef4fb;   /* light blue — matches your combo-item.opt-even */
      |    }
      |    .ts-dropdown .option:nth-child(odd) {
      |      background-color: #ffffff;
      |    }
      |    /* Hover wins over zebra */
      |    .ts-dropdown .option:hover,
      |    .ts-dropdown .option.active {
      |      background-color: #e3f2fd !important;
      |      color: #1976d2;
      |    }
      |    /* Selected option stays highlighted even when not hovered */
      |    .ts-dropdown .option.selected {
      |      font-weight: 600;
      |      color: #1976d2;
      |    }
      |
      |    .ts-dropdown {
      |     z-index: 1000 !important;
      |   }
      |   .collapsible-section {
      |     border: 1px solid #e5e7eb;
      |     border-radius: 6px;
      |     background: #fff;
      |     margin-bottom: var(--grid-row-gap);
      |     overflow: visible;      /* ← was hidden */
      |     }
      |
      |    .combo-cell {
      |       min-width: 0;      /* allow shrink in the grid's 1fr column */
      |       width: 100%;
      |     }
      |   .combo-cell .ts-wrapper {
      |     width: 100%;
      |     max-width: var(--combo-width, 260px);
      |   }
      |   /* Tom Select control — single line: value + input on one row */
      |   .ts-wrapper.single .ts-control {
      |     display: flex;
      |     flex-wrap: nowrap;
      |     align-items: center;
      |     height: var(--ts-control-height);
      |     min-height: var(--ts-control-height);
      |     padding: 0 6px;
      |     font-size: 11px;
      |     line-height: var(--ts-control-height);
      |     box-sizing: border-box;
      |     overflow: hidden;
      |   }
      |   .ts-wrapper.single .ts-control > .item {
      |     flex: 0 1 auto;
      |     min-width: 0;
      |     max-width: calc(100% - 22px);
      |     height: var(--ts-item-line-height);
      |     line-height: var(--ts-item-line-height);
      |     font-size: 11px;
      |     overflow: hidden;
      |     text-overflow: ellipsis;
      |     white-space: nowrap;
      |   }
      |   .ts-wrapper.single .ts-control > input {
      |     flex: 1 1 40px;
      |     min-width: 0;
      |     height: var(--ts-item-line-height);
      |     line-height: var(--ts-item-line-height);
      |     font-size: 11px;
      |     padding: 0;
      |   }
      |   /* Hide the original <select> that Tom Select wraps.
      |   Tom Select sets inline `display: none` — but DaisyUI's .daisy-select or
      |   another `!important` rule can override it — this guarantees it stays hidden.
      |   */
      |   select.tomselected { display: none !important; }
      |
      |   /* Hide any original <select> that already has a Tom Select wrapper sibling —
      |   regardless of whether Tom Select added .tomselected. */
      |   .combo-cell > select {
      |     /* default hidden if a ts-wrapper follows it (Tom Select present) */
      |   }
      |   .combo-cell > .ts-wrapper + select,
      |   .combo-cell > select:has(+ .ts-wrapper) {
      |     display: none !important;
      |   }
      |
      |   /* Hide the original <select> that Tom Select has wrapped.
      |   :has() fallback for cases where the JS-inline hide is not applied
      |   (e.g. before initTomSelect runs on swapped content). */
      |
      |   .combo-cell > select:has(+ .ts-wrapper) {
      |     display: none !important;
      |   }
      |
      |   /* Configurable z-index for Tom Select dropdown (defaults to 1000).
      |   Override globally in :root, or per form via inline style:
      |     <div class="journal-query-bar" style="--ts-dropdown-z: 3000;">
      |   or on the mount:
      |     <div id="…-combined-htmx-mount" style="--ts-dropdown-z: 3000;">
      |   */
      |   .ts-dropdown {
      |     z-index: var(--ts-dropdown-z, 1000) !important;
      |   }
      |
      |   /* Each Tom Select wrapper becomes its own stacking context at a high z-index
      |   while its dropdown is open — so the dropdown floats above siblings that
      |   have their own z-index (subgrid, table wrapper, etc.). */
      |   .ts-wrapper {
      |      position: relative;
      |   }
      |   .ts-wrapper.dropdown-active {
      |     z-index: 1001;
      |   }
      |   .ts-wrapper.dropdown-active .ts-dropdown {
      |     z-index: 1002 !important;
      |   }
      |   #transaction-combined-htmx-mount,
      |   #transaction-combined-htmx-mount .htmx-page-wrapper,
      |   #transaction-combined-htmx-mount .daisy-card,
      |   #transaction-combined-htmx-mount .daisy-card-body,
      |   #transaction-combined-htmx-mount .daisy-card-content,
      |   #transaction-form,
      |   #transaction-form .collapsible-section,
      |   #financials-combined-htmx-mount,
      |   #financials-combined-htmx-mount .htmx-page-wrapper,
      |   #financials-combined-htmx-mount .daisy-card,
      |   #financials-combined-htmx-mount .daisy-card-body,
      |   #financials-combined-htmx-mount .daisy-card-content,
      |   #financials-form,
      |   #financials-form .collapsible-section {
      |     max-width: 100% !important;
      |     min-width: 0 !important;
      |     box-sizing: border-box !important;
      |   }
      |
      |   .transaction-form .ts-wrapper,
      |   .transaction-form .ts-wrapper .ts-control,
      |   .transaction-form .combo,
      |   .transaction-form .combo-trigger,
      |   #transaction-form-fmodule,
      |   #transaction-form-fmodule + *,
      |   #transaction-form-copyFrom,
      |   #transaction-form-copyFrom + * {
      |     width: 100%;
      |     max-width: var(--combo-width);
      |     min-width: 0;
      |     box-sizing: border-box;
      |   }
      |   .collapsible-content > .checkbox,
      |   .collapsible-content > input[type="checkbox"] {
      |     height: 16px;
      |     width: 16px;
      |     justify-self: start;        /* ← do not stretch/push to the right */
      |     margin: 0;
      |     align-self: center;
      |   }
      |
      |   /* Visible Tom Select control — single source of truth */
      | .ts-wrapper.single .ts-control {
      |   display: flex;
      |   flex-wrap: nowrap;
      |   align-items: center;
      |   height: var(--ts-control-height);
      |   min-height: var(--ts-control-height);
      |   padding: 0 6px;
      |   font-size: 11px;
      |   line-height: var(--ts-control-height);
      |   border: 1px solid #ccc;
      |   border-radius: 4px;
      |   background: #fff;
      |   box-sizing: border-box;
      |   overflow: hidden;
      | }
      |
      | /* Read-only mode: keep combo-field interactive (replaces filter-select hack) */
      | .form-readonly .combo-field,
      | .form-readonly .combo-field + .ts-wrapper,
      | .form-readonly .combo-field + .ts-wrapper .ts-control {
      |   pointer-events: auto !important;
      |   opacity: 1 !important;
      |   background: #ffffff !important;
      |   color: #333333 !important;
      |   border-color: #bcd9f5 !important;
      | }
      |
      |  /* ==========================================
      |   Form fields — custom (no DaisyUI classes)
      |   ========================================== */
      | :root {
      |   --field-height:   18px;   /* single-line controls */
      |   --field-font:     11px;
      |   --field-padding:  0 4px;
      |   --field-border:   1px solid #ccc;
      |   --field-radius:   3px;
      |   --ts-control-height:   18px;
      |   --ts-item-line-height: 16px;
      |   --ts-option-line-height: 14px;
      |   --ts-option-padding-y:   1px;
      |   --ts-max-height:         440px;
      | }
      |
      | /* Label */
      | .field-label {
      |   display: block;
      |   margin: 0;
      |   padding: 0;
      |   font-size: var(--field-font);
      |   line-height: 1;
      |   color: #333;
      |   white-space: nowrap;
      |   align-self: center;
      | }
      |
      | /* Inputs / selects / textareas */
      | .field-input,
      | .field-textarea,
      | .field-select,
      | .combo-field {
      |   height: var(--field-height);
      |   min-height: 0;
      |   padding: var(--field-padding);
      |   font-size: var(--field-font);
      |   line-height: var(--field-height);
      |   border: var(--field-border);
      |   border-radius: var(--field-radius);
      |   background: #fff;
      |   color: #222;
      |   box-sizing: border-box;
      |   font-family: inherit;
      | }
      |
      | .field-textarea {
      |   height: auto;
      |   min-height: var(--field-height);
      |   line-height: 1.3;
      |   resize: vertical;
      | }
      |
      | .field-input:focus,
      | .field-textarea:focus,
      | .field-select:focus {
      |   outline: none;
      |   border-color: #1976d2;
      | }
      |
      | .field-checkbox {
      |   width: 14px;
      |   height: 14px;
      |   margin: 0;
      |   accent-color: #1976d2;
      |   justify-self: start;
      |   align-self: center;
      | }
      |
      | /* Form grid — 4 columns, tight rows */
      | .collapsible-content {
      |   display: grid;
      |   grid-template-columns: max-content minmax(0, 1fr) max-content minmax(0, 1fr);
      |   column-gap: var(--grid-col-gap);
      |   row-gap: var(--grid-row-gap);
      |   align-items: center;
      |   align-content: start;
      |   background: #fafafa;
      |   padding: 4px 8px;
      | }
      |
      | .collapsible-content > input[type="hidden"] { display: none; }
      |
      | /* Tom Select visible control */
      | .ts-wrapper.single .ts-control {
      |   display: flex;
      |   flex-wrap: nowrap;
      |   align-items: center;
      |   height: var(--ts-control-height);
      |   min-height: var(--ts-control-height);
      |   padding: 0 6px;
      |   font-size: var(--field-font);
      |   line-height: var(--ts-control-height);
      |   border: var(--field-border);
      |   border-radius: var(--field-radius);
      |   background: #fff;
      |   box-sizing: border-box;
      |   overflow: hidden;
      | }
      | .ts-wrapper.single .ts-control > .item {
      |   flex: 0 1 auto;
      |   min-width: 0;
      |   max-width: calc(100% - 22px);
      |   height: var(--ts-item-line-height);
      |   line-height: var(--ts-item-line-height);
      |   font-size: var(--field-font);
      |   overflow: hidden;
      |   text-overflow: ellipsis;
      |   white-space: nowrap;
      | }
      | .ts-wrapper.single .ts-control > input {
      |   flex: 1 1 40px;
      |   min-width: 0;
      |   height: var(--ts-item-line-height);
      |   line-height: var(--ts-item-line-height);
      |   font-size: var(--field-font);
      |   padding: 0;
      | }
      |
      | /* Tom Select dropdown */
      | .ts-dropdown {
      |   font-size: var(--field-font);
      |   border: var(--field-border);
      |   border-radius: var(--field-radius);
      |   background: #fff;
      |   max-height: var(--ts-max-height);
      |   overflow-y: auto;
      |   z-index: var(--ts-dropdown-z, 1000);
      | }
      | .ts-dropdown .option {
      |   padding: var(--ts-option-padding-y) 6px;
      |   line-height: var(--ts-option-line-height);
      |   font-size: var(--field-font);
      | }
      |   .ts-dropdown .option:nth-child(even) { background: #eef4fb; }
      |   .ts-dropdown .option:hover,
      |   .ts-dropdown .option.active        { background: #e3f2fd; color: #1976d2; }
      |  .ts-dropdown .option.selected      { font-weight: 600; color: #1976d2; }
      |
      |   #financials-form-sec-header.collapsible-section {
      |     background: #f4f9ff !important;
      |     border-color: #bcd9f5 !important;
      |   }
      |   #financials-form-sec-header > .collapsible-summary {
      |     background: linear-gradient(135deg, #e6f2fc 0%, #d6e9fb 100%) !important;
      |     color: #1e4e7a !important;
      |     border-bottom: 1px solid #bcd9f5;
      |   }
      |   #financials-form-sec-header > .collapsible-content {
      |     background: #eaf4fe !important;
      |   }
      |
      |   /* 1. Ensure zero td padding (more specific than .htmx-subgrid …) */
      |.subgrid-block .htmx-subgrid .htmx-subgrid-table th,
      |.subgrid-block .htmx-subgrid .htmx-subgrid-table td {
      |  padding: 0 !important;
      |  line-height: 1;
      |  vertical-align: middle;
      |}
      |
      |/* 2. All controls inside the subgrid: same height, no radius */
      |.subgrid-block .field-input,
      |.subgrid-block .combo-field,
      |.subgrid-block .ts-wrapper.single .ts-control,
      |.subgrid-block .calc-cell {
      |  height: 16px;
      |  min-height: 16px;
      |  line-height: 16px;
      |  padding: 0 3px;
      |  border-radius: 0;
      |  margin: 0;
      |  box-sizing: border-box;
      |  font-size: 11px;
      |}
      |
      |/* 3. Computed cells were 26px via --grid-input-height */
      |.subgrid-block .calc-cell {
      |  height: 16px;
      |  line-height: 16px;
      |}
      |
      | /* 4. Action button was unstyled after dropping daisy-btn */
      |   .subgrid-block .subgrid-actions {
      |     padding: 0 !important;
      |     vertical-align: middle;
      | }
      |   .subgrid-block .subgrid-actions .field-btn {
      |      height: 16px;
      |     min-height: 16px;
      |     line-height: 16px;
      |     padding: 0 4px;
      |     margin: 0;
      |     border-radius: 0;
      |     font-size: 11px;
      |   }
      |
      |   /* 5. Keep one divider between columns instead of two borders (optional) */
      |   .subgrid-block .field-input,
      |   .subgrid-block .combo-field,
      |   .subgrid-block .calc-cell {
      |     border-width: 0 1px 0 0;
      |   }
      |   /* All subgrid header rows: same fixed height, single line */
      |   .htmx-subgrid .htmx-subgrid-table thead th,
      |   .subgrid-block .htmx-subgrid .htmx-subgrid-table thead th {
      |     height: 20px;              /* set the shared height (pick 18–22px) */
      |     min-height: 20px;
      |     line-height: 20px;
      |     padding: 0 4px;            /* no vertical padding */
      |     font-size: 11px;
      |     font-weight: 600;
      |     vertical-align: middle;
      |     white-space: nowrap;       /* prevent 2-line labels from growing the row */
      |     overflow: hidden;
      |     text-overflow: ellipsis;
      |     box-sizing: border-box;
      |   }
      |   .pac-page-body { width: 100%; max-width: none; margin: 0; padding: 0; }
      |
      |   tfoot.pac-summary-foot tr.pac-sum-row > td {
      |     font-weight: 600;
      |     background: #f6f1fd;
      |     border-top: 1.5px solid #cdb8ec;
      |     padding: 2px 6px;
      |     white-space: nowrap;
      |     vertical-align: middle;
      |   }
      |   tfoot.pac-summary-foot tr.pac-sum-row > td.num-cell {
      |     text-align: right;
      |     font-variant-numeric: tabular-nums;
      |   }
      |   tfoot.pac-summary-foot tr.pac-sum-row > td.pac-sum-label {
      |     text-align: right;
      |     font-weight: 700;
      |     color: #4a2b7a;
      |   }
      |   table.daisy-table.htmx-table-fixed,
      |   table.htmx-daisy-table { table-layout: fixed; }
      |
      |   /* Summary row inside <tbody> (last row) */
      |   tr.pac-sum-row > td {
      |     font-weight: 600;
      |     background: #f6f1fd;
      |     border-top: 1.5px solid #cdb8ec;
      |     padding: 2px 6px;
      |     white-space: nowrap;
      |     vertical-align: middle;
      |     position: sticky;
      |     bottom: 0;                 /* sticks to the bottom of the scroll container, if you like */
      |     z-index: 1;
      |   }
      |   tr.pac-sum-row > td.num-cell {
      |     text-align: right;
      |     font-variant-numeric: tabular-nums;
      |   }
      |   tr.pac-sum-row > td.pac-sum-label {
      |     text-align: right;
      |     font-weight: 700;
      |     color: #4a2b7a;
      |   }
      |   table.daisy-table tbody > tr.pac-sum-row:hover > td {
      |     background: #f6f1fd !important;
      |   }
      |
      |
      |   /* PAC summary row — sticky, bold, tinted */
      |   table.daisy-table tbody > tr.pac-sum-row > td {
      |     font-weight: 700;
      |     background: #f6f1fd;
      |     border-top: 1.5px solid #cdb8ec;
      |     padding: 2px 6px;
      |     white-space: nowrap;
      |     vertical-align: middle;
      |     position: sticky;
      |     bottom: 0;
      |     z-index: 2;
      |   }
      |   table.daisy-table tbody > tr.pac-sum-row > td.num-cell {
      |     text-align: right;
      |     font-variant-numeric: tabular-nums;
      |   }
      |   table.daisy-table tbody > tr.pac-sum-row > td.pac-sum-label {
      |     text-align: right;
      |     color: #4a2b7a;
      |   }
      |   table.daisy-table tbody > tr.pac-sum-row:nth-child(even) > td,
      |   table.daisy-table tbody > tr.pac-sum-row:nth-child(odd)  > td,
      |   table.daisy-table tbody > tr.pac-sum-row:hover > td {
      |     background: #f6f1fd !important;
      |   }
      |
      |  /* List height — driven by --table-scroll-max (per page class or :root default) */
      |   .daisy-table-scroll {
      |     max-height: var(--table-scroll-max) !important;
      |     overflow-y: auto;
      |   }
      |
      |   /* Transaction / Financials: tighter gap between the header section and the subgrid header */
      |   .transaction-form .collapsible-section,
      |   .financials-form .collapsible-section {
      |     border-bottom: none;
      |     margin-bottom: 0;
      |   }
      |   .transaction-form .collapsible-content,
      |   .financials-form .collapsible-content {
      |      padding-bottom: 0;
      |   }
      |   .transaction-form .subgrid-block .htmx-subgrid,
      |   .financials-form .subgrid-block .htmx-subgrid {
      |     border-top: none;
      |   }
      |""".stripMargin
