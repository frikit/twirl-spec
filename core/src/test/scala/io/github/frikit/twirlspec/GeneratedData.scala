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

package io.github.frikit.twirlspec

import play.api.data.Form
import play.api.data.Forms.{mapping, text}

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What a user tells the test views, made by random-data-generator: `rdg[A]`
  * reads the field names, so `firstName` and `lastName` come from its name
  * lists and `dateOfBirth` is a date.
  */
object GeneratedData {

  final case class Applicant(
      firstName: String,
      lastName: String,
      dateOfBirth: LocalDate
  ) {
    def fullName: String = s"$firstName $lastName"

    /** The date as a check your answers page shows it: 27 March 1993. */
    def dateOfBirthShown: String =
      dateOfBirth.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK))
  }

  /** The answer to a yes or no question, or no answer yet. The boxed Boolean is
    * what tells the generator the type: Scala records Option[Boolean] in the
    * class file as Option[Object].
    */
  final case class Answer(livesInUk: Option[java.lang.Boolean]) {

    /** The value of the radio the answer selects. */
    def selected: Option[String] = livesInUk.map(_.toString)
  }

  /** The name page's form, with nothing bound. */
  val nameForm: Form[(String, String)] =
    Form(
      mapping("firstName" -> text, "lastName" -> text)(Tuple2.apply)(t =>
        Some((t._1, t._2))
      )
    )
}
