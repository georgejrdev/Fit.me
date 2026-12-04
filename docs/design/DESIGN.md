# Design — Fit.me

## Figma

| Name | Link | Scope | Status |
| --- | --- | --- | --- |
| Fit.me | https://www.figma.com/design/9TBBQ2lWnEekdEn5FJJkrJ/Fit.me?node-id=0-1 | All 12 MVP screens | active |

## Decisions

### D-01 — Single `:app` module with a manual container

- Date: 2026-12-04
- Status: active
- Context: The MVP has 12 screens and one developer working with AI agents (SPEC D21). SPEC D33 fixes a single module with package-by-feature layers and MVVM plus a repository, and D34 fixes a manual dependency graph. The UI is pt-BR only (D24), so the `ui` package carries Portuguese labels while code stays in English (D37).
- Decision: One `:app` module with `core`, `domain`, `data` and `ui` packages. Screens follow MVVM with a repository between the view model and Room. `AppContainer` is built by hand in the application class and passed down; no DI framework.
- Rationale: 12 screens do not justify module boundaries or annotation processing. A single module keeps builds and navigation simple, and a manual container makes the object graph explicit and testable in one file.
- Alternatives considered: Multi-module split into `:core`, `:data` and `:ui` — rejected because it adds build complexity without a team boundary to protect; Hilt or Koin — rejected because they add annotation processing or runtime lookup for a graph small enough to read at once; one view model per use case — rejected as ceremony for CRUD screens.

### D-02 — Toolchain pinned to the versions proven in S0

- Date: 2026-12-04
- Status: active
- Context: The project starts from an empty repository on a fast-moving Android toolchain. Compose 1.13.1 declares `minCompileSdk` 37.1, so `compileSdk = 37` alone fails the build. AGP 9.4.1 pins KSP 2.2.10-2.0.2, which does not match the Kotlin 2.5.0 compiler used by the Compose plugin.
- Decision: Gradle 9.8.1; AGP 9.4.1 with built-in Kotlin support (no `kotlin-android` plugin, no `kapt`, no `kotlinOptions` block); Kotlin/Compose compiler plugin 2.5.0; KSP 2.3.15; Room 2.8.5; `compileSdk = 37` with `compileSdkMinor = 1`; `targetSdk = 37`; `minSdk = 26`; JDK 17.
- Rationale: `compileSdkMinor = 1` selects platform 37.1 and satisfies Compose's `minCompileSdk`. KSP 2.3.15 resolves above AGP's pinned 2.2.10-2.0.2 and was proven by a successful `kspDebugKotlin` run with Room on the classpath. AGP 9's built-in Kotlin removes the separate Kotlin Android plugin and the deprecated `kotlinOptions` block. `minSdk 26` covers Android 8.0 and newer without desugaring (D16).
- Alternatives considered: `compileSdk = 38` preview — not a stable target; downgrading Compose — loses current Material 3 fixes; `kapt` — slower and deprecated; keeping KSP 2.2.10-2.0.2 — incompatible with Kotlin 2.5.0.

### D-03 — Coverage gate per layer, no global threshold

- Date: 2026-12-04
- Status: active
- Context: SPEC D53 rejects a global coverage gate because a global percentage rewards getter tests. The repository rule asks for 80% coverage. Coverage tooling is not wired yet; S0 only proves the test harness.
- Decision: When Kover lands in S1, gate coverage per layer: `domain` at least 90% line coverage, `data` at least 80% line coverage, `ui` excluded, and no global threshold.
- Rationale: The nutrition math and the persistence mapping are where a defect changes a user's numbers, so they carry the strictest gate. Compose UI is covered by behaviour tests rather than line counting. Layer gates reconcile D53 with the repository's 80% rule without lowering it.
- Alternatives considered: One global 80% gate — rejected by D53; 100% on `domain` — unrealistic for defensive branches; no gate at all — contradicts the repository rule.

### D-04 — One CI job that calls the Makefile

- Date: 2026-12-04
- Status: active
- Context: SPEC D55 requires GitHub Actions with lint, unit tests and `assembleDebug`, while device tests stay local. Lint, tests and the debug build share the same runner, JDK and SDK packages.
- Decision: A single `Verify` job in `.github/workflows/ci.yml` runs `make lint`, `make test` and `make build` in that order and uploads the debug APK as the `app-debug` artifact.
- Rationale: Splitting the checks into three jobs would download the Android SDK three times and run the slow build in parallel with a lint that may fail in seconds. One job keeps a single SDK install, fails fast in step order, and still exposes one stable required check for branch protection.
- Alternatives considered: Three jobs named `Lint`, `Test` and `Build` — rejected for the triple SDK download and wasted parallel work; a build matrix — there is no second environment to cover; inline Gradle commands — rejected because CI must call the project's own Makefile targets.

### D-05 — Transitive exported components stay, guarded by manifest review

- Date: 2026-12-04
- Status: active
- Context: SPEC D59 states that only the launcher activity is exported. The merged manifest of the release build does not match that sentence literally: `androidx.profileinstaller.ProfileInstallReceiver` is exported because `androidx.profileinstaller:1.4.0` arrives transitively through `androidx.compose.ui:ui-tooling-preview`. The debug manifest additionally exposes `androidx.compose.ui.tooling.PreviewActivity` and `androidx.activity.ComponentActivity`.
- Decision: Keep the transitive components and document them; do not strip them with `tools:node="remove"`. `MainActivity` remains the only exported component the project itself declares. D59 is read as a rule about the app's own manifest, not about every transitive library.
- Rationale: `ProfileInstallReceiver` is exported with `android:permission="android.permission.DUMP"`, which only shell and privileged system apps hold, and it answers only to `androidx.profileinstaller.action.*` broadcasts; removing it would break baseline profile installation and gain no reachable attack surface. `PreviewActivity` and `ComponentActivity` come from the Compose tooling artifact, which is `debugImplementation` only and never reaches the release APK. `InitializationProvider` and `Room`'s `MultiInstanceInvalidationService` are already `exported="false"`. Merged-manifest review stays part of every release check so a genuinely unguarded export is caught.
- Alternatives considered: `tools:node="remove"` on `ProfileInstallReceiver` — loses profile installation for no real risk reduction; `androidx.profileinstaller` exclusions — the same, and the dependency returns with the next Compose bump; rewriting D59 — rejected because the intent (no reachable entry point beyond the launcher) is already satisfied and the spec stays as approved.
