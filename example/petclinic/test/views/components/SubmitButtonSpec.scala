package views.components

import views.ViewSpecBase
import views.html.components.SubmitButton

class SubmitButtonSpec extends ViewSpecBase {

  private val view = inject[SubmitButton]

  cataloguePage(staticPage("SubmitButton")(view("addPet.submit"))) {

    "say what it does, and submit once however often it is pressed" in inEachLanguage { _ =>
      render(view("addPet.submit")) must display(
        submitButton("addPet.submit"),
        cssSelector("button[data-prevent-double-click=true]")
      )
    }
  }
}
