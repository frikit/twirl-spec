package repositories

import anorm.*
import anorm.SqlParser.{get, scalar}
import models.{PageOf, Specialty, Vet}
import play.api.db.Database

import javax.inject.{Inject, Singleton}
import scala.concurrent.Future

@Singleton
class VetRepository @Inject() (db: Database)(using ec: DatabaseExecutionContext) {

  /** One page of the vets by last name, each with their specialties. */
  def list(page: Int): Future[PageOf[Vet]] = Future {
    db.withConnection { implicit connection =>
      val total = SQL"SELECT COUNT(*) FROM vets".as(scalar[Int].single)
      val vets = SQL"""
        SELECT * FROM vets ORDER BY last_name, first_name, id
        LIMIT ${PageOf.Size} OFFSET ${PageOf.offset(page)}
      """.as(VetRepository.vet.*)

      PageOf(
        vets.map { vet =>
          val specialties = SQL"SELECT specialty FROM vet_specialties WHERE vet_id = ${vet.id} ORDER BY specialty"
            .as(Codes.column("specialty")(Specialty.withCode).*)
          vet.copy(specialties = specialties)
        },
        page,
        total
      )
    }
  }
}

object VetRepository {

  private val vet: RowParser[Vet] = for {
    id <- get[Long]("id")
    firstName <- get[String]("first_name")
    lastName <- get[String]("last_name")
  } yield Vet(id, firstName, lastName, specialties = Nil)
}
