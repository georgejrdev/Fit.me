#!/usr/bin/env bash
# Install the Android SDK packages the build needs.
#
# The CI runner image already provides the Android SDK through ANDROID_HOME; this script accepts
# the licences and installs the exact platform and build-tools the project pins (see docs/ci.md).
set -euo pipefail

if [ -z "${ANDROID_HOME:-}" ]; then
  echo "ANDROID_HOME is not set; the runner image must provide the Android SDK." >&2
  exit 1
fi

sdkmanager="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$sdkmanager" ]; then
  echo "sdkmanager not found at $sdkmanager." >&2
  exit 1
fi

printf 'y\n%.0s' {1..100} | "$sdkmanager" --licenses > /dev/null
"$sdkmanager" --install "platforms;android-37.1" "build-tools;37.0.0"
