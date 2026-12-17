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

import io.github.frikit.rdg.scaladsl.*
import io.github.frikit.rdg.scalatest.RdgSuite
import io.github.frikit.twirlspec.GeneratedData.{Answer, Applicant, nameForm}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import testviews.deep.html.nestedView
import testviews.html.{
  checkAnswersView,
  companionView,
  nameView,
  objectView,
  radioView,
  repeatedView
}

/** Every test view that takes data, rendered with what random-data-generator
  * makes rather than with one fixed name. Each test draws from its own seeded
  * session, and a failing test prints its seed with the command that replays
  * it.
  */
class GeneratedViewsSpec
    extends AnyWordSpec
    with Matchers
    with Bilingual
    with RdgSuite {

  private val name = inject[nameView]
  private val radio = inject[radioView]
  private val checkAnswers = inject[checkAnswersView]
  private val companion = inject[companionView]

  "the name page" should {

    "show the names it was filled with" in {
      val applicant = rdg[Applicant]
      val filled = nameForm.fill((applicant.firstName, applicant.lastName))
      render(name(filled)) must display(
        textInput("firstName").withValue(applicant.firstName),
        textInput("lastName").withValue(applicant.lastName),
        noErrors
      )
    }
  }

  "the radio page" should {

    "ask about the person it names, in English and in Welsh" in {
      val person = rdg[Applicant].fullName
      val asked = expectations(
        title("livesInUk.title", person),
        radioGroup("value").legendIs("livesInUk.heading", person)
      )
      render(radio(person)) must display(asked)
      inLanguage(welsh)(render(radio(person)) must display(asked))
    }

    "keep the answer it was given" in {
      val answer = rdg[Answer]
      val group = radioGroup("value")
      render(radio(rdg[Applicant].fullName, answer.selected)) must display(
        answer.selected.fold(group.nothingSelected)(group.selectedIs(_))
      )
    }
  }

  "the check your answers page" should {

    "list each answer with its change link" in {
      val applicant = rdg[Applicant]
      render(
        checkAnswers(applicant.fullName, applicant.dateOfBirthShown)
      ) must display(
        summaryRow("checkAnswers.name")
          .withValue(applicant.fullName)
          .withChangeLinkTo("/change/name"),
        summaryRow("checkAnswers.dob")
          .withValue(applicant.dateOfBirthShown)
          .withChangeLinkTo("/change/dob")
      )
    }
  }

  "a fragment" should {

    "show the name it is given, whichever way it is built" in {
      val person = rdg[Applicant].fullName
      render(objectView(person)).css("p").text mustBe person
      render(nestedView(person)).css("p").text mustBe person
      render(companion(person)).css("p").text mustBe
        s"$person ${languages.size}"
    }

    "show several names in the order they are given" in {
      val people = rdgList[Applicant](3).map(_.fullName)
      render(repeatedView(people*)).css("p").text mustBe people.mkString(", ")
    }
  }
}
