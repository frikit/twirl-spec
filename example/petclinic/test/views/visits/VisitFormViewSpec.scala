package views.visits

import controllers.routes.{OwnerController, VisitController}
import forms.VisitForm
import play.api.data.Form
import models.VisitDetails
import play.twirl.api.Html
import support.Clinic.{clock, jean, max, samantha}
import views.ViewSpecBase
import views.html.visits.VisitFormView

class VisitFormViewSpec extends ViewSpecBase {

  private val view = inject[VisitFormView]
  private val form = new VisitForm(clock)()

  private def page(form: Form[VisitDetails]): Html = view(form, jean, samantha)

  private def on(day: String, month: String, year: String) =
    Map("date.day" -> day, "date.month" -> month, "date.year" -> year)

  catalogue(staticPage("VisitFormView, for a pet's first visit")(view(form, jean, max)))

  cataloguePage(
    formPage(
      "VisitFormView",
      form,
      "part of a date" -> on("4", "", ""),
      "a date that is not real" -> on("4", "13", "2027"),
      "a date in the past" -> on("26", "3", "2027"),
      "a reason too long" -> Map("description" -> "x" * 256)
    )(page)
  ) {

    "ask when the visit is and what it is for" in inEachLanguage { _ =>
      render(page(form)) must display(
        title("addVisit.title"),
        captionText("Samantha"),
        heading("addVisit.heading"),
        backLink.to(OwnerController.show(jean.id).url),
        formPostsTo(VisitController.create(jean.id, samantha.id).url),
        dateInput("date").legendIs("date").hinted("date.hint"),
        element("date"),
        textInput("description").labelled("description").hinted("description.hint"),
        submitButton("addVisit.submit"),
        noErrors
      )
    }

    "list the pet's visits so far" in inEachLanguage { lang =>
      render(page(form)) must display(
        content("addVisit.previous"),
        columnHeaders("addVisit.previous.date", "addVisit.previous.description"),
        tableRow(if (lang.code == "cy") "1 Ionawr 2013" else "1 January 2013", "rabies shot")
      )
      render(view(form, jean, max)) must display(noCssSelector("table"))
    }

    "say what is missing" in {
      render(page(form.bind(Map.empty[String, String]))) must display(
        errorTitlePrefix,
        errorSummary("date" -> "date.error.required", "description" -> "description.error.required"),
        fieldError("date", "date.error.required"),
        fieldError("description", "description.error.required")
      )
    }

    "have had everything it shows asserted" in {
      render(page(form)) must assertEverything
    }
  }
}
