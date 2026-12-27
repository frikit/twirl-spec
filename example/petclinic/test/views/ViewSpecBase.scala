package views

import io.github.frikit.twirlspec.i18n.TranslationConfig
import io.github.frikit.twirlspec.{GovukServiceChecks, PageCatalogue, TwirlSpec}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import support.Clinic.{james, jean, jeff, linda, max, samantha}

/** What every view's spec is built on: the service's own application, every rule under each check, and the
  * catalogue that makes a test of each rule in each language.
  */
trait ViewSpecBase extends AnyWordSpec with Matchers with TwirlSpec with GovukServiceChecks with PageCatalogue {

  // a name is the same in every language
  override def translationConfig: TranslationConfig = TranslationConfig(sameTextIsFine =
    Set(jean, jeff).map(_.details.fullName) ++ Set(samantha, max).map(_.details.name) ++ Set(james, linda).map(_.fullName)
  )
}
