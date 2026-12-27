package views

import play.api.data.{Field, FormError}
import play.api.i18n.Messages

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** What the templates share that is not markup. */
object ViewHelpers {

  /** `7 September 2010`, with the month in the page's language. */
  def longDate(date: LocalDate)(implicit messages: Messages): String =
    date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", messages.lang.toLocale))

  /** The ids of what a screen reader reads after a field's name: its hint, then its error. */
  def describedBy(field: Field, hint: Option[String]): Option[String] = {
    val ids = hint.map(_ => s"${field.name}-hint") ++ field.error.map(_ => s"${field.name}-error")
    Option.when(ids.nonEmpty)(ids.mkString(" "))
  }

  def errorText(error: FormError)(implicit messages: Messages): String = messages(error.message, error.args*)
}
