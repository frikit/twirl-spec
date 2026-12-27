package views.owners

import controllers.routes.{OwnerController, PetController, VisitController}
import play.api.i18n.Lang
import support.Clinic.{jean, jeff, max, samantha}
import views.ViewSpecBase
import views.html.owners.OwnerView

class OwnerViewSpec extends ViewSpecBase {

  private val view = inject[OwnerView]

  catalogue(
    staticPage("OwnerView, with no pets")(view(jeff)),
    staticPage("OwnerView, after a change")(view(jean, success = Some("editOwner.success")))
  )

  cataloguePage(staticPage("OwnerView")(view(jean))) {

    "show the owner's details" in inEachLanguage { _ =>
      render(view(jean)) must display(
        title("owner.title"),
        caption("owner.caption"),
        headingText("Jean Coleman"),
        backLink.to(OwnerController.find.url),
        within("#owner-details")(
          summaryList("address" -> "105 N. Lake St.", "city" -> "Monona", "telephone" -> "6085552654")
        ),
        link("owner.edit").to(OwnerController.edit(jean.id).url),
        subheading("owner.pets"),
        link("owner.addPet").to(PetController.newPet(jean.id).url),
        noContent("owner.noPets")
      )
    }

    "show each pet, with its visits" in {
      render(view(jean)) must display(
        within("#pet-7")(
          headingAtLevel(3, literal("Samantha")),
          summaryList(
            "petType" -> "Cat",
            "birthDate" -> "4 September 2012",
            "owner.visits" -> "1 January 2013: rabies shot 4 January 2013: spayed"
          ),
          link("owner.editPet", "Samantha").to(PetController.edit(jean.id, samantha.id).url),
          link("owner.addVisit", "Samantha").to(VisitController.newVisit(jean.id, samantha.id).url)
        ),
        within("#pet-8")(
          headingAtLevel(3, literal("Max")),
          summaryList("petType" -> "Hamster", "birthDate" -> "6 August 2012", "owner.visits" -> "None"),
          link("owner.editPet", "Max").to(PetController.edit(jean.id, max.id).url),
          link("owner.addVisit", "Max").to(VisitController.newVisit(jean.id, max.id).url)
        )
      )
    }

    "write a date in the page's language" in inLanguage(Lang("cy")) {
      render(view(jean)) must display(contentText("4 Medi 2012"))
    }

    "say when there are no pets" in inEachLanguage { _ =>
      render(view(jeff)) must display(paragraph("owner.noPets"), noCssSelector(".govuk-summary-card"))
    }

    "say what has just been done" in inEachLanguage { _ =>
      render(view(jean, success = Some("editOwner.success"))) must display(notificationBanner("editOwner.success"))
    }

    "have had everything it shows asserted" in {
      render(view(jean)) must assertEverything
    }
  }
}
