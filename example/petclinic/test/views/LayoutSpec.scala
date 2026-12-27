package views

import controllers.routes.{HomeController, LanguageController, OwnerController, VetController}
import io.github.frikit.twirlspec.i18n.TranslationConfig
import play.api.i18n.Lang
import play.api.test.FakeRequest
import play.twirl.api.Html
import views.html.Layout

/** What every page has around it, which no other spec has to repeat. */
class LayoutSpec extends ViewSpecBase {

  private val layout = inject[Layout]
  private val content = Html("<h1>Pets</h1>")

  // the heading stands for a page's own content, which its own spec sees translated
  override def translationConfig: TranslationConfig = TranslationConfig(sameTextIsFine = Set("Pets"))

  // here the whole page is the layout's, not only <main>
  override def coverageScope: String = "body"

  cataloguePage(staticPage("Layout")(layout("Pets")(content))) {

    "name the service, and link to its pages" in inEachLanguage { _ =>
      render(layout("Pets")(content)) must display(
        serviceName(),
        link("service.name").to(HomeController.show.url),
        link("skip.link").to("#main-content"),
        link("nav.owners").to(OwnerController.find.url),
        link("nav.vets").to(VetController.list().url),
        element("navigation"),
        element("main-content"),
        content("footer.example"),
        languageToggle,
        noBackLink
      )
    }

    "offer the other language" in {
      render(layout("Pets")(content)) must display(linkText("Cymraeg").to(LanguageController.switchTo("cy").url))
      inLanguage(Lang("cy")) {
        render(layout("Pets")(content)) must display(linkText("English").to(LanguageController.switchTo("en").url))
      }
    }

    "title the page, and say when it has errors" in {
      renderPage(layout("Pets")(content)).title mustBe "Pets - PetClinic"
      renderPage(layout("Pets", hasErrors = true)(content)).title mustBe "Error: Pets - PetClinic"
    }

    "link back where a page has somewhere to go back to" in {
      render(layout("Pets", back = Some(HomeController.show))(content)) must display(
        backLink.to(HomeController.show.url)
      )
    }

    "mark the page the user is on" in {
      val onVets = FakeRequest("GET", VetController.list().url)
      render(layout("Vets")(content)(onVets, messages)).css("[aria-current=page]").texts mustBe List("Vets")
    }

    "have had everything it shows asserted" in {
      render(layout("Pets")(content)) must assertEverything
    }
  }
}
