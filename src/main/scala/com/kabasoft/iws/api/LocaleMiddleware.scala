package com.kabasoft.iws.api

import zio._
import zio.http._

object LocaleMiddleware:
  // Intercepts the incoming request, sets the locale, and passes it along
  val layer: HandlerAspect[Any, Unit] =
    HandlerAspect.interceptIncomingHandler(
      Handler.fromFunctionZIO[Request] { request =>
        val lang = request.cookie("locale").map(_.content).getOrElse("en")
        I18n.setLocale(lang)
        ZIO.succeed((request, ()))
      }
    )