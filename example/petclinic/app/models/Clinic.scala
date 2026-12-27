package models

import java.time.LocalDate

/** What a form asks for about an owner, and what the database keeps under an id. */
final case class OwnerDetails(firstName: String, lastName: String, address: String, city: String, telephone: String) {
  def fullName: String = s"$firstName $lastName"
}

final case class Owner(id: Long, details: OwnerDetails, pets: Seq[Pet])

final case class PetDetails(name: String, birthDate: LocalDate, petType: PetType)

final case class Pet(id: Long, details: PetDetails, visits: Seq[Visit])

final case class VisitDetails(date: LocalDate, description: String)

final case class Visit(id: Long, details: VisitDetails)

final case class Vet(id: Long, firstName: String, lastName: String, specialties: Seq[Specialty]) {
  def fullName: String = s"$firstName $lastName"
}

/** Stored and submitted as its code; `petType.<code>` in conf/messages names it. */
enum PetType(val code: String) {
  case Cat extends PetType("cat")
  case Dog extends PetType("dog")
  case Lizard extends PetType("lizard")
  case Snake extends PetType("snake")
  case Bird extends PetType("bird")
  case Hamster extends PetType("hamster")
}

object PetType {
  def withCode(code: String): Option[PetType] = values.find(_.code == code)
}

/** Stored as its code; `specialty.<code>` in conf/messages names it. */
enum Specialty(val code: String) {
  case Radiology extends Specialty("radiology")
  case Surgery extends Specialty("surgery")
  case Dentistry extends Specialty("dentistry")
}

object Specialty {
  def withCode(code: String): Option[Specialty] = values.find(_.code == code)
}
