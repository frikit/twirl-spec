/*
 * Copyright 2026 frikiT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import sbt.*
import sbt.Keys.pomPostProcess

import scala.xml.transform.{RewriteRule, RuleTransformer}
import scala.xml.{Elem, Node}

/** Leaves out of a module's POM the dependencies only its tests use, which sbt
  * would otherwise write with the `test` scope. A consumer never resolves them,
  * so the POM declares what the library needs and nothing more; `checkPoms`
  * holds every POM to having none.
  */
object PomWithoutTests {

  private val testScoped = new RewriteRule {
    override def transform(node: Node): Seq[Node] = node match {
      case dependency: Elem
          if dependency.label == "dependency" &&
            (dependency \ "scope").text == "test" =>
        Nil
      case other => other
    }
  }

  val settings: Seq[Setting[?]] = Seq(
    pomPostProcess := (pom =>
      new RuleTransformer(testScoped).transform(pom).head
    )
  )

}
