package forms

import play.api.data.Forms.{default, of, text}
import play.api.data.format.Formatter
import play.api.data.validation.{Constraint, Invalid, Valid}
import play.api.data.{FormError, Mapping}

import java.time.LocalDate
import scala.util.Try

/** The kinds of field the forms are made of. A field's messages are named after it: `city.error.required`. */
object Fields {

  /** Words the user has to enter, without the spaces around them, up to a length. */
  def requiredText(field: String, maxLength: Int): Mapping[String] =
    default(text, "")
      .transform[String](_.trim, identity)
      .verifying(Constraint[String] { (value: String) =>
        if (value.isEmpty) Invalid(s"$field.error.required")
        else if (value.length > maxLength) Invalid(s"$field.error.tooLong", maxLength)
        else Valid
      })

  /** One of a set of choices, submitted as a code. */
  def choice[A](field: String)(withCode: String => Option[A], code: A => String): Mapping[A] = of(new Formatter[A] {
    def bind(key: String, data: Map[String, String]): Either[Seq[FormError], A] =
      data.get(key).flatMap(withCode).toRight(Seq(FormError(key, s"$field.error.required")))

    def unbind(key: String, value: A): Map[String, String] = Map(key -> code(value))
  })

  /** A date in three boxes, `field.day`, `field.month` and `field.year`. */
  def date(field: String): Mapping[LocalDate] = of(new Formatter[LocalDate] {
    def bind(key: String, data: Map[String, String]): Either[Seq[FormError], LocalDate] = {
      val parts = DateParts.map(part => data.get(s"$key.$part").map(_.trim).filter(_.nonEmpty))
      val entered = parts.flatten

      if (entered.isEmpty) Left(Seq(FormError(key, s"$field.error.required")))
      else if (entered.size < DateParts.size) Left(Seq(FormError(key, s"$field.error.incomplete")))
      else
        Try {
          val Seq(day, month, year) = entered.map(_.toInt): @unchecked
          LocalDate.of(year, month, day)
        }.toOption.filter(_.getYear >= EarliestYear).toRight(Seq(FormError(key, s"$field.error.real")))
    }

    def unbind(key: String, value: LocalDate): Map[String, String] = Map(
      s"$key.day" -> value.getDayOfMonth.toString,
      s"$key.month" -> value.getMonthValue.toString,
      s"$key.year" -> value.getYear.toString
    )
  })

  private val DateParts = Seq("day", "month", "year")

  /** A year before this is a slip of the finger, such as 26 for 2026. */
  private val EarliestYear = 1900
}
