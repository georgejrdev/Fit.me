# Run log — Figma visual rebuild

- Date: 2026-12-05
- Branch: `feature/s0-foundation`
- Objective: rebuild the Android UI of all 12 MVP frames to match Figma file `9TBBQ2lWnEekdEn5FJJkrJ` literally, replacing the invented green Material look.
- Acceptance: every frame rendered with the file's fonts, icons, colours, shapes and navigation; `make verify` green; coverage gates unchanged (`domain` ≥ 90%, `data` ≥ 80%, `ui` excluded); docs updated.

## Decisions taken before work

- Figma is the visual source of truth (user, 2026-12-05).
- Bottom bar Home/Metas; remove the invented top bar (user).
- Bundle Source Serif 4; export the action/star icons from the file.
- Literal geometry: 7/14/100 radii, `#D9D9D9` chrome, square meal cards, 48 dp touch targets.
- Keep the app-only save/archive actions and the global bottom bar as documented deviations.

## Phases

1. Reader — mapped the 12 frames and their tokens with the Figma MCP (`get_metadata`, `get_screenshot`); exported 12 PNG references to `/tmp/opencode/fig/`.
   Result: node map + geometry (topbar 32, dividers 248, rows 32/40/48, picker card 286+radio 32).
2. Implementer — bundled Source Serif 4 (200/300/400) + OFL, added five Figma vectors, added `FitMeComponents`/`FitMeBottomBar`, rewrote Home, nutrients, goals, meal add/edit/view and the food form.
   Result: commit `6beb247`, `make verify` green (171 tests, both coverage gates).
3. Test fix — `MainActivityTest` asserted the removed "Fit.me" placeholder; replaced with Home frame + bottom bar assertions, full unit suite green.
4. Visual pass — emulator screenshots against the 12 references; fixed Goals header spacing (rows 176.7 → 173.8 dp vs Figma 173), Home see-all gap, BackHeader top padding, meal/food form gaps.
5. Picker pass — restructured the food card to Figma `20:28`: 286 card + 8 gap + 32 radio, always-visible 23 dp quantity row, inline edit icon, add button below the list.
6. Evidence — captured Home (empty + card), Goals, nutrients, top banner, meal form, selector open, meal view, picker empty/list/selected/qty, create food, edit food at 1080×2220 / 440 dpi.
7. Commit — `6b5a88b fix(ui): align spacing and picker with the Figma frames`, after `6beb247`; `make verify` green with 171 tests and a clean tree.
8. CI — ran the whole GitHub workflow locally with `act` 0.2.99 (medium image, host SDK mounted, local artifact server): exit 0, lint/tests/build/upload all green, `app-debug.zip` 14 MB. The step label "Set up JDK 17" was renamed to "Set up JDK" because it reads `.java-version` (21). Procedure in `docs/ci.md`; the GitHub-hosted run is still pending.
9. CI gate + local mirror — added the missing `Verify coverage` step (`make coverage`) between tests and the APK build, so the workflow now matches `make verify`. Added `scripts/ci-local.sh` and `make ci-local`: one command that checks the prerequisites, mounts the host SDK read-only, keeps Gradle in a named volume, runs the `Verify` job and cleans the per-run volumes. First full run: 4m15, every step green including coverage, artifact 14 MB, no container or job volume left behind.

## Findings and resolutions

- Green palette was invented: replaced by the file tokens.
- Goals rows were 3.7 dp low: divider/header padding corrected; now 0.8 dp.
- Home counters had 3 dp side padding: removed; counters at 32/294 dp.
- Meal card description/action bar aligned to 117+48 dp.
- Two documented conflicts remain (see `docs/design/DESIGN.md` D-16/D-19):
  - over-goal carbs bar: file renders `#E29090`, layer note + AC-7 say `#FF0000`; implemented red.
  - AC-27 "no bar" vs frame `4:14` drawing a full-width colour strip on no-goal rows; kept the strip, "sem meta" in semantics; flagged as an open spec decision.

## Verification

- `make verify` → `spotlessCheck`, `lintDebug`, `testDebugUnitTest`, `verifyCoverage` (`domain`/`data` green), `assembleDebug` all pass.
- `make ci-local` → the `Verify` job under `act` 0.2.99: 4m15, every step green (`Lint`, `Run unit tests`, `Verify coverage`, `Build the debug APK`, `Upload the debug APK`), `app-debug.zip` 14 MB, no leftover container or job volume.
- Pixel checks (dp, Figma → app): Goals divider 124 → 124.7, first row 173 → 173.8, pitch 40; BackHeader screens consistently −8.7 (status bar 24 vs topbar 32).
- Emulator: Home/Card, Goals, nutrients, banner, meal form, meal view, picker, create/edit food all render without crash.
