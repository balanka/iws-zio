package com.kabasoft.iws
import com.kabasoft.iws.healthcheck.expose
import com.kabasoft.iws.api.LoginRoutes.loginRoutes
import com.kabasoft.iws.config.AppConfig
import com.kabasoft.iws.resources.AppResources
import zio.interop.catz.*
import cats.effect.std.Console
import org.typelevel.otel4s.trace.TracerProvider
import com.kabasoft.iws.config.appConfig
import com.kabasoft.iws.api.AccountEndpoint.AccountRoutes
import com.kabasoft.iws.api.ArticleEndpoint.articleRoutes
import com.kabasoft.iws.api.AssetEndpoint.assetRoutes
import com.kabasoft.iws.api.BankStmtEndpoint.bankStmtRoutes
import com.kabasoft.iws.api.JournalEndpoint.journalRoutes
import com.kabasoft.iws.api.PacEndpoint.pacRoutes
import com.kabasoft.iws.api.CompanyEndpoint.companyRoutes
import com.kabasoft.iws.api.CustomerEndpoint.customerRoutes
import com.kabasoft.iws.api.EmployeeEndpoint.employeeRoutes
import com.kabasoft.iws.api.FModuleEndpoint.fmoduleRoutes
import com.kabasoft.iws.api.FinancialsEndpoint.financialsRoutes
import com.kabasoft.iws.api.ImportFileEndpoint.importFileRoutes
import com.kabasoft.iws.api.InventoryJournalEndpoint.inventoryJournalRoutes
import com.kabasoft.iws.api.MasterfileEndpoint.masterfileRoutes
import com.kabasoft.iws.api.ModuleEndpoint.moduleRoutes
import com.kabasoft.iws.api.PayrollEndpoint.payrollRoutes
import com.kabasoft.iws.api.PermissionEndpoint.permissionRoutes
import com.kabasoft.iws.api.PartnerEndpoint.partnerRoutes
import com.kabasoft.iws.api.RoleEndpoint.roleRoutes
import com.kabasoft.iws.api.SalaryItemEndpoint.salaryItemRoutes
import com.kabasoft.iws.api.PayrollTaxRangeEndpoint.payrollTaxRoutes
import com.kabasoft.iws.api.StockEndpoint.stockRoutes
import com.kabasoft.iws.api.StoreEndpoint.storeRoutes
import com.kabasoft.iws.api.SupplierEndpoint.supplierRoutes
import com.kabasoft.iws.api.TransactionEndpoint.transactionRoutes
import com.kabasoft.iws.api.UserEndpoint.userRoutes
import com.kabasoft.iws.api.Utils.bearerAuthWithContext2
import com.kabasoft.iws.api.ApartmentEndpoint.apartmentRoutes
import com.kabasoft.iws.api.RoomEndpoint.roomRoutes
import com.kabasoft.iws.api.RealEstateEndpoint.realEstateRoutes
import com.kabasoft.iws.api.FloorEndpoint.floorRoutes
import com.kabasoft.iws.api.{PacCombinedPage, InventoryJournalCombinedPage, InventoryJournalHtmxEndpoint
  , JournalCombinedPage, JournalHtmxEndpoint, LocaleMiddleware}
import com.kabasoft.iws.api.VatEndpoint.vatRoutes
import com.kabasoft.iws.repository.*
import com.kabasoft.iws.service.*
import zio.*
import zio.http.Server.Config
import zio.http.Server

import java.lang.System
import java.time.Clock
import java.util
import scala.annotation.nowarn
import scala.language.postfixOps
given TracerProvider[Task] = TracerProvider.noop
import com.kabasoft.iws.api.{AccountCombinedPage, AccountHtmlEndpoint, AccountPage, ArticleCombinedPage
  , ArticleHtmlEndpoint, ArticlePage, AssetCombinedPage, AssetHtmlEndpoint, BusinessPartnerCombinedPage
  , BusinessPartnerHtmlEndpoint, CompanyCombinedPage, CompanyHtmlEndpoint, ContactCombinedPage, ContactHtmlEndpoint
  , FinancialsCombinedPage, FinancialsHtmlEndpoint, FmoduleCombinedPage, FmoduleHtmlEndpoint, FormLists
  , MasterfileCombinedPage, MasterfileHtmlEndpoint, PartnerHtmlEndpoint, PartnerPage, PermissionCombinedPage
  , PermissionHtmlEndpoint, StoreCombinedPage, StoreHtmlEndpoint, TransactionCombinedPage, TransactionHtmlEndpoint
  , UserCombinedPage, UserHtmlEndpoint, VatCombinedPage, PacHtmxEndpoint, VatHtmlEndpoint}
object IwsApp extends ZIOAppDefault {
  
  implicit val clock: Clock = Clock.systemUTC
  val env: util.Map[String, String] = System.getenv()
  val api_hostName_env: String = env.get("IWS_API_HOST")
  val web_hostName_env: String = env.get("IWS_WEB_HOST")
  val api_port_env: String = env.get("IWS_API_PORT")
  val api_hostName_prop: String = System.getProperty("IWS_API_HOST")
  val web_hostName_prop: String = System.getProperty("IWS_WEB_HOST")
  val api_port_prop: String = System.getProperty("IWS_API_PORT")
  val api_hostName: String = if (api_hostName_env == null || api_hostName_env.isEmpty ) api_hostName_prop else  api_hostName_env
  val web_hostName: String = if (web_hostName_env == null || web_hostName_env.isEmpty ) web_hostName_prop else  web_hostName_env
  val api_port: Int = if (api_port_env == null || api_port_env.isEmpty) api_port_prop.toInt else api_port_env.toInt


  println("api-hostName>>> " + api_hostName + " api_host Port >>>" + api_port)
  println("web-hostName>>> " + web_hostName )
  private val serverLayer: ZLayer[Any, Throwable, Server] = {
    implicit val trace: Trace = Trace.empty
    ZLayer.succeed(
      Config.default.binding(api_hostName, api_port)
    ) >>> Server.live
  }


  private val httpApp = (AccountRoutes++assetRoutes ++ supplierRoutes++ customerRoutes ++ moduleRoutes ++ companyRoutes
   ++ bankStmtRoutes++transactionRoutes ++fmoduleRoutes++employeeRoutes++articleRoutes++salaryItemRoutes
   ++ importFileRoutes++payrollRoutes++pacRoutes++journalRoutes++payrollRoutes++masterfileRoutes++stockRoutes
   ++ userRoutes++permissionRoutes++payrollTaxRoutes++ financialsRoutes++roleRoutes++vatRoutes++storeRoutes
   ++ inventoryJournalRoutes++partnerRoutes++apartmentRoutes++roomRoutes++realEstateRoutes++floorRoutes)
  
  @nowarn val run: ZIO[Any & ZIOAppArgs & Scope, Any, Any] =
    given Console[Task] = Console.make[Task]
    val appResourcesL: ZLayer[AppConfig, Throwable, AppResources] = ZLayer.scoped(
      for
        config <- ZIO.service[AppConfig]
        res <- AppResources.make(config.postgreSQL).toScopedZIO
      yield res
    )
    ZIO.logInfo(s"Starting http server") *>
      Server
        .serve(
        loginRoutes
        ++ expose
          ++ (
          BusinessPartnerHtmlEndpoint.routes ++ BusinessPartnerCombinedPage.routes
          ++ CompanyHtmlEndpoint.routes ++ CompanyCombinedPage.routes
          ++ PartnerPage.routes ++ PartnerHtmlEndpoint.routes
          ++ AccountPage.routes  ++ AccountHtmlEndpoint.routes++ AccountCombinedPage.routes
          ++ ArticlePage.routes ++ ArticleHtmlEndpoint.routes ++ ArticleCombinedPage.routes
          ++ VatCombinedPage.routes ++ VatHtmlEndpoint.routes
          ++ ContactCombinedPage.routes ++ ContactHtmlEndpoint.routes
          ++ StoreCombinedPage.routes ++ StoreHtmlEndpoint.routes
          ++ VatCombinedPage.routes ++ VatHtmlEndpoint.routes
          ++ ContactCombinedPage.routes ++ ContactHtmlEndpoint.routes
          ++ PermissionCombinedPage.routes ++ PermissionHtmlEndpoint.routes
          ++ AssetCombinedPage.routes ++ AssetHtmlEndpoint.routes
          ++ UserCombinedPage.routes ++ UserHtmlEndpoint.routes
          ++ AssetCombinedPage.routes ++ AssetHtmlEndpoint.routes
          ++ FmoduleCombinedPage.routes ++ FmoduleHtmlEndpoint.routes
          ++ TransactionHtmlEndpoint.routes ++ TransactionCombinedPage.routes
          ++ FinancialsHtmlEndpoint.routes ++  FinancialsCombinedPage.routes
          ++ JournalCombinedPage.routes ++ JournalHtmxEndpoint.routes
          ++InventoryJournalCombinedPage.routes ++ InventoryJournalHtmxEndpoint.routes
          ++ PacCombinedPage.routes ++ PacHtmxEndpoint.routes
            // ── masterfile wildcard LAST ──
            ++ MasterfileHtmlEndpoint.routes  ++ MasterfileCombinedPage.routes
          //++ I18HtmlEndpoint.routes
          ).@@(LocaleMiddleware.layer)
          ++ (httpApp @@ bearerAuthWithContext2)
        )
        .provide(
          serverLayer,
          appResourcesL.project(_.postgres),
          appResourcesL,
          FormLists.cacheLayer,
          appConfig,
          ArticleRepositoryLive.live,
          PacServiceLive.live,
          AssetRepositoryLive.live,
          AssetsServiceLive.live,
          AccountServiceLive.live,
          AccountRepositoryLive.live,
          BankAccountRepositoryLive.live,
          PartnerRepositoryLive.live,
          CompanyRepositoryLive.live,
          CustomerRepositoryLive.live,
          PayrollTaxRangeRepositoryLive.live,
          EmployeeRepositoryLive.live,
          EmployeeServiceLive.live,
          MasterfileRepositoryLive.live,
          SupplierRepositoryLive.live,
          StoreRepositoryLive.live,
          StockRepositoryLive.live,
          ImportFileRepositoryLive.live,
          ModuleRepositoryLive.live,
          FModuleRepositoryLive.live,
          RoleRepositoryLive.live,
          PermissionRepositoryLive.live,
          BankStatementRepositoryLive.live,
          FinancialsRepositoryLive.live,
          PacRepositoryLive.live,
          UserRepositoryLive.live,
          VatRepositoryLive.live,
          SalaryItemRepositoryLive.live,
          JournalRepositoryLive.live,
          BankStatementServiceLive.live,
          FinancialsServiceLive.live,
          PostFinancialsTransactionRepositoryLive.live,
          PostTransactionRepositoryLive.live,
          TransactionRepositoryLive.live,
          TransactionServiceLive.live,
          TransactionLogRepositoryLive.live,
          PostOrderLive.live,
          PostSalesOrderLive.live,
          PostGoodreceivingLive.live,
          PostBillOfDeliveryLive.live,
          PostCustomerInvoiceLive.live,
          PostSupplierInvoiceLive.live,
          PostStockTransferLive.live,
          PostStocktakeLive.live,
          PostConsumptionLive.live,
          ApartmentRepositoryLive.live,
          RoomRepositoryLive.live,
          FloorRepositoryLive.live,
          RealEstateRepositoryLive.live,
        ).<*( ZIO.logInfo(s"http server started successfully!!!!"))
}
