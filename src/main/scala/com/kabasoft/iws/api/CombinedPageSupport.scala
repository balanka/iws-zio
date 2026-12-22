package com.kabasoft.iws.api

import com.kabasoft.iws.domain.AppError.RepositoryError
import zio._
import zio.http._

/**
 * Rendering + routing for "*CombinedPage" endpoints.
 * Loading is delegated entirely to FormLists (single loader).
 */
object CombinedPageSupport:

  /**
   * Build the body HTML for a combined page.
   * `renderForm(lang, company, data, initialModelid)` renders the form.
   *
   * The returned HTML is prefixed with `<style>${HtmxCss.grid}</style>` so the
   * combined page carries the current fragment CSS (Tom Select, density, etc.) —
   * same as `Html.getX` does for the pages that don't go through this support.
   */
  def buildBody(
                 prefix: String,
                 parentModelId: Int,
                 company: String,
                 data: FormLists.FormData,
                 title: String,
                 formId: String,
                 newFormUrl: String,
                 newFormInclude: String,
                 listPlaceholderId: String,
                 listPlaceholderText: String,
                 showEdit: Boolean,
                 lang: String,
                 renderForm: (String, String, FormLists.FormData, Int) => String
               ): String =

    I18n.withLocale(lang) {
      val initialModelid =
        data.fmodules.headOption.map(_.id).getOrElse(parentModelId)

      val formHtml = renderForm(lang, company, data, initialModelid)

      val translatedPlaceholder = I18n.t(listPlaceholderText)

      val listHtml =
        s"""<div id="$listPlaceholderId"
           |     class="p-4 text-center text-gray-500">
           |  $translatedPlaceholder
           |</div>""".stripMargin

      val toolbarHtml = HtmxToolbar.render(
        prefix, parentModelId, company,
        newFormUrl = newFormUrl, newFormInclude = newFormInclude, showEdit = showEdit)

      // ── inject the current fragment CSS ─────────────────────────────
      val body = HtmxCombinedLayout.render(
        prefix = prefix,
        title = s"$company/$title",
        toolbarHtml = toolbarHtml,
        formHtml = formHtml,
        listHtml = listHtml)

      s"""<style>${HtmxCss.grid}</style>$body"""
    }

  /**
   * Base variant: load via FormLists.loadBase, routes for full page + fragment.
   */
  def routesBase(
                  fullPathSegment:     String,
                  fragmentPathSegment: String,
                  parentModelId:       Int,
                  title:               String,
                  formId:              String,
                  newFormUrl:          String,
                  newFormInclude:      String,
                  listPlaceholderId:   String,
                  listPlaceholderText: String,
                  renderForm:          (String, String, FormLists.FormData, Int) => String
                ): Routes[FormLists.BaseEnv & FormLists.Cache, Response] =

    def build(company: String, lang: String): ZIO[FormLists.BaseEnv & FormLists.Cache, RepositoryError, String] =
      FormLists.loadBase(company, parentModelId).map { data =>
        buildBody(
          prefix             = title.toLowerCase,
          parentModelId      = parentModelId,
          company            = company,
          data               = data,
          title              = title,
          formId             = formId,
          newFormUrl         = newFormUrl,
          newFormInclude     = newFormInclude,
          listPlaceholderId  = listPlaceholderId,
          listPlaceholderText= listPlaceholderText,
          showEdit           = false,
          lang               = lang,
          renderForm         = renderForm)
      }

    val pageGet: Route[FormLists.BaseEnv & FormLists.Cache, Response] =
      Method.GET / fullPathSegment / string("company") ->
        handler { (company: String, req: Request) =>
          val lang = req.cookie("locale").map(_.content).getOrElse("en")
          build(company, lang)
            .map(bodyHtml => HtmxResponse.htmlNoCache(HtmxPage.renderRaw(title, bodyHtml)))
            .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
        }

    val fragmentGet: Route[FormLists.BaseEnv & FormLists.Cache, Response] =
      Method.GET / "html" / fragmentPathSegment / string("company") ->
        handler { (company: String, req: Request) =>
          val lang = req.cookie("locale").map(_.content).getOrElse("en")
          build(company, lang)
            .map(bodyHtml => HtmxResponse.htmlNoCache(bodyHtml))
            .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
        }

    Routes(pageGet, fragmentGet) @@ Middleware.debug

  /**
   * With-articles-and-vats variant: load via FormLists.loadWithArticlesAndVats.
   */
  def routesWithArticlesAndVats(
                                 fullPathSegment:     String,
                                 fragmentPathSegment: String,
                                 parentModelId:       Int,
                                 title:               String,
                                 formId:              String,
                                 newFormUrl:          String,
                                 newFormInclude:      String,
                                 listPlaceholderId:   String,
                                 listPlaceholderText: String,
                                 renderForm:          (String, String, FormLists.FormData, Int) => String
                               ): Routes[FormLists.WithArticlesAndVats & FormLists.Cache, Response] =

    def build(company: String, lang: String)
    : ZIO[FormLists.WithArticlesAndVats & FormLists.Cache, RepositoryError, String] =
      FormLists.loadWithArticlesAndVats(company, parentModelId).map { data =>
        buildBody(
          prefix             = title.toLowerCase,
          parentModelId      = parentModelId,
          company            = company,
          data               = data,
          title              = title,
          formId             = formId,
          newFormUrl         = newFormUrl,
          newFormInclude     = newFormInclude,
          listPlaceholderId  = listPlaceholderId,
          listPlaceholderText= listPlaceholderText,
          showEdit           = false,
          lang               = lang,
          renderForm         = renderForm)
      }

    val pageGet: Route[FormLists.WithArticlesAndVats & FormLists.Cache, Response] =
      Method.GET / fullPathSegment / string("company") ->
        handler { (company: String, req: Request) =>
          val lang = req.cookie("locale").map(_.content).getOrElse("en")
          build(company, lang)
            .map(bodyHtml => HtmxResponse.htmlNoCache(HtmxPage.renderRaw(title, bodyHtml)))
            .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
        }

    val fragmentGet: Route[FormLists.WithArticlesAndVats & FormLists.Cache, Response] =
      Method.GET / "html" / fragmentPathSegment / string("company") ->
        handler { (company: String, req: Request) =>
          val lang = req.cookie("locale").map(_.content).getOrElse("en")
          build(company, lang)
            .map(bodyHtml => HtmxResponse.htmlNoCache(bodyHtml))
            .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
        }

    Routes(pageGet, fragmentGet) @@ Middleware.debug