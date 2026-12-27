package forms

import forms.Fields.requiredText
import models.OwnerDetails
import play.api.data.Form
import play.api.data.Forms.mapping
import play.api.data.validation.Constraints.pattern

object OwnerForm {

  def apply(): Form[OwnerDetails] = Form(
    mapping(
      "firstName" -> requiredText("firstName", maxLength = 30),
      "lastName" -> requiredText("lastName", maxLength = 30),
      "address" -> requiredText("address", maxLength = 255),
      "city" -> requiredText("city", maxLength = 80),
      "telephone" -> requiredText("telephone", maxLength = 20)
        .transform[String](_.replace(" ", ""), identity)
        .verifying(pattern("[0-9]{10}".r, error = "telephone.error.digits"))
    )(OwnerDetails.apply)(details => Some(Tuple.fromProductTyped(details)))
  )
}
