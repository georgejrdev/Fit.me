#!/usr/bin/env bash
# Run the GitHub Actions "Verify" job locally with act.
#
# The runner image has no JDK and no Android SDK: the JDK comes from
# actions/setup-java (cached in act's toolcache volume) and the host SDK is
# mounted read-only with a writable licences overlay. Gradle dependencies live
# in a named volume so repeated runs stay fast.
set -euo pipefail

ROOT=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
cd "$ROOT"

ACT_IMAGE=${ACT_IMAGE:-catthehacker/ubuntu:act-latest}
ANDROID_SDK=${ANDROID_SDK:-${ANDROID_HOME:-$HOME/Android/Sdk}}
ARTIFACTS=${ACT_ARTIFACTS:-$ROOT/build/act-artifacts}
LICENSES=${ACT_LICENSES:-$ROOT/build/act-sdk-licenses}
GRADLE_VOLUME=${ACT_GRADLE_VOLUME:-fitme-act-gradle}
CONTAINER_NAME=act-CI-Verify

fail() {
  echo "$1" >&2
  exit 1
}

# act removes the container on success but leaves the per-run volumes behind.
# Keep the named Gradle and toolcache volumes; drop the job ones.
cleanup() {
  local ids volumes
  ids=$(docker ps -aq --filter "name=${CONTAINER_NAME}" 2>/dev/null || true)
  if [ -n "$ids" ]; then
    # shellcheck disable=SC2086 # word splitting is intended
    docker rm -f $ids >/dev/null 2>&1 || true
  fi
  volumes=$(docker volume ls -q --filter "name=${CONTAINER_NAME}" 2>/dev/null || true)
  if [ -n "$volumes" ]; then
    # shellcheck disable=SC2086 # word splitting is intended
    docker volume rm $volumes >/dev/null 2>&1 || true
  fi
}
trap cleanup EXIT INT TERM

command -v act >/dev/null 2>&1 || fail "act is required: https://nektosact.com/installation"
docker info >/dev/null 2>&1 || fail "The Docker daemon must be running and reachable."

case "$ANDROID_SDK" in
  /*) ;;
  *) fail "ANDROID_SDK must be an absolute path, got: $ANDROID_SDK" ;;
esac

command -v "$ANDROID_SDK/cmdline-tools/latest/bin/sdkmanager" >/dev/null 2>&1 ||
  fail "sdkmanager not found at $ANDROID_SDK/cmdline-tools/latest/bin/sdkmanager."
for component in "platforms/android-37.1" "build-tools/37.0.0"; do
  [ -d "$ANDROID_SDK/$component" ] ||
    fail "Missing Android SDK component: $ANDROID_SDK/$component. Install platforms;android-37.1 and build-tools;37.0.0."
done

mkdir -p "$ARTIFACTS" "$LICENSES"
if [ -d "$ANDROID_SDK/licenses" ]; then
  cp -a "$ANDROID_SDK/licenses/." "$LICENSES/"
fi

docker volume create "$GRADLE_VOLUME" >/dev/null
if ! docker image inspect "$ACT_IMAGE" >/dev/null 2>&1; then
  echo "Pulling ${ACT_IMAGE} (first run only)..." >&2
  docker pull "$ACT_IMAGE"
fi

echo "Running the Verify job with act (${ACT_IMAGE})..." >&2
act -j Verify \
  -P "ubuntu-latest=${ACT_IMAGE}" \
  --pull=false \
  --artifact-server-path "$ARTIFACTS" \
  --container-architecture linux/amd64 \
  --container-options "-v ${ANDROID_SDK}:/opt/android-sdk:ro -v ${LICENSES}:/opt/android-sdk/licenses -v ${GRADLE_VOLUME}:/gradle" \
  --container-options-policy allow \
  --env ANDROID_HOME=/opt/android-sdk \
  --env ANDROID_SDK_ROOT=/opt/android-sdk \
  --env GRADLE_USER_HOME=/gradle

artifact=$(find "$ARTIFACTS" -type f -name app-debug.zip -print -quit 2>/dev/null || true)
if [ -n "$artifact" ]; then
  echo "Artifact: ${artifact}"
else
  echo "Warning: app-debug.zip was not found under ${ARTIFACTS}." >&2
fi
