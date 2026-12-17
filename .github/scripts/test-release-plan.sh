#!/usr/bin/env bash
#
# Pins release-plan.sh's decisions, and those of the scripts built on it,
# check-changelog.sh and prepare-release.sh, in throwaway repositories. A
# version on Maven Central can never be withdrawn, so the logic that picks it
# is tested rather than trusted.
set -euo pipefail

plan="$(cd "$(dirname "$0")" && pwd)/release-plan.sh"
failures=0
root="$(mktemp -d)"
trap 'rm -rf "$root"' EXIT

repo() {
  cd "$(mktemp -d "$root/repo.XXXXXX")"
  git init -q -b main
  git config user.name test
  git config user.email test@example.com
  git config commit.gpgsign false
  git config tag.gpgsign false
}

commit() { git commit -q --allow-empty -m "$1"; }

expect() {
  local name=$1 want=$2 got
  got="$("$plan" | tr '\n' ' ')"
  if [[ "$got" == *"$want"* ]]; then
    echo "ok   $name"
  else
    echo "FAIL $name: wanted [$want] in [$got]"
    failures=$((failures + 1))
  fi
}

repo
commit "Start"
expect "no tag yet: the first release is v1.0.0" "last= bump=patch next=v1.0.0 skip=false commits=1"

repo
commit "Release #minor"
git tag v1.4.2
expect "nothing since the last release: skip" "last=v1.4.2 bump=patch next=v1.4.3 skip=true commits=0"

repo
commit "Release"
git tag v1.4.2
commit "Fix a rule"
expect "an unmarked commit: patch" "bump=patch next=v1.4.3 skip=false commits=1"

repo
commit "Release"
git tag v1.4.2
commit "Add a rule #minor"
commit "Correct a typo in the docs"
expect "a marker on an earlier commit still counts" "bump=minor next=v1.5.0 skip=false commits=2"

repo
commit "Release"
git tag v1.4.2
commit "Add a rule #minor"
commit "Remove a method #major"
commit "Tidy up"
expect "the highest bump wins" "bump=major next=v2.0.0"

repo
commit "Release"
git tag v1.4.2
commit "Update the workflow [skip release]"
commit "Update the docs [SKIP RELEASE]"
expect "every commit skipping: skip" "skip=true commits=2"

repo
commit "Release"
git tag v1.4.2
commit "Fix a rule"
commit "Update the docs [skip release]"
expect "one commit that needs releasing: release, even under a skip" "bump=patch next=v1.4.3 skip=false commits=2"

repo
commit "Release"
git tag v1.4.2
git switch -q -c feature
commit "Update a plugin [skip release]"
git switch -q main
git merge -q --no-ff feature -m "Merge pull request #1 from someone/feature"
expect "a merge commit's own message is not read" "skip=true commits=1"

repo
commit "Release"
git tag v1.4.2
commit "$(printf 'Explain the release process\n\nA commit that says #major bumps the major, and [skip release] skips.')"
expect "a marker mentioned in a body does not count" "bump=patch next=v1.4.3 skip=false"

repo
commit "Release"
git tag v1.4.2
commit "Count the #majority of cases"
expect "a marker has to be a whole word" "bump=patch"

repo
commit "One"
git tag v1.9.0
commit "Two"
git tag v1.10.0
commit "Three"
expect "the latest tag by version, not by name" "last=v1.10.0 bump=patch next=v1.10.1"

repo
commit "Release"
git tag v1.4.2
git switch -q -c other
commit "Something else"
git tag v9.0.0
git switch -q main
commit "Fix a rule"
expect "a tag on another branch is not the last release" "last=v1.4.2 bump=patch next=v1.4.3 skip=false commits=1"

repo
commit "Release"
git tag v1.4.2
commit "Try something"
git tag v1.5.0-rc1
commit "Fix a rule"
expect "a pre-release tag is not the last release" "last=v1.4.2 bump=patch next=v1.4.3 skip=false commits=2"

repo
commit "Release"
git tag v1.4.2
git tag v2
git tag version-one
expect "a tag that is not a version is not the last release" "last=v1.4.2 bump=patch next=v1.4.3 skip=true commits=0"

repo
commit "Start"
git tag v1.5.0-rc1
expect "only pre-releases: the first release is still v1.0.0" "last= bump=patch next=v1.0.0 skip=false commits=1"

repo
commit "Release"
git tag v1.4.2
expect "a released commit says so" "commits=0 tagged=v1.4.2"

repo
commit "Release"
git tag v1.4.2
commit "Try something"
git tag v1.5.0-rc1
expect "a pre-release tag does not make a commit released" "next=v1.4.3 skip=false commits=1 tagged= "

repo
commit "Release"
git tag v1.4.2
commit "Fix a rule"
expect "a commit since the last release is not released" "commits=1 tagged= "

# check-changelog.sh and prepare-release.sh, in a repository released as v1.4.2
# with the scripts, a changelog and a guide in place.
scripts="$(dirname "$plan")"
compare=https://github.com/frikit/twirl-spec/compare
project() {
  repo
  mkdir -p .github/scripts docs
  cp "$scripts/release-plan.sh" "$scripts/check-changelog.sh" "$scripts/prepare-release.sh" .github/scripts/
  cat > CHANGELOG.md <<EOF
# Changelog

## [1.4.2] - 2026-01-01

### Fixed

- A rule.

[Unreleased]: $compare/v1.4.2...HEAD
[1.4.2]: $compare/v1.4.1...v1.4.2
EOF
  cat > docs/guide.md <<'EOF'
libraryDependencies += "io.github.frikit" %% "twirl-spec-all" % "1.4.2" % Test
  "io.github.frikit" %% "twirl-spec-i18n"     % "1.4.2" % Test,
  "io.github.frikit" %% "twirl-spec-core"     % twirlSpecVersion % Test,
EOF
  cp docs/guide.md README.md
  git add -A
  commit "Release"
  git tag v1.4.2
}

checks() {
  local name=$1 want=$2 got
  shift 2
  if got="$(.github/scripts/check-changelog.sh "$@" 2>&1)"; then got="pass: $got"; else got="fail: $got"; fi
  if [[ "$got" == "$want"* ]]; then
    echo "ok   $name"
  else
    echo "FAIL $name: wanted [$want...] in [$got]"
    failures=$((failures + 1))
  fi
}

holds() {
  local name=$1
  shift
  if "$@"; then
    echo "ok   $name"
  else
    echo "FAIL $name"
    failures=$((failures + 1))
  fi
}

project
commit "Update a plugin [skip release]"
checks "a skipped release needs no changelog section" "pass: Every commit"

project
checks "a released commit needs no new section" "pass: This commit is already released"

project
commit "Fix a rule"
checks "a release without its section fails" "fail: ::error::Merging this releases 1.4.3"

project
commit "Fix a rule"
.github/scripts/prepare-release.sh "A rule." > /dev/null
git add -A
commit "Release 1.4.3"
commit "Add a rule #minor"
checks "a #minor after the patch was prepared wants the minor's section" "fail: ::error::Merging this releases 1.5.0"

project
.github/scripts/prepare-release.sh --heading Fixed "A rule that read the wrong attribute now reads the right one, as the guide always said it would, in every language." > /dev/null
holds "prepare-release writes a dated, wrapped section" \
  grep -qxF "## [1.4.3] - $(date -u +%F)" CHANGELOG.md
holds "prepare-release wraps its entry" \
  grep -qxF "  always said it would, in every language." CHANGELOG.md
holds "prepare-release moves Unreleased and links the release" \
  grep -qxF "[Unreleased]: $compare/v1.4.3...HEAD" CHANGELOG.md
holds "prepare-release links the release to the one before" \
  grep -qxF "[1.4.3]: $compare/v1.4.2...v1.4.3" CHANGELOG.md
holds "prepare-release moves every literal install line, i18n too" \
  test "$(grep -c '% "1.4.3" % Test' docs/guide.md README.md | tr '\n' ' ')" = "docs/guide.md:2 README.md:2 "
holds "prepare-release leaves a version read from a setting alone" \
  grep -qF '% twirlSpecVersion % Test' docs/guide.md
git add -A
commit "Release 1.4.3: fix a rule"
checks "a prepared release passes the changelog check" "pass: The changelog describes 1.4.3"
holds "prepare-release refuses to prepare a second section" \
  bash -c '! .github/scripts/prepare-release.sh "Again." 2> /dev/null'

project
commit "Update a plugin [skip release]"
holds "prepare-release --minor names the minor and its marker" \
  bash -c '.github/scripts/prepare-release.sh --minor "Starts the 1.5 line." | grep -qF "Release 1.5.0: <what it brings> #minor"'

project
commit "Add a rule #minor"
holds "prepare-release does not ask again for a marker a commit has" \
  bash -c '.github/scripts/prepare-release.sh "A rule." | grep -qxF "  Release 1.5.0: <what it brings>"'

project
commit "Fix a rule"
{ printf '# Changelog\n\n## [1.4.3] - 2026-01-02\n\n'; sed -n '/^## \[1.4.2\]/,$p' CHANGELOG.md; } > c.md
mv c.md CHANGELOG.md
git add -A
commit "Release 1.4.3"
checks "an empty section fails" "fail: ::error::The changelog's section for 1.4.3 says nothing"

project
commit "Fix a rule"
{ printf '# Changelog\n\n## [1.4.3] - 2026-01-02\n\n### Fixed\n\n'; sed -n '/^## \[1.4.2\]/,$p' CHANGELOG.md; } > c.md
mv c.md CHANGELOG.md
git add -A
commit "Release 1.4.3"
checks "a section with only a heading fails" "fail: ::error::The changelog's section for 1.4.3 says nothing"

project
commit "Update a plugin [skip release]"
checks "a manual release after skipped commits still needs its section" \
  "fail: ::error::Merging this releases 1.4.3" --releasing

if [ "$failures" -gt 0 ]; then
  echo "$failures failure(s)"
  exit 1
fi
echo "release-plan.sh holds"
