# Contributing

## Building

```sh
./run_all_tests.sh
```

Adds any missing licence header, formats, tests the release plan, checks binary
compatibility with the last release, tests under coverage against a 100%
statement and branch gate, and lists dependency updates. The library is built
for Scala 3 only, on the 3.3 LTS line, so there is no cross-build.

Binary compatibility is MiMa's, against the last release tag (fetch the tags,
or it compares with an older one). A change it flags is either a break, which
needs a `#major`, or one that cannot break a compiled caller, which is accepted
in `<module>/src/main/mima-filters/<last version>.backwards.excludes` with the
reasoning written above the filter. A file for a version stops applying once
the next release is made.

`example/` is a separate build of three Play applications whose specs run against
the library as a service gets it: `petclinic`, a whole service to read;
`service`, one view tested with ScalaTest and MUnit, which the guides quote; and
`nofilters`, a service without Play's filters. CI runs it on the combinations in
`.github/workflows/ci.yml`: a row pinned to the Scala, `-release` and Play of
a service today, and a row on the newest Scala whose Play is the default in
`example/project/plugins.sbt`, which Scala Steward keeps current. Locally:

```sh
sbt 'set ThisBuild / version := "0.0.0-EXAMPLE"' publishLocal makePom checkPoms
cd example && sbt test
sbt clean coverage petclinic/test petclinic/coverageReport
```

The last line fails if anything petclinic's own code does, its views included, is
not run by a test. `clean` matters: scoverage counts only the files compiled in
that run, so without it the report can say 100% of a few files.

An unused import is a compile error, through `-Wunused:imports` and `-Wconf`
in `build.sbt`. The Twirl test fixtures therefore declare exactly the imports
they use in place of Twirl's defaults, and a template that needs more, such as
`nameView` with `Form`, imports it at the top of the template, before `@this`.

Play, Twirl and Scala are pinned deliberately: Play 3.0.0 and its Twirl 2.0.1
are the oldest 3.0.x, so any 3.0.x consumer resolves the artifacts without an
upgrade, and Scala 3.3 is the LTS line. `dependencyUpdates` is told not to
propose newer ones.

Every module is fully covered, with no `$COVERAGE-OFF$` exclusions anywhere in
the source. That is a deliberate constraint rather than a trophy: a new branch
has to arrive with a test, be excluded with a marker and a stated reason, or
lower the gate in a commit someone can see. Getting there also deleted three
pieces of unreachable code — a `getOrElse` on a key Play always defines, a
not-found branch in a helper only called for values already found, and a
`catch` that the tests written to justify it showed had never caught
anything.

Tests are not forked. Suites share one Play application, and one suite
exercises the shutdown hook that stops it, so `build.sbt` runs suites one at a
time within a module and test tasks one module at a time.

`src/test/resources/captured/` holds markup captured verbatim from a real GOV.UK
Design System implementation, so the Design System rules are checked against
genuine output without this library depending on any component package. It
was rendered by play-frontend-hmrc's Twirl components in August 2026; the
exact versions were not recorded, but the service-navigation markup dates it
to govuk-frontend 5.7 or later. To recapture it — after a govuk-frontend
major, say — render the same components with the messages in
`core/src/test/resources` in a scratch Play application (a name form with a
hint and autocomplete, the lives-in-the-UK radios, the date of birth, a
summary row and the continue button; with no errors, with errors, and with
errors in Welsh), save the output verbatim, put the play-frontend-hmrc and
govuk-frontend versions in an HTML comment on the first line of each file,
and run `GovukFrontendMarkupSpec`. A failure there is either a rule that has
to follow the new markup or a change worth understanding first.

## Licence headers

Every Scala source carries the Apache 2.0 header. `sbt headerCreateAll` adds it
to a new file and `sbt headerCheckAll` fails when one is missing; the pre-push
hook and CI both run the check.

`headerCreateAll` is incremental and keyed on file content, so after changing
the licence text in `build.sbt` it leaves every unchanged file alone while
`headerCheckAll` reports all of them. Run `sbt clean headerCreateAll` to rewrite
them, which is what `run_all_tests.sh` does anyway.

## The README's rule tables

The tables under *The rules* and the criteria table are derived from the rule
sets, and `ReadmeSpec` in the `all` module holds the README to them. A rule
added, renamed, reworded or re-graded fails that spec, and its message carries
the table to paste in.

## Dependencies

Scala Steward runs on Mondays through `.github/workflows/scala-steward.yml` and
opens a pull request per update; Dependabot does not understand sbt. The
repository allows Actions to create pull requests, a setting under Settings,
Actions, General that the workflow needs. With the workflow's own token, GitHub
does not start CI on the pull requests it opens; a fine-grained personal access
token with contents and pull-requests write access, stored as the
`SCALA_STEWARD_TOKEN` secret, lifts that. Without it, start CI on a bot's branch
by hand: `gh workflow run ci.yml --ref <branch>`.

`.scala-steward.conf` holds Steward to the deliberate pins: Scala to 3.3, sbt to
1.x, and Play and twirl-api left alone. It also reads the `example/` build,
where it leaves twirl-spec itself alone, because that build has to test what
CI has just published locally rather than a release from Central. It edits
only the builds, never the workflows: a version in `ci.yml` is a pin, and a
token without the workflows permission could not push the change anyway. It marks
every commit `[skip release]`, so an update ships with the next
change that needs a release rather than spending a version of its own.
Dependabot moves the actions, which are pinned by commit SHA, weekly and
grouped, with the same marker. Merge a bot's pull request with a merge commit
or by rebasing, which keep its commit's subject; a squash takes the pull
request's title, which for Steward carries the marker too.

## The pre-push hook

`.githooks/pre-push` runs the same formatting and header checks and tests that
CI runs, and `build.sbt` points `core.hooksPath` at it on load, so a fresh clone
gets it by running sbt once rather than by remembering a setup step. It takes a
few seconds; `git push --no-verify` skips it.

It exists because formatting broke CI twice, each time for a different reason
and each time invisible locally: `.scalafmt.conf` was skipping untracked files,
and then sbt's scalafmt cache reported success on a file it had not looked at.
The hook clears just the scalafmt caches — not the whole `target` — so being
careful does not cost a full recompile on every push.

## The documentation site

[frikit.github.io/twirl-spec](https://frikit.github.io/twirl-spec/) is built by
`.github/workflows/docs.yml` from the newest release's tag, each time
`release.yml` succeeds on `main`, so it describes what Maven Central has. A
change to the README or the guides goes live with the next release, not with
its own merge, and `gh workflow run docs.yml` rebuilds the same release by
hand. There is no second copy of anything: Jekyll builds the site from the
repository itself, so the README is the home page and `docs/*.md` are the
guides. Three GitHub Pages
plugins do the work of a copy — `jekyll-readme-index` makes a README the index
of its folder, `jekyll-relative-links` turns a link to a `.md` file into a link
to the built page, and `jekyll-optional-front-matter` means no page needs a
front-matter block that would then show up on GitHub. Write ordinary Markdown
with ordinary relative links and both places stay right.

`DocsLinksSpec` holds the links to that arrangement: every relative link has
to name a file that exists, and a published page has to reach an unpublished
one — `CONTRIBUTING.md`, `LICENSE`, `build.sbt` — through its address on
GitHub, because the site has no page to send the reader to. The spec also
checks that the pages named in the site's navigation exist.

The same workflow runs `sbt unidoc`, which renders every module's Scaladoc as
one site, and puts it under `/api`. Run it locally with `sbt unidoc` and open
`target/scala-*/unidoc/index.html`. Each module still publishes its own
javadoc jar; this is the copy a reader can browse.

## Releasing

Every push to `main` is a release, unless nothing in it needs one.
`release.yml` runs the same checks as a pull request, the example build and
the binary compatibility check among them, and, if they pass, tags the commit
with the next version, publishes every module to Maven Central through the
Sonatype Central Portal, and only then pushes the tag and creates a GitHub
Release. Its notes are the version's section of `CHANGELOG.md`, and the release
stops before tagging when the changelog's newest section does not name the
version it is about to publish, so a change arrives with its changelog entry
and a forgotten marker cannot publish the wrong number. A publish that fails
leaves no tag behind, so the next attempt gets the same version. There are no
snapshots.

The changelog records every release on the current major line in full and
keeps each earlier line to one entry, so the history stays readable.

What to release is read from every commit since the last release, by
`.github/scripts/release-plan.sh`, and only from each commit's subject line:
the bump is a patch unless a subject says `#minor` or `#major`, as a whole word,
the highest winning; and the push publishes nothing when every subject says
`[skip release]`. A commit body can describe the markers freely. Merge commits
are not read but the commits they bring in are, so a pull request merged with a
merge commit or by rebasing keeps its markers, while a squash keeps only the
pull request's title. To see what a push would do:

```sh
.github/scripts/release-plan.sh
```

The first release, with no tag yet in the repository, is `v1.0.0`.

Two scripts build on the plan. `prepare-release.sh` makes a release's routine
edits: the dated changelog section, the changelog's comparison links, and the
version in every install line of the README and the guides. It takes the
section's entry, and `--minor` or `--major` for a release whose marker is not
committed yet, and prints the commit subject to use. `check-changelog.sh` fails
when merging would release a version the changelog's newest section does not
describe; CI runs it on every pull request, and `release.yml` again before
publishing.

```sh
.github/scripts/prepare-release.sh "The library is built with sbt 1.13.3."
.github/scripts/check-changelog.sh
```

After a release, `verify-release.yml` runs `verify-release.sh` on the new tag:
every module's files on Maven Central, their signatures and checksums, the POM
metadata Central requires and the class-file version, then a list of what
changed in each jar since the release before. It reads and never publishes, so
it can be run on any version from 3.2.0, the first with all ten modules, by hand
or from the Actions tab:

```sh
.github/scripts/verify-release.sh 3.4.1 --compare 3.4.0
```

`[skip release]` is for a change to the workflows, the build or the
documentation that no user could depend on. A version on Maven Central can
never be withdrawn or altered, so it is worth not spending one on a change that
alters no artifact.

A re-run is safe. A commit that is already a release only has its GitHub
Release made sure of; a version already on Maven Central is tagged and released
without publishing again; and Central refuses a version it already holds, so a
re-run that races Central's own sync fails instead of publishing twice. The
release runs only on `main`, and missing publishing secrets fail it on this
repository rather than letting it pass without publishing.

The version is the tag, read by `sbt-ci-release` through `sbt-dynver`, so
`build.sbt` does not carry one. Locally, `sbt version` gives a derived value such
as `1.0.0+3-1a2b3c4d-SNAPSHOT`. `sbt-ci-release` also wants to see the tag in
`GITHUB_REF` before it will publish a stable release, and the runner sets that to
the branch, so the workflow hands the sbt process the tag it has just made.

### Secrets

Four repository secrets, named as in `frikit/krandom` so the same values serve
both. On this repository a release fails when any of the four is missing, so a
run that publishes nothing cannot pass unnoticed. A fork without them verifies
each push and publishes nothing, with a notice rather than a failure.

| Secret | What it is |
|---|---|
| `CENTRAL_PORTAL_USERNAME` | the username half of a Central Portal user token |
| `CENTRAL_PORTAL_PASSWORD` | the password half of that token |
| `GPG_SIGNING_KEY` | the armoured private key — raw or base64, either is accepted |
| `GPG_SIGNING_PASSWORD` | the passphrase of that key |

The signing key is accepted in either form because Gradle's `useInMemoryPgpKeys`
wants the raw armoured text and `sbt-ci-release` wants it base64-encoded; the
workflow looks at what it was given and converts if it has to.

The `io.github.frikit` namespace is already verified in the Portal for krandom,
and a namespace covers every artifact under it.

Unlike krandom's release, which uploads and waits for a manual **Publish** in the
Portal, this one publishes as soon as the Portal has validated the upload. There
is no human step, because there is no human in a push to `main`.

To make a fresh signing key, should you ever need one:

```sh
gpg --gen-key                                                  # RSA, 4096, no expiry is fine
gpg --list-secret-keys --keyid-format LONG                     # note the key id
gpg --armor --export-secret-keys <KEY_ID> | pbcopy             # GPG_SIGNING_KEY, either form works
gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>      # Central checks the public half
```

A release can also be started by hand from the Actions tab (`workflow_dispatch`)
on `main`, without a code change: it publishes the commits since the last
release even where each of them says `[skip release]`. On a commit that is
already a release it publishes nothing and only makes sure of its GitHub
Release.

## Continuity

A library that services depend on for years has to outlive any one person's
access to it. What that takes, and where it stands:

- **A second maintainer** with admin rights on the repository and access to
  the `io.github.frikit` namespace in the Central Portal, so a release does not
  wait on one account.
- **The signing key** backed up offline, with its revocation certificate kept
  beside it (`gpg --gen-revoke <KEY_ID>`). A key that is lost is replaced as
  above and its successor's public half published; one that is compromised is
  revoked with that certificate first.
- **The Portal token** is replaced by making a new one in the Portal, updating
  the two `CENTRAL_PORTAL_*` secrets, and only then revoking the old token, so
  no release runs without credentials.
- **Security reports** go through GitHub's private vulnerability reporting, as
  [SECURITY.md](SECURITY.md) says, and a rule that gets a page wrong through
  the "A rule gets a page wrong" issue form, which asks for what settles it:
  the rule id, the markup, the verdict expected and the source behind it.
