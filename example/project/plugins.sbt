// The Play a service builds with. The default is the newest, which Scala
// Steward keeps current; CI also runs this build on the Play of a service
// today, which it passes as example.play.
addSbtPlugin(
  "org.playframework" % "sbt-plugin" % sys.props
    .getOrElse("example.play", "3.0.12")
)

// Holds petclinic to 100% coverage, its views included.
addSbtPlugin("org.scoverage" % "sbt-scoverage" % "2.4.5")
