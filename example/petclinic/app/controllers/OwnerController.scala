package controllers

import forms.{FindOwnersForm, OwnerForm}
import models.OwnerDetails
import play.api.data.{Form, FormError}
import play.api.mvc.*
import repositories.OwnerRepository
import views.html.errors.NotFoundView
import views.html.owners.{FindOwnersView, OwnerFormView, OwnerView, OwnersView}

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class OwnerController @Inject() (
    val controllerComponents: ControllerComponents,
    val owners: OwnerRepository,
    val notFoundView: NotFoundView,
    findOwnersView: FindOwnersView,
    ownersView: OwnersView,
    ownerView: OwnerView,
    ownerFormView: OwnerFormView
)(using val ec: ExecutionContext)
    extends OwnerPages {

  val find: Action[AnyContent] = Action(implicit request => Ok(findOwnersView(FindOwnersForm())))

  /** One match goes straight to that owner, and none back to the search. */
  def search(lastName: String, page: Int): Action[AnyContent] = Action.async { implicit request =>
    val name = lastName.trim

    if (page < 1) Future.successful(Redirect(routes.OwnerController.search(name)))
    else
      owners.search(name, page).map { found =>
        if (found.total == 0) {
          val form = FindOwnersForm().fill(name).withError(FormError("lastName", "findOwners.lastName.error.none"))
          BadRequest(findOwnersView(form))
        } else if (page > found.pages) Redirect(routes.OwnerController.search(name))
        else if (found.total == 1) Redirect(routes.OwnerController.show(found.items.head.id))
        else Ok(ownersView(found, name))
      }
  }

  def show(ownerId: Long): Action[AnyContent] = Action.async { implicit request =>
    withOwner(ownerId)(owner => Future.successful(Ok(ownerView(owner, request.flash.get(OwnerPages.Success)))))
  }

  val newOwner: Action[AnyContent] = Action(implicit request => Ok(registerPage(OwnerForm())))

  val create: Action[AnyContent] = Action.async { implicit request =>
    OwnerForm()
      .bindFromRequest()
      .fold(
        errors => Future.successful(BadRequest(registerPage(errors))),
        details => owners.create(details).map(id => ownerPage(id, "registerOwner.success"))
      )
  }

  def edit(ownerId: Long): Action[AnyContent] = Action.async { implicit request =>
    withOwner(ownerId)(owner => Future.successful(Ok(editPage(ownerId, OwnerForm().fill(owner.details)))))
  }

  def update(ownerId: Long): Action[AnyContent] = Action.async { implicit request =>
    withOwner(ownerId) { _ =>
      OwnerForm()
        .bindFromRequest()
        .fold(
          errors => Future.successful(BadRequest(editPage(ownerId, errors))),
          details => owners.update(ownerId, details).map(_ => ownerPage(ownerId, "editOwner.success"))
        )
    }
  }

  private def registerPage(form: Form[OwnerDetails])(implicit request: RequestHeader) =
    ownerFormView(form, "registerOwner", routes.OwnerController.create, back = routes.OwnerController.find)

  private def editPage(ownerId: Long, form: Form[OwnerDetails])(implicit request: RequestHeader) =
    ownerFormView(
      form,
      "editOwner",
      routes.OwnerController.update(ownerId),
      back = routes.OwnerController.show(ownerId)
    )
}
