package com.kabasoft.iws.api

import com.kabasoft.iws.domain.Masterfile

object MasterfileListView:

  private val columns = List(
    HtmxTable.Column("id",          "Id",          Some("100px"), resizable = true),
    HtmxTable.Column("name",        "Name",        None,          resizable = true),
    HtmxTable.Column("description", "Description", None,          resizable = true),
    HtmxTable.Column("parent",      "Parent",      Some("100px"), resizable = true)
  )

  def render(
              page:         HtmxTable.Page[Masterfile],
              modelid:      Int,
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty
            ): String =
    HtmxTable.render(
      path         = s"/html/masterfile-list/$modelid/$company",
      columns      = columns,
      p            = page,
      rowCells     = m => List(m.id, m.name, m.description, m.parent),
      detailUrl    = (m: Masterfile) => s"/html/masterfile/${m.id}/${m.modelid}/${m.company}",
      query        = query,
      filterValues = filterValues,
      rowMode      = HtmxTable.RowMode.Fetch("#masterfile-form"), // All masterfiles target the same form ID
      rowId        = (m: Masterfile) => m.id,
      selectionKey = s"masterfile:$modelid:$company"
    )