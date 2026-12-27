package controllers

import models.{Owner, Pet}
import play.api.i18n.I18nSupport
import play.api.mvc.{BaseController, RequestHeader, Result}
import repositories.OwnerRepository
import views.html.errors.NotFoundView

import scala.concurrent.{ExecutionContext, Future}

/** The pages under one owner, which are not found for an owner or a pet that does not exist. */
trait OwnerPages extends BaseController with I18nSupport {

  protected def owners: OwnerRepository
  protected def notFoundView: NotFoundView
  protected given ec: ExecutionContext

  protected def withOwner(id: Long)(page: Owner => Future[Result])(implicit request: RequestHeader): Future[Result] =
    owners.find(id).flatMap(_.fold(Future.successful(NotFound(notFoundView())))(page))

  /** The pet has to be this owner's: another owner's pet is not found under them. */
  protected def withPet(ownerId: Long, petId: Long)(
      page: (Owner, Pet) => Future[Result]
  )(implicit request: RequestHeader): Future[Result] =
    withOwner(ownerId) { owner =>
      owner.pets.find(_.id == petId).fold(Future.successful(NotFound(notFoundView())))(page(owner, _))
    }

  /** The owner's page, saying what has just been done. */
  protected def ownerPage(id: Long, success: String): Result =
    Redirect(routes.OwnerController.show(id)).flashing(OwnerPages.Success -> success)
}

object OwnerPages {
  val Success = "success"
}
