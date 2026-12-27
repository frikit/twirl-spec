// Play services built against twirl-spec as a service gets it: the artifacts
// `publishLocal` made, on the Scala, `-release` and Play a service builds with.
// CI runs it on the combinations in .github/workflows/ci.yml; locally:
//
//   sbt 'set ThisBuild / version := "0.0.0-EXAMPLE"' publishLocal
//   cd example && sbt test
val twirlSpecVersion = sys.props.getOrElse("twirlspec.version", "0.0.0-EXAMPLE")
val randomDataGeneratorVersion = "0.2.0"

ThisBuild / scalaVersion := sys.props.getOrElse("example.scala", "3.3.7")
// Many service builds compile with -release 11 unless they say otherwise.
ThisBuild / scalacOptions ++= Seq(
  "-release",
  sys.props.getOrElse("example.release", "11")
)

val specDependencies = Seq(
  guice,
  "org.playframework" %% "play-test" % play.core.PlayVersion.current % Test,
  "io.github.frikit" %% "twirl-spec-all" % twirlSpecVersion % Test
)

/** The example to read: a PetClinic with a database, forms, two languages and a spec for every view. */
lazy val petclinic = (project in file("petclinic"))
  .enablePlugins(PlayScala)
  .settings(
    libraryDependencies ++= specDependencies ++ Seq(
      jdbc,
      evolutions,
      "org.playframework.anorm" %% "anorm" % "3.1.0",
      "com.h2database" % "h2" % "2.6.260",
      "org.webjars.npm" % "govuk-frontend" % "6.6.0"
    ),
    // a report of each run, at target/twirl-spec-report/index.html
    Test / testOptions += Tests.Argument(
      TestFrameworks.ScalaTest,
      "-C",
      "io.github.frikit.twirlspec.TwirlSpecReporter"
    ),
    // `sbt coverage petclinic/test petclinic/coverageReport` fails under 100%.
    // The compiler skips a block too large to measure and only warns, which
    // would leave a view out of that 100%, so the warning is an error.
    scalacOptions += "-Wconf:msg=Skipping coverage instrumentation:e",
    coverageExcludedPackages := "router\\..*;controllers\\.Reverse.*;controllers\\.javascript\\..*;controllers\\.routes.*",
    coverageMinimumStmtTotal := 100,
    coverageMinimumBranchTotal := 100,
    coverageFailOnMinimum := true
  )

/** The smallest service: one view, tested with ScalaTest and with MUnit. */
lazy val service = (project in file("service"))
  .enablePlugins(PlayScala)
  .settings(libraryDependencies ++= specDependencies)
  // A service may test its views with MUnit as well, beside ScalaTest.
  .settings(
    libraryDependencies += "io.github.frikit" %% "twirl-spec-munit" % twirlSpecVersion % Test
  )
  // A service may generate the data its views render, as random-data-generator does here: a
  // seed per test, printed with a replay command when the test fails.
  .settings(
    libraryDependencies ++= Seq(
      "io.github.frikit" %% "random-data-generator-scala" % randomDataGeneratorVersion % Test,
      "io.github.frikit" %% "random-data-generator-scalatest" % randomDataGeneratorVersion % Test,
      "io.github.frikit" %% "random-data-generator-munit" % randomDataGeneratorVersion % Test
    )
  )

/** A Play application built without the filters, and so without
  * play-filters-helpers: TwirlSpec has to work there too, without a token.
  */
lazy val nofilters = (project in file("nofilters"))
  .enablePlugins(PlayScala)
  .disablePlugins(play.sbt.PlayFilters)
  .settings(libraryDependencies ++= specDependencies)

lazy val root = (project in file("."))
  .aggregate(petclinic, service, nofilters)
  .settings(publish / skip := true)
