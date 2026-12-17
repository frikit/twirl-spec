#!/usr/bin/env bash
#
# Fails when merging this commit would release a version the changelog does not
# describe: its newest section has to name the version release-plan.sh would
# publish, and say something, because that section becomes the GitHub
# Release's notes. Passes when nothing would be released: every commit says
# [skip release], or the commit is already a release.
#
# ci.yml runs it on every pull request, so a forgotten #minor or changelog
# section shows before the merge. release.yml runs it with --releasing once it
# has decided to publish: a manual run publishes even when every commit says
# [skip release], so the skip excuses nothing there.
set -euo pipefail

releasing=false
[ "${1:-}" = --releasing ] && releasing=true

plan="$("$(dirname "$0")/release-plan.sh")"
value() { sed -n "s/^$1=//p" <<< "$plan"; }
next="$(value next)"
skip="$(value skip)"
tagged="$(value tagged)"

if [ -n "$tagged" ] && ! $releasing; then
  echo "This commit is already released as $tagged."
  exit 0
fi
if [ "$skip" = true ] && ! $releasing; then
  echo "Every commit since $(value last) says [skip release]; nothing to describe."
  exit 0
fi

version="${next#v}"
newest="$(grep -m1 -oE '^## \[[0-9]+\.[0-9]+\.[0-9]+\]' CHANGELOG.md || true)"
if [ "$newest" != "## [$version]" ]; then
  echo "::error::Merging this releases $version, but the changelog's newest section is '${newest:-none}'. Add a '## [$version] - date' section (.github/scripts/prepare-release.sh writes one), or mark a commit subject #minor or #major."
  exit 1
fi

notes="$(awk -v v="$version" '
  index($0, "## [" v "]") == 1 { on = 1; next }
  /^## \[/ { if (on) exit }
  on && NF && !/^[[:space:]]*#/ { print }
' CHANGELOG.md)"
if [ -z "$notes" ]; then
  echo "::error::The changelog's section for $version says nothing beyond its headings, and it would be the GitHub Release's notes."
  exit 1
fi

echo "The changelog describes $version, the version merging this releases."
