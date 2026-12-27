package views.components

import forms.Fields
import models.PetType
import play.api.data.Form
import play.api.data.Forms.single
import views.ViewSpecBase
import views.html.components.Radios

class RadiosSpec extends ViewSpecBase {

  private val view = inject[Radios]
  private val form = Form(single("petType" -> Fields.choice("petType")(PetType.withCode, _.code)))
  private val options = Seq("cat" -> "petType.cat", "dog" -> "petType.dog")

  cataloguePage(staticPage("Radios")(view(form("petType"), "petType", options))) {

    "offer each option, with none chosen" in inEachLanguage { _ =>
      render(view(form("petType"), "petType", options)) must display(
        radioGroup("petType").legendIs("petType").withOptions(options*),
        noCssSelector("input[checked]"),
        noErrors
      )
    }

    "show what was chosen" in {
      render(view(form.fill(PetType.Dog)("petType"), "petType", options)) must display(
        radioGroup("petType").selectedIs("dog")
      )
    }

    "give the first option the id an error links to, and announce the error" in {
      val page = render(view(form.bind(Map.empty[String, String])("petType"), "petType", options))

      page must displayOnly(fieldError("petType", "petType.error.required"))
      page.css("input").ids mustBe List("petType", "petType-2")
      page.css("fieldset").attr("aria-describedby") mustBe Some("petType-error")
    }
  }
}
