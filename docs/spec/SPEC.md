# Fit.me — Specification

**Status:** approved
**Last updated:** 2026-12-04

## 1. Problem

People who track what they eat need to know, at a glance, how today's intake compares with
their daily calorie and macronutrient goals. Spreadsheets are slow to update and generic apps
force their own food catalog and their own nutrient model. Fit.me logs meals against the user's
own goals, using foods the user registered, and shows the result immediately on a single Home
screen.

## 2. Users and use cases

- **Primary user:** a person tracking daily intake, opening the app several times a day
  (after each meal) on their own Android phone.
- **Data model:** data is **local to the device**, with **one profile per device** — no login,
  no accounts, no synchronization. Each person installs the app on their own phone. The
  "2–10 people with isolated data" model from Round 0 is superseded.
- **Key use cases:**
  1. Open Home, see calories consumed vs. goal and the two pinned nutrients.
  2. Register a meal: pick the meal type, add foods with quantities, save.
  3. Review all eight nutrients for the day, with progress against each goal.
  4. Create and edit goals.
  5. Create and edit the foods used in meals.

## 3. Goals

- Log a complete meal in **≤ 60 seconds** on a phone.
- Daily totals always equal the sum of the meal items — **zero divergence** between the meal
  screen and the Home screen.
- Pin up to two nutrients to the Home header in at most two taps.
- The user never needs an external database to find or register a food.

## 4. Non-goals

- Social login, password recovery, public sign-up.
- Integrations with wearables or exercise apps; calories burned.
- Photo/IA food recognition.
- Barcode scanning and any external food database (Open Food Facts, TACO, TBCA, USDA).
- Pre-loaded or seeded food catalog: every food is user-created.
- PDF/CSV export.
- Push notifications.
- Multiple languages (pt-BR only) and light/dark themes.
- Cloud sync, accounts and multi-device data; the app is device-local and fully offline by design.
- History browsing UI (data is stored, but the MVP shows only today).
- Custom user-defined nutrients.

## 5. Scope

### MVP

12 screens from the Figma file `9TBBQ2lWnEekdEn5FJJkrJ`:

1. Calorias Home
2. Calorias Home — nutrientes do dia
3. Calorias Home — nutrientes do dia — error state
4. Calorias Home — adicionar refeição
5. Calorias Home — editar refeição
6. Calorias Home — ver refeição
7. Calorias Home — adicionar alimento
8. Calorias Home — adicionar alimento — inserir quantidade
9. Calorias Home — criar novo alimento
10. Calorias Home — editar alimento
11. Calorias Home — menu de seleção (expandir e empurrar)
12. Metas

### Later

- History browsing by date and weekly/monthly summaries.
- Barcode scanning (only with a licensed data source).
- Food search improvements (fuzzy match, recent foods, favorites).
- Multi-device sync and accounts, if a backend is ever introduced.
- Export.

### Data model (MVP)

```text
food
  id, name (required, 1..80), brand (optional, <= 80)
  reference_quantity > 0, unit ∈ {G, ML, UNIT}
  kcal, protein_g, carbs_g, fat_total_g, fat_saturated_g,
  fat_poly_g, fat_mono_g, sodium_mg   (all >= 0)
  archived, last_used_at, created_at, updated_at

meal
  id, local_date (ISO yyyy-MM-dd), type ∈ {BREAKFAST, LUNCH, DINNER, OTHER},
  created_at, updated_at

meal_item
  id, meal_id -> meal (cascade), food_id -> food (restrict)
  snapshot: food_name, unit, reference_quantity, 8 nutrients
  quantity > 0, created_at

goal
  id, effective_from (ISO yyyy-MM-dd, unique), 8 goals >= 0

preference
  pinned_1, pinned_2   (nutrient enum, nullable)
```

Indexes: `meal(local_date)`, `meal_item(meal_id)`, `food(name)`, `goal(effective_from)`.

## 6. Functional requirements

| ID | Requirement | Priority |
| --- | --- | --- |
| R1 | Home shows calories consumed vs. goal for the current day. | must |
| R2 | Home shows counters for the two pinned nutrients. | must |
| R3 | Home lists meals grouped by type (breakfast, lunch, dinner, other), with several meals allowed per type. | must |
| R4 | Each meal entry shows its foods, its calorie total, and actions: view nutritional info, edit, delete. | must |
| R5 | Nutrient detail screen lists the 8 nutrients with consumed/goal and a progress bar. | must |
| R6 | A nutrient bar turns red when consumption exceeds the goal. | must |
| R7 | The user can pin at most 2 nutrients to the Home header; a third attempt shows the error message from the design. | must |
| R8 | The user can edit goals for the 8 nutrients. | must |
| R9 | Registering a meal: choose the meal type, add foods, enter a quantity per food, review meal nutrients, save. | must |
| R10 | Selecting a food in the add-food screen reveals a quantity input directly below that food. | must |
| R11 | A meal can be edited and deleted. | must |
| R12 | A meal can be viewed read-only with its foods and nutrients. | must |
| R13 | Food catalog: create and edit a food with name, brand, reference quantity + unit, and the 8 nutrients. | must |
| R14 | Food search operates only on the user's own catalog, with no external request. | must |
| R15 | Today's data persists on the device across restarts. | must |
| R16 | Nutrient totals are computed from item quantities and the food's reference quantity. | must |
| R17 | The app works with no network connection and declares no `INTERNET` permission. | must |
| R18 | A food's reference quantity is expressed in exactly one unit — grams, millilitres or units — chosen at creation. | must |
| R19 | When an edited food is used by meals, the user is asked whether to refresh those meals' snapshots. | must |
| R20 | The add-food flow requires a valid quantity for every selected food before adding. | must |
| R21 | A meal cannot be saved without at least one item. | must |
| R22 | Meal types are fixed: breakfast, lunch, dinner, other. | must |
| R23 | Creating a food requires name, reference quantity, unit and kcal; the other nutrients default to 0. | must |
| R24 | Food search ignores case and accents and orders by recent use, then name. | must |
| R25 | Saving a food with the same name and brand as an existing one shows a non-blocking warning. | must |
| R26 | Before any goal is set, Home shows a "set your goals" prompt and no division by zero. | must |
| R27 | Protein and carbohydrates are pinned by default; the third-pin error is a snackbar. | must |
| R28 | Dirty-form exit, meal deletion and food archiving require confirmation. | must |
| R29 | Any nutrient above its goal renders a red progress bar. | must |

## 7. Non-functional requirements

- **Performance:** cold start ≤ 2 s on a mid-range phone; Home renders in < 1 s with 50 foods and
  20 meals; database queries ≤ 50 ms, verified with a debug-only data generator.
- **Correctness:** totals are deterministic; values stored as `Double` in canonical units
  (kcal, g, mg), rounded once at presentation. Totals are computed by a pure domain function.
- **Compatibility:** Android 8.0 (API 26) and above; layout targets 360–430 dp width.
- **Language:** pt-BR only; kcal, g, mg; pt-BR number formatting and dd/mm dates.
- **Privacy:** no analytics or tracking, no email, no PII, no network permission; deletion by
  clearing app data/uninstalling. Android Auto Backup is the only off-device copy.
- **Logging:** food names, quantities and nutrients are never logged; verbose logs are debug-only.
- **Accessibility:** WCAG AA for the implemented screens (contrast, 48 dp targets, content
  descriptions, labeled inputs); TalkBack and font scale 2.0 checked each release.
- **Platform/stack:** native Android in **Kotlin**, Jetpack Compose + Material 3, Gradle, minSdk 26.
  No language instruction module applies (the `java` module was removed on 2026-12-04).
- **Testing:** domain unit tests, Room tests in memory, Compose tests for three flows; JUnit4 +
  Truth + Turbine + Robolectric; no global coverage gate.
- **CI:** GitHub Actions running `lint`, `testDebugUnitTest` and `assembleDebug`; required on `main`.
- **Build integrity:** upload keystore outside the repository, `keystore.properties` gitignored,
  backup and rotation documented.
- **Distribution:** signed APK shared by the owner; Play Store deferred. Updates install over the
  previous version with the same key and a higher `versionCode`; rollback is fix-forward.
- **Failure handling:** a failed migration or a corrupted database fails closed with an actionable
  error; data is never deleted automatically; writes run in transactions.
- **Backup:** Android Auto Backup includes the Room database and preferences and excludes cache,
  declared through `dataExtractionRules` and `fullBackupContent`.
- **Observability:** debug-only local logs and GitHub Issues; no telemetry, no crash reporting.
- **Versioning:** semver from `0.1.0`, monotonic `versionCode`, `vX.Y.Z` tags.
- **Retention:** no pruning; growth estimate documented.
- **Code language:** TBD in Round 2 (identifiers and commits).

## 8. Acceptance criteria

- [ ] AC-1: With no meals for the day, Home shows 0 consumed and the saved goal for all 8 nutrients.
- [ ] AC-2: Adding a meal with items of known quantities makes every daily total equal
      `Σ(item.quantity / food.referenceQuantity × food.nutrient)` for each nutrient.
- [ ] AC-3: Pin attempts 1 and 2 update the Home counters; attempt 3 shows the exact error text
      from frame `16:456` and keeps the previous two.
- [ ] AC-4: Selecting a food in the add-food screen shows a quantity input directly below it;
      "adicionar à refeição" does not complete while any selected food has an invalid quantity.
- [ ] AC-5: Deleting a meal removes its contribution from the Home totals immediately.
- [ ] AC-6: Creating a food with an empty name, reference quantity ≤ 0, or a negative nutrient is
      rejected and nothing is persisted.
- [ ] AC-7: A nutrient bar renders red when consumed > goal, and in the normal color otherwise.
- [ ] AC-8: After a restart, today's meals and goals reload unchanged.
- [ ] AC-9: With the network blocked, food search still returns the user's foods.
- [ ] AC-10: The built APK's manifest declares no `INTERNET` permission and the app has no
      network call site.
- [ ] AC-11: Selecting a food leaves the quantity empty; the add action stays disabled for an
      empty, zero or negative quantity and enables on a valid one.
- [ ] AC-12: Saving a meal with zero items is impossible from the UI and no empty meal row exists
      in the database.
- [ ] AC-13: Searching "cafe" returns "Café"; a food used yesterday appears before an unused one
      with an earlier name.
- [ ] AC-14: Creating a food with an existing name and brand shows a warning and still persists
      when confirmed.
- [ ] AC-15: On first run, Home shows 0 and the "set your goals" prompt with no `NaN`/`Infinity`;
      after saving a goal, progress renders against it.
- [ ] AC-16: Changing a form and pressing system back shows a discard dialog; cancelling keeps the
      edits.
- [ ] AC-17: A nutrient above its goal renders a red bar; at or below, the normal color.
- [ ] AC-18: CI fails the build on a lint error or a failing unit test, and passes on a clean tree.
- [ ] AC-19: With 50 foods and 20 meals, Home renders within 1 s and a day query stays under 50 ms
      on a mid-range device.
- [ ] AC-20: A release build's `logcat` contains no food name, quantity or nutrient value.
- [ ] AC-21: The keystore and `keystore.properties` are absent from the repository and from the APK.
- [ ] AC-22: The exported Room schema v1 exists in `schemas/` and `MigrationTestHelper` opens it.
- [ ] AC-23: Installing a new version over the previous one preserves every meal, food and goal.
- [ ] AC-24: A forced migration failure shows the error screen and leaves the database unchanged.
- [ ] AC-25: The Auto Backup rules include the database and preferences and exclude the cache.
- [ ] AC-26: With an empty catalog, the add-food screen shows the empty-state explanation and the
      "criar novo alimento" action; after creating a food, it appears in the list.
- [ ] AC-27: A nutrient whose goal is 0 shows "sem meta" with no progress fill (the frame's 16 dp
      colour strip stays) and no `NaN`; the "set your goals" prompt appears only while all eight
      goals are 0.
- [ ] AC-28: The built APK declares `applicationId` `dev.georgejr.fitme`.
- [ ] AC-29: Pushing a `vX.Y.Z` tag publishes a signed `fitme-X.Y.Z.apk` and its SHA-256 to
      GitHub Releases, with the tag's description and a changelog grouped by commit type; the APK
      installs over the previous version.

## 9. Constraints

- Greenfield repository: no application code yet.
- Native Android, Kotlin, Jetpack Compose + Material 3, Gradle, minSdk 26 (D14, D15, D16).
- One local profile per device; no login, no sync, no `INTERNET` permission (D17, D18).
- AGPL-3.0-or-later for the application.
- The `.ai-instructions` `java` module was removed on 2026-12-04; no language module applies.
- Documentation layout and language policy from `.ai-instructions/core/documentation.md`.
- No external food database and no bundled nutrition dataset (licensing and explicit decision).
- Mobile-first UI: the design is 390 px wide; tablets and desktop are not targets.
- Team: owner plus AI agents; no hard external deadline; budget R$ 0/month (D21, D22).
- Distribution: signed APK; Play Store deferred (D19).

## 10. Decisions

| # | Decision | Rationale |
| --- | --- | --- |
| D1 | MVP, 7 interview rounds | Irreversible choices exist (stack, auth, storage, deployment) |
| D2 | Core problem: intake vs. daily goals | The design is built around today-vs-goal |
| D3 | ~~2–10 users, isolated data, no login UI in the MVP~~ **Superseded by D14**; user model reopened in Round 1 | Device-local data makes shared users impossible without sync |
| D4 | Success: ≤ 60 s per meal and exact totals | Speed drives adherence, correctness drives trust |
| D5 | Non-goals as listed in §4 | Protects the MVP from scope creep |
| D6 | All 12 design frames in scope | They form one navigation flow |
| D7 | Quantity typed inline below the selected food | User-authored design decision (frame 20:28) |
| D8 | Several meals per type per day | Matches real eating patterns |
| D9 | Fixed set of 8 nutrients | Matches the design; keeps schema simple |
| D10 | Pin at most 2 nutrients to the Home header | Matches the widget counters and error frame |
| D11 | Persist history per user/day; UI shows today only | Cheap to store; browsing is a later feature |
| D12 | Spec and log in English, conversation in pt-BR | Repository documentation policy |
| D13 | No external food database, no seed; user creates every food | Explicit user decision; removes licensing risk |
| D14 | Native Android app in Kotlin (Android Studio + Gradle); no server, no web client | Explicit user decision; the 390 px design maps to a phone app |
| D15 | Jetpack Compose + Material 3 | Default for new Kotlin apps; reusable composables; semantics-based accessibility |
| D16 | minSdk 26 (Android 8.0) | Near-total coverage; `java.time` and adaptive icons without desugaring |
| D17 | One local profile per device; no login or sync | Follows from D14; each person uses their own phone |
| D18 | No `INTERNET` permission in the MVP | Strongest, cheapest privacy guarantee; offline is structural |
| D19 | Signed APK via GitHub Releases/Drive; Play Store later | Works for a small group now, no fee or review |
| D20 | Android Auto Backup enabled | Free protection against device loss; data stays in the user's account |
| D21 | No external deadline; ~3 weeks of assisted work; solo + agents | Allows vertical slices and a CI gate sized for one person |
| D22 | R$ 0/month budget | No server exists; only cost is the optional developer account |
| D23 | Minimal LGPD posture (no analytics, no email, deletion by clearing data) | Nothing leaves the device |
| D24 | pt-BR only; comma decimal; kcal/g/mg; dd/mm | Design labels are pt-BR; docs stay English with a pt-BR mirror |
| D25 | WCAG AA minimum on implemented screens | 24 px icons need enlarged hit areas from the first component |
| D26 | Room (SQLite) + KSP | Official stack, `Flow` queries, migrations, in-memory tests |
| D27 | Normalized relational schema | Totals are `SUM` queries; edits do not rewrite a day |
| D28 | `meal_item` snapshots food name and nutrients; explicit recalculation refreshes it | History is a record; changing it needs consent |
| D29 | Goals versioned by `effective_from` | Editing today's goals must not reinterpret past days |
| D30 | Foods used by meals are archived, not deleted | Preserves history and allows catalog cleanup |
| D31 | Reference quantity in g, ml or units | Liquids and countable items are common |
| D32 | `Double` in kcal/g/mg; one rounding at presentation | Float error is irrelevant at this scale |
| D33 | Single module, package-by-feature, MVVM + repository; pure nutrition function | 12 screens do not justify modules or use cases everywhere |
| D34 | Manual `AppContainer` DI | No annotation processing; explicit graph |
| D35 | Navigation Compose with type-safe routes | Back stack, arguments and results for the meal flow |
| D36 | Local device date; refresh on resume and at midnight | Users think in "today" in their own timezone |
| D37 | English code, pt-BR UI strings | Repository policy; the user never sees code |
| D38 | Saving an in-use food prompts to refresh affected meals' snapshots | Consent appears when history would change |
| D39 | One unit per food (g/ml/un), no conversion; decimals allowed | Matches the single reference-quantity field; avoids hand-entered factors |
| D40 | Schema v1 with five tables; `local_date` as ISO text; snapshot in `meal_item` | Covers all screens without a day table; history decoupled from food |
| D41 | Quantity mandatory and empty; add disabled until valid | Matches frame 20:28; no silent 100 g records |
| D42 | A meal requires at least one item | Empty meals only pollute totals |
| D43 | Fixed meal types: breakfast, lunch, dinner, other | The design assumes the four everywhere |
| D44 | Food requires name, reference, unit, kcal; other nutrients default 0 | kcal is core; all-eight blocks partial labels |
| D45 | kcal typed from the label, with an optional 4/4/9 helper | Labels and 4/4/9 diverge |
| D46 | Accent/case-insensitive substring search, recent use first | "cafe" must find "Café"; recency speeds logging |
| D47 | Duplicates allowed with a non-blocking warning | Real duplicates exist; blocking irritates |
| D48 | First run: zero goals, Home prompt, goal 0 = "no goal" | No invented targets; no onboarding in the design |
| D49 | Protein + carbs pinned by default; third-pin error in a snackbar | Matches the prototype |
| D50 | Confirm dirty-form exit, meal deletion and food archiving | Costly or irreversible actions |
| D51 | Any nutrient over goal renders a red bar | One rule in one component |
| D52 | Domain unit tests + Room in-memory + Compose tests for three flows | Highest return per hour; math and flows are where failure hurts |
| D53 | No global coverage gate; Kover on the domain package | A global percentage produces getter tests |
| D54 | JUnit4 + Truth + Turbine + Robolectric + Compose Test; MockK at boundaries | Native Android path, fast JVM UI tests |
| D55 | GitHub Actions: lint, unit tests, assembleDebug; device tests local | CI emulators are slow and flaky |
| D56 | ktlint via Spotless + Android Lint; no detekt | Formatting settled; lint catches real issues |
| D57 | Cold start ≤ 2 s, Home ≤ 1 s, query ≤ 50 ms; debug data generator | Explicit numbers prevent "feels fast" |
| D58 | Accessibility checklist each release | Clipped text and unlabeled icons are the real failures |
| D59 | Trust device lock; no FLAG_SECURE; only launcher exported; no deep links | SQLCipher/FLAG_SECURE add cost without real gain |
| D60 | Never log food data; no crash reporting | Nutrition data is health data |
| D61 | Keystore outside the repo, CI secret, documented backup | Losing the key blocks updates |
| D62 | No PII at all | No profile screen; collecting nothing is simplest |
| D63 | Schema export, migration tests, restore check | Migrations need the schema; an unrestored backup is not a backup |
| D64 | Semver from 0.1.0, monotonic versionCode, vX.Y.Z tags | Semver communicates change size; tags match artifacts |
| D65 | Updates install over the previous APK, same key | Preserves the database; only path without a server |
| D66 | Fix-forward rollback; downgrade requires uninstall | Android refuses lower versionCode |
| D67 | Failed migration fails closed, no destructive fallback | Wiping months of records is the worst outcome |
| D68 | Corruption/full disk: actionable error, never delete; transactional writes | A failed save must not leave orphan items |
| D69 | Local date at write time; travel does not move meals | Consistent with D36 |
| D70 | Auto Backup includes the DB and preferences, excludes cache | Defaults may omit the database or include junk |
| D71 | Release checklist with upgrade smoke test and SHA-256 | Only the upgrade test catches a broken migration |
| D72 | Local logs and GitHub Issues; no telemetry | Telemetry needs network and ships health data |
| D73 | Ad hoc releases | No team or SLA; a fixed cadence is ceremony |
| D74 | No retention or pruning; size estimate documented | Deleting history defeats the product |
| D75 | GitHub Issues in pt-BR, no health data in reports | Searchable and avoids sensitive data |
| D76 | `applicationId` is `dev.georgejr.fitme` | Stable identity; changing it forces reinstall with data loss |
| D77 | Empty catalog shows an explanation and "criar novo alimento" as primary action | A manual catalog always starts empty; must not look broken |
| D78 | Goal 0 = "no goal" for that nutrient; prompt only when all eight are 0 | Avoids NaN and red bars at 0/0; allows partial tracking |

## 11. Risks

| Risk | Impact | Mitigation |
| --- | --- | --- |
| Manual-only catalog makes the first meal slow | Abandons the 60 s goal | Fast create-food form, reuse of recent foods, duplicate detection |
| Nutrition math drift between screens | User distrust | Single calculation service; AC-2 and AC-5 |
| Rounding at the wrong layer | Totals differ from the label | Store full precision; round at presentation only |
| Scope creep toward barcode/import | Delay and licensing exposure | Non-goals §4; revisit only with a licensed source |
| Data is lost when the phone is lost or the app is uninstalled | Months of records gone | Android Auto Backup (D20); export later |
| Android fragmentation | Crashes on untested devices | minSdk 26 (D16); test on a physical device |
| No authentication on a shared phone | Anyone opening the app sees the data | Device lock is the boundary; documented in D17/D23 |
| APK sideloading is unfamiliar to some users | Installation friction | Short install guide in `docs/human_guide` |
| Upload key lost | Cannot update installed apps | Documented backup and rotation (D61) |
| Room migration breaks on upgrade | Data inaccessible after update | Exported schema, migration tests, no destructive fallback |
| No telemetry means silent crashes | Bugs go unreported | Local debug logs; GitHub Issues template; smoke test each release |
| Auto Backup may lag or not run | Data loss after device loss | Documented expectation; checklist verifies restore |
| No rollback for a bad release | Users stuck until a fix ships | Upgrade smoke test in the checklist; previous APK kept published |

## 12. Open questions

None. Every branch was decided or explicitly deferred during the kickoff.

## 13. Change log

| Date | Change | Reason |
| --- | --- | --- |
| 2026-12-04 | Initial draft after Round 0 | Kickoff started |
| 2026-12-04 | Added frame 20:28 to scope; removed external food data | User updated the design and rejected external databases |
| 2026-12-04 | Round 1: Android/Kotlin constraints, Compose, minSdk 26, local profile, no network, APK, backup, LGPD, a11y (D15–D25) | User accepted all Round 1 recommendations |
| 2026-12-04 | Round 2: Room, normalized schema, item snapshots + recalculation, versioned goals, archive, unit choice, precision, architecture (D26–D37) | User accepted all except Q3 (chose C) and Q6 (chose B) |
| 2026-12-04 | Sub-round 2b: recalculation prompt on food save; one unit per food (D38, D39) | User accepted both recommendations |
| 2026-12-04 | Round 3: schema v1, quantity rule, fixed meal types, required food fields, search, duplicates, first run, confirmations, red bar (D40–D51) | User accepted all Round 3 recommendations |
| 2026-12-04 | Round 4: test levels, no coverage gate, CI, lint, perf budgets, a11y checklist, threat model, logs, signing, no PII, schema export (D52–D63) | User accepted all Round 4 recommendations |
| 2026-12-04 | Round 5: versioning, install-over updates, fix-forward, fail-closed, local time, backup rules, release checklist, no telemetry, ad hoc cadence, no pruning, support (D64–D75); Round 6 skipped | User accepted all Round 5 recommendations |
| 2026-12-04 | Round 7: applicationId, empty-catalog state, goal 0 semantics (D76–D78); AC-26 to AC-28 | User approved the specification |
| 2026-12-04 | Status changed to approved | Explicit user approval |
| 2026-12-04 | Platform changed to native Android/Kotlin (D14); D3 superseded; hosting/budget re-scoped | User corrected the platform after Round 0 |
| 2026-12-05 | AC-27 clarified: a goal-0 nutrient keeps frame `4:14`'s 16 dp colour strip and has no progress fill | User chose literal Figma fidelity over the "no bar" wording |
| 2026-12-06 | Release pipeline: `vX.Y.Z` tags publish the signed APK, its SHA-256, the tag description and a generated changelog to GitHub Releases (D19, D61, D64, D71); AC-29 added | User requested installable releases with a version description and changelog |
