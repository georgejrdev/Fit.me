# Fit.me — Specification

**Status:** approved
**Last updated:** 2026-12-22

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
- Exercise mode and the navbar's "calorias"/"exercícios" mode switching: the buttons exist visually
  in the v0.2.0 navbar but are inert (D83).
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

### Design migration (v0.2.0)

The v0.2.0 release replaces the v0.1.0 monochrome visuals with the redesigned Figma file
`9TBBQ2lWnEekdEn5FJJkrJ` (page `App`, `0:1`), keeping the same 12 screens and the same data model.
The new frame `Elementos e componentes` (`42:178`) defines 25 components that become the source of
truth for the UI:

- `topbar`, `navbar - modo calorias`, `cabeçalho - visores`, `cabeçalho - voltar`, `separador`
- `botão principal`, `botão secundário`, `botão secundário - seleção`,
  `botão secundário - seleção - expandido`, `Botão - texto clicável`
- `input - nutriente`, `input - número`, `input - texto`
- `nutriente`, `nutriente - com estrela`, `nutriente - versão reduzida`
- `Item - Refeição`, `descrição de refeição`, `alimento`, `selecionar alimento`,
  `alimento selecionado`
- `Título de seção`, `Subtítulo de seção`
- `caixa de diálogo - confirmar exclusão`, `caixa de diálogo - erro`

Palette of record (`Paleta de cores - kcal`): `#3F6929`, `#273620`, `#B2CFA3`, `#E0FFCF`,
`#ABE08E`, `#EDFFE3`, `#D9D9D9`. `Paleta de cores - ignore` (blue tokens) is out of scope.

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
| R7 | The user can pin at most 2 nutrients to the Home header; a third attempt shows the error dialog from frame `16:456`. | must |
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
| R27 | Protein and carbohydrates are pinned by default; the third-pin error is the dialog from frame `16:456`. | must |
| R28 | Dirty-form exit, meal deletion, removing a food from a meal and food archiving require confirmation. | must |
| R29 | Any nutrient above its goal renders a red progress bar. | must |
| R30 | Every screen and component uses the v0.2.0 Figma design tokens: exact palette colors, Source Serif 4 type styles, 1px black borders and 7dp/14dp radii; the old monochrome and per-nutrient bar tokens are removed. | must |
| R31 | All screens show the 32dp top bar in `#273620` with light status bar icons. | must |
| R32 | Element heights and component geometry match the Figma frames: topbar 32dp, navbar 64dp, primary button 48dp, secondary buttons and inputs 32dp, food row 48dp, selected food 70dp, nutrient row 47dp (32dp header + 16dp bar), reduced nutrient 32dp, meal card 164dp (117dp description + 48dp action bar), meal description card 96dp, back header 31dp, section title 22dp, subtitle 14dp; 32dp horizontal margins and 326dp content width. | must |
| R33 | Primary buttons use `#ABE08E`, radius 7dp, 1px black border, Light 16 label, 48dp height; secondary buttons use `#B2CFA3`, radius 7dp, 1px black border, Light 16 label, 32dp height; the expanded meal-type selector is 156dp tall with the selected option in `#E0FFCF`. | must |
| R34 | Inputs are 32dp tall, radius 7dp, 1px black border, Regular 12: text inputs `#B2CFA3`; number inputs `#B2CFA3` with a `#3F6929` unit chip and white text; nutrient inputs have a `#EDFFE3` label panel (191dp), a 64dp value field and a `#D9D9D9` unit chip (63dp), with rounded outer corners only. | must |
| R35 | Nutrient rows are 326×47dp: 32dp header with 1px black border and top radius 7dp, 16dp `#BEBEBE` bar with bottom radius 7dp, Regular 12 label; starred rows show an 18dp `#FFCC00` star at the right; the reduced variant is 32dp with radius 7dp and no bar; over-goal bars stay red (`ErrorRed`). | must |
| R36 | Home shows `cabeçalho - visores` (320×175dp: 128dp calorie ring, two 64×64dp pinned counters with double border and radius 14dp, "clique aqui para ver tudo" link Regular 10, separator), the 48dp primary button "registrar uma nova refeição", and sections "Café da manhã", "Almoço", "Janta", "Outros" with Regular 16 titles and meal cards (transparent description area with 1px black border and top radius 7dp; `#B2CFA3` action bar with "Calorias: X kcal" Regular 16 and 24dp view/edit/delete icons). | must |
| R37 | Meal screens use the new components: meal view description card `#EDFFE3` 96dp Light 12; meal edit food rows 48dp `#EDFFE3` radius 7dp with delete icon; add-food rows 48dp with edit pencil and 32dp multi-select ellipse; selected food card 70dp `#D9D9D9` with white 24dp quantity row; back header with "voltar" Regular 10 and a 248×1dp separator. | must |
| R38 | The Goals screen shows the title "metas" (Regular 16), subtitle "defina metas de consumo de nutrientes" (Regular 10), the eight nutrient inputs and the 48dp "salvar" primary button. | must |
| R39 | The new navbar (`navbar - modo calorias`) appears on all 12 screens: 390×64dp `#D9D9D9`, 56×56dp `#404040` logo at (8,4), 1×32dp divider at x=184, two 48×48dp `#404040` mode buttons ("calorias", "exercícios") rendered inert, and two 32×32dp `#404040` context buttons (home, goals) that navigate; the navbar is an explicit palette exception. | must |
| R40 | Dialogs are 320dp wide, `#EDFFE3`, radius 14dp: the error dialog shows the message "O máximo de nutrientes marcados com estrela são dois" (Light 14) and an "ok" action (Light 16); the delete-meal dialog shows title "Excluir refeição?" (Regular 16), message "A refeição e seus alimentos serão removidos." (Light 14) and actions "cancelar"/"excluir" (Light 16) in 48dp-tall action areas. | must |
| R41 | Accessibility is preserved: every interactive target has at least a 48dp hit area even when its visual size is 24dp or 32dp; WCAG AA contrast; content descriptions and labeled inputs; font scale 2.0 does not clip or overlap text. | must |
| R42 | Behavior, navigation and data are unchanged: same domain rules, database schema v1, calculations, confirmation rules, food archiving and eight nutrients; only the UI layer and presentation change. | must |
| R43 | pt-BR strings follow the corrected Figma labels: singular "Proteína", "Carboidrato", "Calorias"; "Sódio: … mg" (mg lowercase); "Excluir refeição?"; "A refeição e seus alimentos serão removidos."; "O máximo de nutrientes marcados com estrela são dois"; space before kcal/KCAL; case per screen: "Café da manhã" in sections and lowercase in the selector, uppercase `KCAL` in nutrient rows, reduced nutrient summaries and form unit fields ("Calorias: 159/2.000 KCAL", "Calorias: 0 KCAL"), lowercase `kcal` in the Home ring and meal-card action bar ("Calorias: 130 kcal"). | must |
| R44 | Release 0.2.0 bumps the version, installs over 0.1.0 preserving data and keeps every v0.1.0 acceptance criterion passing. | must |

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
- **Design fidelity:** the redesigned Figma file is the visual source of truth for v0.2.0
  (D79–D89); element heights and component geometry match the frames; the navbar is the only
  documented palette exception (D83).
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
- **Code language:** English identifiers, table names and commits; pt-BR UI strings in `strings.xml` (D37).

## 8. Acceptance criteria

- [x] AC-1: With no meals for the day, Home shows 0 consumed and the saved goal for all 8 nutrients.
- [x] AC-2: Adding a meal with items of known quantities makes every daily total equal
      `Σ(item.quantity / food.referenceQuantity × food.nutrient)` for each nutrient.
- [x] AC-3: Pin attempts 1 and 2 update the Home counters; attempt 3 shows the error dialog from
      frame `16:456` with the exact message and keeps the previous two.
- [x] AC-4: Selecting a food in the add-food screen shows a quantity input directly below it;
      "adicionar à refeição" does not complete while any selected food has an invalid quantity.
- [x] AC-5: Deleting a meal removes its contribution from the Home totals immediately.
- [x] AC-6: Creating a food with an empty name, reference quantity ≤ 0, or a negative nutrient is
      rejected and nothing is persisted.
- [x] AC-7: A nutrient bar renders red when consumed > goal, and `#BEBEBE` otherwise.
- [x] AC-8: After a restart, today's meals and goals reload unchanged.
- [x] AC-9: With the network blocked, food search still returns the user's foods.
- [x] AC-10: The built APK's manifest declares no `INTERNET` permission and the app has no
      network call site.
- [x] AC-11: Selecting a food leaves the quantity empty; the add action stays disabled for an
      empty, zero or negative quantity and enables on a valid one.
- [x] AC-12: Saving a meal with zero items is impossible from the UI and no empty meal row exists
      in the database.
- [x] AC-13: Searching "cafe" returns "Café"; a food used yesterday appears before an unused one
      with an earlier name.
- [x] AC-14: Creating a food with an existing name and brand shows a warning and still persists
      when confirmed.
- [x] AC-15: On first run, Home shows 0 and the "set your goals" prompt with no `NaN`/`Infinity`;
      after saving a goal, progress renders against it.
- [x] AC-16: Changing a form and pressing system back shows a discard dialog; cancelling keeps the
      edits.
- [x] AC-17: A nutrient above its goal renders a red bar; at or below, `#BEBEBE`.
- [x] AC-18: CI fails the build on a lint error or a failing unit test, and passes on a clean tree.
- [x] AC-19: With 50 foods and 20 meals, Home renders within 1 s and a day query stays under 50 ms
      on a mid-range device.
- [x] AC-20: A release build's `logcat` contains no food name, quantity or nutrient value.
- [x] AC-21: The keystore and `keystore.properties` are absent from the repository and from the APK.
- [x] AC-22: The exported Room schema v1 exists in `schemas/` and `MigrationTestHelper` opens it.
- [x] AC-23: Installing a new version over the previous one preserves every meal, food and goal.
- [x] AC-24: A forced migration failure shows the error screen and leaves the database unchanged.
- [x] AC-25: The Auto Backup rules include the database and preferences and exclude the cache.
- [x] AC-26: With an empty catalog, the add-food screen shows the empty-state explanation and the
      "criar novo alimento" action; after creating a food, it appears in the list.
- [x] AC-27: A nutrient whose goal is 0 shows "sem meta" with no progress fill (the frame's 16 dp
      colour strip stays) and no `NaN`; the "set your goals" prompt appears only while all eight
      goals are 0.
- [x] AC-28: The built APK declares `applicationId` `dev.georgejr.fitme`.
- [x] AC-29: Pushing a `vX.Y.Z` tag publishes a signed `fitme-X.Y.Z.apk` and its SHA-256 to
      GitHub Releases, with the tag's description and a changelog grouped by commit type; the APK
      installs over the previous version.
- [ ] AC-30: No v0.1.0 color token remains in UI code (monochrome `Panel`, grey `TopBar`,
      `NavIdle`, per-nutrient bar colors); all UI colors are the v0.2.0 tokens (`#273620`,
      `#ABE08E`, `#B2CFA3`, `#E0FFCF`, `#EDFFE3`, `#3F6929`, `#D9D9D9`, `#BEBEBE`, `#FFCC00`,
      `#404040`, `#000000`, `#FFFFFF`) plus `ErrorRed` for over-goal bars.
- [ ] AC-31: Screenshot comparison of each of the 12 screens against its Figma frame passes for
      palette, 1px black borders, radii, typography and the element heights/sizes in R32 (e.g.
      topbar 390×32, navbar 390×64, primary button 326×48, secondary/inputs 326×32, food row
      326×48, selected food 326×70, meal card 326×164, nutrient row 326×47, reduced nutrient
      326×32).
- [ ] AC-32: Every screen renders the 32dp top bar in `#273620` and the status bar icons are
      light.
- [ ] AC-33: Home renders `cabeçalho - visores` at 320×175 with a 128dp ring and 64×64 counters;
      meal cards at 326×164 with a transparent 117dp description and 48dp `#B2CFA3` action bar,
      three 24dp icons with 48dp hit boxes and "Calorias: X kcal"; primary button 326×48
      `#ABE08E`; sections ordered Café da manhã, Almoço, Janta, Outros.
- [ ] AC-34: Nutrient rows show `#BEBEBE` bars; over-goal rows render `ErrorRed`; starred rows
      show the 18dp `#FFCC00` star; meal screens use the 32dp reduced row.
- [ ] AC-35: A third pin attempt shows the 320dp `#EDFFE3` radius-14 error dialog with the exact
      message and an "ok" action that dismisses it; no snackbar appears.
- [ ] AC-36: Deleting a meal shows the confirmation dialog with title "Excluir refeição?", message
      "A refeição e seus alimentos serão removidos.", actions "cancelar"/"excluir"; confirming
      deletes and updates totals, cancelling keeps the meal.
- [ ] AC-37: All 12 screens show the navbar 390×64 `#D9D9D9` with logo 56×56, divider, two 48×48
      mode buttons that have no click action and are not exposed as clickable, and two 32×32
      home/goals buttons that navigate and expose the selected state; every control has a ≥48dp
      hit area.
- [ ] AC-38: Add-food screens show 48dp food rows with a 32dp multi-select ellipse and edit
      pencil; selecting a food renders the 70dp `#D9D9D9` card with the white 24dp quantity row;
      quantity validation from AC-4/AC-11 still passes.
- [ ] AC-39: The meal edit screen shows 48dp `#EDFFE3` food rows with delete icons, the expanded
      meal-type selector with `#E0FFCF` on the selected option, and a 48dp `#ABE08E` "salvar"
      button.
- [ ] AC-40: Food form and Goals screens match the Figma components: 32dp inputs (`#B2CFA3`,
      1px black border, radius 7dp), three-part nutrient inputs (`#EDFFE3` label, 64dp field,
      `#D9D9D9` unit), number input with `#3F6929` white unit chip; Goals has the "metas" title,
      subtitle and 48dp "salvar" button; values persist (AC-8/AC-15 pass).
- [ ] AC-41: Typography matches the frames: Source Serif 4 with Regular 16 titles, Light 16
      buttons and dialog actions, Regular 14 meal-card names/description, Light 14 dialog message,
      Regular 12 nutrient/input labels, Light 12 view-meal description, Light 12 counter values,
      Regular 10 links/subtitle, Regular 10 brand text, ExtraLight 10 counter captions.
- [ ] AC-42: Accessibility checks pass on all 12 screens: all touch targets ≥48dp, WCAG AA
      contrast, TalkBack content descriptions/labels, and font scale 2.0 shows no clipped or
      overlapping text.
- [ ] AC-43: The 0.2.0 build installs over 0.1.0 preserving all meals, foods and goals, requires
      no schema migration, and all AC-1..AC-29 still pass.
- [ ] AC-44: Visible strings match the corrected Figma labels: "Proteína", "Carboidrato",
      "Calorias", "Sódio: … mg" (mg lowercase), "Excluir refeição?", "A refeição e seus
      alimentos serão removidos.", "O máximo de nutrientes marcados com estrela são dois",
      "Café da manhã" in sections and lowercase in the selector; per-screen casing: uppercase
      `KCAL` in nutrient rows, reduced nutrient summaries and form unit fields
      ("Calorias: 159/2.000 KCAL", "Calorias: 0 KCAL"), lowercase `kcal` in the Home ring and
      meal-card action bar ("Calorias: 130 kcal"), with a space before kcal/KCAL.
- [ ] AC-45: Removing a food from a meal shows the confirmation dialog with title
      "Excluir alimento?", message "O alimento será removido da refeição.", actions
      "cancelar"/"excluir"; confirming removes the item and cancelling keeps it.

## 9. Constraints

- Repository started greenfield; the MVP is implemented and shipped as release `v0.1.0` (2026-12-06).
- Native Android, Kotlin, Jetpack Compose + Material 3, Gradle, minSdk 26 (D14, D15, D16).
- One local profile per device; no login, no sync, no `INTERNET` permission (D17, D18).
- AGPL-3.0-or-later for the application.
- The `.ai-instructions` `java` module was removed on 2026-12-04; no language module applies.
- Documentation layout and language policy from `.ai-instructions/core/documentation.md`.
- No external food database and no bundled nutrition dataset (licensing and explicit decision).
- Design migration v0.2.0 uses the redesigned Figma file as the visual source of truth; the navbar
  is the only documented exception (D79–D83).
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
| D49 | Protein + carbs pinned by default; third-pin error in a snackbar (superseded by D85: dialog) | Matches the prototype |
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
| D79 | v0.2.0 is a full design migration to the redesigned Figma (palette, components, typography, icons, layout, new interactions visible in the frames); domain, data and schema unchanged | Owner asked for an integral, unchanged import of the new design |
| D80 | Element heights and component geometry follow the Figma frames literally | Explicit owner instruction; removes approximations |
| D81 | Visual sizes follow Figma; every interactive element keeps a ≥48dp hit area | D25/D-18 and WCAG AA remain mandatory |
| D82 | New green palette tokens replace the monochrome and per-nutrient tokens; `Paleta de cores - ignore` excluded | Verified Figma palette; single token set |
| D83 | `navbar - modo calorias` implemented on all 12 screens as drawn, mode buttons inert; explicit palette exception | User decision; exercise mode out of scope while the navbar is in exception state |
| D84 | Nutrient bars `#BEBEBE`; over-goal keeps red `ErrorRed` (`#FF0000`) | Preserves R6/R29; user decision |
| D85 | Third-pin error uses `caixa de diálogo - erro`; snackbar removed | User chose the Figma dialog |
| D86 | Delete-meal confirmation uses `caixa de diálogo - confirmar exclusão` with exact title, message and actions | Component now defined in Figma |
| D87 | DESIGN.md behavioral deviations (D-11..D-19) remain; visual conflicts resolve to Figma; new Figma affordances adopted (multi-select, edit pencil, delete-food icon, Metas subtitle/save, reduced nutrient, back header, section titles) | User decision: behaviors kept, appearance follows Figma |
| D88 | Figma text labels are the pt-BR source strings (singular names, mg for sodium, space before kcal) | Strings verified consistent across all frames |
| D89 | Version 0.2.0, no schema change; AC-1..AC-29 remain and visual AC-30..AC-44 are added | User chose the 0.2.0 version |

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
| Fixed Figma heights vs font scale 2.0 | Clipped or overlapping text | Allow content growth above the base height when font scale > 1.0; verify AC-42 |
| Navbar in exception state | Rework when the final navbar/logo arrives | Isolated single component; palette exception documented (D83) |
| Token drift between Figma palette and code | Old colors survive the migration | Single token file; AC-30 checks old tokens are gone |
| Visual regression across 12 screens | Missed restyled detail | Screenshot comparison against every frame (AC-31) |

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
| 2026-12-22 | Version 0.1.0 closed: all 29 acceptance criteria marked done; stale §7 code-language and §9 greenfield lines corrected; device smoke test passed | User installed the published `fitme-0.1.0.apk` on a phone and confirmed it works |
| 2026-12-22 | Design migration v0.2.0: new green palette, componentized Figma, navbar, dialogs, typography and heights; R30–R44, AC-30–AC-44, D79–D89; R7/R27/AC-3/AC-7/AC-17 updated | Owner redesigned the Figma file and asked for the new design imported fully into the app |
| 2026-12-22 | v0.2.0 design migration specification approved | Explicit user approval |
| 2026-12-22 | AC-41 corrected: brand text is Regular 10 per the frames (user chose Figma over the original wording) | Conflict found during v0.2.0 implementation |
| 2026-12-23 | Per-screen casing clarified in R43 and AC-44: uppercase KCAL in nutrient rows, reduced nutrient summaries and form unit fields; lowercase kcal in the Home ring and meal-card action bar | Direct Figma text dump and user-approved test edits |
| 2026-12-23 | Owner manual-test review: meal-type selector arrow added per Figma components `42:320`/`42:359`; meal-card action bar bottom corners r7 corrected; food removal from a meal now requires confirmation (R28, AC-45); Home meal-card icon targets centered in non-overlapping 48dp boxes at approximately x=194/242/290 (DESIGN D-29, no spec change) | Owner manual test of the v0.2.0 migration |
