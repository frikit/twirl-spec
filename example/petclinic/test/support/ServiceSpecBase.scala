package support

import io.github.frikit.twirlspec.{GovukServiceChecks, TwirlSpec}
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec

/** For a spec that writes to the database: an application of its own, on a database of its own, filled by the same
  * evolutions as the service's.
  */
trait ServiceSpecBase
    extends AnyWordSpec
    with Matchers
    with ScalaFutures
    with IntegrationPatience
    with TwirlSpec
    with GovukServiceChecks {

  override def applicationConfig: Map[String, Any] =
    super.applicationConfig + ("db.default.url" -> s"jdbc:h2:mem:${getClass.getSimpleName};DB_CLOSE_DELAY=-1")
}
