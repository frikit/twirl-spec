package views

import controllers.routes.HomeController
import forms.OwnerForm
import models.PageOf
import play.api.mvc.Call
import play.twirl.api.Html
import support.Clinic.{jean, linda, samantha}

import java.nio.file.{Files, Path}

/** What is asked of all the views at once, rather than of each in its own spec. */
class EveryViewSpec extends ViewSpecBase {

  // sbt runs the tests from the root of the build, and an IDE often from this project
  private val views: Path = Seq("petclinic/app/views", "app/views").map(Path.of(_)).find(Files.isDirectory(_)).get

  private val form = OwnerForm()
  private val link: Int => Call = _ => HomeController.show

  "the message files" should {
    "agree across the service's languages" in {
      messagesApi must beConsistentAcrossLanguages()
    }
  }

  "every template" should {
    "render the same from each method Twirl generates" in {
      views must haveAgreeingEntryPoints(
        form,
        form("firstName"),
        "addPet",
        false,
        None,
        Map.empty[String, String],
        Seq("cat" -> "petType.cat"),
        HomeController.show,
        link,
        Html("<p>Pets</p>"),
        jean,
        samantha,
        PageOf(Seq(jean), number = 1, total = 1),
        request,
        messages
      ).forTemplate("views.html.vets.VetsView")(PageOf(Seq(linda), number = 1, total = 1), request, messages)
    }
  }
}
