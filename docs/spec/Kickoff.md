# Kickoff — Fit.me

**Started:** 2026-12-04
**Status:** complete

## Context before Round 0

Repository inspected before the first question:

- No application code, no manifest, no `README.md`, no `docs/`. Only the AI instruction pack
  (`.ai-instructions/`, `AGENTS.md`, `CLAUDE.md`, `.cursorrules`, `.ai-instructions.lock`).
- Installed module: `java` (`.ai-instructions.lock`, version 2.0.0). Imposes Java 21, Maven,
  groupId `dev.georgejr`, AGPL-3.0-or-later, and the documentation layout.
- Figma file `9TBBQ2lWnEekdEn5FJJkrJ` ("Fit.me"), page `App`, 12 frames at 390 px width:
  Calorias Home; nutrientes do dia (+ error state); adicionar/editar/ver refeição;
  adicionar/criar/editar alimento; adicionar alimento – inserir quantidade;
  menu de seleção (expandir e empurrar); Metas.

External research dispatched (nutrition data sources) before Round 0. Conclusion recorded in
Round 0 as input to the food-data decision.

---

## Round 0 — Framing

**Date:** 2026-12-04

**Questions**

1. Q: Project type and depth — MVP (7 rounds, 10–12 questions) or internal tool (5 rounds)?
   A: MVP, 7 rounds (accepted recommendation).
2. Q: Which problem does Fit.me solve — (a) log intake against calorie/macro goals without a
   spreadsheet, (b) discover food nutrition data, (c) track evolution over time?
   A: (a) (accepted recommendation).
3. Q: Who uses it — (a) only the owner, (b) 2–10 people with separate data, (c) public product
   with sign-up?
   A: (b), with `user_id` in the data model from the start and no login screen in the MVP
   (authentication decided in Round 2) (accepted recommendation).
4. Q: Definition of MVP success — (a) log a full meal in ≤ 60 s, (b) 7 consecutive days logged,
   (c) daily totals always equal the sum of items?
   A: (a) + (c) (accepted recommendation).
5. Q: Confirm the non-goals block (social login, wearables/exercise, calories burned, photo/IA
   recognition, barcode, PDF/CSV export, push, multi-language, themes, offline PWA).
   A: All confirmed as non-goals. Barcode listed as the first post-MVP candidate.
6. Q: Do the 11 Figma frames all belong to the MVP, or is the scope a subset?
   A: All of them. The user then updated the design, adding a 12th frame
   (`adicionar alimento - inserir quantidade`), which also enters the MVP.
7. Q: How is the quantity of each food in a meal informed — (a) default reference quantity,
   editable in grams, (b) typed when adding, (c) fixed portions only?
   A: **Recommendation rejected.** The user updated the design to define it: selecting a food
   opens a quantity input directly below the food row; the user types the quantity.
   Verified in frame `20:28` (`Inserir quantidade` placeholder, value rendered as `400 g`).
8. Q: Multiple meals of the same type per day — (a) yes, grouped by type, (b) one per type?
   A: (a) (accepted recommendation).
9. Q: Fixed set of 8 nutrients or user-created nutrients?
   A: Fixed set of 8 (kcal, protein, carbohydrates, total fat, saturated, polyunsaturated,
   monounsaturated, sodium) (accepted recommendation).
10. Q: Meaning of the "star" on nutrients — pin up to 2 to the Home header, error on the third?
    A: Confirmed, with the exact error state from the design (accepted recommendation).
11. Q: History — (a) persist data, MVP shows only today, (b) date navigation now, (c) no history?
    A: (a) (accepted recommendation).
12. Q: Documentation language — repo rules require `docs/spec` in English while the conversation
    stays in pt-BR?
    A: English docs, pt-BR conversation (accepted recommendation).
13. Q (raised by the user after answering): external food database?
    A: **No external database.** The user registers every food manually; all foods are
    user-owned records. No import, no seed from TACO/TBCA/Open Food Facts.

**Decisions**

- D1: Project is an MVP at depth 7 rounds (0–5 and 7). — rationale: product design, persistence
  and nutrition math create irreversible choices that a shallower interview would leave implicit.
- D2: The core problem is logging intake against daily calorie/macro goals; discovery and
  long-term analytics are secondary. — rationale: the design is built around "today vs. goal".
- D3: 2–10 users with isolated data; `user_id` exists from the first schema; no login UI in the
  MVP. — rationale: avoids a painful migration if it becomes a product without paying for auth now.
- D4: Success = a complete meal logged in ≤ 60 s and totals always equal to the sum of items.
  — rationale: speed drives adherence; correct sums drive trust.
- D5: Non-goals recorded in `SPEC.md` §4 (social login, wearables, burned calories, photo/IA,
  barcode, export, push, i18n, themes, offline). — rationale: protects the MVP from scope creep.
- D6: MVP scope = all 12 Figma frames; they form one navigation flow. — rationale: cutting a
  screen leaves navigation holes without saving architecture.
- D7: Quantity is captured inline, below the selected food, after selection; value is typed by
  the user and stored per meal item. — rationale: user-authored design decision; replaces the
  "default reference quantity" idea.
- D8: Several meals of the same type may exist in one day, grouped by type on Home. — rationale:
  real eating patterns; blocking duplicates would require an arbitrary rule.
- D9: Exactly 8 fixed nutrients; no custom nutrients. — rationale: matches the design and keeps
  the schema and the goal screen simple.
- D10: Up to 2 nutrients can be pinned to the Home header; a third attempt is rejected with the
  design's error message. — rationale: matches the widget counter and the error frame.
- D11: Data is persisted per day and per user; the MVP UI only exposes "today". — rationale:
  history is cheap to store and is the natural next feature; navigation by date is deferred.
- D12: `SPEC.md` and `Kickoff.md` are written in English; the conversation is pt-BR.
  — rationale: repository documentation policy (`.ai-instructions/core/documentation.md`).
- D13: No external food database, no import, no seed. Every food is created by the user.
  — rationale: explicit user decision; also removes the licensing risk of TACO/TBCA
  (no open license, redistribution forbidden) and the ODbL share-alike obligation of Open Food Facts.

**Research notes (input to D13, not a decision by itself)**

- TACO (NEPA/UNICAMP) and TBCA 7.3 (USP) have no open license and forbid reproduction; they
  cannot be bundled into a public AGPL repository.
- Open Food Facts: ~38.8k Brazilian products, API v3.6, ODbL 1.0 (share-alike), ~10–15 req/min,
  no free-text search on v3. Rejected by D13, but relevant if barcode support returns later.
- Open Food Facts pitfalls if ever used: `sodium_100g` in grams (label uses mg, ×1000),
  `nutrition_data_per` may be `serving`, energy may be kJ-only, optional fields arrive absent.
- USDA FoodData Central is CC0 but English-only and weak for Brazilian packaged foods.

**Deferred**

- Authentication model (Round 2) — needed before the schema is frozen.
- Platform/client technology (Round 1) — one-way door, next round.
- Storage engine and hosting (Rounds 2 and 5).

---

## Round 0 — Revision: platform correction

**Date:** 2026-12-04

**Trigger:** the user corrected the platform immediately after Round 0, before Round 1 was
answered.

**Question**

1. Q: Which client platform — mobile web on Spring Boot, SPA + API, or Android native in Java?
   A: **Android native, Kotlin, Android Studio.** The installed `java` module exists only as
   guidance for object-oriented practice, not as a stack requirement. The user intends to remove
   it to avoid conflicts.

**Decisions**

- D14: The MVP is a **native Android app written in Kotlin**, built with Android Studio and
  Gradle. No server, no web client. — rationale: explicit user decision; the 390 px design maps
  directly to a phone app.
- D3 (2–10 users with isolated data, no login UI) is **superseded by D14**: without a server,
  data is device-local. The exact user model is reopened in Round 1.
- The `java` language module is not a project constraint. Removing
  `.ai-instructions/languages/java` and its lock entry is a repository change outside
  `docs/spec/`; the user performs it. Until then, this kickoff does not rely on those rules.

**Consequences to re-ask in Round 1**

- Distribution and installation (no hosting question anymore).
- Offline becomes the default state, not a feature to add.
- Multi-user isolation becomes impossible without sync; the user model must be restated.
- Free-tier hosting budget is no longer relevant; store fees may be.

---

## Round 1 — Constraints (Android native)

**Date:** 2026-12-04

**Questions**

1. Q: Confirm Kotlin + Gradle + Android Studio, no Java code, `java` module removed as a stack
   requirement?
   A: Accepted recommendation (yes).
2. Q: UI toolkit — Jetpack Compose + Material 3, XML Views, or hybrid?
   A: Jetpack Compose + Material 3 (accepted).
3. Q: Minimum Android version — minSdk 26, 24, or 29?
   A: minSdk 26 / Android 8.0 (accepted).
4. Q: User model with no server — one local profile per device, several local profiles, or
   accounts + sync?
   A: One local profile per device, no login, no sync (accepted). Supersedes D3.
5. Q: Network — no `INTERNET` permission in the MVP, or allow it for future features?
   A: No `INTERNET` permission (accepted).
6. Q: Distribution — signed APK shared via GitHub Releases/Drive, Play Store internal testing, or
   Android Studio only?
   A: Signed APK, manual install (accepted).
7. Q: Backup — Android Auto Backup, disabled, or manual export file?
   A: Android Auto Backup enabled (accepted).
8. Q: Deadline and capacity — no external deadline, ~3 weeks of assisted work, solo + agents?
   A: Accepted (yes).
9. Q: Budget — R$ 0/month, optional one-time Play Store fee later?
   A: R$ 0/month (accepted).
10. Q: LGPD posture — minimal (no analytics, no email, optional display name, delete = clear
    data), full policy, or undocumented?
    A: Minimal posture (accepted).
11. Q: App language and formats — pt-BR only, comma decimal, kcal/g/mg, dd/mm?
    A: Accepted (yes).
12. Q: Accessibility — WCAG AA minimum on implemented screens, full audit, or none?
    A: WCAG AA minimum (accepted).

**Decisions**

- D15: Jetpack Compose + Material 3. — rationale: current default for new Kotlin apps; repeated
  design rows become reusable composables; semantics-based accessibility.
- D16: minSdk 26. — rationale: near-total device coverage, `java.time` and adaptive icons without
  desugaring.
- D17: One local profile per device; no login, no sync, no accounts. — rationale: follows from
  D14; each person installs on their own phone. Replaces D3.
- D18: The MVP app declares no `INTERNET` permission. — rationale: strongest and cheapest privacy
  guarantee; makes "works offline" structural instead of behavioral.
- D19: Distribution as a signed APK (GitHub Releases/Drive); Play Store deferred. — rationale:
  works for 2–10 people today, no fee, no review, and AGPL is satisfied by a public repository.
- D20: Android Auto Backup enabled. — rationale: protects against device loss or replacement with
  no server and no code; data stays in the user's own Google account.
- D21: No external deadline; target a usable version in ~3 weeks of assisted work; solo owner plus
  agents. — rationale: allows vertical slices and a CI gate sized for one person.
- D22: R$ 0/month infrastructure budget. — rationale: no server exists; the only possible cost is
  the optional Play Store developer account.
- D23: Minimal LGPD posture: no analytics, no tracking, no email, optional display name, deletion
  by clearing data/uninstalling. — rationale: nothing leaves the device; documenting the posture
  costs one paragraph.
- D24: pt-BR only in the app; comma decimal; kcal/g/mg; dd/mm dates. — rationale: all design
  labels are pt-BR; documentation stays English with a pt-BR mirror in `docs/human_guide`.
- D25: WCAG AA minimum on implemented screens (contrast, 48 dp touch targets, content
  descriptions, input labels). — rationale: the 24 px icons need enlarged hit areas from the
  first composable.

**Deferred**

- Play Store publication (D19) — post-MVP, needs a developer account and signing/upload flow.
- Multi-device sync and multi-user accounts — only if a backend is ever introduced (D14/D17).
- Manual export/import of data — Auto Backup covers the MVP; export remains a non-goal.

---

## Round 2 — Internal stack and architecture

**Date:** 2026-12-04

**Questions**

1. Q: Persistence — Room + KSP, SQLDelight, or DataStore/JSON?
   A: Room + KSP (accepted).
2. Q: Schema shape — normalized relational tables or one JSON document per day?
   A: Normalized relational (accepted).
3. Q: Editing a food against history — snapshot per meal item, live reference, or snapshot plus
   explicit recalculation?
   A: **(c) snapshot + explicit recalculation** (recommendation (a) changed by the user).
   The exact recalculation affordance is asked in sub-round 2b.
4. Q: Goals over time — single mutable row, effective-dated versions, or snapshot per day?
   A: Effective-dated versions with `effective_from` (accepted).
5. Q: Deleting a food used by meals — archive, cascade, or block?
   A: Archive (accepted).
6. Q: Reference quantity unit — grams only, grams/ml/units, or named portions?
   A: **(b) grams, ml and units** (recommendation (a) changed by the user).
   Whether a food has one unit or several is asked in sub-round 2b.
7. Q: Numeric precision — `Double` in canonical units, scaled integers, or `BigDecimal`?
   A: `Double` in kcal/g/mg with rounding only at presentation (accepted).
8. Q: Architecture — single module with package-by-feature, multi-module, or full Clean?
   A: Single `app` module, packages by feature, MVVM + repository (accepted).
9. Q: Dependency injection — manual container, Hilt, or Koin?
   A: Manual `AppContainer` (accepted).
10. Q: Navigation — Navigation Compose with type-safe routes, a sealed-class state machine, or one
    activity per screen?
    A: Navigation Compose (accepted).
11. Q: Day boundary — local device date with refresh on resume and at midnight, UTC, or a 3 a.m.
    cutoff?
    A: Local device date (accepted).
12. Q: Code language — English identifiers/commits with pt-BR `strings.xml`, or everything in
    pt-BR?
    A: English code, pt-BR UI strings (accepted).

**Decisions**

- D26: Room (SQLite) with KSP. — rationale: official persistence stack, `Flow` queries, versioned
  migrations, in-memory tests.
- D27: Normalized relational schema (`food`, `meal`, `meal_item`, `goal`, `preference`).
  — rationale: totals are `SUM` queries; edits do not rewrite a whole day.
- D28: Each `meal_item` stores a **snapshot** of the food's name and nutrient values at the time
  it was added, plus an **explicit recalculation** action to refresh it from the current food.
  — rationale: history is a record, not a projection; changing it requires consent.
- D29: Goals are versioned with `effective_from`; a date resolves to the latest goal version at or
  before it. — rationale: editing today's goals must not reinterpret past days.
- D30: Foods used by meals are archived, never hard-deleted; archived foods disappear from search.
  — rationale: preserves history while allowing catalog cleanup.
- D31: A food's reference quantity is expressed in **g, ml or units** (user choice over grams
  only). — rationale: liquids and countable items are common; the unit detail is sub-round 2b.
- D32: Values stored as `Double` in canonical units (kcal, g, mg); rounding happens once, at
  presentation (kcal integer, macros 1 decimal, sodium integer mg). — rationale: float error is
  irrelevant at this scale; `BigDecimal` adds cost without visible benefit.
- D33: Single `app` module, package-by-feature, MVVM + repository + DAO; nutrition math is a pure
  domain function with tests. — rationale: 12 screens do not justify multi-module or a use case
  per operation.
- D34: Manual `AppContainer` with constructor injection. — rationale: no annotation processing,
  faster builds, explicit graph; Hilt can replace it locally if modules appear.
- D35: Navigation Compose with type-safe routes. — rationale: back stack, arguments and result
  passing are required by the meal → food → quantity flow.
- D36: The active day is the device's local date; Home recomputes on resume and at midnight while
  in the foreground. — rationale: users think in "today" in their own timezone; UTC would move
  evening meals to the next day.
- D37: Code identifiers, table names, commits and log messages in English; UI strings in
  `strings.xml` pt-BR. — rationale: repository documentation policy; the user never sees code.

**Deferred**

- Bulk recalculation of every meal after a food change — out of the MVP; the explicit action from
  D28 covers the cases that matter.
- Multiple units per food with conversion factors — only if single-unit (sub-round 2b) proves
  insufficient.
- Play Store publication, sync, export — unchanged.

---

## Sub-round 2b — Recalculation and units

**Date:** 2026-12-04

**Questions**

1. Q: Where does the explicit recalculation live — (a) prompt on saving an edited food that is in
   use, (b) a "Recalcular" button on the edit-meal screen, (c) both, (d) a global "recalculate
   everything" tool?
   A: **(a)** prompt on food save, shown only when the food is used by at least one meal.
2. Q: Units per food — (a) one unit (g, ml or un) chosen at creation, no conversion, (b) several
   units with conversion factors, (c) unit chosen per meal item?
   A: **(a)** one unit per food, no conversion; fractional quantities allowed.

**Decisions**

- D38: When the user saves an edited food that is used by N ≥ 1 meals, the app asks whether to
  update those meals; confirming refreshes the stored snapshot (name, unit, reference quantity and
  nutrient values) of every affected item. Declining keeps history untouched. — rationale: the
  correction originates in the food; consent appears exactly when history would change.
- D39: Each food has exactly one unit — `g`, `ml` or `un` — chosen at creation, and no conversion
  table. Quantities accept decimals (2 places); `un` hints at integers. — rationale: matches the
  single reference-quantity field; hand-entered conversion factors are a common source of wrong
  data. A portion table can be added later without a breaking migration.

**Deferred**

- Multiple units/portions per food with conversion — post-MVP.
- Recalculating all data at once — post-MVP; D38 covers the realistic case.

---

## Round 3 — Interfaces and data

**Date:** 2026-12-04

**Questions**

1. Q: Approve the proposed schema (`food`, `meal`, `meal_item`, `goal`, `preference`) with ISO
   `local_date`, optional brand and a snapshot inside `meal_item`?
   A: Approved (accepted).
2. Q: Quantity in the add-food flow — required and empty, pre-filled with the reference quantity,
   or optional?
   A: Required, empty by default; "adicionar à refeição" disabled until valid (accepted).
3. Q: A meal with zero items — cannot be saved, can exist empty, or is discarded on exit?
   A: Cannot be saved; at least one item is required (accepted).
4. Q: Meal types — the four fixed ones or user-defined?
   A: Fixed: breakfast, lunch, dinner, other (accepted).
5. Q: Required food fields — name/reference/unit/kcal required with the other seven optional at 0,
   all eight required, or only name/reference?
   A: Name, reference quantity, unit and kcal required; the other seven default to 0 (accepted).
6. Q: kcal typed or derived from macros?
   A: Typed from the label, with an optional "calculate from macros" helper (accepted).
7. Q: Food search — accent/case-insensitive substring ordered by recent use then name, alphabetical,
   or full-text?
   A: Accent/case-insensitive substring, recent use first, then name (accepted).
8. Q: Duplicate foods — allow with a non-blocking warning, block, or allow silently?
   A: Allow with a non-blocking warning on equal name + brand (accepted).
9. Q: First run — zero goals with a "set your goals" prompt, pre-filled defaults, or forced
   onboarding?
   A: Zero goals, Home prompt, goal = 0 treated as "no goal" (accepted). No onboarding screen.
10. Q: Default pinned nutrients — none or protein + carbohydrates (as designed)?
    A: Protein + carbohydrates by default; the third-pin error goes to a snackbar (accepted).
11. Q: Protection against loss — confirm on dirty form exit, meal deletion and food archiving;
    confirm only deletions; or none?
    A: All three confirmations, including the Android back action (accepted).
12. Q: Red progress bar — any nutrient over goal, only kcal/carbs, or never?
    A: Any nutrient over its goal turns red (accepted).

**Decisions**

- D40: Schema v1 = `food`, `meal`, `meal_item` (with snapshot), `goal` (versioned) and `preference`
  (single row). `local_date` is ISO `yyyy-MM-dd`. — rationale: covers all 12 screens without a day
  table; snapshot decouples history from the food row.
- D41: Quantity is mandatory and starts empty; the add action stays disabled until every selected
  food has a valid quantity. — rationale: matches frame 20:28; avoids silent 100 g records.
- D42: A meal must have at least one item; empty meals cannot be saved. — rationale: empty meals
  only pollute Home and totals.
- D43: Fixed meal types: breakfast, lunch, dinner, other. — rationale: the whole design assumes
  the four, including Home sections.
- D44: Required food fields: name, reference quantity, unit, kcal. The other seven nutrients are
  optional and default to 0. — rationale: kcal is the core metric; requiring all eight blocks
  users with partial labels.
- D45: kcal is typed from the label; an optional helper computes 4/4/9 from macros. — rationale:
  labels and 4/4/9 diverge (fiber, polyols, rounding); the user trusts the label.
- D46: Search is accent/case-insensitive substring, ordered by `last_used_at` desc, then name.
  — rationale: "cafe" must find "Café"; recent use is the biggest speed win.
- D47: Duplicate food names are allowed with a non-blocking warning when name + brand match.
  — rationale: real duplicates exist (brands, corrected values); blocking irritates, silence
  leaves the catalog dirty.
- D48: First run shows Home with zeros and a "set your goals" prompt; goal = 0 renders as "no
  goal", never as a division. — rationale: no invented targets; the design has no onboarding.
- D49: Protein and carbohydrates are pinned by default; the third-pin error is a snackbar.
  — rationale: matches the prototype and avoids an empty header.
- D50: Confirmations on dirty-form exit (including system back), meal deletion and food archiving.
  — rationale: three costly or irreversible actions; Material 3 dialogs need no new screen.
- D51: Any nutrient over its goal renders a red bar. — rationale: the design note describes the
  over-goal state, not a carbohydrate exception; one rule in one component.

**Deferred**

- Custom meal types — post-MVP; needs ordering and migration rules.
- Full-text search — unnecessary at catalog sizes expected here.

---

## Round 4 — Quality and security

**Date:** 2026-12-04

**Questions**

1. Q: Test levels — unit + Room in-memory + Compose for three critical flows, unit only, or full E2E?
   A: Unit + Room in-memory + Compose for three flows (accepted).
2. Q: Coverage policy — no global gate with Kover on the domain package, 80% global gate, or no
   requirement?
   A: No global gate; domain functions table-driven (accepted).
3. Q: Test stack — JUnit4 + Truth + Turbine + Robolectric + Compose UI Test, JUnit5 + AssertJ, or
   Kotest?
   A: JUnit4 stack with MockK only at Android boundaries (accepted).
4. Q: CI — GitHub Actions running lint, unit tests and assembleDebug, emulator on CI, or no CI?
   A: GitHub Actions without emulator; device tests local (accepted).
5. Q: Lint/format — ktlint via Spotless + Android Lint, plus detekt, or IDE defaults?
   A: ktlint + Android Lint (accepted).
6. Q: Performance budget — cold start ≤ 2 s, Home ≤ 1 s with 50 foods/20 meals, query ≤ 50 ms,
   Macrobenchmark in CI, or none?
   A: Explicit budgets verified manually with a debug data generator (accepted).
7. Q: Accessibility verification — manual checklist per release, automated CI checks, or only D25?
   A: Manual checklist per release, including TalkBack and font scale 2.0 (accepted).
8. Q: Threat model — trust device lock with no exported components, `FLAG_SECURE`, or SQLCipher?
   A: Trust device lock; only the launcher is exported; no deep links (accepted).
9. Q: Logs — never log food data, debug-only verbose logs, with values, or analytics/crash reporting?
   A: Never log food data; no crash reporting (accepted).
10. Q: Signing — keystore outside the repo with CI secret and documented backup, keystore in repo,
    or debug signing only?
    A: Keystore outside the repo, documented backup (accepted).
11. Q: PII — none, optional display name, or account email later?
    A: No PII at all; the app is anonymous (accepted).
12. Q: DB integrity — exported schema + migration tests + documented restore check, no schema
    export, or no policy?
    A: Schema export, migration test from v1 and a documented restore check (accepted).

**Decisions**

- D52: Tests: pure-domain unit tests, Room DAO tests in memory, Compose tests for the three
  critical flows; device checks before release. — rationale: highest return per hour; the math and
  the three flows are where failures hurt.
- D53: No global coverage gate; Kover measured on the domain package; table-driven domain tests and
  one test per validator. — rationale: a global percentage produces getter tests; the domain is
  what must be pinned.
- D54: JUnit4 + Truth + Turbine + Robolectric + Compose UI Test; MockK only at Android boundaries.
  — rationale: native Android path, fast JVM UI tests, fewer mocks.
- D55: GitHub Actions runs `lint`, `testDebugUnitTest` and `assembleDebug` with Gradle cache;
  instrumented device tests are local; the check is required on `main`. — rationale: emulators on
  CI are slow and flaky; Robolectric already covers the flows on the JVM.
- D56: ktlint through Spotless plus Android Lint; errors fail, warnings are reported; no detekt.
  — rationale: formatting is settled without debate; lint catches permissions and API level issues.
- D57: Performance budgets: cold start ≤ 2 s, Home ≤ 1 s with 50 foods and 20 meals, query ≤ 50 ms;
  verified manually with a debug-only data generator. — rationale: an explicit number prevents
  "feels fast"; macrobenchmarks cost more than the risk.
- D58: Accessibility checklist per release: TalkBack on all 12 screens, font scale 1.3× and 2.0×,
  48 dp targets, contrast, Accessibility Scanner. — rationale: clipped text and unlabeled icons are
  the real failures and are visible in minutes.
- D59: Threat model trusts the device lock; no `FLAG_SECURE`; only the launcher activity is
  exported; no deep links. — rationale: SQLCipher adds key management without gain on a locked
  device; `FLAG_SECURE` breaks screenshots and sharing.
- D60: Never log food names, quantities or nutrients; verbose logs only in debug builds; no crash
  reporting. — rationale: nutrition data is health data, and `logcat` is readable on older devices.
- D61: Upload keystore outside the repository; `keystore.properties` gitignored; CI secret; backup
  and rotation documented. — rationale: losing the key blocks updates to installed apps.
- D62: No PII: no name, e-mail or profile. — rationale: the design has no profile screen; collecting
  nothing is simpler than minimizing.
- D63: Room schema exported to `schemas/` and versioned; `MigrationTestHelper` from v1; restore from
  Auto Backup verified once per release. — rationale: without the exported schema the first
  migration is archaeology; an unrestored backup is not a backup.

**Deferred**

- Macrobenchmark suite and CI emulator — only if a performance regression escapes the manual budget.
- Detekt — ktlint plus Android Lint is enough at this size.

---

## Round 5 — Operations and failure modes

**Date:** 2026-12-04

**Questions**

1. Q: Versioning — semantic `versionName` from `0.1.0` with increasing `versionCode` and `vX.Y.Z`
   tags, date-based versions, or only `versionCode`?
   A: Semantic versioning with tags (accepted).
2. Q: How updates arrive — new APK installed over the previous one, in-app update, or clean
   reinstall?
   A: APK installed over the previous version, same key, higher `versionCode` (accepted).
3. Q: Rollback — fix forward keeping the previous release, support downgrade, or no policy?
   A: Fix forward; downgrade requires uninstall and loses data unless the backup restores it
   (accepted).
4. Q: Failed database migration — fail closed with an error screen, destructive reset, or
   best-effort?
   A: Fail closed; no `fallbackToDestructiveMigration` (accepted).
5. Q: Corruption or full disk — actionable error without deleting, reset, or ignore?
   A: Actionable error, never delete; writes in transactions (accepted).
6. Q: Timezone and clock — local date at write time, normalize to UTC, or confirm on timezone
   change?
   A: Local date at write; no recalculating (accepted).
7. Q: Auto Backup — explicit rules including the Room database, Android defaults, or disabled?
   A: Explicit rules including the database and preferences, excluding cache (accepted).
8. Q: Release checklist — build/lint/tests, signed APK, clean-install and upgrade smoke tests,
   SHA-256, tag and pt-BR notes, or just build?
   A: Full checklist with upgrade smoke test and published checksum (accepted).
9. Q: Observability without network — local debug logs and GitHub Issues, crash reporting, or
   nothing?
   A: Local logs and GitHub Issues; no telemetry (accepted).
10. Q: Release cadence — ad hoc, weekly, or once at the end?
    A: Ad hoc (accepted).
11. Q: Retention — no pruning with a documented size estimate, delete old data, or compaction?
    A: No pruning (accepted).
12. Q: Support channel — GitHub Issues in pt-BR with a template, a messaging group, or none?
    A: GitHub Issues with a template that forbids health data (accepted).

**Decisions**

- D64: `versionName` is semver starting at `0.1.0`; `versionCode` increases monotonically; releases
  are tagged `vX.Y.Z`. — rationale: semver communicates change size; the tag matches the artifact.
- D65: Updates are APKs installed over the previous version, signed with the same key and a higher
  `versionCode`. — rationale: preserves the database; the only path without a server.
- D66: Rollback is fix-forward; the previous release stays published; a downgrade requires
  uninstall and loses local data unless Auto Backup restores it. — rationale: Android refuses lower
  `versionCode`; this is the only workable policy.
- D67: A failed migration fails closed: no destructive fallback, data untouched, clear error with
  restore instructions. — rationale: silently wiping months of records is the worst outcome.
- D68: Corruption and full disk produce actionable errors and never delete data; writes run in
  transactions. — rationale: same principle as D67; a failed save must not leave orphan items.
- D69: The day is the local date at write time; travel and clock changes do not move saved meals.
  — rationale: consistent with D36; UTC would move evening meals to another day.
- D70: Auto Backup includes the Room database and preferences, excludes cache, with explicit
  `dataExtractionRules` (API 31+) and `fullBackupContent` (older). — rationale: defaults may omit
  the database or include useless files; wrong expectations are worse than no backup.
- D71: Release checklist: clean build, green lint/tests, signed APK, clean-install and upgrade
  smoke tests, published SHA-256, tag, pt-BR notes. — rationale: the upgrade test is the only one
  that catches a broken migration; the checksum verifies the download.
- D72: Observability is local debug logs plus GitHub Issues; no telemetry. — rationale: telemetry
  needs the internet permission and would ship health data.
- D73: Releases are ad hoc. — rationale: no team or SLA; a fixed cadence becomes ceremony.
- D74: No retention or pruning; the size estimate (~1 KB per meal, a few MB per year) is documented.
  — rationale: deleting food history defeats the product; SQLite does not care.
- D75: Support is GitHub Issues in pt-BR with a template requesting app version, Android version and
  steps, and no health data. — rationale: searchable, recorded, and does not mix sensitive data.

**Deferred**

- In-app update check — requires network, conflicts with D18.
- Migration tooling beyond Room's own tests.

---

## Round 6 — Distribution and lifecycle (skipped)

**Date:** 2026-12-04

**Reason:** the project is an MVP Android app, not a library or SDK. Packaging, versioning and
upgrade were already settled in Round 1 (D19: signed APK) and Round 5 (D64–D66). A separate
lifecycle round would repeat those decisions without adding a new branch.

---

## Round 7 — Confirmation

**Date:** 2026-12-04

**Questions**

1. Q: Which `applicationId` — `dev.georgejr.fitme`, `com.fitme.app`, or another?
   A: `dev.georgejr.fitme` (accepted).
2. Q: What does the add-food screen show with an empty catalog — an empty state with a
   "criar novo alimento" primary action, a bare empty list, or jump straight to the create form?
   A: Empty state with explanation and primary "criar novo alimento" action (accepted).
3. Q: Is a goal of 0 per nutrient "no goal", a valid goal that any intake exceeds, or an invalid
   value?
   A: 0 means "no goal" for that nutrient (accepted).
4. Q: Approve the specification as a whole?
   A: **Approved by the user.** `SPEC.md` marked `Status: approved`.

**Decisions**

- D76: `applicationId` is `dev.georgejr.fitme`; changing it later would create a new app identity
  and force a reinstall with data loss. — rationale: stable, lowercase, matches the owner's domain.
- D77: With an empty catalog, the add-food screen shows a short explanation and a primary
  "criar novo alimento" action. — rationale: a manual-only catalog always starts empty; the first
  run must not look broken.
- D78: A goal of 0 means "no goal" for that nutrient: Home shows "sem meta", no bar and no
  division; the "set your goals" prompt appears only while all eight are 0. — rationale: avoids
  `NaN` and red bars at 0/0, and lets the user track only the nutrients they care about.

**Verification after the round**

- The user removed the `java` language module: `.ai-instructions/languages/` and the
  `module=java` line in `.ai-instructions.lock` no longer exist. The `java` rules are no longer a
  constraint of any kind.

**Deferred**

- Nothing functional. `docs/design/DESIGN.md` with the Figma link and the bilingual
  `docs/human_guide` are implementation-phase obligations from the repository policy, outside the
  kickoff's write scope.

**Outcome:** decision frontier empty; spec approved.

---

## Open questions

| Question | Why it matters | Owner | Needed by |
| --- | --- | --- | --- |
| None. | All branches were decided or explicitly deferred. | — | — |

## Assumptions

- The design is a native Android app (D14); the 390 px frames are the phone layout.
- "Widgets" in the error message means the Home header counters — confirmed in Round 0 Q10.
- The app is a single-profile tool per device; there is no sign-up, login or sync (D17).
- The Figma file is the visual source of truth; deviations are recorded in `docs/design/DESIGN.md`
  by the implementation, which is outside this kickoff's write scope.
- Auto Backup runs on the user's Google account; the project operates no server and holds no data.
- The `java` instruction module was removed by the user on 2026-12-04; it imposes nothing.

## Post-approval decisions

- 2026-12-05 — AC-27: the user chose literal Figma fidelity. A nutrient with goal 0 keeps the
  16 dp colour strip drawn in frame `4:14`; AC-27 is read as "no progress fill" and was updated in
  the SPEC. "sem meta" stays in the row text and semantics.
- 2026-12-06 — Release pipeline: the user asked for tag-driven GitHub Releases containing an
  installable APK, a version description and a changelog. Recorded as AC-29, on top of D19
  (GitHub Releases), D61 (keystore outside the repo), D64 (semver and monotonic versionCode) and
  D71 (SHA-256 and upgrade smoke test). The implementation is handed to the build agent.

## Release closure — v0.1.0

**Date:** 2026-12-22

- 2026-12-06 — The owner merged `feature/s0-foundation` into `main` and pushed tag `v0.1.0`. The
  GitHub Actions `Release` workflow published `fitme-0.1.0.apk` and `fitme-0.1.0.apk.sha256` on
  the GitHub release; the `Verify` CI run passed on the merge.
- 2026-12-22 — The owner installed the published APK on a physical phone and confirmed the app
  works. The D71 device smoke test is recorded as passed (clean install; there is no previous
  release to test an upgrade over). All 29 acceptance criteria in `SPEC.md` §8 are marked done.
  Version 0.1.0 is closed.

---

## Round 1 — Design migration v0.2.0

**Date:** 2026-12-22

**Context**

The owner redesigned the Figma file `9TBBQ2lWnEekdEn5FJJkrJ` (page `App`, `0:1`): a new green
palette replaces the monochrome palette and the per-nutrient bar
colors, every element is componentized in the new frame `Elementos e componentes` (`42:178`, 25
components), and new components appear (`navbar - modo calorias`, `cabeçalho - visores`,
`cabeçalho - voltar`, `Título de seção`, `Subtítulo de seção`, `nutriente - versão reduzida`,
`alimento selecionado`, `selecionar alimento`, `caixa de diálogo - erro`,
`caixa de diálogo - confirmar exclusão`). The owner asked to map every change and bring the new
design into the app "plena, integral, sem mudanças", asking questions when in doubt.

**Design audit**

Read-only audit of all 12 screen frames and the 25 components:

- Palette (`Paleta de cores - kcal`): `#3F6929`, `#273620`, `#B2CFA3`, `#E0FFCF`, `#ABE08E`,
  `#EDFFE3`, `#D9D9D9`; the blue tokens belong to `Paleta de cores - ignore`.
- Typography: Source Serif 4 at 10/12/14/16, weights ExtraLight/Light/Regular, with new style
  mappings (meal-card description Regular 14, view-meal description Light 12, links Regular 10,
  button labels Light 16, section title Regular 16, subtitle Regular 10, dialog title Regular 16,
  dialog message Light 14).
- Geometry: topbar 390×32; navbar 390×64 (logo 56×56, mode buttons 48×48, context buttons 32×32,
  divider 1×32); primary button 326×48; secondary buttons and inputs 326×32; nutrient row 326×47
  (32 header + 16 bar); reduced nutrient 326×32; food row 326×48; selected food 326×70; meal card
  326×164 (117 description + 48 action bar); meal description card 326×96; dialogs 320 wide with
  radius 14; cards/buttons/inputs radius 7 with 1px black borders; 32dp margins and 326dp content.
- Inconsistencies found and fixed by the owner over three review passes: missing borders/radius in
  `editar alimento`; plural vs singular nutrient labels; missing colon in "Gordura saturada:";
  "Calorias: 130kcal" vs "Calorias: 130 kcal"; "Caloria: 0 KCAL"; "Sódio: 0 g" vs "mg"; primary
  button `#AAE08E` vs palette `#ABE08E`; selected option `#BEFF9C` vs palette `#E0FFCF`; dialog
  `#ECE6F0` vs palette `#EDFFE3`. The remaining exception is `navbar - modo calorias` (working
  state with `#404040` controls and placeholder logo), confirmed by the owner.

**Questions**

1. Q: What is included in the design migration?
   A: Integral Figma design (recommended), plus explicit attention to element heights.
2. Q: The new navbar is in an exception state — how to handle it?
   A: Implement as in Figma with inert mode buttons (recommended).
3. Q: Keep 48dp touch targets even where Figma draws 24px icons and 32px buttons?
   A: Yes, keep 48dp (recommended).
4. Q: Keep the red bar when consumption exceeds the goal, although Figma only shows `#BEBEBE`?
   A: Keep red above goal using ErrorRed (recommended).
5. Q: How to show the third-pin error (frame `16:456`)?
   A: Figma dialog (recommended).
6. Q: What applies to the deviations recorded in `docs/design/DESIGN.md` (D-11..D-19)?
   A: Keep behaviors, Figma appearance (recommended).
7. Q: Version for this delivery?
   A: `0.2.0` (recommended).

**Decisions**

- D79: v0.2.0 is a full design migration to the redesigned Figma (palette, components, typography,
  icons, layout and the new interactions visible in the frames); domain, data model and schema
  stay unchanged. — rationale: owner requested an integral, unchanged import of the new design.
- D80: Element heights and component geometry follow the Figma frames literally. — rationale:
  explicit owner instruction; removes approximations.
- D81: Visual sizes follow Figma but every interactive element keeps a ≥48dp hit area. —
  rationale: D25/D-18 and WCAG AA remain mandatory.
- D82: New green palette tokens replace the monochrome and per-nutrient tokens; `Paleta de cores -
  ignore` is excluded. — rationale: verified Figma palette; single token set.
- D83: `navbar - modo calorias` is implemented on all 12 screens as drawn: logo placeholder
  `#404040` 56×56, non-interactive `calorias`/`exercícios` mode buttons 48×48, home/goals context
  buttons 32×32; it is an explicit exception to the palette until the design leaves its exception
  state. — rationale: user decision; exercise mode is out of scope.
- D84: Nutrient bars are `#BEBEBE`; a nutrient over goal keeps the red bar (`ErrorRed`
  `#FF0000`), preserving R6/R29. — rationale: user decision; the over-goal state is required.
- D85: Third-pin error is shown as the Figma dialog (`caixa de diálogo - erro`, `#EDFFE3`, radius
  14) with the exact message and "ok"; it replaces the snackbar (supersedes the snackbar part of
  D49 and updates R27). — rationale: user chose the Figma dialog.
- D86: Delete-meal confirmation uses `caixa de diálogo - confirmar exclusão`: title "Excluir
  refeição?", message "A refeição e seus alimentos serão removidos.", actions
  "cancelar"/"excluir". — rationale: the component is now defined in the Figma.
- D87: Existing behavioral deviations in `docs/design/DESIGN.md` (D-11..D-19) remain where they
  are behavior; visual conflicts resolve in favor of Figma; new Figma affordances are adopted
  (multi-select ellipse, edit-food pencil, delete-food icon, Metas subtitle + save button,
  reduced nutrient row, back header, section title/subtitle). — rationale: user decision.
- D88: Figma text labels are the pt-BR source strings (singular "Proteína"/"Carboidrato"/
  "Calorias", "Sódio" in mg, "Calorias: X kcal" with space; verified across all frames). —
  rationale: strings are now consistent in the file.
- D89: Version 0.2.0; no database/schema change; AC-1..AC-29 stay in force and visual AC-30..AC-44
  are added. — rationale: user chose 0.2.0.

**Non-goals**

- Exercise mode and mode switching: the navbar mode buttons are inert (D83).
- Definitive logo artwork and the final navbar design: deferred while the navbar is in its
  exception state.
- Any change to domain rules, database schema, nutrition math or data.

**Deferred**

- Final navbar design and app logo (the navbar is explicitly in an exception state).
- Exercises mode functionality (buttons inert).

**Outcome:** decision frontier empty; `SPEC.md` updated for v0.2.0 and approved by the user on
2026-12-22. Handed off to `lead` / `build`.
