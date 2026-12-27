package views.errors

import controllers.routes.HomeController
import views.ViewSpecBase
import views.html.errors.NotFoundView

class NotFoundViewSpec extends ViewSpecBase {

  private val view = inject[NotFoundView]

  cataloguePage(staticPage("NotFoundView")(view())) {

    "say what to check" in inEachLanguage { _ =>
      render(view()) must display(
        title("notFound.title"),
        heading("notFound.heading"),
        paragraph("notFound.typed"),
        paragraph("notFound.pasted"),
        link("error.home").to(HomeController.show.url)
      )
    }

    "have had everything it shows asserted" in {
      render(view()) must assertEverything
    }
  }
}
