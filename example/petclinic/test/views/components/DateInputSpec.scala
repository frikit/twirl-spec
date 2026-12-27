package views.components

import forms.Fields
import play.api.data.Form
import play.api.data.Forms.single
import views.ViewSpecBase
import views.html.components.DateInput

import java.time.LocalDate

class DateInputSpec extends ViewSpecBase {

  private val view = inject[DateInput]
  private val form = Form(single("birthDate" -> Fields.date("birthDate")))

  cataloguePage(staticPage("DateInput")(view(form("birthDate"), "birthDate", "birthDate.hint"))) {

    "have a box for each part, under one legend" in inEachLanguage { _ =>
      render(view(form("birthDate"), "birthDate", "birthDate.hint")) must display(
        dateInput("birthDate").legendIs("birthDate").hinted("birthDate.hint"),
        textInput("birthDate.day").labelled("date.day"),
        textInput("birthDate.month").labelled("date.month"),
        textInput("birthDate.year").labelled("date.year"),
        noErrors
      )
    }

    "show the date it is given" in {
      render(view(form.fill(LocalDate.of(2012, 9, 4))("birthDate"), "birthDate", "birthDate.hint")) must display(
        formValues("birthDate.day" -> "4", "birthDate.month" -> "9", "birthDate.year" -> "2012")
      )
    }

    "announce its hint and then its error" in {
      val wrong = form.bind(Map("birthDate.day" -> "31", "birthDate.month" -> "2", "birthDate.year" -> "2012"))
      val page = render(view(wrong("birthDate"), "birthDate", "birthDate.hint"))

      page must displayOnly(fieldError("birthDate", "birthDate.error.real"))
      page.css("fieldset").attr("aria-describedby") mustBe Some("birthDate-hint birthDate-error")
      page.css("#birthDate .govuk-input--error").elements must have size 3
    }
  }
}
