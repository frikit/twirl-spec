package journeys

import org.scalatest.BeforeAndAfterAll
import play.api.test.TestServer
import support.{Browser, ServiceSpecBase}

/** The service from end to end: a server, on a port of its own, and a browser that asks it for pages. Each page is
  * held to the same rules as the views' own specs.
  */
trait JourneySpecBase extends ServiceSpecBase with BeforeAndAfterAll {

  private lazy val server = {
    val server = TestServer(port = 0, app)
    server.start()
    server
  }

  protected def address: String = s"http://localhost:${server.runningHttpPort.get}"

  /** A user who has just arrived, at the service's first page. */
  protected def newBrowser(): Browser = new Browser(address, messagesApi)

  override def afterAll(): Unit = try server.stop()
  finally super.afterAll()
}
