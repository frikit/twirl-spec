package controllers

import forms.PetForm
import models.{Owner, PetDetails}
import play.api.data.{Form, FormError}
import play.api.mvc.*
import repositories.{DuplicatePetName, OwnerRepository, PetRepository}
import views.html.errors.NotFoundView
import views.html.pets.PetFormView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class PetController @Inject() (
    val controllerComponents: ControllerComponents,
    val owners: OwnerRepository,
    val notFoundView: NotFoundView,
    pets: PetRepository,
    petForm: PetForm,
    petFormView: PetFormView
)(using val ec: ExecutionContext)
    extends OwnerPages {

  def newPet(ownerId: Long): Action[AnyContent] = Action.async { implicit request =>
    withOwner(ownerId)(owner => Future.successful(Ok(addPage(owner)(petForm()))))
  }

  def create(ownerId: Long): Action[AnyContent] = Action.async { implicit request =>
    withOwner(ownerId)(owner => save(owner, addPage(owner), "addPet.success")(pets.create(ownerId, _)))
  }

  def edit(ownerId: Long, petId: Long): Action[AnyContent] = Action.async { implicit request =>
    withPet(ownerId, petId) { (owner, pet) =>
      Future.successful(Ok(editPage(owner, petId)(petForm().fill(pet.details))))
    }
  }

  def update(ownerId: Long, petId: Long): Action[AnyContent] = Action.async { implicit request =>
    withPet(ownerId, petId) { (owner, _) =>
      save(owner, editPage(owner, petId), "editPet.success")(pets.update(petId, _))
    }
  }

  private def save(owner: Owner, page: Form[PetDetails] => play.twirl.api.Html, success: String)(
      saving: PetDetails => Future[Either[DuplicatePetName.type, Unit]]
  )(implicit request: Request[AnyContent]): Future[Result] = {
    val form = petForm().bindFromRequest()
    form.fold(
      errors => Future.successful(BadRequest(page(errors))),
      details =>
        saving(details).map {
          case Right(_)               => ownerPage(owner.id, success)
          case Left(DuplicatePetName) => BadRequest(page(form.withError(FormError("name", "name.error.duplicate"))))
        }
    )
  }

  private def addPage(owner: Owner)(form: Form[PetDetails])(implicit request: RequestHeader) =
    petFormView(form, "addPet", owner, routes.PetController.create(owner.id))

  private def editPage(owner: Owner, petId: Long)(form: Form[PetDetails])(implicit request: RequestHeader) =
    petFormView(form, "editPet", owner, routes.PetController.update(owner.id, petId))
}
