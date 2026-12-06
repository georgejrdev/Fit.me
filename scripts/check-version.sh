#!/bin/sh
# Validate a release tag against version.properties (SPEC D64).
#
# Fails unless the tag is vVERSION_NAME and VERSION_CODE is strictly higher than the code of the
# previous release tag. Run before the build so a wrong tag never publishes an artifact.
# Usage: scripts/check-version.sh v0.1.0
set -eu

if [ "$#" -ne 1 ]; then
  echo "usage: $0 <tag>" >&2
  exit 2
fi

root=$(CDPATH='' cd "$(dirname "$0")/.." && pwd)
cd "$root"

tag=$1

fail() {
  echo "$1" >&2
  exit 1
}

[ -f version.properties ] || fail "version.properties not found."

version=$(sed -n 's/^VERSION_NAME=//p' version.properties)
code=$(sed -n 's/^VERSION_CODE=//p' version.properties)
[ -n "$version" ] || fail "VERSION_NAME is missing from version.properties."
[ -n "$code" ] || fail "VERSION_CODE is missing from version.properties."

printf '%s' "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+([-+][0-9A-Za-z.-]+)?$' ||
  fail "VERSION_NAME must be MAJOR.MINOR.PATCH, got: $version"

case "$code" in
  '' | *[!0-9]*) fail "VERSION_CODE must be a positive integer, got: $code" ;;
esac
[ "$code" -ge 1 ] || fail "VERSION_CODE must be at least 1."

[ "$tag" = "v$version" ] ||
  fail "Tag $tag does not match version.properties (expected v$version)."

git rev-parse --verify --quiet "refs/tags/$tag" > /dev/null ||
  fail "Tag $tag does not exist locally."

if [ "$(git rev-parse --is-shallow-repository)" = "true" ]; then
  fail "This is a shallow clone; the version check needs the full tag history."
fi

# The previous release is the reachable v* tag with the highest VERSION_CODE whose name matches the
# VERSION_NAME committed with it. This follows merge parents and ignores non-release tags.
max_previous_code=0
for previous_tag in $(git tag --merged "$tag" --list 'v*'); do
  if [ "$previous_tag" = "$tag" ]; then
    continue
  fi
  previous_version=$(git show "$previous_tag:version.properties" 2> /dev/null | sed -n 's/^VERSION_NAME=//p' | tr -d '[:space:]' || true)
  if [ "$previous_tag" != "v$previous_version" ]; then
    continue
  fi
  previous_code=$(git show "$previous_tag:version.properties" 2> /dev/null | sed -n 's/^VERSION_CODE=//p' | tr -d '[:space:]' || true)
  [ -n "$previous_code" ] ||
    fail "VERSION_CODE is missing from $previous_tag:version.properties."
  case "$previous_code" in
    *[!0-9]*) fail "VERSION_CODE in $previous_tag is not an integer: $previous_code" ;;
  esac
  if [ "$previous_code" -gt "$max_previous_code" ]; then
    max_previous_code=$previous_code
  fi
done

if [ "$max_previous_code" -gt 0 ]; then
  [ "$code" -gt "$max_previous_code" ] ||
    fail "VERSION_CODE must increase: the highest previous release has $max_previous_code, this release has $code."
fi

echo "Tag $tag matches version $version (code $code)."
