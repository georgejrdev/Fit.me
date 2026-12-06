# Release

A release is driven by an annotated `vX.Y.Z` tag. Pushing the tag runs
`.github/workflows/release.yml`, which verifies the project, builds a signed APK, packages it with a
SHA-256 checksum, and publishes both to GitHub Releases together with a version description and a
changelog (SPEC D19, D61, D64, D71 and AC-29).

Nothing is published from a branch: only a tag does it, and a published release is never rewritten.

## What a release contains

| Asset | Contents |
| --- | --- |
| `fitme-X.Y.Z.apk` | The signed, installable release APK (`applicationId` `dev.georgejr.fitme`) |
| `fitme-X.Y.Z.apk.sha256` | The SHA-256 of that APK, in `sha256sum` format |

The release body is the annotated tag message (the version description), followed by the commits
since the previous release tag, grouped by conventional-commit type.

## `version.properties` is the source of truth

```properties
VERSION_NAME=0.1.0
VERSION_CODE=1
```

- `VERSION_NAME` is the semantic version; the tag is `v` + `VERSION_NAME`.
- `VERSION_CODE` is the Android integer version and must increase with every published release,
  because an update only installs over the previous APK when the code is higher.
- `app/build.gradle.kts` reads both values, so the APK metadata can never drift from the tag.

A release is rejected before the build when:

- the tag is not exactly `vVERSION_NAME`;
- `VERSION_NAME` is not `MAJOR.MINOR.PATCH` (a `-suffix` or `+build` is allowed);
- `VERSION_CODE` is missing, not an integer, or not strictly higher than the code stored in the
  previous release tag.

## One-time setup

### 1. Create the keystore, once, outside the repository

The same key must sign every release, or an update cannot be installed over the previous APK.
Keep the keystore and its passwords somewhere safe and backed up; losing them means existing
installations can only move to a new key by uninstalling, which deletes the data.

```bash
keytool -genkeypair \
  -keystore fitme-release.jks \
  -alias fitme \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Fit.me, O=Fit.me, C=BR"
```

Never commit the keystore: `*.jks` and `*.keystore` are already in `.gitignore`.

### 2. Add the four required secrets

In **Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | `base64 -w 0 fitme-release.jks` |
| `RELEASE_KEYSTORE_PASSWORD` | The keystore password |
| `RELEASE_KEY_ALIAS` | The key alias (`fitme` above) |
| `RELEASE_KEY_PASSWORD` | The key password |

Optionally, in **Settings → Secrets and variables → Actions → Variables**, add
`RELEASE_CERT_SHA256` with the certificate's SHA-256 from `keytool -list -v`. It is public
information, so it is a variable, not a secret: when present, `package-release.sh` requires the APK
to be signed by exactly that certificate. Without it, the debug-key check still applies.

`RELEASE_KEYSTORE_BASE64` is decoded into `$RUNNER_TEMP/release.keystore` during the run, used only
for that build, and deleted by a final `if: always()` step. It is never written to the workspace or
uploaded as an artifact.

### 3. Allow the workflow to write

`Release` needs `contents: write` to create the GitHub release; the job declares it, while the
workflow default stays `contents: read`. Repository settings must not restrict it further: under
**Settings → Actions → General → Workflow permissions**, choose **Read and write permissions**.
That raises the ceiling for every workflow, so also protect the `v*` tags (Settings → Rules →
Rulesets) and, if the repository offers it, put the release secrets behind an Environment with
required reviewers. A tag can point at any commit, and the release job runs the tagged code.

## Publishing a release

1. Bump `version.properties`:

   ```properties
   VERSION_NAME=0.1.1
   VERSION_CODE=2
   ```

2. Commit the change with a conventional message, for example
   `chore(release): 0.1.1`.
3. Create an **annotated** tag. The first line is the title; the body is the version description
   shown at the top of the release:

   ```bash
   git tag -a v0.1.1 -m "Fit.me 0.1.1" -m "Meal editing, the database error screen and automatic backup."
   ```

4. Push the commit and the tag:

   ```bash
   git push origin HEAD
   git push origin v0.1.1
   ```

The tag push is what starts the release. Do not create the GitHub release by hand: the workflow
creates it. A release that already exists is not modified; the job only reports success when both
assets are already attached.

### Before tagging: the manual upgrade smoke test

SPEC D71 asks for an upgrade smoke test that no CI job can perform, because it needs an installed
app and a device:

1. Install the previous release APK (`fitme-X.Y.Z-1.apk`) on a device or emulator.
2. Register a meal and set a goal.
3. Install the new `fitme-X.Y.Z.apk` over it, without uninstalling.
4. Confirm the app opens, the meal and the goal are still there, and the new version is shown by
   asking `adb shell dumpsys package dev.georgejr.fitme | grep versionName`.

The check is recorded in the release description or the pull request; the workflow does not repeat
it, because hosted runners have no emulator in this pipeline.

## What the workflow does

`.github/workflows/release.yml`, job `Release`, triggered by `push` of a `v*` tag:

1. Checks out the full history (`fetch-depth: 0`); the version check needs the previous tag.
2. Sets up JDK 21 from `.java-version`, Gradle and the Android SDK packages.
3. `make release-check TAG=<tag>` — validates the tag against `version.properties`, including the
   monotonic `VERSION_CODE`.
4. Fails fast when any of the four signing secrets is missing, with one `::error::` per secret.
5. `make verify` — the same acceptance gate as CI: format, lint, unit tests, coverage and the debug
   build. A tag never publishes an APK the project does not verify.
6. Decodes the keystore and runs `make release` with the signing environment variables.
7. `make package-release TAG=<tag>` — verifies the APK signature with `apksigner`, refuses a
   missing, unsigned or debug-signed APK (and, when `RELEASE_CERT_SHA256` is set, an APK signed by
   another key), copies it to `dist/fitme-X.Y.Z.apk` and writes the checksum.
8. Uploads `dist/*` as a workflow artifact (7 days).
9. Creates the release with `gh release create` when it does not exist yet, title `Fit.me vX.Y.Z`,
   body from `make release-notes`, assets `dist/*.apk` and `dist/*.sha256`. A rerun for an existing
   release is a no-op only when both assets are already attached; a release that exists without
   them fails the job instead of reporting a success whose APK never reached the release.
10. Deletes the decoded keystore.

Because the release step reports success only when a complete release already exists, re-running
the job for a tag never mutates a published release. A partial or draft release fails the job and
must be deleted by the owner before the tag is re-run.

## Release notes

`scripts/release-notes.sh <tag>` builds the body without network access:

- the annotated tag body, or its subject when there is no body, or `Fit.me X.Y.Z` as a fallback;
- a `Version X.Y.Z (versionCode N).` line;
- `## Changelog`, with sections for `feat`, `fix`, `perf`, `refactor`, `docs`, `test`, `build`,
  `ci`, `chore`, `style` and `revert`; a scope becomes a bold prefix (`- **ui:** ...`), merge
  commits and `chore(release):` commits are omitted;
- a link to the compare page of the repository when `GITHUB_REPOSITORY` or `origin` identifies it.

Write commit subjects for the changelog: they are the user-visible text of the release.

## Local commands

The workflow calls Make targets, so the same steps can be run locally against a checkout that
already has the tag:

```bash
make release-check TAG=v0.1.0     # validate the tag and the version bump
make verify                       # the acceptance gate
make release                      # signed APK when the FITME_* variables are set, else unsigned
make package-release TAG=v0.1.0   # verify the signature and produce dist/
make release-notes TAG=v0.1.0     # print the release body
```

`make release` reads the keystore from the environment, never from a properties file:

```bash
FITME_KEYSTORE_PATH=/secure/fitme-release.jks \
FITME_KEYSTORE_PASSWORD=... \
FITME_KEY_ALIAS=fitme \
FITME_KEY_PASSWORD=... \
make release
```

All four variables are required together: a path without the passwords fails at configuration time
with a clear message. Without `FITME_KEYSTORE_PATH` the build produces an unsigned APK instead of
failing, so a fresh checkout can still run `make release`. `package-release` then refuses that APK
with "the release is unsigned; signing is not configured", which is the intended safety net.

`package-release` finds `apksigner` on `PATH`, through `APKSIGNER`, or at
`$ANDROID_HOME/build-tools/37.0.0/apksigner`. Set `EXPECTED_CERT_SHA256` to also require a specific
signing certificate.

## Manual publication, if the workflow is unavailable

The same guarantees can be reproduced by hand:

```bash
make release-check TAG=v0.1.0
make verify
make release            # with the FITME_* variables
make package-release TAG=v0.1.0
(cd dist && sha256sum -c fitme-0.1.0.apk.sha256)
gh release create v0.1.0 \
  --title "Fit.me v0.1.0" \
  --notes-file <(make -s release-notes TAG=v0.1.0) \
  dist/*.apk dist/*.sha256
```

On macOS, use `(cd dist && shasum -a 256 -c fitme-0.1.0.apk.sha256)`.

## Verification performed

2026-12-06, locally:

- `make verify` — exit 0, 181 tests, domain 98.3 %, data 100 %.
- `scripts/check-version.sh` against throwaway clones: `v0.1.0` and a bumped `v0.1.1` accepted; a
  non-release `v*` tag ignored; a release tag reachable through a merge parent used as the
  baseline; a tag that does not match `version.properties`, a non-increasing `VERSION_CODE`, and a
  shallow clone all rejected with a clear message.
- `scripts/release-notes.sh` — picks the previous release tag (not a newer non-release tag) and
  prints the description, version line, grouped changelog and compare link.
- `make release` unsigned, then signed with a throwaway keystore in `/tmp`: `apksigner verify`
  accepted the certificate and `package-release` produced `fitme-0.1.0.apk` plus its checksum,
  which `sha256sum -c` confirms.
- `package-release` refused a debug-signed APK, an unsigned build, a certificate that does not match
  `EXPECTED_CERT_SHA256`, and a `VERSION_NAME` that is not semver.
- Both workflows parse as YAML; the scripts pass `bash -n` and `shellcheck`.

Not verified here: the hosted run itself. It needs the four secrets, the real keystore and a tag
push, so the first release must be triggered by the repository owner.

## Troubleshooting

| Symptom | Cause |
| --- | --- |
| `Tag vX.Y.Z does not match version.properties` | The tag and `VERSION_NAME` disagree; retag after fixing the file |
| `VERSION_CODE must increase` | The previous tag already carries this code; bump `VERSION_CODE` |
| `VERSION_CODE is missing from <tag>:version.properties` | A release tag was created before the version file; delete or fix the tag |
| `Missing repository secret: ...` | One of the four required secrets is absent or empty |
| `the release is unsigned; signing is not configured` | `make release` ran without the four `FITME_*` variables |
| `refusing to publish a debug-signed APK` | The signing config fell back to the debug key; check the four variables |
| `signing certificate mismatch` | The APK is not signed by `RELEASE_CERT_SHA256`; check the keystore and the repository variable |
| `shallow clone; the version check needs the full tag history` | `git fetch --unshallow` (or `fetch-depth: 0` in CI) |
| `Release ... exists as a draft` | Publish or delete the draft release, then re-run the tag workflow |
| `Release ... exists without the expected assets` | A partial or manually created release; delete it and re-run the tag workflow |
