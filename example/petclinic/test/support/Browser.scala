package support

import io.github.frikit.twirlspec.page.Page
import play.api.i18n.{Lang, MessagesApi}
import play.twirl.api.Html

import java.net.http.HttpClient.Redirect
import java.net.http.HttpRequest.BodyPublishers
import java.net.http.HttpResponse.BodyHandlers
import java.net.http.{HttpClient, HttpRequest}
import java.net.{CookieManager, URI, URLEncoder}
import java.nio.charset.StandardCharsets.UTF_8

/** A user's browser, as far as the service can tell: it keeps cookies, follows redirects and submits the forms it was
  * shown, the CSRF token and the values already in them included.
  */
class Browser(address: String, messagesApi: MessagesApi) {

  private val client =
    HttpClient.newBuilder().cookieHandler(new CookieManager).followRedirects(Redirect.NORMAL).build()

  /** The path and query of the page now shown, its status, and the page. */
  var path: String = "/"
  var status: Int = 0
  var page: Page = open("/")

  def open(url: String): Page = show(HttpRequest.newBuilder(URI.create(address + url)))

  /** Follows the one link with these words. */
  def follow(words: String): Page =
    page.links.elements.filter(_.text() == words).map(_.attr("href")).distinct match {
      case List(href) => open(href)
      case found      => throw new AssertionError(s"$path has ${found.size} links called '$words'")
    }

  /** Submits the page's one form, with these fields filled in. */
  def submit(fields: (String, String)*): Page = {
    val form = page.css("form").elements.head
    val action = form.attr("action")
    val data = (page.formSubmission.toMap ++ fields)
      .map((name, value) => s"${encode(name)}=${encode(value)}")
      .mkString("&")

    if (form.attr("method").equalsIgnoreCase("post"))
      show(
        HttpRequest
          .newBuilder(URI.create(address + action))
          .header("Content-Type", "application/x-www-form-urlencoded")
          .POST(BodyPublishers.ofString(data))
      )
    else open(s"$action?$data")
  }

  private def show(request: HttpRequest.Builder): Page = {
    val response = client.send(request.header("Referer", address + path).build(), BodyHandlers.ofString())
    val html = response.body
    // the page is read in the language it says it is in
    val lang = Lang("""<html[^>]* lang="(\w+)"""".r.findFirstMatchIn(html).fold("en")(_.group(1)))

    path = response.uri.toString.stripPrefix(address)
    status = response.statusCode
    page = Page(Html(html), lang, messagesApi.preferred(Seq(lang)))
    page
  }

  private def encode(text: String): String = URLEncoder.encode(text, UTF_8)
}
