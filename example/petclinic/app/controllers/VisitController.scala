package controllers

import forms.VisitForm
import play.api.mvc.*
import repositories.{OwnerRepository, PetRepository}
import views.html.errors.NotFoundView
import views.html.visits.VisitFormView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class VisitController @Inject() (
    val controllerComponents: ControllerComponents,
    val owners: OwnerRepository,
    val notFoundView: NotFoundView,
    pets: PetRepository,
    visitForm: VisitForm,
    visitFormView: VisitFormView
)(using val ec: ExecutionContext)
    extends OwnerPages {

  def newVisit(ownerId: Long, petId: Long): Action[AnyContent] = Action.async { implicit request =>
    withPet(ownerId, petId)((owner, pet) => Future.successful(Ok(visitFormView(visitForm(), owner, pet))))
  }

  def create(ownerId: Long, petId: Long): Action[AnyContent] = Action.async { implicit request =>
    withPet(ownerId, petId) { (owner, pet) =>
      visitForm()
        .bindFromRequest()
        .fold(
          errors => Future.successful(BadRequest(visitFormView(errors, owner, pet))),
          details => pets.addVisit(petId, details).map(_ => ownerPage(ownerId, "addVisit.success"))
        )
    }
  }
}
