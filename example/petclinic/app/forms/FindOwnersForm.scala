package forms

import play.api.data.Form
import play.api.data.Forms.{default, single, text}

/** The search for owners by last name; leaving it empty finds everyone. */
object FindOwnersForm {

  def apply(): Form[String] = Form(single("lastName" -> default(text, "")))
}
