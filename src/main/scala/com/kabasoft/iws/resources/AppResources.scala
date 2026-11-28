package com.kabasoft.iws.resources

import org.typelevel.otel4s.trace.TracerProvider
import org.typelevel.otel4s.metrics.MeterProvider
import cats.effect.kernel.{Resource, Temporal}
import cats.effect.std.Console
import fs2.io.net.Network
import skunk.util.Typer
import skunk.Session
import zio.Task
import com.kabasoft.iws.config.AppConfig
import com.kabasoft.iws.config.AppConfig.PostgreSQLConfig
import zio.interop.catz.asyncInstance

case class AppResources(postgres: Resource[Task, Session[Task]])
object AppResources:
  def make(c: PostgreSQLConfig)(using TracerProvider[Task], Console[Task]): Resource[Task, AppResources] =
    mkPostgreSqlResource(c).map(pool => AppResources(pool))

  def mkPostgreSqlResource(c: PostgreSQLConfig)(using Console[Task])
  : Resource[Task, Resource[Task, Session[Task]]] = {
    given TracerProvider[Task] = TracerProvider.noop
    given MeterProvider[Task] = MeterProvider.noop
    Session.Builder[Task]
      .withHost(c.host)
      .withPort(c.port)
      .withDatabase(c.database)
      .withUserAndPassword(c.user, c.password)
      .pooled(max = 10)
  }

//object AppResources:
//  def make(c: PostgreSQLConfig)(using Tracer[Task], Console[Task]): Resource[Task, AppResources] =
//    mkPostgreSqlResource(c).map(pool => AppResources(pool))
//
//  def mkPostgreSqlResource(c: PostgreSQLConfig)(using Tracer[Task], Console[Task])
//  : Resource[Task, Resource[Task, Session[Task]]] = {
//    Session.Builder[Task]
//      .withHost(c.host)
//      .withPort(c.port)
//      .withDatabase(c.database)
//      .withUserAndPassword(c.user, c.password)
//      .pooled(max = 10)
//  }