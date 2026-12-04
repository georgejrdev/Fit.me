# Installation

## Prerequisites

- JDK 17. `java -version` must report version 17.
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
