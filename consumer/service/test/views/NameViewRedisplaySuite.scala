package views

import io.github.frikit.rdg.munitsupport.RdgSuite
import io.github.frikit.rdg.scaladsl.*
import io.github.frikit.twirlspec.TwirlSuite
import play.api.data.Form
import play.api.data.Forms.{single, text}
import views.Generated.Applicant

/** The same page shown again, from an MUnit suite: RdgSuite gives each test its own seeded session and reports the
  * seed of a failing test with the command that replays it.
  */
class NameViewRedisplaySuite extends TwirlSuite with RdgSuite {

  private val view = inject[views.html.NameView]
  private val form: Form[String] = Form(single("value" -> text))

  test("NameView keeps the name the user entered") {
    val name = rdg[Applicant].fullName

    assertDisplays(
      renderPage(view(form.bind(Map("value" -> name)))),
      textInput("value").labelled("name.heading").withValue(name)
    )
  }
}
