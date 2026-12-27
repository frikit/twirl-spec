package views.pets

import controllers.routes.{OwnerController, PetController}
import forms.PetForm
import models.{PetDetails, PetType}
import play.api.data.Form
import play.twirl.api.Html
import support.Clinic.{clock, jean, samantha}
import views.ViewSpecBase
import views.html.pets.PetFormView

class PetFormViewSpec extends ViewSpecBase {

  private val view = inject[PetFormView]
  private val form = new PetForm(clock)()

  private def add(form: Form[PetDetails]): Html = view(form, "addPet", jean, PetController.create(jean.id))
  private def edit(form: Form[PetDetails]): Html =
    view(form, "editPet", jean, PetController.update(jean.id, samantha.id))

  private def born(day: String, month: String, year: String) =
    Map("birthDate.day" -> day, "birthDate.month" -> month, "birthDate.year" -> year)

  catalogue(formPage("PetFormView, changing a pet", form)(edit))

  cataloguePage(
    formPage(
      "PetFormView",
      form,
      "a name too long" -> Map("name" -> "x" * 31),
      "part of a date" -> born("4", "9", ""),
      "a date that is not real" -> born("31", "2", "2012"),
      "a date in the future" -> born("28", "3", "2027")
    )(add)
  ) {

    "ask for a new pet's details" in inEachLanguage { _ =>
      render(add(form)) must display(
        title("addPet.title"),
        captionText("Jean Coleman"),
        heading("addPet.heading"),
        backLink.to(OwnerController.show(jean.id).url),
        formPostsTo(PetController.create(jean.id).url),
        textInput("name").labelled("name"),
        dateInput("birthDate").legendIs("birthDate").hinted("birthDate.hint"),
        radioGroup("petType").legendIs("petType").withOptions(PetType.values.toSeq.map(t => t.code -> s"petType.${t.code}")*),
        element("birthDate"),
        submitButton("addPet.submit"),
        noErrors
      )
    }

    "show a pet's details to change" in inEachLanguage { _ =>
      render(edit(form.fill(samantha.details))) must display(
        title("editPet.title"),
        heading("editPet.heading"),
        formPostsTo(PetController.update(jean.id, samantha.id).url),
        formValues(
          "name" -> "Samantha",
          "birthDate.day" -> "4",
          "birthDate.month" -> "9",
          "birthDate.year" -> "2012",
          "petType" -> "cat"
        ),
        submitButton("editPet.submit")
      )
    }

    "link each error to where it is put right" in {
      render(add(form.bind(Map.empty[String, String]))) must display(
        errorTitlePrefix,
        errorSummary(
          "name" -> "name.error.required",
          "birthDate" -> "birthDate.error.required",
          "petType" -> "petType.error.required"
        ),
        fieldError("name", "name.error.required"),
        fieldError("birthDate", "birthDate.error.required"),
        fieldError("petType", "petType.error.required")
      )
    }

    "have had everything it shows asserted" in {
      render(add(form)) must assertEverything
    }
  }
}
