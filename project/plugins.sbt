
addSbtPlugin("ch.epfl.scala" % "sbt-bloop" % "2.1.3")
addSbtPlugin("com.eed3si9n" % "sbt-assembly" % "2.3.1")        // Confirm availability of sbt 2.x version, check releases
addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.11.3") // Confirmed sbt 2.x support[citation:11]
addSbtPlugin("org.scalameta" % "sbt-scalafmt" % "2.6.1")       // Newer version, check sbt 2.x support status
addSbtPlugin("ch.epfl.scala" % "sbt-scalafix" % "0.14.9")      // Confirmed sbt 2.x support[citation:13]
addSbtPlugin("ch.epfl.scala" % "sbt-bloop" % "2.1.3")          // Bloop also needs a version that supports sbt 2.x
addSbtPlugin("org.scalameta" % "sbt-native-image" % "0.4.0")   // Same as above
