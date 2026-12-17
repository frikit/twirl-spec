#!/usr/bin/env bash
#
# Writes the edits every release makes by hand: a dated changelog section, the
# changelog's comparison links, and the version in every install line of the
# README and the guides. The version is the one release-plan.sh would publish,
# raised to a minor or major when asked, for a release whose #minor or #major
# marker is not committed yet.
#
#   .github/scripts/prepare-release.sh [--minor | --major] [--heading Changed] "What changed."
#
# The text becomes the section's single entry, wrapped to the changelog's
# width; edit the section afterwards for anything longer. Nothing is committed:
# review the diff, then commit with the subject printed at the end, which
# carries the marker a minor or major needs.
set -euo pipefail

usage() {
  echo "usage: $0 [--minor | --major] [--heading Added|Changed|Fixed|Removed] \"What changed.\"" >&2
  exit 2
}

want=patch
heading=Changed
while [ $# -gt 0 ]; do
  case "$1" in
    --minor) want=minor; shift ;;
    --major) want=major; shift ;;
    --heading) [ $# -ge 2 ] || usage; heading=$2; shift 2 ;;
    -*) usage ;;
    *) break ;;
  esac
done
[ $# -eq 1 ] && [ -n "$1" ] || usage
entry=$1

cd "$(git rev-parse --show-toplevel)"
plan="$(.github/scripts/release-plan.sh)"
value() { sed -n "s/^$1=//p" <<< "$plan"; }
last="$(value last)"
bump="$(value bump)"
[ -n "$last" ] || { echo "no release tag yet; write the first section by hand" >&2; exit 1; }

rank() { case "$1" in major) echo 2 ;; minor) echo 1 ;; *) echo 0 ;; esac; }
[ "$(rank "$want")" -gt "$(rank "$bump")" ] && bump=$want
IFS=. read -r major minor patch <<< "${last#v}"
case "$bump" in
  major) version="$((major + 1)).0.0" ;;
  minor) version="$major.$((minor + 1)).0" ;;
  *) version="$major.$minor.$((patch + 1))" ;;
esac

newest="$(grep -m1 -oE '^## \[[0-9]+\.[0-9]+\.[0-9]+\]' CHANGELOG.md || true)"
if [ "$newest" = "## [$version]" ]; then
  echo "the changelog already has a section for $version" >&2
  exit 1
fi
if [ "$newest" != "## [${last#v}]" ]; then
  echo "the changelog's newest section is '${newest:-none}', not ${last#v}, the last release; finish or remove it first" >&2
  exit 1
fi

compare=https://github.com/frikit/twirl-spec/compare
grep -qxF "[Unreleased]: $compare/$last...HEAD" CHANGELOG.md ||
  { echo "the changelog's [Unreleased] link does not start at $last" >&2; exit 1; }

# The section goes above the newest one; the entry is wrapped at 78 columns,
# under a "- " and indented to match.
section="$(mktemp)" rewritten="$(mktemp)"
trap 'rm -f "$section" "$rewritten"' EXIT
{
  printf '## [%s] - %s\n\n### %s\n\n' "$version" "$(date -u +%F)" "$heading"
  printf '%s\n' "$entry" | fold -s -w 78 | sed -E 's/ +$//; 1s/^/- /; 2,$s/^/  /'
  printf '\n'
} > "$section"
awk -v section="$section" -v last="${last#v}" -v version="$version" -v compare="$compare" '
  !done && index($0, "## [" last "]") == 1 {
    while ((getline line < section) > 0) print line
    done = 1
  }
  $0 == "[Unreleased]: " compare "/v" last "...HEAD" {
    print "[Unreleased]: " compare "/v" version "...HEAD"
    print "[" version "]: " compare "/v" last "...v" version
    next
  }
  { print }
' CHANGELOG.md > "$rewritten"
cat "$rewritten" > CHANGELOG.md

# Only literal versions in install lines move; a line that reads the version
# from a setting is left alone.
for page in README.md docs/*.md; do
  [ -f "$page" ] || continue
  sed -E "s/(\"io\.github\.frikit\" %% \"twirl-spec-[a-z0-9-]+\"[[:space:]]*% \")[0-9]+\.[0-9]+\.[0-9]+(\")/\1$version\2/" "$page" > "$rewritten"
  cat "$rewritten" > "$page"
done

# A minor or major the commits do not ask for yet needs its marker in the
# release commit's subject. The subjects are read whole, as release-plan.sh
# reads them, so a grep stopping early cannot fail the pipeline.
subjects="$(git log --no-merges --format=%s "$last..HEAD")"
marker=""
if [ "$bump" != patch ] && ! grep -qiwE "#$bump" <<< "$subjects"; then
  marker=" #$bump"
fi
git --no-pager diff --stat
echo
echo "Prepared $version. Review the diff, then commit with a subject such as:"
echo "  Release $version: <what it brings>$marker"
