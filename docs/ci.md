# CI

The workflow is `.github/workflows/ci.yml` with one job, `Verify`: check out, install the JDK from `.java-version` (21), set up Gradle, install `platforms;android-37.1` and `build-tools;37.0.0`, run `make lint`, `make test`, `make build`, and upload `app-debug`.

## Running the workflow locally with act

Tested with `act` 0.2.99, Docker, and the medium runner image `catthehacker/ubuntu:act-latest` (2.3 GB). The image has no JDK and no Android SDK, so the JDK comes from `actions/setup-java` and the host SDK is mounted.

Prerequisites:

- Docker daemon running.
- `act` installed (https://nektosact.com/).
- Android SDK in `$HOME/Android/Sdk` with `platforms;android-37.1` and `build-tools;37.0.0`, and the licences already accepted.

Run from the repository root:

```bash
mkdir -p /tmp/act-sdk-licenses
cp -a "$HOME/Android/Sdk/licenses/." /tmp/act-sdk-licenses/

act -j Verify \
  -P ubuntu-latest=catthehacker/ubuntu:act-latest \
  --pull=false --reuse \
  --artifact-server-path /tmp/act-artifacts \
  --container-architecture linux/amd64 \
  --container-options "-v $HOME/Android/Sdk:/opt/android-sdk:ro -v /tmp/act-sdk-licenses:/opt/android-sdk/licenses" \
  --container-options-policy allow \
  --env ANDROID_HOME=/opt/android-sdk \
  --env ANDROID_SDK_ROOT=/opt/android-sdk \
  --env GRADLE_USER_HOME=/tmp/gradle-home
```

Why each flag:

- `-P ubuntu-latest=catthehacker/ubuntu:act-latest` — the medium image has the runner tooling act needs without the 17 GB full image.
- `--artifact-server-path` — starts act's local artifact server. Without it `actions/upload-artifact` fails with `Unable to get the ACTIONS_RUNTIME_TOKEN`, the only failure seen in the first run.
- `--container-options "-v ..."` — mounts the host SDK; the read-only mount plus the writable `licenses` overlay lets `sdkmanager --licenses` run without changing the host SDK.
- `--reuse` — keeps the container between runs, so Gradle is incremental. Remove the container with `docker rm -f <act-container>` when finished.

Verified 2026-12-06: exit 0, every step green, and `app-debug.zip` (14 MB) under `/tmp/act-artifacts`.

The GitHub-hosted run still has to happen; the repository has no remote configured yet.
