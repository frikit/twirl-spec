package repositories

import anorm.*
import anorm.SqlParser.scalar
import models.{PetDetails, VisitDetails}
import play.api.db.Database

import java.sql.SQLIntegrityConstraintViolationException
import javax.inject.{Inject, Singleton}
import scala.concurrent.Future

/** The owner already has a pet of this name. */
case object DuplicatePetName

@Singleton
class PetRepository @Inject() (db: Database)(using ec: DatabaseExecutionContext) {

  def create(ownerId: Long, details: PetDetails): Future[Either[DuplicatePetName.type, Unit]] = uniqueName {
    db.withConnection { implicit connection =>
      SQL"""
        INSERT INTO pets (owner_id, name, birth_date, pet_type)
        VALUES ($ownerId, ${details.name}, ${details.birthDate}, ${details.petType.code})
      """.executeInsert(scalar[Long].single)
    }
  }

  def update(id: Long, details: PetDetails): Future[Either[DuplicatePetName.type, Unit]] = uniqueName {
    db.withConnection { implicit connection =>
      SQL"""
        UPDATE pets SET name = ${details.name}, birth_date = ${details.birthDate}, pet_type = ${details.petType.code}
        WHERE id = $id
      """.execute()
    }
  }

  def addVisit(petId: Long, details: VisitDetails): Future[Unit] = Future {
    db.withConnection { implicit connection =>
      SQL"INSERT INTO visits (pet_id, visit_date, description) VALUES ($petId, ${details.date}, ${details.description})"
        .execute()
      ()
    }
  }

  /** The database decides whether a name is taken, so two requests at once cannot both have it. */
  private def uniqueName(save: => Any): Future[Either[DuplicatePetName.type, Unit]] = Future {
    save
    Right(())
  }.recover {
    case e: SQLIntegrityConstraintViolationException if e.getMessage.toUpperCase.contains("UNIQUE_OWNER_PET_NAME") =>
      Left(DuplicatePetName)
  }
}
