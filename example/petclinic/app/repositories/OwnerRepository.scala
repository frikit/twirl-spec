package repositories

import anorm.*
import anorm.SqlParser.{get, scalar}
import models.*
import play.api.db.Database

import java.sql.Connection
import java.time.LocalDate
import javax.inject.{Inject, Singleton}
import scala.concurrent.Future

@Singleton
class OwnerRepository @Inject() (db: Database)(using ec: DatabaseExecutionContext) {

  /** The owner with their pets by name, and each pet's visits from the first. */
  def find(id: Long): Future[Option[Owner]] = Future {
    db.withConnection { implicit connection =>
      SQL"SELECT * FROM owners WHERE id = $id".as(OwnerRepository.owner.singleOpt).map(withPets)
    }
  }

  /** One page of the owners whose last name starts with these letters, in any case. */
  def search(lastName: String, page: Int): Future[PageOf[Owner]] = Future {
    val startsWith = lastName.toLowerCase.replaceAll("""([\\%_])""", """\\$1""") + "%"

    db.withConnection { implicit connection =>
      val total = SQL"SELECT COUNT(*) FROM owners WHERE LOWER(last_name) LIKE $startsWith".as(scalar[Int].single)
      val owners = SQL"""
        SELECT * FROM owners WHERE LOWER(last_name) LIKE $startsWith
        ORDER BY last_name, first_name, id LIMIT ${PageOf.Size} OFFSET ${PageOf.offset(page)}
      """.as(OwnerRepository.owner.*)
      PageOf(owners.map(withPets), page, total)
    }
  }

  def create(details: OwnerDetails): Future[Long] = Future {
    db.withConnection { implicit connection =>
      SQL"""
        INSERT INTO owners (first_name, last_name, address, city, telephone)
        VALUES (${details.firstName}, ${details.lastName}, ${details.address}, ${details.city}, ${details.telephone})
      """.executeInsert(scalar[Long].single)
    }
  }

  def update(id: Long, details: OwnerDetails): Future[Unit] = Future {
    db.withConnection { implicit connection =>
      SQL"""
        UPDATE owners SET first_name = ${details.firstName}, last_name = ${details.lastName},
          address = ${details.address}, city = ${details.city}, telephone = ${details.telephone}
        WHERE id = $id
      """.execute()
      ()
    }
  }

  private def withPets(owner: Owner)(implicit connection: Connection): Owner = {
    val visits = SQL"""
      SELECT visits.* FROM visits JOIN pets ON pets.id = visits.pet_id
      WHERE pets.owner_id = ${owner.id} ORDER BY visit_date, visits.id
    """.as(OwnerRepository.visitOfPet.*).groupMap(_._1)(_._2)

    val pets = SQL"SELECT * FROM pets WHERE owner_id = ${owner.id} ORDER BY name".as(OwnerRepository.pet.*)
    owner.copy(pets = pets.map(pet => pet.copy(visits = visits.getOrElse(pet.id, Nil))))
  }
}

object OwnerRepository {

  private val owner: RowParser[Owner] = for {
    id <- get[Long]("id")
    firstName <- get[String]("first_name")
    lastName <- get[String]("last_name")
    address <- get[String]("address")
    city <- get[String]("city")
    telephone <- get[String]("telephone")
  } yield Owner(id, OwnerDetails(firstName, lastName, address, city, telephone), pets = Nil)

  private val pet: RowParser[Pet] = for {
    id <- get[Long]("id")
    name <- get[String]("name")
    birthDate <- get[LocalDate]("birth_date")
    petType <- Codes.column("pet_type")(PetType.withCode)
  } yield Pet(id, PetDetails(name, birthDate, petType), visits = Nil)

  private val visitOfPet: RowParser[(Long, Visit)] = for {
    petId <- get[Long]("pet_id")
    id <- get[Long]("id")
    date <- get[LocalDate]("visit_date")
    description <- get[String]("description")
  } yield petId -> Visit(id, VisitDetails(date, description))
}
