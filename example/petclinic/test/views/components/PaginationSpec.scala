package views.components

import controllers.routes.VetController
import models.PageOf
import play.twirl.api.Html
import views.ViewSpecBase
import views.html.components.Pagination

class PaginationSpec extends ViewSpecBase {

  private val view = inject[Pagination]

  /** One of three pages. */
  private def page(number: Int): Html = view(PageOf(Seq("a vet"), number, total = 11))(VetController.list(_))

  catalogue(staticPage("Pagination, on the first page")(page(1)), staticPage("Pagination, on the last page")(page(3)))

  cataloguePage(staticPage("Pagination")(page(2))) {

    "link to the pages either side, and to each by its number" in inEachLanguage { _ =>
      render(page(2)) must display(
        role("navigation").named("pagination.label"),
        link("pagination.previous").to(VetController.list(1).url),
        link("pagination.next").to(VetController.list(3).url),
        role("link").named("pagination.page", 1),
        role("link").named("pagination.page", 2),
        role("link").named("pagination.page", 3)
      )
      renderPage(page(2)).css("[aria-current=page]").texts mustBe List("2")
    }

    "have nothing before the first page or after the last" in {
      render(page(1)) must display(noContent("pagination.previous"), content("pagination.next"))
      render(page(3)) must display(content("pagination.previous"), noContent("pagination.next"))
    }

    "show nothing for a single page" in {
      view(PageOf(Seq("a vet"), number = 1, total = 5))(VetController.list(_)).body.trim mustBe empty
    }
  }
}
