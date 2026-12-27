package forms

import models.*
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.data.{Form, FormError}
import support.Clinic.{clock, jean, samantha, today}

class FieldsSpec extends AnyWordSpec with Matchers {

  private val petForm = new PetForm(clock)()
  private val visitForm = new VisitForm(clock)()

  private val pet =
    Map("name" -> "Leo", "birthDate.day" -> "7", "birthDate.month" -> "9", "birthDate.year" -> "2010", "petType" -> "cat")
  private val owner = Map(
    "firstName" -> " Jean ",
    "lastName" -> "Coleman",
    "address" -> "105 N. Lake St.",
    "city" -> "Monona",
    "telephone" -> "608 555 2654"
  )

  private def errors(form: Form[?], data: Map[String, String]): Seq[(String, String)] =
    form.bind(data).errors.map((error: FormError) => error.key -> error.message)

  "an owner" should {

    "be read without the spaces around the words or in the telephone number" in {
      OwnerForm().bind(owner).value mustBe Some(jean.details)
    }

    "need every detail, and a number of 10 digits" in {
      errors(OwnerForm(), owner - "city" + ("telephone" -> "123")) mustBe
        Seq("city" -> "city.error.required", "telephone" -> "telephone.error.digits")
      OwnerForm().bind(owner + ("city" -> "x" * 81)).errors mustBe
        Seq(FormError("city", "city.error.tooLong", Seq(80)))
    }
  }

  "a pet" should {

    "be read from its three-part date and its type's code" in {
      petForm.bind(pet).value.map(_.petType) mustBe Some(PetType.Cat)
      petForm.bind(petForm.fill(samantha.details).data).value mustBe Some(samantha.details)
    }

    "need a type the clinic knows" in {
      errors(petForm, pet + ("petType" -> "dragon")) mustBe Seq("petType" -> "petType.error.required")
    }

    "have been born, on a real date" in {
      def bornIn(year: String) = errors(petForm, pet + ("birthDate.year" -> year)).map(_._2)

      bornIn("") mustBe Seq("birthDate.error.incomplete")
      bornIn("ten") mustBe Seq("birthDate.error.real")
      bornIn("10") mustBe Seq("birthDate.error.real")
      bornIn("2027") mustBe Seq("birthDate.error.future")
      bornIn("2026") mustBe empty
    }
  }

  "a visit" should {
    "be today or later" in {
      def on(date: java.time.LocalDate) = errors(visitForm, visitForm.fill(VisitDetails(date, "rabies shot")).data)

      on(today) mustBe empty
      on(today.minusDays(1)) mustBe Seq("date" -> "date.error.past")
    }
  }
}
