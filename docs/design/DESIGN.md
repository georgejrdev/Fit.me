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
- Decision: Gradle 9.8.1; AGP 9.4.1 with built-in Kotlin support (no `kotlin-android` plugin, no `kapt`, no `kotlinOptions` block); Kotlin/Compose compiler plugin 2.5.0; KSP 2.3.15; Room 2.8.5; `compileSdk = 37` with `compileSdkMinor = 1`; `targetSdk = 37`; `minSdk = 26`; JDK 21 (the JDK baseline moved from 17 to 21 in D-06).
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
- Decision: A single `Verify` job in `.github/workflows/ci.yml` runs `make lint`, `make test`, `make coverage` and `make build` in that order and uploads the debug APK as the `app-debug` artifact.
- Rationale: Splitting the checks into three jobs would download the Android SDK three times and run the slow build in parallel with a lint that may fail in seconds. One job keeps a single SDK install, fails fast in step order, and still exposes one stable required check for branch protection. The coverage gate runs between tests and the APK build because a missing threshold should fail before packaging.
- Alternatives considered: Three jobs named `Lint`, `Test` and `Build` — rejected for the triple SDK download and wasted parallel work; a build matrix — there is no second environment to cover; inline Gradle commands — rejected because CI must call the project's own Makefile targets.
- Evidence (2026-12-06): the whole job is green under `act` 0.2.99 with the medium image, the host SDK mounted read-only, and act's local artifact server (`app-debug.zip` 14 MB). The procedure is in `docs/ci.md`. The GitHub-hosted run remains pending because the repository has no remote. The JDK step names Temurin because the hosted runner images pre-cache that distribution (a cache hit instead of a download) and the action requires an explicit vendor; the version still comes from `.java-version`.

### D-05 — Transitive exported components stay, guarded by manifest review

- Date: 2026-12-04
- Status: active
- Context: SPEC D59 states that only the launcher activity is exported. The merged manifest of the release build does not match that sentence literally: `androidx.profileinstaller.ProfileInstallReceiver` is exported because `androidx.profileinstaller:1.4.0` arrives transitively through `androidx.compose.ui:ui-tooling-preview`. The debug manifest additionally exposes `androidx.compose.ui.tooling.PreviewActivity` and `androidx.activity.ComponentActivity`.
- Decision: Keep the transitive components and document them; do not strip them with `tools:node="remove"`. `MainActivity` remains the only exported component the project itself declares. D59 is read as a rule about the app's own manifest, not about every transitive library.
- Rationale: `ProfileInstallReceiver` is exported with `android:permission="android.permission.DUMP"`, which only shell and privileged system apps hold, and it answers only to `androidx.profileinstaller.action.*` broadcasts; removing it would break baseline profile installation and gain no reachable attack surface. `PreviewActivity` and `ComponentActivity` come from the Compose tooling artifact, which is `debugImplementation` only and never reaches the release APK. `InitializationProvider` and `Room`'s `MultiInstanceInvalidationService` are already `exported="false"`. Merged-manifest review stays part of every release check so a genuinely unguarded export is caught.
- Alternatives considered: `tools:node="remove"` on `ProfileInstallReceiver` — loses profile installation for no real risk reduction; `androidx.profileinstaller` exclusions — the same, and the dependency returns with the next Compose bump; rewriting D59 — rejected because the intent (no reachable entry point beyond the launcher) is already satisfied and the spec stays as approved.

### D-06 — JDK 21 is the build baseline

- Date: 2026-12-04
- Status: active
- Context: S0 was built on JDK 17, so the Robolectric tests had to run on SDK 35. Robolectric 4.18.1 refuses SDK 36 on Java 17 with "Android SDK 36 requires Java 21". The developer machine now pins `java openjdk-21` through asdf, and the project has a `.tool-versions` file.
- Decision: The project targets JDK 21. `.java-version`, `.tool-versions`, the README and both human guides name 21, and CI keeps reading `.java-version`, so CI and the machine run the same JVM.
- Rationale: One JVM for local and CI removes the "works on my machine" class of failure. JDK 21 is the current LTS and is supported by AGP 9.4.1, Gradle 9.8.1, Kotlin 2.5.0 and KSP 2.3.15. It also unlocks Robolectric SDK 36 if a test ever needs it.
- Alternatives considered: stay on 17 and keep tests at SDK 35 — rejected because the machine already moved and a split JDK is a silent source of divergence; target 25 — not needed by any dependency and not yet the machine default.

### D-07 — Search, duplicate detection and ranking run in memory

- Date: 2026-12-04
- Status: active
- Context: R24 and AC-13 require accent- and case-insensitive search ("cafe" finds "Café") ordered by recent use, then name. SQLite's `lower()` only folds ASCII, so a `LIKE`/`lower()` query cannot match "Café" against "cafe" without a normalized column or the ICU extension.
- Decision: `FoodDao` only exposes ordered reads. `FoodSearch.normalize` (Unicode NFD minus combining marks, lowercase, whitespace collapsed) does matching, ranking and duplicate comparison in `RoomFoodRepository`, over the catalog loaded from Room.
- Rationale: The MVP catalog is manual and small (the performance budget is 50 foods), so loading it is cheap and the rule lives in one tested pure function. A normalized column would add schema and migration surface for a problem that disappears at this size, and ICU is not guaranteed on every device.
- Alternatives considered: a `name_normalized` column with an index — rejected as premature for a manual catalog; `LIKE` with `COLLATE NOCASE` — does not fold accents; SQLite ICU extension — an extra native dependency and not present on stock Android.

### D-08 — Room schemas are copied into the debug assets for Robolectric

- Date: 2026-12-04
- Status: active
- Context: AC-22 requires `MigrationTestHelper` to open schema v1 in a unit test. The helper reads the JSON from the instrumentation context's assets. Robolectric (through AGP's `test_config.properties`) points at the merged **debug** assets, not at the `test` source set, so `sourceSets["test"].assets` has no effect and the helper fails with "Cannot find the schema file in the assets folder".
- Decision: A `CopyRoomSchemasTask` copies `app/schemas` into `build/generated/roomSchemas`, and `androidComponents.onVariants` attaches it to the debug variant through `addGeneratedSourceDirectory`. The release variant never includes it.
- Rationale: The schema test runs in the same JVM suite as everything else, so `make verify` proves AC-22 on every commit without an emulator. Keeping the copy debug-only means the shipped APK does not carry schema JSON.
- Alternatives considered: pointing `schemaDirectory` at `src/debug/assets` — rejected because AC-22 names `schemas/`; moving the test to `androidTest` — it would stop running in CI, and D55 keeps device tests local; asserting that the JSON file exists — does not prove the helper can open it.
- Follow-up: AGP 9.4.1 does not propagate the generated-directory dependency to every lint task, so the build declares `dependsOn` for tasks whose name contains `lint`. Revisit when AGP fixes it; the comment in `app/build.gradle.kts` marks the workaround.

### D-09 — Coverage is gated per layer by a dedicated Gradle task

- Date: 2026-12-04
- Status: active
- Context: D-03 requires `domain` at 90% and `data` at 80% with no global threshold, and excludes `ui`. Kover 0.9.11's project-level DSL (`kover { reports { verify { rule(name) { minBound(n) } } } }`) accepts only one bound per rule and `KoverVerifyRule` exposes no class filters, so a single rule cannot express two layers. The settings-level API (`org.jetbrains.kotlinx.kover.aggregation`) does expose per-rule filters, but its rules were never read by the project report tasks: `koverVerify` passed even with `minBound(100)`, and its aggregated XML stayed empty without a root `kover(project(":app"))` dependency.
- Decision: Kover is applied as the project plugin only. `:app:koverXmlReport` produces the report with generated code excluded (`*_Impl*`, `*_ImplKt`, `*_Factory`, `*_Module*`, `Compose*`, `androidx.*`, `kotlinx.*`), and `:app:verifyCoverage` parses that XML and enforces one rule per layer: `dev.georgejr.fitme.domain.` at 90 and `dev.georgejr.fitme.data.` at 80. `make verify` runs it after `testDebugUnitTest`.
- Rationale: The gate is deterministic, fails with a readable message naming the layer, the actual percentage and the required one, and does not depend on an experimental Kover API. The task also skips `_Impl` classes defensively in case the report filter changes.
- Alternatives considered: one global Kover rule — rejected because it recreates the global gate D-03 forbids and would let `domain` fall to 80%; the settings/aggregation plugin — rejected after it proved inert for this build; a third-party coverage plugin — an extra dependency for a task of about 40 lines.
- Evidence: `domain` 168/173 = 97.11%, `data` 275/275 = 100.00%, 124 tests green, `make verify` exit 0. Induced failure with `domain` at 100% produced `dev.georgejr.fitme.domain.: 97.11% (required 100%, 168/173 lines)` and exit 1.
- Follow-up: If Kover ships a stable per-rule filter in the project DSL, replace the custom task and keep the thresholds unchanged.

### D-10 — Type-safe navigation and the first UI slice

- Date: 2026-12-04
- Status: active
- Context: S2 starts from the 12 Figma frames. D35 fixes Navigation Compose with type-safe routes, D33 MVVM plus repository, and D37 keeps code in English with pt-BR strings. The Home frame (`1:3`) and the nutrient frame (`4:14`) are the two screens every other flow returns to, so they are the first slice. The existing `MainActivityTest` asserts that the app name is displayed, and the rule forbids editing existing tests without approval.
- Decision: Navigation uses `kotlinx.serialization` `@Serializable` destinations in `ui/navigation/Routes.kt`, wired in `FitMeNavHost`. Home and Nutrient detail are implemented against `HomeViewModel`, which combines the day flow, the goals flow and the preferences flow. The remaining destinations (`GoalsRoute`, `AddMealRoute`, meal view/edit/delete) resolve to an explicit `ComingSoonScreen` with a back action, never to a dead button. Home carries a 32 dp top bar with the app name, matching the grey strip in the frame and keeping the existing smoke test valid without editing it. Icons come from `material-icons-core`, which the Compose BOM already versions; the extended icon set is not added.
- Rationale: Serializing routes gives compile-time safety for the meal flow arguments (D35) and costs one plugin already compatible with Kotlin 2.5.0. One view model for both screens keeps the day snapshot identical across them. A visible "Em construção" screen is honest about what is not built and keeps every navigation edge testable.
- Alternatives considered: string routes — rejected by D35 and by the argument safety the meal flow needs; a bottom navigation bar — the frames have none; `material-icons-extended` — several megabytes for a handful of glyphs; hiding unimplemented actions — leaves the design's action bar incomplete and makes the gap invisible.
- Evidence: `make verify` exit 0 with 128 tests, `domain` and `data` gates green; app installed on the API 26 emulator, Home rendered with zero data and the goals prompt, tapping "clique aqui para ver tudo" opened the eight nutrient bars, no crash in `logcat -b crash`.
- Follow-up: Nutrient detail repeats the day summary only as bars; the frame also shows the kcal ring and pinned counters, to be added when the header is extracted into a shared component.

### D-11 — Goals screen, "sem meta" and a persistent goals entry point

- Date: 2026-12-05
- Status: active
- Context: Frame `16:28` ("Metas") plus R8 (edit the eight goals), R28/AC-16 (dirty-form confirmation) and AC-27 (a nutrient with goal 0 shows "sem meta" with no bar, and the Home prompt disappears once any goal is set). The frame has no save button and no back affordance, and the only goal entry point implied by the design is the "Definir metas" prompt that AC-27 hides after the first save. `GoalRepository.save` already replaces the row for a given effective date (D29), and D78 defines goal 0 as "no goal".
- Decision: `GoalsViewModel` holds the eight fields and delegates parsing to a pure `parseGoals`, which accepts comma and dot as decimal marks and rejects non-numbers and negatives; a blank field is saved as 0. Loading renders a 0 goal as a blank field, matching the frame. The screen adds a back arrow and a "salvar" button (deviation from the frame), shows the parse error inline, and opens a discard dialog on system back or the arrow when the form is dirty (R28). Saving writes the goals effective today and pops back through a `saved` `SharedFlow`. Nutrient detail shows "sem meta" and skips the progress bar when a nutrient's goal is 0 (AC-27). Home's top bar grows from 32 dp to 48 dp and carries a "Definir metas" action, so R8 stays reachable after AC-27 hides the prompt; 48 dp is the Material minimum touch target the accessibility NFR asks for.
- Rationale: A pure parser is testable without a ViewModel and keeps the error rules in one place. Writing an empty field as 0 reuses D78 instead of adding a nullable goal column. The top-bar action is the smallest change that keeps R8 satisfiable and discoverable; a hidden or ring-only gesture would leave the requirement unreachable for most users.
- Alternatives considered: a save button inside the frame's layout with no back arrow — leaves the form with no explicit exit; making the kcal ring the only entry point — no visual affordance after the prompt disappears; keeping the 32 dp bar and shrinking the action below 48 dp — violates the accessibility NFR; treating "." as a thousands separator — ambiguous with the decimal keyboard and not needed by the MVP.
- Test change: `HomeScreenTest`'s empty-state case now calls `performScrollTo()` on "Nenhuma refeição registrada hoje." because the 48 dp bar pushes the text out of the Robolectric viewport. The assertion itself is unchanged; the adjustment was explicitly approved by the user on 2026-12-05 and is recorded in the commit message.
- Evidence: `make verify` exit 0 with 137 tests and both coverage gates green. On the API 26 emulator: goals saved 91 g of protein, the row was replaced (not duplicated) when changed to 100 g for the same date, the top-bar action reopened the form prefilled with 91, and Nutrient detail rendered "Proteína: 0/100 g" with a bar while the other seven read "sem meta" with no bar. No crash in `logcat -b crash`.
- Follow-up: The goals form has no per-field inline error; the single message below the fields is enough for eight numeric inputs but should become per-field if the form grows.

### D-12 — Add, edit and view meal share one screen; the picker is a state

- Date: 2026-12-05
- Status: active
- Context: Frames `4:200` (add), `13:208` (edit), `4:302` (view) and `20:28` (quantity inline) cover R9–R12, R20, R21 and R28. The add and edit frames are identical apart from the title, the picker expands one food at a time with the quantity field directly below it (D7), and the frames show no save button. AC-11 requires an empty quantity to keep the add action disabled; AC-12 requires zero-item meals to be impossible from the UI.
- Decision: Add and edit use one `MealEditScreen` and one `MealEditViewModel`; `mealId` null means a new meal for today, otherwise the meal is loaded and its type, items and `createdAt` are preserved. The food picker is a state of the same screen (`picker` in the UI state) rather than a destination, so the draft cannot be lost while browsing foods; back closes the picker before it can leave the screen. One food expands at a time with the quantity input below it, matching frame `20:28`; the add button is enabled only for a valid quantity, so the "any selected food" wording of AC-4 holds by construction. Quantities accept comma or dot and reject empty, zero and negative values. The meal form adds a "salvar" button that the frame does not have, disabled while the draft has no items; `saveMeal` keeps its own empty-list guard (D42). Deleting a meal asks for confirmation on Home (R28) and relies on the day flow to refresh the totals (AC-5). Saving marks each used food, so search keeps ordering by recent use (D46).
- Rationale: One screen keeps the draft in memory and removes the need to serialize it between destinations, which is where a multi-step form usually loses data. A single expanded card follows the frame and makes the disabled state of the add action unambiguous.
- Alternatives considered: a separate picker destination carrying the draft — needs a shared scoped ViewModel or a serialized draft, more moving parts for no user-visible gain; multi-select with a global add button — contradicts frame `20:28`; auto-saving on back — hides the confirm-before-discard rule of R28.
- Deviations: the frame has no save button; the food card shows the brand, but a saved item cannot, because `meal_item` stores the snapshot without the brand (SPEC §5); the picker omits the frame's pencil (food editing) until the food form exists, to avoid a dead button; "criar novo alimento" opens the explicit "Em construção" screen.
- Evidence: `make verify` exit 0 with 150 tests and both gates green. On the API 26 emulator the full loop worked: Home → new meal → add food → inline quantity 150 g → totals 195 kcal → save → Home with 195 kcal and 4 g protein → view → back → edit the type to "Almoço" → save → Home under Almoço → delete with confirmation → totals back to 0. No crash in `logcat -b crash`.
- Verification fixture: the catalog was seeded by inserting two foods directly into the emulator database, because the food form is not built yet. This is emulator state, not a repository fixture, and must not be treated as seed data.
- Follow-up: the food catalog (create/edit/list, R13, R23–R26) is the next slice and the only thing between this flow and a usable app.

### D-13 — The food catalog is one form reached from the meal picker

- Date: 2026-12-05
- Status: active
- Context: Frames `4:383` (create), `13:20` (edit) and `4:339` (list/search) cover R13, R14, R23–R26 and R28, with AC-6 (invalid food rejected), AC-14 (duplicate warns but persists) and AC-26 (empty catalog offers creation and the new food appears). D9 fixes eight nutrients, D30 archives instead of deleting, D38 asks before refreshing snapshots, D39 allows one unit per food (g/ml/un) and D47 makes duplicates a non-blocking warning. The frames show seven nutrient rows and no archive action; `4:339` is the same list the meal picker already renders.
- Decision: `FoodFormScreen`/`FoodFormViewModel` handle both create and edit, selected by an optional `foodId`, exactly like the meal form (D12). The form always shows all eight nutrients in canonical order, so "Gordura total" is present even though the frame omits it. kcal is required, every other nutrient defaults to 0 when blank, and the pure `parseFoodInput` delegates the final rules to `FoodValidator` (blank name, reference quantity ≤ 0, non-finite or negative nutrient). The reference quantity is a decimal field plus a unit selector limited to g/ml/un; there is no conversion. Saving first runs `findDuplicates` excluding the food being edited; a match opens a non-blocking dialog whose confirmation persists anyway (AC-14). Editing a food that meals already use asks whether to refresh their snapshots (R19) and calls `refreshSnapshots` only on consent. Editing exposes "arquivar alimento", which fetches `usageCount` for the plural message and confirms before archiving (R28/D30). The picker gains a pencil per food, and the catalog has no separate destination: `4:339` is the picker, so create/edit are reached from the meal flow, which is also where a new food is immediately needed.
- Rationale: A single form keeps the two nearly identical frames from diverging and reuses the validation and duplicate rules in one place. Requiring kcal and defaulting the rest to 0 matches label reading, where calories are mandatory and the remaining nutrients are often missing. Reusing the picker as the catalog avoids a fifth navigation destination that the frames do not define, and the pencil is the frame's own affordance for editing.
- Alternatives considered: a standalone catalog screen with its own menu entry — no frame and no requirement ask for one; blocking duplicates — D47 rejects it and real products repeat; converting between units — D39 keeps one unit per food; silently archiving from a list — R28 requires confirmation.
- Deviations: the form has eight nutrient rows instead of the frame's seven (D9 wins); the edit frame has no archive button, added below "salvar" as a destructive text action; the create button says "criar alimento" and the edit one says "salvar", matching each frame; the form has no title, only "voltar", as in the frames.
- Evidence: `make verify` exit 0 with 163 tests and both coverage gates green. On the API 26 emulator: empty form rejected with the three messages at once (AC-6); created `Teste` 100 g / 130 kcal and it appeared in the picker (AC-26); creating the same name again showed "Alimento já cadastrado" and persisted on confirmation (AC-14); added the food to a meal → 130 kcal; edited it to 200 then 300 kcal, confirmed "Atualizar refeições?", and Home as well as the open meal showed the new value; archived it with "Usado em 1 refeição.", the picker hid it while the meal kept 300 kcal. No Fit.me crash in `logcat -b crash`.
- Correction during the slice: returning from the food form left the open meal showing the old snapshot, because the draft lives in memory. `MealEditViewModel.reloadIfClean()` now reloads the stored items when the draft has no unsaved changes, and both meal destinations call it on entry.
- Known limitation: a meal draft with unsaved changes is deliberately not reloaded, so confirming a food refresh while editing a meal can leave the draft stale; saving that meal then rewrites the old snapshots. The conservative reload avoids losing the user's unsaved items; a merge of fresh snapshots into a dirty draft is left for a later slice.
- Emulator state: the AVD retains `Arroz branco`, `Feijão carioca`, two `Teste` foods (one archived), a 300 kcal breakfast and a 100 g protein goal for 2026-12-05. This is AVD state, not repository seed data.
- Follow-up: pin (`16:456`) and the selection menu (`13:293`).

### D-14 — Pin nutrients from the detail screen's stars

- Date: 2026-12-05
- Status: active
- Context: Frames `4:14` (nutrient detail) and `16:456` (the same screen with an error snackbar) cover R2, R7, R27, AC-3, D10 and D49. The detail frame repeats Home's header (kcal ring and the two pinned counters), shows a filled star on the two pinned nutrients, an outlined star on the other non-calorie rows, and no star on Calories. The error frame adds the snackbar "Só é possível marcar dois nutrientes para serem exibidos nos widgets".
- Decision: Extract the ring and the two counters from `HomeScreen` into a shared `DayCounters`, used by Home and by Nutrient detail, closing the D-10 follow-up. Every nutrient except Calories carries an `IconButton` star: filled and primary when pinned, outlined and muted otherwise. Tapping calls `HomeViewModel.togglePin`, whose rule lives in the pure `togglePinIn`: an already pinned nutrient is removed, a third unpinned one is refused, and the event stream `pinLimit` turns the refusal into the exact snackbar text. The new list is persisted through `PreferenceRepository` as `Preferences`, so Home reflects it immediately and it survives a restart. Calories are never pinnable because they always own the ring.
- Rationale: The detail screen is the only place that lists all eight nutrients, so it is the natural pin surface and keeps the "at most two taps" story (Home → "clique aqui para ver tudo" → star). A pure toggle is trivial to test and keeps the two-pin rule and the order in one place. Reusing the header removes a duplicated ring implementation and makes the two screens consistent.
- Alternatives considered: pinning from the Home counters — they only show two and would not let the user reach the others; a long-press menu — hidden affordance and a third interaction pattern; blocking the persist call when full — the limit is a UI warning, the repository already refuses invalid `Preferences`; a third editable counter — D10 fixes two.
- Deviations: the frame uses a small 14 px star; the app uses the exported star vectors at 18 dp inside a 48 dp box for the accessibility target (D25). Since D-16 the third-pin message is the file's black top banner with red 10 px text (frame `16:456`), shown for 4 s over the header, not a Material snackbar.
- Evidence: `make verify` exit 0 with 170 tests and both gates green. On the API 26 emulator: the detail screen rendered the header and seven stars; tapping the sodium star with protein and carbs pinned showed the exact snackbar and left both pins in place (AC-3); unpinning protein and pinning sodium moved the Home counters to "carb."/"sódio" immediately; after force-stop and relaunch the same two counters were still there. No Fit.me crash in `logcat -b crash`.
- Test note: the star-count test uses a taller Robolectric qualifier (`h1000dp`) because a `LazyColumn` only composes the viewport and the lower rows would otherwise be missing from the semantics tree.
- Follow-up: the selection-menu behaviour of frame `13:293` is closed by D-15; the first CI run remains.

### D-15 — The meal type selector expands inline and pushes the form down

- Date: 2026-12-05
- Status: active
- Context: Frame `13:293` is named "Calorias Home - Menu de seleção - comportamento - expandir e empurrar elementos para baixo" and covers R9 (choose the meal type when registering a meal) and R22 (fixed types: breakfast, lunch, dinner, other). It shows the closed pill, a bordered panel of 326 x 250 right below it with four rows of roughly 48 px, and "adicionar alimento", the item list and "Nutrientes da refeição" pushed down while the panel is open. The panel's rows carry no text in the export. The app had a Material `DropdownMenu`, which floats above the form, leaves the layout in place and dismisses on an outside tap.
- Decision: `MealTypeSelector` renders the options inline instead of an overlay. The pill toggles a bordered `Surface` (1 dp outline, 4 dp radius, full form width) holding four `MealType.entries` rows of 48 dp, each a clickable text row. Selecting a row calls `onTypeChange` and collapses the panel; tapping the pill again also collapses it. Because the panel lives inside the form's scrollable `Column`, opening it pushes "adicionar alimento", the items and the nutrients down exactly as the frame does, and the scroll extent grows with it. A `HorizontalDivider` now separates "adicionar alimento" from the items, as in the frame; there is no divider before "Nutrientes da refeição".
- Rationale: The frame's own name states the behaviour, so an overlay is not just a visual difference — it leaves the form behind and hides what the frame moves. An inline panel is a plain `Column` in the existing vertical scroll: no popup positioning, no anchor drift, no outside-click dismissal to implement, and the 48 dp rows satisfy D25's touch target. The rows are ordinary composables, so the semantics tree and the tests see the options directly.
- Alternatives considered: keeping `DropdownMenu` with an offset — reproduces a floating menu the frame explicitly replaces; `ExposedDropdownMenuBox` — Material guidance, but it is a popup again and looks different; `ModalBottomSheet` — a heavier pattern not present in the design; an animated accordion — the frame shows a plain expansion, and animation would complicate the tests.
- Deviations: the exported panel has no row labels, so the app labels the four rows with the canonical fixed meal types (R22); the panel uses the full content width with a 1 dp outline and no elevation, matching the app's other bordered surfaces rather than the frame's single outline rectangle; tapping the open pill again closes the panel, which a static frame cannot show.
- Evidence: `make verify` exit 0 with 171 tests and both gates green. On the API 26 emulator: opening the selector rendered the four options at 48 dp and moved "adicionar alimento" from y=500 to y=1039 px (+539 px, about 195 dp) and "Calorias" from y=939 to y=1456, proving the push-down rather than an overlay; selecting "Almoço" collapsed the panel, renamed the pill to "Almoço ▾" and restored the positions; the meal saved with "Arroz branco" 100 g appeared under an "Almoço" section on Home with the totals rising to 430 kcal, 28 g carbs and 1 mg sodium; selecting "Janta" and pressing back opened "Descartar alterações?" and discarding left Home untouched. No Fit.me crash in `logcat -b crash`.
- Test note: `MealEditScreenTest` gained one case (expand, four options, select and collapse) and its shared `setContent` helper gained a defaulted `onTypeChange`; the existing cases were not touched.
- Follow-up: the first CI run is the only known remaining gap in this area.

### D-16 — The visual system is the file's monochrome serif, not an invented palette

- Date: 2026-12-05
- Status: active
- Context: The S2 slices used a green Material look (`#2E7D32`, `#66BB6A`, `#F7F9F4`) that does not exist in the Figma file. The user reviewed the result and fixed Figma as the visual source of truth for all 12 frames on 2026-12-05, with literal fidelity.
- Decision: The UI uses Source Serif 4 (variable font, `wght` 200/300/400) bundled in `res/font`, sizes 10/12/14/16 px and 0.08em tracking (`FitMeType`). Colours come from `ui/theme/Color.kt`: black ink and borders, white paper, `#EBEBEB` panels and action bars, `#D9D9D9` chrome, `#404040` current nav square, `#787878` idle, `#FF0000` error and over-goal, `#FFCC00` star fill with a black stroke. Radii are 7 dp (fields/rows), 14 dp (cards) and 100 dp (pill). There is no elevation. Icons are the five vectors exported from the frame (`ic_eye`, `ic_edit`, `ic_delete`, `ic_star_filled`, `ic_star_outline`) instead of Material glyphs. The nutrient bars use the file order and colours: `#90D9E2`, `#CBE290`, `#E29090`, `#90E2B2`, `#90BDE2`, `#909FE2`, `#CF90E2`, `#E2909B`.
- Rationale: The green palette was the defect being fixed; the file already carries the complete type, colour and radius scale, so re-deriving a Material theme would reintroduce the same drift. A bundled variable font keeps the three weights on one file and one licence. Exporting the vectors preserves the exact stroke and eye/pencil/trash shapes.
- Alternatives considered: keep Material 3 default theming with the green seed — rejected by the user; download a static weight per size — three files for no benefit; Material icons — visibly different shapes; a Google Fonts provider — runtime network and licence metadata the offline app must not need.
- Deviations: the file's carb bar is drawn `#E29090` while the layer note and AC-7 require red when over goal; the app uses `#FF0000` for any exceeded nutrient and documents the conflict in D-19.
- Evidence: `make verify` exit 0; screenshots on the API 26 emulator match the exported frames for Home, nutrients, Goals, meal add/view, picker and food form; no crash in `logcat -b crash`.

### D-17 — A global bottom bar replaces the invented top bar

- Date: 2026-12-05
- Status: active
- Context: D-10 added a 32 dp top bar and D-11 grew it to 48 dp to keep a Goals entry point. The user rejected that top bar and asked for the file's bottom navigation (Home/Metas). The 12 frames each draw a 64 dp grey navbar; form frames omit the two squares.
- Decision: `Scaffold` hosts a 64 dp `FitMeBottomBar` on every route. It has two 32×32 visual squares at x=16 and x=64, each in a 48 dp touch box (8 dp start padding), no visible labels, and semantics labels `Início` and `Metas`. The current screen's square is `#404040`, the other `#787878`; the Goals screen marks Goals current even though the file frame still highlights Home. The top bar and the Material `TopAppBar` are gone.
- Rationale: The bar is the file's only navigation affordance and the user's explicit requirement. Keeping it on form routes preserves one consistent entry point and keeps R8 reachable after AC-27 hides the goals prompt; dropping it on forms would make the app's navigation jump between frames.
- Alternatives considered: no bar on form routes as drawn — the user would lose the only way back to Home/Metas from a form except `voltar`; a Material `NavigationBar` — different height, ripple and icon treatment; keeping both top and bottom bars — rejected by the user.
- Deviations: the file's form frames omit the squares; the app keeps the bar on every route. The file's Goals frame highlights Home; the app highlights Goals. Because the bar stays visible on forms, a bottom-tab tap while a form is dirty discards the draft without a confirmation; this is a known limitation recorded in D-19, not a claimed behaviour.
- Evidence: `make verify` exit 0; emulator: Home and Goals show the correct current square, the labels are read by `uiautomator` as `Início`/`Metas`, and all form routes keep the bar.

### D-18 — Frame geometry, with 48 dp touch targets

- Date: 2026-12-05
- Status: active
- Context: The file specifies exact geometry that the first slices approximated. The accessibility NFR asks for 48 dp targets, while several dense rows are drawn at 32 dp.
- Decision: Home uses a 128 dp double black ring without a progress arc, 64 dp counters, a 48 dp new-meal button and a 326×164 meal card (117 dp description + 48 dp action bar, square corners, `#EBEBEB` bar). The see-all divider is the 248 dp short divider. Section titles are 16 px Regular, descriptions 14 px Light, the card action value 16 px Regular. Nutrient rows are 48 dp (32 label + 16 colour strip), radius 7, label 12 px Regular; the star is 18 dp inside a 48 dp box and Calories has none. Forms keep the drawn 32 dp rows (191 label + 4 + 64 value + 4 + 63 unit; reference 239 + 83); the meal add-food and type buttons are 48 dp; the picker card is 286 wide + 8 gap + 32 radio. Action icons keep 48 dp boxes even though the file draws smaller glyphs.
- Rationale: Using the drawn sizes for dense numeric rows keeps eight nutrients and eight goals on one screen at 390×844, while the 48 dp boxes on actions, stars and the bottom bar satisfy the touch-target NFR without changing the visible drawing.
- Alternatives considered: 48 dp on every form row — the eight-row forms would no longer fit the frame; scaling the type up — changes the line heights and breaks the measured pitches; drawing icons at their 18–24 px size with no padding — fails the touch target.
- Deviations: action-icon boxes are visually wider than the file (48 dp around an 18–24 px glyph); dense form rows stay 32 dp as drawn.
- Evidence: emulator pixel checks — Goals first row 173.8 dp (file 173), pitch 40; BackHeader screens consistently 8.7 dp above the file because the app has a 24 dp status bar where the file has a 32 dp top bar; Home ring/counters and the meal card match the exported frames.

### D-19 — Documented conflicts and the "sem meta" reading

- Date: 2026-12-05
- Status: active
- Context: Two places in the file disagree with the approved spec, and one interaction (bottom-tab navigation from a dirty form) is a consequence of D-17.
- Decision: (1) An exceeded nutrient uses `#FF0000` per the layer note and AC-7, although the rendered carb bar is `#E29090`. (2) A nutrient with goal 0 keeps the 16 dp colour strip that frame `4:14` draws, while the row text reads "sem meta" and its state description is "sem meta"; the "progress fill" that AC-27 forbids is not rendered. (3) A bottom-tab tap while a form is dirty discards the draft without the `Descartar alterações?` dialog; the system back and the `voltar` arrow keep the guard.
- Rationale: (1) AC-7 is explicit and the layer note agrees; the rendered carb colour is the outlier. (2) The file is the user's stated visual source and shows the strip; AC-27's intent is to avoid a misleading progress fill and a divide-by-zero, both satisfied. (3) Guarding tab taps would require intercepting the `Scaffold` bar on every form and was out of the approved scope; recording it is honest.
- Alternatives considered: (1) use the file's carb colour — contradicts AC-7; (2) hide the strip — matches a literal reading of AC-27 but breaks the file's look; (3) block tab navigation while dirty — a larger navigation change not requested.
- Resolution (user, 2026-12-05): Figma wins — the strip stays and AC-27 now reads "no progress fill", recorded in the SPEC change log.
- Evidence: emulator screenshots of the red over-goal bar and of the "sem meta" rows; the banner and stars match frame `16:456`/`4:14`.

### D-20 — `act` mirrors the CI job locally, as an optional pre-flight

- Date: 2026-12-06
- Status: active
- Context: The repository has no remote yet, so a broken workflow would only surface on the first hosted run. The project rules also require every CI check to be reachable through one documented local command.
- Decision: `make ci-local` runs `scripts/ci-local.sh`, which replays the `Verify` job with `act` on the medium `catthehacker/ubuntu:act-latest` image, with the host Android SDK mounted read-only, a writable licences overlay, and a named volume for `GRADLE_USER_HOME`. It is recommended before a push and remains optional: `make verify` is the acceptance command and GitHub Actions is the authoritative gate.
- Rationale: One command keeps the workflow and the local run in sync, and the script fails with a clear message when a dependency is missing. Mounting the host SDK avoids duplicating a 5.7 GB SDK inside the image; the named Gradle volume keeps later runs incremental. Making it mandatory would impose Docker, 4–5 GB of extra storage and amd64 emulation on Apple Silicon for no gain over `make verify`.
- Alternatives considered: The full runner image (17 GB download, 53 GB on disk) — disproportionate; a fixed `.actrc` with the SDK path — the path is machine-specific; git hooks — they slow every commit and are hard to bypass; documenting only the raw `act` command — it drifts from the workflow and leaves per-run volumes behind.
- Evidence: `make ci-local` green on 2026-12-06 with `act` 0.2.99, including `Verify coverage`; artifact `app-debug.zip` (14 MB). Dependency sizes, per-OS installation and storage cost are in `docs/ci.md`.

