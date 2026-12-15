package com.kabasoft.iws.api

import com.kabasoft.iws.domain.User

object UserListView:

  private def columns = List(
    HtmxTable.Column("id",        I18n.t("id"),         Some("60px"),  resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("userName",  I18n.t("username"),   None,          resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("firstName", I18n.t("first.name"), None,          resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("lastName",  I18n.t("last.name"),  None,          resizable = true, filter = HtmxTable.FilterKind.Text),
    HtmxTable.Column("email",     I18n.t("email"),      Some("150px"), resizable = true, filter = HtmxTable.FilterKind.Text)
  )

  def render(
              page:         HtmxTable.Page[User],
              company:      String,
              query:        String,
              filterValues: Map[String, String] = Map.empty,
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
      filterValues = filterValues,
      rowMode      = rowMode,
      rowId        = (u: User) => u.id.toString,
      selectionKey = s"user:$company"
    )