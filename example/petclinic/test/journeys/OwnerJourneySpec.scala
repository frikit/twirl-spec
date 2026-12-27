package journeys

import java.time.LocalDate

/** An owner registered, changed and found again. */
class OwnerJourneySpec extends JourneySpecBase {

  private def date(field: String, date: LocalDate) =
    Seq(s"$field.day" -> date.getDayOfMonth, s"$field.month" -> date.getMonthValue, s"$field.year" -> date.getYear)
      .map((name, value) => name -> value.toString)

  "a new owner" should {
    "be registered, with a pet and a visit" in {
      val browser = newBrowser()
      browser.page must display(heading("home.heading"))

      browser.follow("Register an owner")
      browser.submit() must display(errorSummaryContaining("firstName", "firstName.error.required"), errorTitlePrefix)
      browser.status mustBe 400

      browser.submit(
        "firstName" -> "Ada",
        "lastName" -> "Lovelace",
        "address" -> "12 St James’s Square",
        "city" -> "London",
        "telephone" -> "ask at the desk"
      ) must display(errorSummary("telephone" -> "telephone.error.digits"))

      browser.submit("telephone" -> "6085550000") must display(
        headingText("Ada Lovelace"),
        notificationBanner("registerOwner.success"),
        paragraph("owner.noPets")
      )
      browser.open(browser.path) must display(noContent("registerOwner.success"))

      browser.follow("Add a pet")
      browser.submit("name" -> "Byron") must display(
        errorSummary("birthDate" -> "birthDate.error.required", "petType" -> "petType.error.required"),
        textInput("name").withValue("Byron")
      )
      browser.submit(date("birthDate", LocalDate.of(2020, 12, 10)) :+ ("petType" -> "dog")*) must display(
        notificationBanner("addPet.success"),
        summaryRow("birthDate").withValue("10 December 2020")
      )

      browser.follow("Add a visit for Byron")
      browser.submit("description" -> "first check") must display(errorSummary("date" -> "date.error.required"))
      browser.submit(date("date", LocalDate.now.plusYears(1))*) must display(
        notificationBanner("addVisit.success"),
        content("owner.visits")
      )
      browser.page.text must include("first check")
    }
  }

  "an owner and their pet" should {
    "be changed" in {
      val browser = newBrowser()
      browser.open("/owners/3/edit") must display(formValues("lastName" -> "Rodriquez"))
      browser.submit("city" -> "") must display(errorSummary("city" -> "city.error.required"))
      browser.submit("city" -> "Stoughton") must display(
        notificationBanner("editOwner.success"),
        within("#owner-details")(summaryRow("city").withValue("Stoughton"))
      )

      browser.follow("Change Jewel’s details") must display(formValues("name" -> "Jewel", "petType" -> "dog"))
      browser.submit("name" -> "Rosy") must display(errorSummary("name" -> "name.error.duplicate"))
      browser.submit("name" -> "Ruby") must display(
        notificationBanner("editPet.success"),
        link("owner.editPet", "Ruby")
      )
    }
  }

  "the search" should {

    "list several owners, and turn the page" in {
      val browser = newBrowser()
      browser.follow("Find owners")
      browser.submit() must display(heading("owners.heading"), linkText("Jeff Black"))
      browser.follow("Next page").css("[aria-current=page]").texts mustBe List("2")
    }

    "go straight to the only match, and say when there is none" in {
      val browser = newBrowser()
      browser.open("/owners/find")
      browser.submit("lastName" -> "Frank") must display(headingText("George Franklin"))

      browser.open("/owners/find")
      browser.submit("lastName" -> "Nobody") must display(
        errorSummary("lastName" -> "findOwners.lastName.error.none"),
        textInput("lastName").withValue("Nobody")
      )
    }

    "show the first page for one that does not exist" in {
      val browser = newBrowser()
      Seq(0, 99).foreach { page =>
        browser.open(s"/owners?page=$page")
        browser.path mustBe "/owners"
      }
    }
  }
}
