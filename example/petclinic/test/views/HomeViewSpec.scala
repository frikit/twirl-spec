package views

import controllers.routes.{OwnerController, VetController}
import views.html.HomeView

class HomeViewSpec extends ViewSpecBase {

  private val view = inject[HomeView]

  cataloguePage(staticPage("HomeView")(view())) {

    "say what the service is for, and where to start" in inEachLanguage { _ =>
      render(view()) must display(
        title("home.title"),
        heading("home.heading"),
        paragraph("home.intro"),
        link("home.findOwner").to(OwnerController.find.url),
        link("home.registerOwner").to(OwnerController.newOwner.url),
        link("home.vets").to(VetController.list().url),
        noBackLink
      )
    }

    "have had everything it shows asserted" in {
      render(view()) must assertEverything
    }
  }
}
