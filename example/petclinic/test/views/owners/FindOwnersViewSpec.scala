package views.owners

import controllers.routes.{HomeController, OwnerController}
import forms.FindOwnersForm
import views.ViewSpecBase
import views.html.owners.FindOwnersView

class FindOwnersViewSpec extends ViewSpecBase {

  private val view = inject[FindOwnersView]
  private val form = FindOwnersForm()
  private val noneFound = form.fill("Zz").withError("lastName", "findOwners.lastName.error.none")

  // leaving the name empty is allowed, so its one error comes from the search and not from the form
  catalogue(staticPage("FindOwnersView, with nobody found")(view(noneFound)))

  cataloguePage(staticPage("FindOwnersView")(view(form))) {

    "ask for a last name" in inEachLanguage { _ =>
      render(view(form)) must display(
        title("findOwners.title"),
        heading("findOwners.heading"),
        backLink.to(HomeController.show.url),
        formGetsFrom(OwnerController.search().url),
        textInput("lastName").labelled("findOwners.lastName").hinted("findOwners.lastName.hint"),
        submitButton("findOwners.submit"),
        link("findOwners.register").to(OwnerController.newOwner.url),
        noErrors
      )
    }

    "say when nobody is found, keeping the name" in inEachLanguage { _ =>
      render(view(noneFound)) must display(
        errorTitlePrefix,
        errorSummary("lastName" -> "findOwners.lastName.error.none"),
        fieldError("lastName", "findOwners.lastName.error.none"),
        textInput("lastName").withValue("Zz")
      )
    }

    "have had everything it shows asserted" in {
      render(view(form)) must assertEverything
    }
  }
}
