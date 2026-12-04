package com.kabasoft.iws.api

import com.kabasoft.iws.domain.{Account, ModelId}
import com.kabasoft.iws.repository.AccountRepository
import zio._
import zio.http._

object AccountHtmlEndpoint:

  private def blank(company: String): Account =
    Account(
      id           = "",
      name         = "",
      description  = "",
      company      = company,
      account      = "-1",
      isDebit      = false,
      balancesheet = false,
      currency     = ""
    )

  private def applyParams(base: Account, params: Map[String, String]): Account =
    base.copy(
      name         = params.getOrElse("name",         base.name),
      description  = params.getOrElse("description",  base.description),
      account      = params.getOrElse("account",      base.account),
      currency     = params.getOrElse("currency",     base.currency),
      isDebit      = params.get("isDebit").exists(v => v == "true" || v == "on" || v == "1"),
      balancesheet = params.get("balancesheet").exists(v => v == "true" || v == "on" || v == "1"),
      company      = params.getOrElse("company",      base.company)
    )

  private val formNew: Route[AccountRepository, Response] =
    Method.GET / "html" / "account" / "new-form" / int("modelid") / string("company") ->
      handler { (modelid: Int, company: String, _: Request) =>
        AccountRepository
          .all((ModelId.ACCOUNT.modelid, company))
          .map(all => HtmxResponse.html(
            AccountFormView.render(blank(company), all, mode = "create")))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formGet: Route[AccountRepository, Response] =
    Method.GET / "html" / "account" / string("id") / int("modelid") / string("company") ->
      handler { (id: String, modelid: Int, company: String, _: Request) =>
        (for {
          acc <- AccountRepository.getById((id, modelid, company))
          all <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
        } yield HtmxResponse.html(
          AccountFormView.render(acc, all, mode = "view")))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  private val formPut: Route[AccountRepository, Response] =
    Method.PUT / "html" / "account" ->
      handler { (req: Request) =>
        (for {
          body     <- req.body.asString
          params    = HtmxResponse.parseForm(body)
          mode      = params.getOrElse("mode", "view")
          company   = params.getOrElse("company", "")
          modelid   = params.get("modelid").flatMap(_.toIntOption)
            .getOrElse(ModelId.ACCOUNT.modelid)

          existing <- if mode == "create" then ZIO.succeed(blank(company))
          else AccountRepository.getById(
            (params.getOrElse("id", ""), modelid, company))

          toSave   = applyParams(existing, params)

          _       <- if mode == "create" then AccountRepository.create(toSave)
          else AccountRepository.modify(toSave)

          fresh   <- AccountRepository.getById((toSave.id, modelid, company))
          all     <- AccountRepository.all((ModelId.ACCOUNT.modelid, company))
        } yield HtmxResponse.html(
          AccountFormView.render(fresh, all, mode = "view")))
          .catchAll(err => ZIO.succeed(HtmxResponse.errorHtml(err.toString)))
      }

  val routes: Routes[AccountRepository, Response] =
    Routes(formNew, formGet, formPut) @@ Middleware.debug