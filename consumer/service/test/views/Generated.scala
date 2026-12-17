package views

/** What a user types into the service's pages, for random-data-generator to make: `rdg[Applicant]` reads the field
  * name, so `fullName` is a person's full name. Generated classes live at the top level or in an object, where the
  * generator can build them.
  */
object Generated {

  final case class Applicant(fullName: String)
}
