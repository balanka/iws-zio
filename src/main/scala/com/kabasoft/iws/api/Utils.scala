package com.kabasoft.iws.api

import pdi.jwt.{Jwt, JwtAlgorithm, JwtClaim}
import zio.ZIO
import zio.http.{Handler, HandlerAspect, Header, Headers, Request, Response}
import java.time.Clock
import scala.util.Try

object Utils {
  //private val defaultLifeSpan = 2*365*24*60*60L // 2 years
  private val SECRET_KEY = "secretKey"
  //private val SECRET_KEY = "PqRwLF2rhHe8J22oBeHy_9"
  private val never = Long.MaxValue-1000
  implicit val clock: Clock = Clock.systemUTC

  def jwtEncode(username: String, liveSpan: Long =never, key: String = SECRET_KEY): String =
     Jwt.encode(JwtClaim(subject = Some(username)).issuedNow.expiresIn(liveSpan), key, JwtAlgorithm.HS512)
  
  def jwtDecode(token: String): Option[JwtClaim] = 
        val result = Jwt.decode(token, SECRET_KEY, Seq(JwtAlgorithm.HS512)).toOption
        println(s"jwtDecodedX  $result")
        result


  def jwtDecode(token: String, key: String): Try[JwtClaim] =
     val result = Jwt.decode(token, key, Seq(JwtAlgorithm.HS512))
     println(s"jwtDecodedY  $result")
     result

  val bearerAuthWithContext2: HandlerAspect[Any, String] =
    HandlerAspect.interceptIncomingHandler(Handler.fromFunctionZIO[Request] { request =>
      val tokenOpt: Option[String] =
        request.header(Header.Authorization) match
          case Some(Header.Authorization.Bearer(t)) => Some(t.value.asString)
          case _ =>
            request.cookie("iws_session").map(_.content) // ← the cookie set by login

      tokenOpt match
        case Some(token) =>
          ZIO.fromTry(jwtDecode(token, SECRET_KEY))
            .orElseFail(Response.unauthorized("Invalid or expired token"))
            .flatMap(claim =>
              ZIO.fromOption(claim.subject)
                .orElseFail(Response.unauthorized("Missing subject")))
            .map(subject => (request, subject))
        case None =>
          ZIO.fail(
            Response.unauthorized
              .addHeaders(Headers(Header.WWWAuthenticate.Bearer(realm = "Access"))))
    })
  val bearerAuthWithContext2OLD: HandlerAspect[Any, String] =
    HandlerAspect.interceptIncomingHandler(Handler.fromFunctionZIO[Request] { request =>
      request.header(Header.Authorization) match {
        case Some(Header.Authorization.Bearer(token)) =>
          ZIO
            .fromTry(jwtDecode(token.value.asString, SECRET_KEY))
            .orElseFail(Response.badRequest("Invalid or expired token!"))
            .flatMap(claim => ZIO.fromOption(claim.subject).orElseFail(Response.badRequest("Missing subject claim!")))
            .map(u => (request, u))

        case _ => ZIO.fail(Response.unauthorized.addHeaders(Headers(Header.WWWAuthenticate.Bearer(realm = "Access"))))
      }
    })
  val bearerAuthWithContext: HandlerAspect[Any, String] =
    HandlerAspect.interceptIncomingHandler(Handler.fromFunctionZIO[Request] { request =>
      request.header(Header.Authorization) match
        case Some(Header.Authorization.Bearer(token)) =>
          ZIO.logInfo(s"token.value.asString >>>>>>${token.value.asString}")*>
          ZIO
            .fromTry(jwtDecode(token.value.asString, SECRET_KEY))
            .orElseFail(Response.badRequest(s"Invalid or expired token! 400  value:${token.value.asString} "))
            .flatMap(claim => ZIO.logInfo(s"claim >>>>>>n ${claim}")*>ZIO.fromOption(claim.subject)
              .orElseFail(Response.badRequest(s"Missing subject claim! 400 ${claim}")))
            .map(u => (request, u))

        case _ => ZIO.fail(Response.unauthorized.addHeaders(Headers(Header.WWWAuthenticate.Bearer(realm = "Access"))))
    })
}
