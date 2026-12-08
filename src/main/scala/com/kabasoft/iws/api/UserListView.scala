package com.kabasoft.iws.api

import com.kabasoft.iws.domain.User

object UserListView:

  private val columns = List(
    HtmxTable.Column("id",        "Id",         Some("60px"),  resizable = true),
    HtmxTable.Column("userName",  "Username",   None,          resizable = true),
    HtmxTable.Column("firstName", "First Name", None,          resizable = true),
    HtmxTable.Column("lastName",  "Last Name",  None,          resizable = true),
    HtmxTable.Column("email",     "Email",      Some("150px"), resizable = true)
  )

  def render(
              page:         HtmxTable.Page[User],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty, // ← ADDED
              rowMode:      HtmxTable.RowMode = HtmxTable.RowMode.Fetch("#user-form"),
              detailFn:     User => String = u => s"/html/user/${u.id}/${u.modelid}/${u.company}"
            ): String =
    HtmxTable.render(
      path         = s"/html/user-list/$company",
      columns      = columns,
      p            = page,
      rowCells     = u => List(u.id.toString, u.userName, u.firstName, u.lastName, u.email),
      cellClasses  = _ => List("", "", "", "", ""),
      detailUrl    = detailFn,
      query        = query,
      filterValues = filterValues, // ← PASS DOWN
      rowMode      = rowMode,
      rowId        = (u: User) => u.id.toString,
      selectionKey = s"user:$company"
    )