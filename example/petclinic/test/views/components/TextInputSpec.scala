package views.components

import play.api.data.Form
import play.api.data.Forms.{single, text}
import views.ViewSpecBase
import views.html.components.TextInput

class TextInputSpec extends ViewSpecBase {

  private val view = inject[TextInput]
  private val form = Form(single("telephone" -> text))
  private val withError = form.fill("12").withError("telephone", "telephone.error.digits")

  cataloguePage(staticPage("TextInput")(view(form("telephone"), "telephone", hint = Some("telephone.hint")))) {

    "have a label and a hint" in inEachLanguage { _ =>
      render(view(form("telephone"), "telephone", hint = Some("telephone.hint"))) must display(
        textInput("telephone").labelled("telephone").hinted("telephone.hint").ofType("text"),
        noErrors
      )
    }

    "announce nothing more when it has no hint" in {
      render(view(form("telephone"), "telephone")) must display(noCssSelector("[aria-describedby]"))
    }

    "keep what was entered, and announce its hint and then its error" in {
      val page = render(view(withError("telephone"), "telephone", hint = Some("telephone.hint"), inputType = "tel"))

      page must displayOnly(
        textInput("telephone").withValue("12").ofType("tel"),
        fieldError("telephone", "telephone.error.digits")
      )
      page.css("#telephone").attr("aria-describedby") mustBe Some("telephone-hint telephone-error")
    }
  }
}
