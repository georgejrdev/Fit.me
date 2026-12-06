# Run — Release pipeline and the open acceptance items

- Date: 2026-12-06
- Branch: `feature/s0-foundation`
- Lead: orchestration agent

## Objective

Implement everything that was open after the CI work:

1. **AC-29 / release pipeline** — a `vX.Y.Z` tag publishes a signed `fitme-X.Y.Z.apk` and its
   SHA-256 to GitHub Releases, together with a version description and a changelog grouped by
   conventional-commit type.
2. **AC-25** — Android Auto Backup rules include the Room database and preferences and exclude the
   cache, declared through `dataExtractionRules` and `fullBackupContent`.
3. **AC-24** — a forced database open failure (e.g. a failed migration) shows an error screen and
   leaves the database unchanged.
4. **D36** — Home refreshes the local date on resume and at midnight.
5. **D61** — release signing config driven by environment variables, keystore outside the repo.

`make verify` is the acceptance command. No push, tag, merge or PR.

## Scope

- Release: `version.properties`, `app/build.gradle.kts`, `scripts/{install-android-sdk,check-version,release-notes,package-release}.sh`, `.github/workflows/release.yml`, `.github/workflows/ci.yml`, `Makefile`, `.gitignore`, `docs/release.md`.
- Backup: `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/{backup_rules,data_extraction_rules}.xml`.
- Failure screen: `core/AppContainer.kt`, `FitMeApplication.kt`, `MainActivity.kt`, `ui/error/`, `strings.xml`.
- Refresh: `ui/home/HomeViewModel.kt`, `ui/navigation/FitMeNavHost.kt`.
- Tests: new Robolectric/Compose tests for the three behaviours.
- Docs: `docs/design/DESIGN.md` (new decision), `docs/ci.md`, `README.md`, both human guides.

## Verification plan

- `bash -n` and `shellcheck` on every new script.
- YAML parse of both workflows (PyYAML; `actionlint` is not installed here).
- `make verify` (format, lint, unit tests, coverage gate, debug build).
- `scripts/check-version.sh` and `scripts/release-notes.sh` against a throwaway clone with test tags.
- `make release` unsigned locally, then `scripts/package-release.sh` must refuse it (no keystore).
- Hosted release itself cannot be proven here: no GitHub credential, no keystore, no secrets.

## Log

- 2026-12-06 — Scope fixed. Baseline: tree clean except the SPEC/Kickoff AC-29 edits; 171 tests
  green; domain 98.3%, data 100%.
- 2026-12-06 — Implementation: release pipeline, AC-25, AC-24 and D36 landed; `make verify` green
  with 178 tests (domain 98.3 %, data 100 %). Unsigned and signed release paths proven with a
  throwaway keystore in `/tmp`.
- 2026-12-06 — Docs: `docs/release.md` created; `docs/ci.md`, `DESIGN.md` (D-21…D-24), `README.md`
  and both installation guides updated, bilingual parity kept.
- 2026-12-06 — Review + security in parallel. Blocking findings: `check-version.sh` could skip the
  versionCode comparison; `release.yml` reported success for an existing release without assets;
  the eager DB open ran on the main thread; autocert pinning was missing; backup encryption was not
  gated. Medium/low: missing ticker/manifest/container tests, unsigned-APK message, semver path
  validation.
- 2026-12-06 — Fix cycle 1: previous release tag = highest reachable `v*` tag whose name matches the
  committed `VERSION_NAME` (handles merge parents, ignores test tags, rejects shallow clones);
  `release-notes.sh` uses the same selector and reads the tagged `version.properties`; the release
  step requires both assets and rejects drafts; `EXPECTED_CERT_SHA256` pin; semver and symlink
  guards; all four `FITME_*` required together; DB closed on failed open, retry guarded; cloud
  backup requires encryption; three tests added (ticker, manifest wiring, container open failure).
- 2026-12-06 — Re-review found a release-blocking interaction: the job-level `FITME_KEYSTORE_PATH`
  made `make verify` see a half-configured keystore. Fixed by scoping the path to the decode/build/
  cleanup steps and reading the environment through `providers.environmentVariable` (client env,
  not the Gradle daemon's). Fixed cycle 2 also aligned docs and the troubleshooting table.
- 2026-12-06 — QA forced re-run (`--rerun-tasks`, 76/76 tasks): 181 tests, 0 failures, domain
  98.3 %, data 100 %; shellcheck, `bash -n`, both YAML files, signed build, checksum and every
  rejection path green. QA's two low findings (release-notes version line, troubleshooting text)
  were fixed and re-tested.

## Final report

**Status:** done-with-risks. All locally provable acceptance criteria pass; the hosted release and
the on-device upgrade cannot be proven from this environment.

**Objective and acceptance criteria.** Implement AC-29 (tag-driven signed release with description
and changelog), AC-25 (Auto Backup includes DB/preferences, excludes cache), AC-24 (fail-closed DB
error screen), D36 (Home date refresh), D61 (env-based signing, keystore outside the repo), with
`make verify` as the gate. No push, tag, merge or PR.

**What changed.**
- Release: `version.properties`; `app/build.gradle.kts` (version + signing config, all four
  `FITME_*` variables, `providers.environmentVariable`); `scripts/{install-android-sdk,check-version,
  release-notes,package-release}.sh`; `.github/workflows/release.yml`; `ci.yml` calls the SDK script;
  `Makefile` targets; `.gitignore` `dist/`; `docs/release.md`.
- Backup: `AndroidManifest.xml`, `res/xml/{backup_rules,data_extraction_rules}.xml`,
  `BackupRulesTest`.
- Failure screen: `core/AppState.kt`, `AppContainer` (eager open, close on failure),
  `FitMeApplication` (state machine, guarded retry), `MainActivity`, `ui/error/DatabaseErrorScreen.kt`,
  pt-BR strings, `MainActivityErrorTest`, `DatabaseErrorScreenTest`, `DatabaseFailClosedTest`.
- Refresh: `HomeViewModel` (date flow + ticker), `FitMeNavHost` (ON_RESUME), `HomeViewModelRefreshTest`.
- Docs/spec: `SPEC.md` AC-29 + change log, `Kickoff.md`, `DESIGN.md` D-21…D-24, `docs/ci.md`,
  `README.md`, both installation guides.

**Verification.** `make verify` exit 0; 181 tests, 0 failures; domain 98.3 % (170/173), data 100 %
(275/275); QA re-ran all 76 tasks with `--rerun-tasks`, same result. `shellcheck` and `bash -n`
clean; both workflows parse. `check-version.sh` accepts a valid bump and rejects a wrong tag, a
non-increasing code, a non-integer code and a shallow clone; ignores `v2-test`; uses a release
reachable only through a merge parent. `release-notes.sh` prints the tagged description, version
line and grouped changelog. Signed release with a throwaway keystore verified by `apksigner`;
`package-release.sh` produced the APK + SHA-256, `sha256sum -c` OK, and refused unsigned,
debug-signed, wrong-fingerprint and hostile-version inputs. `make verify` passes with no signing
env; a half-configured keystore fails at configuration time.

**Open / out of scope.** Hosted `Release` run (needs the four secrets, the optional
`RELEASE_CERT_SHA256` variable, a real keystore and a tag push); the D71 on-device upgrade smoke
test; real Auto Backup behaviour on a device. All are documented, not claimed as verified.

**Decisions.** Immutable release: a rerun succeeds only for a complete release, a partial or draft
release fails. The version check uses the highest reachable release tag, not `git describe` on the
first parent. The certificate fingerprint is a repository variable, not a secret. The DB open stays
synchronous for schema v1 (no migration, small file) and moves to a background dispatcher with the
first real migration (D-23).

**Risks.** The release workflow's hosted behaviour, `gh` asset inspection and the Gradle client/daemon
environment are only reasoned about, not executed on GitHub. `check-version.sh` depends on full tag
history (enforced). The main-thread DB open can ANR on a future large migration.

**Next.** The owner creates the keystore and the four secrets, pushes an annotated `v0.1.0`, watches
the first hosted run, and performs the D71 upgrade smoke test on a device.
