package views.components

import views.ViewSpecBase
import views.html.components.SuccessBanner

class SuccessBannerSpec extends ViewSpecBase {

  private val view = inject[SuccessBanner]

  cataloguePage(staticPage("SuccessBanner")(view(Some("addPet.success")))) {

    "say what was done, and be announced at once" in inEachLanguage { _ =>
      render(view(Some("addPet.success"))) must display(
        notificationBanner("addPet.success"),
        elementWithText("success-title", "success.title"),
        role("alert").named("success.title")
      )
    }

    "show nothing when nothing was done" in {
      view(None).body.trim mustBe empty
    }
  }
}
