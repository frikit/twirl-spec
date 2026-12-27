package views.components

import play.api.data.Form
import play.api.data.Forms.{single, text}
import views.ViewSpecBase
import views.html.components.FieldError

class FieldErrorSpec extends ViewSpecBase {

  private val fieldErrorView = inject[FieldError]
  private val form = Form(single("city" -> text))
  private val withError = form.withError("city", "city.error.required")

  "FieldError" should {

    "say what is wrong, after a prefix only a screen reader reads" in inEachLanguage { _ =>
      val error = render(fieldErrorView(withError("city")))

      error.fieldErrors mustBe Map("city" -> messageText("city.error.required"))
      error.css(".govuk-visually-hidden").texts mustBe List(messages("error.browser.title.prefix"))
    }

    "show nothing without an error" in {
      fieldErrorView(form("city")).body.trim mustBe empty
    }
  }
}
