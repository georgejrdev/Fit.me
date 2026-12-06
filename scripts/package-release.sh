#!/bin/sh
# Package the signed release APK as dist/fitme-<version>.apk plus its SHA-256.
#
# Refuses a missing, unsigned or debug-signed APK so a broken artifact never reaches a release.
# Usage: scripts/package-release.sh v0.1.0
set -eu

if [ "$#" -ne 1 ]; then
  echo "usage: $0 <tag>" >&2
  exit 2
fi

root=$(CDPATH='' cd "$(dirname "$0")/.." && pwd)
cd "$root"

tag=$1
version=$(sed -n 's/^VERSION_NAME=//p' version.properties)
[ -n "$version" ] || {
  echo "package-release: VERSION_NAME is missing from version.properties." >&2
  exit 1
}
# Same shape the tag validator enforces; keeps a hostile VERSION_NAME out of the output path.
printf '%s' "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+([-+][0-9A-Za-z.-]+)?$' || {
  echo "package-release: VERSION_NAME must be MAJOR.MINOR.PATCH, got: $version" >&2
  exit 1
}
[ "$tag" = "v$version" ] || {
  echo "package-release: tag $tag does not match v$version." >&2
  exit 1
}

apk=app/build/outputs/apk/release/app-release.apk
if [ ! -f "$apk" ]; then
  if [ -f app/build/outputs/apk/release/app-release-unsigned.apk ]; then
    echo "package-release: the release is unsigned; signing is not configured." >&2
  else
    echo "package-release: signed APK not found at $apk." >&2
  fi
  echo "Set FITME_KEYSTORE_PATH/PASSWORD, FITME_KEY_ALIAS and FITME_KEY_PASSWORD, then run make release." >&2
  exit 1
fi

apksigner=${APKSIGNER:-}
if [ -z "$apksigner" ]; then
  apksigner=$(command -v apksigner 2> /dev/null || true)
fi
if [ -z "$apksigner" ] && [ -n "${ANDROID_HOME:-}" ]; then
  apksigner="$ANDROID_HOME/build-tools/37.0.0/apksigner"
fi
[ -n "$apksigner" ] && [ -x "$apksigner" ] || {
  echo "package-release: apksigner not found; set APKSIGNER or ANDROID_HOME." >&2
  exit 1
}

certs=$("$apksigner" verify --print-certs "$apk")
printf '%s\n' "$certs"
case "$certs" in
  *"Android Debug"*)
    echo "package-release: refusing to publish a debug-signed APK." >&2
    exit 1
    ;;
esac

# Defence in depth: when the expected fingerprint is supplied, the APK must be signed by that
# certificate, not merely by a non-debug key.
expected_cert=$(printf '%s' "${EXPECTED_CERT_SHA256:-}" | tr -d ':' | tr 'A-F' 'a-f')
if [ -n "$expected_cert" ]; then
  actual_cert=$(printf '%s\n' "$certs" | sed -n 's/.*certificate SHA-256 digest: //p' | head -n 1 | tr -d ':' | tr 'A-F' 'a-f')
  [ "$actual_cert" = "$expected_cert" ] || {
    echo "package-release: signing certificate mismatch (expected $expected_cert, got ${actual_cert:-none})." >&2
    exit 1
  }
fi

mkdir -p dist
out="dist/fitme-${version}.apk"
checksum="$out.sha256"
if [ -L "$out" ] || [ -L "$checksum" ]; then
  echo "package-release: refusing to overwrite a symlink in dist/." >&2
  exit 1
fi
cp "$apk" "$out"
(
  cd dist
  sha256sum "fitme-${version}.apk" > "fitme-${version}.apk.sha256"
)

echo "APK: $out"
printf 'SHA-256: %s\n' "$(cut -d' ' -f1 "dist/fitme-${version}.apk.sha256")"
