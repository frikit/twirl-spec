package controllers

import play.api.i18n.I18nSupport
import play.api.mvc.{AbstractController, Action, AnyContent, ControllerComponents}
import repositories.VetRepository
import views.html.vets.VetsView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class VetController @Inject() (cc: ControllerComponents, vets: VetRepository, vetsView: VetsView)(using
    ec: ExecutionContext
) extends AbstractController(cc)
    with I18nSupport {

  /** A page that does not exist shows the first. */
  def list(page: Int): Action[AnyContent] = Action.async { implicit request =>
    val first = Redirect(routes.VetController.list())

    if (page < 1) Future.successful(first)
    else vets.list(page).map(found => if (page > found.pages) first else Ok(vetsView(found)))
  }
}
