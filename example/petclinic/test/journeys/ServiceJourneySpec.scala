package journeys

import play.api.Mode
import play.api.db.Database
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.Helpers.{REFERER, defaultAwaitTimeout, redirectLocation, route, running, writeableOf_AnyContentAsEmpty}
import play.api.test.{FakeRequest, TestServer}
import support.Browser

/** What is not about an owner: the vets, the languages and the error pages. */
class ServiceJourneySpec extends JourneySpecBase {

  "the vets" should {
    "be listed, with the first page for one that does not exist" in {
      val browser = newBrowser()
      browser.follow("Vets") must display(heading("vets.heading"), tableRow("James Carter", "None"))
      browser.follow("Next page").css("tbody tr").elements must have size 1

      Seq(0, 99).foreach { page =>
        browser.open(s"/vets?page=$page")
        browser.path mustBe "/vets"
      }
    }
  }

  "the language" should {

    "change on the page the user is on, and stay changed" in {
      val browser = newBrowser()
      browser.open("/owners?lastName=dav&page=1")

      browser.follow("Cymraeg") must display(heading("owners.heading"))
      browser.path mustBe "/owners?lastName=dav&page=1"
      browser.page.htmlLang mustBe Some("cy")
      browser.open("/vets").htmlLang mustBe Some("cy")
      browser.follow("English").htmlLang mustBe Some("en")
    }

    "lead nowhere but this service, and stay the same for one it does not have" in {
      def switchFrom(referer: (String, String)*) =
        redirectLocation(route(app, FakeRequest("GET", "/language/cy").withHeaders(referer*)).get)

      switchFrom() mustBe Some("/")
      switchFrom(REFERER -> "https://example.com//example.org/") mustBe Some("/")
      switchFrom(REFERER -> "not a url") mustBe Some("/")
      switchFrom(REFERER -> "https://example.com/vets") mustBe Some("/vets")
      newBrowser().open("/language/fr").htmlLang mustBe Some("en")
    }
  }

  "a page that does not exist" should {
    "say so, whether it is the address, the owner or the pet that is wrong" in {
      val browser = newBrowser()
      // pet 1 is there, but is not owner 2's
      Seq("/no-such-page", "/owners/9999", "/owners/9999/pets/new", "/owners/2/pets/1/edit").foreach { url =>
        browser.open(url) must display(heading("notFound.heading"))
        browser.status mustBe 404
      }
      browser.open("/owners/ada") must display(heading("notFound.heading"))
      browser.status mustBe 400
    }
  }

  "a form without its CSRF token" should {
    "be refused" in {
      val browser = newBrowser()
      browser.open("/owners/new")
      browser.submit("csrfToken" -> "") must display(heading("problem.heading"))
      browser.status mustBe 403
    }
  }

  "a fault in the service" should {
    "say sorry in production, and nothing about the fault" in {
      val production = GuiceApplicationBuilder()
        .configure(applicationConfig + ("db.default.url" -> "jdbc:h2:mem:broken;DB_CLOSE_DELAY=-1"))
        .in(Mode.Prod)
        .build()
      val server = TestServer(port = 0, production)

      running(server) {
        production.injector.instanceOf[Database].withConnection(_.createStatement().execute("DROP TABLE vets CASCADE"))
        val browser = new Browser(s"http://localhost:${server.runningHttpPort.get}", messagesApi)

        browser.open("/vets") must display(heading("problem.heading"))
        browser.status mustBe 500
        browser.page.text must not include "SELECT"
      }
    }
  }
}
