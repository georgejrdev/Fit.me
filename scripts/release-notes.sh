#!/bin/sh
# Print the GitHub release notes for a tag.
#
# The annotated tag message is the version description. The commits since the previous release
# tag are the changelog, grouped by conventional-commit type (SPEC D64, AC-29). No network is used.
# Usage: scripts/release-notes.sh v0.1.0
set -eu

if [ "$#" -ne 1 ]; then
  echo "usage: $0 <tag>" >&2
  exit 2
fi

root=$(CDPATH='' cd "$(dirname "$0")/.." && pwd)
cd "$root"

tag=$1

if ! git rev-parse -q --verify "refs/tags/$tag" > /dev/null 2>&1; then
  echo "release-notes: tag not found: $tag" >&2
  exit 1
fi

# Read the version from the tagged commit, not the working tree: running this locally from a later
# HEAD must not label an older release with a newer version.
version=$(git show "$tag:version.properties" 2> /dev/null | sed -n 's/^VERSION_NAME=//p' | tr -d '[:space:]' || true)
code=$(git show "$tag:version.properties" 2> /dev/null | sed -n 's/^VERSION_CODE=//p' | tr -d '[:space:]' || true)
[ -n "$version" ] || {
  echo "release-notes: VERSION_NAME is missing from $tag:version.properties." >&2
  exit 1
}

description=$(git tag -l --format='%(contents:body)' "$tag")
if [ -z "$(printf '%s' "$description" | tr -d '[:space:]')" ]; then
  description=$(git tag -l --format='%(contents:subject)' "$tag")
fi
if [ -z "$(printf '%s' "$description" | tr -d '[:space:]')" ]; then
  description="Fit.me $version."
fi

# The previous release is the reachable v* tag with the highest VERSION_CODE whose name matches
# the VERSION_NAME committed with it. Mirrors scripts/check-version.sh so notes and validation
# agree on the baseline.
previous_release_tag() {
  current=$1
  best_tag=
  best_code=0
  for candidate in $(git tag --merged "$current" --list 'v*'); do
    if [ "$candidate" = "$current" ]; then
      continue
    fi
    candidate_version=$(git show "$candidate:version.properties" 2> /dev/null | sed -n 's/^VERSION_NAME=//p' | tr -d '[:space:]' || true)
    if [ "$candidate" != "v$candidate_version" ]; then
      continue
    fi
    candidate_code=$(git show "$candidate:version.properties" 2> /dev/null | sed -n 's/^VERSION_CODE=//p' | tr -d '[:space:]' || true)
    case "$candidate_code" in
      '' | *[!0-9]*) continue ;;
    esac
    if [ "$candidate_code" -gt "$best_code" ]; then
      best_code=$candidate_code
      best_tag=$candidate
    fi
  done
  printf '%s' "$best_tag"
}

previous_tag=$(previous_release_tag "$tag")
if [ -n "$previous_tag" ]; then
  range="$previous_tag..$tag"
else
  range="$tag"
fi

tmp=$(mktemp "${TMPDIR:-/tmp}/fitme-release-notes.XXXXXX") || exit 1
trap 'rm -f "$tmp"' EXIT HUP INT TERM
git log --no-merges --format='%s' "$range" > "$tmp"

printf '%s\n\n' "$description"
printf 'Version %s (versionCode %s).\n\n' "$version" "${code:-?}"
printf '## Changelog\n\n'

printed=0

emit() {
  type=$1
  heading=$2
  matches=$(grep -E "^${type}(\([^)]*\))?!?: " "$tmp" | grep -v '^chore(release): ' || true)
  [ -n "$matches" ] || return 0
  printed=1
  printf '### %s\n\n' "$heading"
  printf '%s\n' "$matches" | sed -E "s/^${type}\(([^)]+)\)!?: /- **\1:** /; s/^${type}!?: /- /"
  printf '\n'
}

emit feat 'Features'
emit fix 'Fixes'
emit perf 'Performance'
emit refactor 'Refactoring'
emit docs 'Documentation'
emit test 'Tests'
emit build 'Build'
emit ci 'CI'
emit chore 'Chores'
emit style 'Style'
emit revert 'Reverts'

other=$(grep -vE '^(feat|fix|perf|refactor|docs|test|build|ci|chore|style|revert)(\([^)]*\))?!?: ' "$tmp" || true)
if [ -n "$other" ]; then
  printed=1
  printf '### Other\n\n'
  printf '%s\n' "$other" | sed 's/^/- /'
  printf '\n'
fi

[ "$printed" -eq 1 ] || printf 'No changes recorded.\n\n'

repo=${GITHUB_REPOSITORY:-}
if [ -z "$repo" ]; then
  origin=$(git config --get remote.origin.url || true)
  case "$origin" in
    *github.com*)
      repo=$(printf '%s\n' "$origin" | sed -E 's#^.*github\.com[:/]##; s#\.git$##')
      ;;
  esac
fi

if [ -n "$repo" ]; then
  if [ -n "$previous_tag" ]; then
    printf '**Full changelog:** https://github.com/%s/compare/%s...%s\n' "$repo" "$previous_tag" "$tag"
  else
    printf '**Full changelog:** https://github.com/%s/commits/%s\n' "$repo" "$tag"
  fi
fi
