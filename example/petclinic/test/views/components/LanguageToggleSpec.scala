package views.components

import controllers.routes.LanguageController
import io.github.frikit.twirlspec.i18n.TranslationConfig
import play.api.i18n.Lang
import views.ViewSpecBase
import views.html.components.LanguageToggle

class LanguageToggleSpec extends ViewSpecBase {

  // each language is named in itself, whichever the page is in
  override def translationConfig: TranslationConfig = TranslationConfig(sameTextIsFine = Set("English", "Cymraeg"))

  private val view = inject[LanguageToggle]

  cataloguePage(staticPage("LanguageToggle")(view())) {

    "link to the other language, each named in its own" in {
      render(view()) must display(languageToggle, linkText("Cymraeg").to(LanguageController.switchTo("cy").url))
      renderPage(view()).css("[aria-current]").texts mustBe List("English")

      inLanguage(Lang("cy")) {
        render(view()) must display(languageToggle, linkText("English").to(LanguageController.switchTo("en").url))
        renderPage(view()).css("[aria-current]").texts mustBe List("Cymraeg")
      }
    }
  }
}
