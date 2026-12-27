# Example services

Play services tested with twirl-spec, built against the library as a service gets it.

| | |
|---|---|
| [`petclinic`](petclinic) | **the one to read**: a whole service, with a database, forms, two languages and a spec for every view |
| [`service`](service) | the smallest service: one view, tested with ScalaTest and with MUnit; the guides quote it |
| [`nofilters`](nofilters) | a service without Play's filters, which `TwirlSpec` has to work in too |

## PetClinic

A Play port of [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) (Apache License 2.0), written
for this repository with its tables, data and pages: find, register and change owners, add and change their pets, book
visits, and list the vets. It differs in using [GOV.UK Frontend](https://frontend.design-system.service.gov.uk/)
components, and in having a second language. The Welsh was written for the example and has not been checked by a
translator.

### Run it

From the root of the repository, with a JDK of 17 or later:

```sh
sbt 'set ThisBuild / version := "0.0.0-EXAMPLE"' publishLocal
cd example
sbt petclinic/run      # http://localhost:9000, on a new in-memory database each time
```

### Test it

```sh
sbt petclinic/test
sbt "petclinic/testOnly views.*"                                 # the views alone
sbt clean coverage petclinic/test petclinic/coverageReport       # fails under 100%
```

A run writes a report of every page and rule to `target/twirl-spec-report/index.html`.

### Where to look

| To see | Read |
|---|---|
| the base every view's spec extends | [`ViewSpecBase`](petclinic/test/views/ViewSpecBase.scala) |
| a page without a form | [`HomeViewSpec`](petclinic/test/views/HomeViewSpec.scala) |
| a form: blank, filled in, and with each kind of error | [`PetFormViewSpec`](petclinic/test/views/pets/PetFormViewSpec.scala) |
| summary cards, and one page in several states | [`OwnerViewSpec`](petclinic/test/views/owners/OwnerViewSpec.scala) |
| a table and its pages | [`OwnersViewSpec`](petclinic/test/views/owners/OwnersViewSpec.scala) |
| the layout, tested once so that no other spec has to | [`LayoutSpec`](petclinic/test/views/LayoutSpec.scala) |
| a component on its own | [`DateInputSpec`](petclinic/test/views/components/DateInputSpec.scala) |
| the message files, and the methods Twirl generates for each template | [`EveryViewSpec`](petclinic/test/views/EveryViewSpec.scala) |
| the same checks on pages a running server sends | [`OwnerJourneySpec`](petclinic/test/journeys/OwnerJourneySpec.scala) |

### What the 100% means

- **Every statement and branch** of the service's own code, the templates included, is run by a test. Only what Play
  generates for the routes is left out.
- **Everything a page shows** is asserted: the spec of each page ends in `assertEverything`, which fails for an id or a
  link no test has looked at.

Neither says how a page looks. Open it in a browser for that: a missing font once left the error summary blank here, with
every test passing.
