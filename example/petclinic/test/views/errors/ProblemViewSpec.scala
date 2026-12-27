package views.errors

import controllers.routes.HomeController
import views.ViewSpecBase
import views.html.errors.ProblemView

class ProblemViewSpec extends ViewSpecBase {

  private val view = inject[ProblemView]

  cataloguePage(staticPage("ProblemView")(view())) {

    "say sorry, and to try again" in inEachLanguage { _ =>
      render(view()) must display(
        title("problem.title"),
        heading("problem.heading"),
        paragraph("problem.tryAgain"),
        link("error.home").to(HomeController.show.url)
      )
    }

    "have had everything it shows asserted" in {
      render(view()) must assertEverything
    }
  }
}
