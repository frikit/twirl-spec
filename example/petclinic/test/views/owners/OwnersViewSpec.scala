package views.owners

import controllers.routes.OwnerController
import models.PageOf
import support.Clinic.{jean, jeff}
import views.ViewSpecBase
import views.html.owners.OwnersView

class OwnersViewSpec extends ViewSpecBase {

  private val view = inject[OwnersView]
  private val onlyPage = PageOf(Seq(jeff, jean), number = 1, total = 2)
  private val secondPage = PageOf(Seq(jeff, jean), number = 2, total = 7)

  catalogue(staticPage("OwnersView, on a later page")(view(secondPage, "")))

  cataloguePage(staticPage("OwnersView")(view(onlyPage, ""))) {

    "list the owners with their pets" in inEachLanguage { _ =>
      render(view(onlyPage, "")) must display(
        title("owners.title"),
        heading("owners.heading"),
        backLink.to(OwnerController.find.url),
        paragraph("owners.showing", 1, 2, 2),
        elementWithText("owners-table", "owners.table"),
        columnHeaders("owners.name", "owners.address", "owners.city", "owners.telephone", "owners.pets"),
        tableRow("Jeff Black", "1450 Oak Blvd.", "Monona", "6085555387", messages("owners.noPets")),
        tableRow("Jean Coleman", "105 N. Lake St.", "Monona", "6085552654", "Samantha, Max"),
        linkText("Jeff Black").to(OwnerController.show(jeff.id).url),
        linkText("Jean Coleman").to(OwnerController.show(jean.id).url),
        noCssSelector(".govuk-pagination")
      )
    }

    "keep the name searched for on every page of a longer list" in {
      render(view(secondPage, "C")) must display(
        paragraph("owners.showing", 6, 7, 7),
        link("pagination.previous").to(OwnerController.search("C", 1).url)
      )
    }

    "have had everything it shows asserted" in {
      render(view(onlyPage, "")) must assertEverything
    }
  }
}
