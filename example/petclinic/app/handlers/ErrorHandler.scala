package handlers

import play.api.http.DefaultHttpErrorHandler
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.http.Status.{BAD_REQUEST, NOT_FOUND}
import play.api.mvc.Results.{InternalServerError, Status}
import play.api.mvc.{RequestHeader, Result}
import play.api.routing.Router
import play.api.{Configuration, Environment, OptionalSourceMapper, UsefulException}
import views.html.errors.{NotFoundView, ProblemView}

import javax.inject.{Inject, Provider, Singleton}
import scala.concurrent.Future

/** The service's own error pages. While developing, Play's page for an exception still shows its source. */
@Singleton
class ErrorHandler @Inject() (
    environment: Environment,
    configuration: Configuration,
    sourceMapper: OptionalSourceMapper,
    router: Provider[Router],
    val messagesApi: MessagesApi,
    notFoundView: NotFoundView,
    problemView: ProblemView
) extends DefaultHttpErrorHandler(environment, configuration, sourceMapper, router)
    with I18nSupport {

  override def onClientError(request: RequestHeader, statusCode: Int, message: String): Future[Result] = {
    implicit val header: RequestHeader = request
    Future.successful(statusCode match {
      // an address that makes no sense, such as /owners/ada, is as wrong as one that leads nowhere
      case BAD_REQUEST | NOT_FOUND => Status(statusCode)(notFoundView())
      case _                       => Status(statusCode)(problemView())
    })
  }

  override protected def onProdServerError(request: RequestHeader, exception: UsefulException): Future[Result] = {
    implicit val header: RequestHeader = request
    Future.successful(InternalServerError(problemView()))
  }
}
