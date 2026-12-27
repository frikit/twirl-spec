package forms

import forms.Fields.{date, requiredText}
import models.VisitDetails
import play.api.data.Form
import play.api.data.Forms.mapping

import java.time.{Clock, LocalDate}
import javax.inject.Inject

class VisitForm @Inject() (clock: Clock) {

  def apply(): Form[VisitDetails] = Form(
    mapping(
      "date" -> date("date")
        .verifying("date.error.past", !_.isBefore(LocalDate.now(clock))),
      "description" -> requiredText("description", maxLength = 255)
    )(VisitDetails.apply)(details => Some(Tuple.fromProductTyped(details)))
  )
}
