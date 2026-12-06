# CI

The workflow is `.github/workflows/ci.yml` with one job, `Verify`: check out, install the JDK
from `.java-version` (21), set up Gradle, install `platforms;android-37.1` and
`build-tools;37.0.0`, run `make lint`, `make test`, `make coverage`, `make build`, and upload
`app-debug`.

GitHub Actions is the authoritative gate. `act` is the local mirror used before a push; it runs
the same workflow file, not a copy of it.

## Quick start

With Docker, `act` and the Android SDK already installed:

```bash
make ci-local
```

The script checks the prerequisites, mounts the host SDK read-only, keeps the Gradle cache in a
named Docker volume, runs the `Verify` job, and prints the path of `app-debug.zip`.

## Dependencies

Measured on 2026-12-06 (Arch Linux, act 0.2.99):

| Component | Size | Needed by | Installed by |
| --- | --- | --- | --- |
| `act` 0.2.99 | 22 MB | `make ci-local` | Developer |
| Docker Engine 29.10.1 | — (not measured) | `make ci-local` | Developer |
| `catthehacker/ubuntu:act-latest` | 2.32 GB on disk | the job container | Pulled on first run |
| Eclipse Temurin 21 | 362 MB | `actions/setup-java` | Downloaded into act's toolcache |
| Android SDK: `cmdline-tools`, `platform-tools`, `platforms;android-37.1`, `build-tools;37.0.0` | 473 MB | the build | Developer (Android Studio) |
| Gradle 9.8.1 + dependencies | ~1.5 GB | the build | Downloaded into a named volume |
| `app-debug.zip` | 14 MB per run | the upload step | act's local artifact server |

The runner image has **no JDK and no Android SDK**; that is why the JDK comes from the workflow
and the SDK is mounted from the host. No emulator, system image or `adb` is required.

`act` is not a substitute for GitHub Actions: it replays the workflow in a container and
approximates the hosted runner. Some steps depend on GitHub services and need the local
substitutes described below.

## Installing the prerequisites

### Linux

Docker Engine from the distribution or from Docker's own repository, so the daemon is recent.
The user must be able to talk to the daemon (member of the `docker` group, after a re-login).

`act` is a single binary. Install it through the package manager when available, or through the
official script:

```bash
curl --proto '=https' --tlsv1.2 -sSf https://raw.githubusercontent.com/nektos/act/master/install.sh | sudo bash
```

Alternatives: `brew install act` (Linux and macOS), the `gh-act` GitHub CLI extension, the COPR
repository on Fedora, the AUR on Arch, or the release tarball from GitHub.

### macOS

`brew install act` plus Docker Desktop or `colima`. The runner image is `amd64` only, so on
Apple Silicon the script runs it under emulation (`--container-architecture linux/amd64`): it
works, but it is significantly slower.

### Windows

Docker Desktop with the WSL2 backend, `winget install nektos.act`, and run the command from
inside WSL. The repository path must be visible to Docker.

### Android SDK

Install Android Studio, or the command-line tools, and expose `ANDROID_HOME`:

```bash
sdkmanager "platforms;android-37.1" "build-tools;37.0.0"
sdkmanager --licenses
export ANDROID_HOME="$HOME/Android/Sdk"
```

`ANDROID_SDK` overrides the SDK path when it is not `$ANDROID_HOME` or `$HOME/Android/Sdk`.

### Verify the installation

```bash
act --version
docker info
make verify      # host acceptance: Spotless, lint, tests, coverage, debug APK
make ci-local    # the workflow itself
```

## What the script does

`scripts/ci-local.sh`:

1. Fails early when `act`, the Docker daemon, `sdkmanager`, `platforms;android-37.1` or
   `build-tools;37.0.0` are missing.
2. Copies the SDK licences to `build/act-sdk-licenses`, a writable overlay used by the
   `sdkmanager --licenses` step. The SDK itself stays read-only.
3. Creates the `fitme-act-gradle` volume, which holds `GRADLE_USER_HOME` between runs.
4. Pulls the runner image only when it is absent.
5. Runs `act -j Verify` with the flags below.
6. On exit, removes the job container and the `act-CI-Verify-*` volumes that act leaves behind.
   The Gradle volume and act's `act-toolcache` volume are kept.

Why each flag matters:

- `-P ubuntu-latest=catthehacker/ubuntu:act-latest` — the medium image has the runner tooling
  without the 17 GB full image.
- `--artifact-server-path` — starts act's local artifact server. Without it
  `actions/upload-artifact` fails with `Unable to get the ACTIONS_RUNTIME_TOKEN`.
- `--container-options "..."` — mounts the host SDK read-only and the Gradle volume.
- `--container-options-policy allow` — permits those host path mounts; the default policy
  restricts them.
- `--env ANDROID_HOME=...` — the workflow's SDK step reads it; the hosted runner image sets it,
  act's image does not.
- `--pull=false` — the image was already pulled (or checked) by the script.

## Release workflow

`.github/workflows/release.yml` is the second workflow. It is not part of `Verify` and `make
ci-local` does not run it: it is triggered only by a `v*` tag push, because it publishes a signed
artifact and cannot be meaningfully replayed locally without the keystore and the four repository
secrets.

It performs the same setup as `Verify` (checkout with full history, JDK 21, Gradle, the SDK script),
then validates the tag against `version.properties`, checks that the signing secrets exist, runs
`make verify`, builds the signed APK, packages it with `scripts/package-release.sh`, uploads
`dist/*` as an artifact, and creates the GitHub release. The `Release` job declares
`contents: write`, which the release step needs; the workflow default stays `contents: read`.

The release process, the one-time keystore and secrets setup, the version bump rules and the local
commands are documented in [docs/release.md](release.md).

## Storage

Beyond a normal Android setup, `make ci-local` needs the 2.32 GB image, the 362 MB JDK cache and
roughly 1.5 GB of Gradle dependencies: about 4 to 5 GB. The JDK and Gradle caches are optional
and can be deleted at the cost of a slower next run.

Cleaning everything:

```bash
docker rm -f $(docker ps -aq --filter name=act-CI-Verify)
docker volume rm $(docker volume ls -q --filter name=act-CI-Verify)
docker volume rm fitme-act-gradle act-toolcache
docker image rm catthehacker/ubuntu:act-latest
```

The artifact of each run is `build/act-artifacts/<run>/app-debug/app-debug.zip` (14 MB); `build/`
is ignored by Git.

## Differences from the hosted runner

- The image approximates `ubuntu-latest`; preinstalled tool versions can drift from GitHub's.
- act's Docker-based jobs run as `linux/amd64`. On Apple Silicon that means emulation.
- The Gradle cache is the local volume, not GitHub's cache service; cache behaviour of the
  hosted run is not reproduced.
- The image tag `act-latest` floats. Pin `ACT_IMAGE` to a digest to reproduce a specific run.
- The first run is slower: it downloads the JDK, Gradle and the dependencies.

## Evidence

2026-12-06: `act` 0.2.99, Docker 29.10.1, medium image, host SDK mounted read-only with the
licences overlay, local artifact server. Exit 0; every step green, including the upload;
`app-debug.zip` 14 MB. The GitHub-hosted run is still pending: no tag or push was made from this
environment, and the first release needs the repository secrets described in
[docs/release.md](release.md).
