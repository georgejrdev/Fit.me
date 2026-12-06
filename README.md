English | [Português](docs/human_guide/pt-BR/README.md)

# Fit.me

Fit.me is an offline Android app to log meals and track daily intake against personal goals for eight nutrients. Everything stays on the device: there is no account, no sync, and the app declares no `INTERNET` permission.

## Stack

- Kotlin with Jetpack Compose (Material 3 components) and a custom Figma theme (Source Serif 4, monochrome)
- MVVM with a manual `AppContainer` in a single `:app` module
- Room (SQLite) with KSP for persistence
- Gradle 9.8.1, AGP 9.4.1, JDK 21

## Requirements

- JDK 21
- Android SDK platform 37.1 (`platforms;android-37.1`) and build-tools 37.0.0
- An Android 8.0 (API 26) or newer device or emulator to run the app

## Build and install

```bash
make verify   # format check, lint, unit tests and debug build
make build    # debug APK only
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Quickstart

1. Install JDK 21 and the Android SDK packages listed above.
2. Point `local.properties` at the SDK, for example `sdk.dir=/home/<user>/Android/Sdk`.
3. Run `make verify`, then install the APK with the command above.

## Documentation

- [Full guide](docs/human_guide/en/README.md)
- [Installation](docs/human_guide/en/installation.md)
- [Usage](docs/human_guide/en/usage.md)
- [Design decisions](docs/design/DESIGN.md)
- [Release process](docs/release.md)

## CI

The GitHub Actions workflow lives in `.github/workflows/ci.yml`. `make verify` is the local
acceptance command; `make ci-local` replays the whole workflow with `act`. Prerequisites, flags
and storage cost are in [docs/ci.md](docs/ci.md).

## Releases

Installable releases are published on the [Releases page](https://github.com/georgejrdev/Fit.me/releases)
as `fitme-X.Y.Z.apk` with a `.sha256` checksum. They are signed with a dedicated key, so each one
installs over the previous version and keeps the data.

The version lives in `version.properties`; pushing an annotated `vX.Y.Z` tag builds and publishes
the APK. The keystore, the four repository secrets and the tag procedure are documented in
[docs/release.md](docs/release.md).

## License

This project is licensed under the GNU Affero General Public License v3.0 or later. See [LICENSE](LICENSE).
