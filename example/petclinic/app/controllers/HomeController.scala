package controllers

import play.api.i18n.I18nSupport
import play.api.mvc.{AbstractController, Action, AnyContent, ControllerComponents}
import views.html.HomeView

import javax.inject.{Inject, Singleton}

@Singleton
class HomeController @Inject() (cc: ControllerComponents, homeView: HomeView)
    extends AbstractController(cc)
    with I18nSupport {

  val show: Action[AnyContent] = Action(implicit request => Ok(homeView()))
}
