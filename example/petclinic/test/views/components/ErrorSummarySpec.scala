package views.components

import play.api.data.Form
import play.api.data.Forms.{single, text}
import play.twirl.api.{Html, HtmlFormat}
import views.ViewSpecBase
import views.html.components.{ErrorSummary, TextInput}

class ErrorSummarySpec extends ViewSpecBase {

  private val summary = inject[ErrorSummary]
  private val textInput = inject[TextInput]
  private val form = Form(single("city" -> text))
  private val withError = form.withError("city", "city.error.tooLong", 80)

  // beside the field its link goes to, as a page has it
  private def fragment: Html = HtmlFormat.fill(Seq(summary(withError), textInput(withError("city"), label = "city")))

  cataloguePage(staticPage("ErrorSummary")(fragment)) {

    "list each error, with its arguments" in inEachLanguage { _ =>
      render(fragment) must display(errorSummaryTitle(), errorSummaryContaining("city", "city.error.tooLong", 80))
    }

    "link to the control given for a field made of several" in {
      renderPage(summary(withError, controls = Map("city" -> "city.first"))).errorSummaryLinks.map(_._1) mustBe
        List("city.first")
    }

    "show nothing without an error" in {
      summary(form).body.trim mustBe empty
    }
  }
}
