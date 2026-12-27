package views.owners

import controllers.routes.OwnerController
import forms.OwnerForm
import models.OwnerDetails
import play.api.data.Form
import play.twirl.api.Html
import support.Clinic.jean
import views.ViewSpecBase
import views.html.owners.OwnerFormView

class OwnerFormViewSpec extends ViewSpecBase {

  private val view = inject[OwnerFormView]
  private val form = OwnerForm()

  private def register(form: Form[OwnerDetails]): Html =
    view(form, "registerOwner", OwnerController.create, back = OwnerController.find)

  private def edit(form: Form[OwnerDetails]): Html =
    view(form, "editOwner", OwnerController.update(jean.id), back = OwnerController.show(jean.id))

  private val tooLong =
    Map("firstName" -> 31, "lastName" -> 31, "address" -> 256, "city" -> 81, "telephone" -> 21).map {
      case (field, length) => field -> "9" * length
    }

  catalogue(formPage("OwnerFormView, changing an owner", form)(edit))

  cataloguePage(
    formPage(
      "OwnerFormView",
      form,
      "everything too long" -> tooLong,
      "a telephone number with letters" -> Map("telephone" -> "60855510AB")
    )(register)
  ) {

    "ask for a new owner's details" in inEachLanguage { _ =>
      render(register(form)) must display(
        title("registerOwner.title"),
        heading("registerOwner.heading"),
        backLink.to(OwnerController.find.url),
        formPostsTo(OwnerController.create.url),
        textInput("firstName").labelled("firstName"),
        textInput("lastName").labelled("lastName"),
        textInput("address").labelled("address"),
        textInput("city").labelled("city"),
        textInput("telephone").labelled("telephone").hinted("telephone.hint").ofType("tel"),
        submitButton("registerOwner.submit"),
        noErrors
      )
    }

    "show an owner's details to change" in inEachLanguage { _ =>
      render(edit(form.fill(jean.details))) must display(
        title("editOwner.title"),
        heading("editOwner.heading"),
        backLink.to(OwnerController.show(jean.id).url),
        formPostsTo(OwnerController.update(jean.id).url),
        formValues(
          "firstName" -> "Jean",
          "lastName" -> "Coleman",
          "address" -> "105 N. Lake St.",
          "city" -> "Monona",
          "telephone" -> "6085552654"
        ),
        submitButton("editOwner.submit")
      )
    }

    "say which details are missing" in {
      render(register(form.bind(Map.empty[String, String]))) must display(
        errorTitlePrefix,
        errorSummary(
          Seq("firstName", "lastName", "address", "city", "telephone")
            .map(field => field -> s"$field.error.required")*
        ),
        fieldError("firstName", "firstName.error.required"),
        fieldError("telephone", "telephone.error.required")
      )
    }

    "have had everything it shows asserted" in {
      render(register(form)) must assertEverything
    }
  }
}
