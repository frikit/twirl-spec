package support

import models.*

import java.time.{Clock, LocalDate, ZoneOffset}

/** The owners, pets and vets the specs show, and the day it is for them. */
object Clinic {

  val today: LocalDate = LocalDate.of(2027, 3, 27)
  val clock: Clock = Clock.fixed(today.atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

  val rabies: Visit = Visit(1, VisitDetails(LocalDate.of(2013, 1, 1), "rabies shot"))
  val spayed: Visit = Visit(2, VisitDetails(LocalDate.of(2013, 1, 4), "spayed"))

  val samantha: Pet = Pet(7, PetDetails("Samantha", LocalDate.of(2012, 9, 4), PetType.Cat), Seq(rabies, spayed))
  val max: Pet = Pet(8, PetDetails("Max", LocalDate.of(2012, 8, 6), PetType.Hamster), visits = Nil)

  val jean: Owner =
    Owner(6, OwnerDetails("Jean", "Coleman", "105 N. Lake St.", "Monona", "6085552654"), Seq(samantha, max))
  val jeff: Owner =
    Owner(7, OwnerDetails("Jeff", "Black", "1450 Oak Blvd.", "Monona", "6085555387"), pets = Nil)

  val linda: Vet = Vet(3, "Linda", "Douglas", Seq(Specialty.Dentistry, Specialty.Surgery))
  val james: Vet = Vet(1, "James", "Carter", specialties = Nil)
}
