/*
 * Copyright 2026 frikiT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import sbt.*

object LibDependencies {

  // Compiled against the oldest supported Play on purpose: `Provided` means the consumer supplies its own, and
  // building against the oldest 3.0.x keeps the artifact usable by every consumer on that line.
  private val playVersion = "3.0.0"
  private val jsoupVersion = "1.24.1"
  private val scalatestVersion = "3.2.20"

  /** Provided dependencies are not transitive, so every module that touches
    * Play or ScalaTest types has to declare them, not just the core.
    */
  val shared: Seq[ModuleID] = Seq(
    "org.playframework" %% "play" % playVersion % Provided,
    "org.playframework" %% "play-test" % playVersion % Provided,
    "org.playframework" %% "play-guice" % playVersion % Provided,
    "org.scalatest" %% "scalatest" % scalatestVersion
  )

  /** The core also signs a CSRF token onto the request `TwirlSpec` renders
    * with, using `play-filters-helpers`, which a Play application built with
    * the Play sbt plugin already has. `TwirlSpec` checks for it before using
    * it.
    */
  val core: Seq[ModuleID] = shared ++ Seq(
    "org.playframework" %% "play-filters-helpers" % playVersion % Provided,
    "org.jsoup" % "jsoup" % jsoupVersion
  )

  val rules: Seq[ModuleID] = shared

  /** MUnit, which the MUnit module's suite extends, so a consumer's MUnit
    * resolves upward to at least this.
    */
  val munit: Seq[ModuleID] = shared ++ Seq("org.scalameta" %% "munit" % "1.3.6")
  val messages: Seq[ModuleID] = shared

  private val randomDataGeneratorVersion = "0.2.0"

  /** random-data-generator, which the core's tests render the test views with.
    * Only the tests use it, and `PomWithoutTests` keeps it out of the POM.
    */
  val coreTests: Seq[ModuleID] = Seq(
    "io.github.frikit" %% "random-data-generator-scala" % randomDataGeneratorVersion % Test,
    "io.github.frikit" %% "random-data-generator-scalatest" % randomDataGeneratorVersion % Test
  )

}
