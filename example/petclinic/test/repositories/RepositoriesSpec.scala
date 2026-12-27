package repositories

import anorm.*
import models.*
import play.api.db.Database
import support.Clinic.{jean, samantha, today}
import support.ServiceSpecBase

import java.sql.SQLException

class RepositoriesSpec extends ServiceSpecBase {

  private lazy val owners = inject[OwnerRepository]
  private lazy val pets = inject[PetRepository]
  private lazy val vets = inject[VetRepository]

  private def lastNames(prefix: String) = owners.search(prefix, page = 1).futureValue.items.map(_.details.lastName)

  "the owners" should {

    "be found by the start of a last name, in any case" in {
      lastNames("dav") mustBe Seq("Davis", "Davis")
      lastNames("avis") mustBe empty
    }

    "be searched for the characters LIKE treats as wildcards as they are" in {
      owners.create(jean.details.copy(lastName = """50%_\ Off""")).futureValue

      lastNames("%") mustBe empty
      lastNames("_") mustBe empty
      lastNames("""50%_\""") mustBe Seq("""50%_\ Off""")
    }

    "come a page at a time" in {
      val second = owners.search("", page = 2).futureValue
      second.number mustBe 2
      second.items must have size PageOf.Size
      second.items must contain noElementsOf owners.search("", page = 1).futureValue.items
    }

    "come with their pets and each pet's visits, in order" in {
      val owner = owners.find(6).futureValue.value
      owner.pets.map(_.details.name) mustBe Seq("Max", "Samantha")
      owner.pets.map(_.visits.map(_.details.description)) mustBe
        Seq(Seq("rabies shot", "neutered"), Seq("rabies shot", "spayed"))
    }
  }

  "a pet" should {

    "have a name no other pet of its owner has, in any case" in {
      pets.create(1, samantha.details.copy(name = "LEO")).futureValue mustBe Left(DuplicatePetName)
      pets.create(2, samantha.details.copy(name = "Leo")).futureValue mustBe Right(())
    }

    "fail, rather than pass for a duplicate, for an owner who does not exist" in {
      pets.create(9999, samantha.details).failed.futureValue mustBe a[SQLException]
    }

    "not be read with a type the service does not know" in {
      owners.create(jean.details).futureValue
      inject[Database].withConnection { implicit connection =>
        SQL"INSERT INTO pets (owner_id, name, birth_date, pet_type) VALUES (3, 'Smaug', $today, 'dragon')".execute()
      }
      owners.find(3).failed.futureValue.getMessage must include("'dragon' is not a known pet_type")
    }
  }

  "the vets" should {
    "come by last name with their specialties" in {
      vets.list(page = 1).futureValue.items.map(vet => vet.fullName -> vet.specialties) must contain allOf (
        "James Carter" -> Nil,
        "Linda Douglas" -> Seq(Specialty.Dentistry, Specialty.Surgery)
      )
    }
  }

  extension [A](option: Option[A]) private def value: A = option.getOrElse(fail("nothing was found"))
}
