package controllers

import play.api.http.HeaderNames.REFERER
import play.api.i18n.{I18nSupport, Lang}
import play.api.mvc.{AbstractController, Action, AnyContent, ControllerComponents}

import java.net.URI
import javax.inject.{Inject, Singleton}
import scala.util.Try

@Singleton
class LanguageController @Inject() (cc: ControllerComponents) extends AbstractController(cc) with I18nSupport {

  /** Shows the page the user came from in this language, if it is one the service has. */
  def switchTo(code: String): Action[AnyContent] = Action { implicit request =>
    val back = Redirect(request.headers.get(REFERER).flatMap(pathOf).getOrElse(routes.HomeController.show.url))
    supportedLangs.availables.find(_.code == code).fold(back)(back.withLang)
  }

  /** Only the path is used, so a link from elsewhere cannot send the user to another site. */
  private def pathOf(referer: String): Option[String] =
    Try(URI.create(referer)).toOption
      .filter(uri => Option(uri.getRawPath).exists(_.matches("/([^/].*)?")))
      .map(uri => uri.getRawPath + Option(uri.getRawQuery).fold("")("?" + _))
}
