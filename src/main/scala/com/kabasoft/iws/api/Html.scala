package com.kabasoft.iws.api

object Html:
  def esc(s: String | Null): String =
    if (s == null) ""
    else s.replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;")

  def getX(prefix: String, modelid: Int, company: String, formHtml: String, listHtml: String,
           maxWidth: String = "max-w-5xl"): String =
    s"""
       |<style>${HtmxCss.grid}</style>
       |<div class="container mx-auto $maxWidth">
       |  <div class="htmx-page-wrapper">
       |
       |    ${HtmxToolbar.render(prefix, modelid, company)}
       |
       |    <div id="$prefix-form-card" class="daisy-card bg-base-100 shadow-sm">
       |      <div class="daisy-card-body compact">
       |        <div class="daisy-card-content">
       |          $formHtml
       |        </div>
       |      </div>
       |    </div>
       |
       |    <div id="$prefix-list-card" class="daisy-card bg-base-100 shadow-sm">
       |      <div class="daisy-card-body compact">
       |        <div class="daisy-card-content ${prefix}-list-page">$listHtml</div>
       |      </div>
       |    </div>
       |
       |  </div>
       |</div>
       |""".stripMargin