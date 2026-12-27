package views

import io.github.frikit.rdg.scaladsl.*
import io.github.frikit.rdg.scalatest.RdgSuite
import io.github.frikit.twirlspec.TwirlSpec
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.data.Form
import play.api.data.Forms.{single, text}
import views.Generated.Applicant

/** The name page shown again with what the user entered, for names that
  * random-data-generator makes: each test draws from its own seeded session,
  * and a failing test prints its seed with the command that replays it.
  */
class NameViewRedisplaySpec extends AnyWordSpec with Matchers with TwirlSpec with RdgSuite {

  private val view = inject[views.html.NameView]
  private val form: Form[String] = Form(single("value" -> text))

  "the name page shown again" should {

    "keep the name the user entered" in {
      val name = rdg[Applicant].fullName

      render(view(form.bind(Map("value" -> name)))) must display(
        textInput("value").labelled("name.heading").withValue(name)
      )
    }

    "keep each of several names as it was entered" in {
      rdgList[Applicant](5).map(_.fullName).foreach { name =>
        renderPage(view(form.bind(Map("value" -> name)))).css("input#value").attrs("value") mustBe List(name)
      }
    }
  }
}
