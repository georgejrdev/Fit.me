# Installation

## Prerequisites

- JDK 21. `java -version` must report version 21.
- Android SDK platform 37.1 (`platforms;android-37.1`) and build-tools 37.0.0.
- A `local.properties` file at the repository root pointing at the SDK, for example `sdk.dir=/home/<user>/Android/Sdk`.
- An Android 8.0 (API 26) or newer device or emulator, only to run the app.

## Build

`make build` produces the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Test

`make verify` runs the format check, Android Lint, the unit tests and the debug build. The unit tests run on the JVM with Robolectric, so `make verify` needs no device or emulator.

To run one part alone, use `make lint`, `make test` or `make build`. `make format` rewrites the Kotlin sources with ktlint.

## Install on a device

1. Enable developer options and USB debugging on the device.
2. Connect it and confirm that `adb devices` lists it.
3. Install the APK with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
4. Open Fit.me from the launcher.

Android 8.0 (API 26) is the minimum supported version.

## Install a release APK

The [Releases page](https://github.com/georgejrdev/Fit.me/releases) has the installable APK for each
version, with no Android Studio and no build step.

1. Download `fitme-X.Y.Z.apk` and `fitme-X.Y.Z.apk.sha256` from the release.
2. Optionally check the download. In the folder with both files:
   `sha256sum -c fitme-X.Y.Z.apk.sha256` must print `OK`.
3. Open the APK on the device and allow the browser or file manager to install unknown apps when
   Android asks.
4. Confirm the install. If Fit.me is already installed, the new version replaces it and keeps the
   meals and goals.

Releases are signed with the same key, and each has a higher `versionCode`, so an update installs
over the previous APK. Going back to an older release is not an update: Android refuses a lower
`versionCode`, so a downgrade needs an uninstall, which deletes the data unless an Android backup
restores it.

The build instructions above are for development; use a release APK on a phone that should keep
your data.
