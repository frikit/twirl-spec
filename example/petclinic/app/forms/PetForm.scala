package forms

import forms.Fields.{choice, date, requiredText}
import models.{PetDetails, PetType}
import play.api.data.Form
import play.api.data.Forms.mapping

import java.time.{Clock, LocalDate}
import javax.inject.Inject

class PetForm @Inject() (clock: Clock) {

  def apply(): Form[PetDetails] = Form(
    mapping(
      "name" -> requiredText("name", maxLength = 30),
      "birthDate" -> date("birthDate")
        .verifying("birthDate.error.future", !_.isAfter(LocalDate.now(clock))),
      "petType" -> choice("petType")(PetType.withCode, _.code)
    )(PetDetails.apply)(details => Some(Tuple.fromProductTyped(details)))
  )
}
