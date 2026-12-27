package views.vets

import controllers.routes.{HomeController, VetController}
import models.PageOf
import support.Clinic.{james, linda}
import views.ViewSpecBase
import views.html.vets.VetsView

class VetsViewSpec extends ViewSpecBase {

  private val view = inject[VetsView]
  private val onlyPage = PageOf(Seq(james, linda), number = 1, total = 2)
  private val firstPage = PageOf(Seq(james, linda), number = 1, total = 6)

  cataloguePage(staticPage("VetsView")(view(onlyPage))) {

    "list the vets with their specialties" in inEachLanguage { _ =>
      render(view(onlyPage)) must display(
        title("vets.title"),
        heading("vets.heading"),
        backLink.to(HomeController.show.url),
        content("vets.table"),
        columnHeaders("vets.name", "vets.specialties"),
        tableRow("James Carter", messages("vets.noSpecialties")),
        tableRow("Linda Douglas", s"${messages("specialty.dentistry")}, ${messages("specialty.surgery")}")
      )
    }

    "link to the rest of a longer list" in {
      render(view(firstPage)) must display(link("pagination.next").to(VetController.list(2).url))
    }

    "have had everything it shows asserted" in {
      render(view(onlyPage)) must assertEverything
    }
  }
}
