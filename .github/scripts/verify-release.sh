#!/usr/bin/env bash
#
# Checks that a release reached Maven Central whole: for each of the ten
# modules, the POM, jar, sources and javadoc, each with a signature by the
# release key and matching checksums; POMs with the metadata Central requires;
# classes a Java 17 runtime can load; javadoc with an index. Waits for Central
# to show the release first, since it can take a while after publishing.
#
#   .github/scripts/verify-release.sh 3.4.2 [--compare 3.4.1]
#
# --compare lists what changed in each main jar since another release. That is
# for a person to read, not a failure: a new compiler can change every class.
# MiMa is the compatibility gate. Read-only: it downloads, never publishes.
set -uo pipefail

usage() { echo "usage: $0 VERSION [--compare OLD]" >&2; exit 2; }
[ $# -ge 1 ] || usage
version=${1#v}
old=""
if [ $# -eq 3 ] && [ "$2" = --compare ]; then old=${3#v}; elif [ $# -ne 1 ]; then usage; fi
# The checks are today's: ten modules since 3.2.0 brought twirl-spec-munit, and
# Java 17 since 3.1.0. An older release can still be what --compare reads.
if [ "$(printf '%s\n' 3.2.0 "$version" | sort -V | head -1)" != 3.2.0 ]; then
  echo "$0 checks releases from 3.2.0 on, the first with all ten modules" >&2
  exit 2
fi

fingerprint=7CC72C61849FC1A76C83994D10993FD4220F74D6
base=https://repo1.maven.org/maven2/io/github/frikit
modules="core wcag govuk quality messages i18n aria html all munit"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/gnupg" && chmod 700 "$work/gnupg"
export GNUPGHOME="$work/gnupg"

problems=0
fail() { echo "FAIL: $*"; problems=$((problems + 1)); }
# Prints the HTTP status, 000 when there was none. With a third argument it
# keeps asking for a while: Central can show one file of a release before
# another, so a 404 soon after publishing is not yet a missing file.
fetch() {
  local code attempt
  for attempt in 1 2 3 4 5 6; do
    code="$(curl -sS --retry 3 --retry-all-errors -o "$2" -w '%{http_code}' "$1" 2>/dev/null)" || code=000
    [ "$code" = 200 ] || [ -z "${3:-}" ] || [ "$attempt" = 6 ] || { sleep 20; continue; }
    break
  done
  echo "${code:-000}"
}
hash_of() { openssl dgst "-$1" -r "$2" | cut -d' ' -f1; }

# The key comes from a keyserver and counts only with the expected fingerprint.
for attempt in 1 2 3 4 5; do
  curl -fsS -o "$work/key.asc" \
    "https://keyserver.ubuntu.com/pks/lookup?op=get&options=mr&search=0x$fingerprint" 2>/dev/null && break
  sleep $((attempt * 10))
done
if gpg --show-keys --with-colons "$work/key.asc" 2>/dev/null | grep "^fpr:::::::::$fingerprint:" > /dev/null; then
  gpg --dearmor < "$work/key.asc" > "$work/key.gpg" 2>/dev/null
  echo "release key $fingerprint fetched"
else
  echo "::error::could not fetch the release key $fingerprint"
  exit 1
fi

# Central shows a release some minutes after it is published.
first="$base/twirl-spec-core_3/$version/twirl-spec-core_3-$version.pom"
for attempt in $(seq 1 30); do
  [ "$(fetch "$first" /dev/null)" = 200 ] && break
  [ "$attempt" = 30 ] && { echo "::error::$version is not on Maven Central after 30 minutes"; exit 1; }
  echo "waiting for $version to show on Maven Central ($attempt)"
  sleep 60
done

rows=""
for m in $modules; do
  a=twirl-spec-${m}_3
  dir="$work/$m" && mkdir -p "$dir"
  for f in "$a-$version.pom" "$a-$version.jar" "$a-$version-sources.jar" "$a-$version-javadoc.jar"; do
    missing=false
    for ext in "" .asc .sha1 .md5; do
      code="$(fetch "$base/$a/$version/$f$ext" "$dir/$f$ext" patiently)"
      [ "$code" = 200 ] || { fail "$f$ext answered ${code:-nothing}"; missing=true; }
    done
    $missing && continue
    [ "$(cut -c1-40 "$dir/$f.sha1")" = "$(hash_of sha1 "$dir/$f")" ] || fail "$f: sha1 does not match"
    [ "$(cut -c1-32 "$dir/$f.md5")" = "$(hash_of md5 "$dir/$f")" ] || fail "$f: md5 does not match"
    gpgv --keyring "$work/key.gpg" --status-fd 1 "$dir/$f.asc" "$dir/$f" 2>/dev/null |
      grep "VALIDSIG $fingerprint" > /dev/null || fail "$f: not signed by the release key"
  done

  pom="$dir/$a-$version.pom"
  if [ -s "$pom" ]; then
    for tag in name description url licenses scm developers; do
      grep -q "<$tag>" "$pom" || fail "$a POM has no <$tag>"
    done
  fi

  jar="$dir/$a-$version.jar"
  classes=0 changed=""
  if [ -s "$jar" ] && ! { mkdir -p "$dir/new" && unzip -qo "$jar" -d "$dir/new"; }; then
    fail "$a: the jar does not unzip"
  elif [ -s "$jar" ]; then
    classes="$(find "$dir/new" -name '*.class' | wc -l | tr -d ' ')"
    # Java 17 is class-file version 61; the library promises nothing newer.
    newest="$(find "$dir/new" -name '*.class' -exec od -An -tu1 -j6 -N2 {} \; |
      awk '{ v = $1 * 256 + $2; if (v > max) max = v } END { print max + 0 }')"
    [ "$newest" -le 61 ] || fail "$a has classes for class-file version $newest, newer than Java 17's 61"
    [ "$classes" -gt 0 ] || fail "$a has no classes"
    if [ -n "$old" ]; then
      if [ "$(fetch "$base/$a/$old/$a-$old.jar" "$dir/old.jar")" != 200 ]; then
        changed="no $old to compare with"
      elif ! { mkdir -p "$dir/old" && unzip -qo "$dir/old.jar" -d "$dir/old"; }; then
        fail "$a: the $old jar does not unzip"
      else
        # diff says 0 for the same, 1 for different and more for trouble.
        raw="$(cd "$dir" && diff -rq old new)"
        status=$?
        [ "$status" -le 1 ] || fail "$a: could not compare with $old"
        # ~ changed, - only in the old jar, + only in the new; a directory only
        # one of them has is one line.
        diffs="$(sed -E 's#^Files old/(.*) and new/.* differ$#~ \1#
          s#^Only in old/?([^:]*): (.*)$#- \1/\2#
          s#^Only in new/?([^:]*): (.*)$#+ \1/\2#
          s#^([-+]) /#\1 #' <<< "$raw" | grep -v 'META-INF/MANIFEST.MF$' | grep -v '^$')"
        if [ "$status" -gt 1 ]; then
          changed="the comparison with $old failed"
        elif [ -z "$diffs" ]; then
          changed="nothing changed since $old"
        else
          changed="$(wc -l <<< "$diffs" | tr -d ' ') difference(s) since $old"
          sed 's/^/   /' <<< "$diffs" | head -20
        fi
      fi
    fi
  fi
  javadoc="$dir/$a-$version-javadoc.jar"
  # grep reads all it is piped: grep -q stopping early would fail the pipeline.
  [ ! -s "$javadoc" ] || unzip -l "$javadoc" | grep ' index.html$' > /dev/null || fail "$a javadoc has no index.html"
  echo "$m: $classes classes${changed:+, $changed}"
  rows="$rows| $a | $classes | ${changed:-} |"$'\n'
done

if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
  {
    if [ "$problems" -eq 0 ]; then echo "## ✓ $version is on Maven Central, whole and signed"; else echo "## ✗ $version: $problems problem(s) on Maven Central"; fi
    echo
    echo "| Module | Classes | ${old:+Since $old} |"
    echo "|---|---:|---|"
    printf '%s' "$rows"
  } >> "$GITHUB_STEP_SUMMARY"
fi

echo "problems: $problems"
[ "$problems" -eq 0 ]
