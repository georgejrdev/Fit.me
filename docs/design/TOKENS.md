# Design tokens

Extracted from Figma file [`9TBBQ2lWnEekdEn5FJJkrJ`](https://www.figma.com/design/9TBBQ2lWnEekdEn5FJJkrJ/Fit.me), page `App` (`0:1`), on 2026-12-22 with the `Figma MCP Plugin API — use_figma node-data dump` (`use_figma`, node-data dump).

Plan limitation: Figma variables are Enterprise-only. The file uses raw fills and text styles, so the extraction read node fills, strokes and text styles, not variables.

Code lives in `app/src/main/java/dev/georgejr/fitme/ui/theme/` (`Color.kt`, `Type.kt`, `Theme.kt`). The v0.2.0 refactor of these files is planned (SPEC R30, D79–D89); the style and token names below are the target names for that refactor.

Frames on page `App` (`0:1`):

- `1:3` Calorias Home
- `4:14` Calorias Home - nutrientes do dia
- `16:456` Calorias Home - nutrientes do dia - erro
- `4:200` Calorias Home - adicionar refeição
- `13:208` Calorias Home - editar refeição
- `4:302` Calorias Home - ver refeição
- `4:339` Calorias Home - adicionar alimento
- `20:28` Calorias Home - adicionar alimento - inserir quantidade
- `4:383` Calorias Home - criar novo alimento
- `13:20` Calorias Home - editar alimento
- `13:293` Calorias Home - Menu de seleção - comportamento - expandir e empurrar elementos para baixo
- `16:28` Metas
- `42:178` Elementos e componentes (component source frame, 25 components)

## Typography

Family: **Source Serif 4** (variable font, `wght` axis), bundled at `app/src/main/res/font/source_serif_4.ttf`. Licence: SIL Open Font License 1.1 (SPDX `OFL-1.1`), `docs/licenses/source-serif-4-OFL.txt`.

Every style uses `letter-spacing: 0.08em`; line height is automatic (`Type.kt`).

| Style (`FitMeType`, `Type.kt`) | Size | Weight | Used for |
| --- | --- | --- | --- |
| `title16` | 16 px | Regular 400 | section and screen titles, meal action-bar `Calorias: …`, ring value, dialog title, food row name |
| `button16` | 16 px | Light 300 | primary and secondary buttons, meal-type selector labels, dialog actions, food-picker search trigger |
| `description14` | 14 px | Regular 400 | meal card description, food row name (replaces the old Light 14 style) |
| `message14` | 14 px | Light 300 | dialog messages |
| `label12` | 12 px | Regular 400 | nutrient rows, input labels and values, unit chips (including the white unit text on `#3F6929`) |
| `counter12` | 12 px | Light 300 | counter values, view-meal description |
| `caption10` | 10 px | Regular 400 | links `voltar` and `clique aqui para ver tudo`, field placeholders, food brand text, goals subtitle, selected-food quantity row |
| `mini10` | 10 px | ExtraLight 200 | `prot.` / `carb.` counter captions |

Note on the food row name: the initial style list associated the food row name with `title16`, while the food row geometry draws the name at 14 Regular at (8,8), matching `description14`.

Note on the food-picker search trigger: frames `4:339` and `20:28` draw it with `button16` (16 Light, centered `buscar`); R34's `label12` applies to regular text inputs. See `docs/design/DESIGN.md` D-28.

Material `Typography` slots map onto these styles (`FitMeTypography` in `Type.kt`) so dialogs and text fields stay in the family; the custom UI uses `FitMeType` directly.

## Colour

| Token (`Color.kt`) | Hex | Use |
| --- | --- | --- |
| `Ink` | `#000000` | text, 1 px borders |
| `Paper` | `#FFFFFF` | page background, unit-chip text |
| `TopBar` | `#273620` | 32 dp top bar |
| `Neutral` | `#D9D9D9` | navbar strip, nutrient-input unit chip, selected food card |
| `NavControl` | `#404040` | navbar logo, mode buttons and context buttons |
| `Primary` | `#ABE08E` | primary buttons |
| `Secondary` | `#B2CFA3` | secondary and selection buttons, text and number inputs, meal action bar |
| `MenuSelected` | `#E0FFCF` | selected option in the expanded meal-type selector |
| `PanelLight` | `#EDFFE3` | nutrient-input label panel, food rows, meal description card, dialogs |
| `UnitChip` | `#3F6929` | number-input unit chip with white text |
| `NutrientBar` | `#BEBEBE` | nutrient bars |
| `StarYellow` | `#FFCC00` | pinned star fill, with black stroke |
| `ErrorRed` | `#FF0000` | over-goal nutrient bar only |
| `ErrorText` | `#B3261E` | validation messages, archive link, Material `error` |

`ErrorText` was added during implementation for WCAG AA contrast (R41/AC-42); it is not a Figma raw fill. See `docs/design/DESIGN.md` D-27.

Removed tokens (v0.1.0): `Panel #EBEBEB`, the old grey `TopBar #D9D9D9`, `NavCurrent`, `NavIdle`, `KcalBar`, `ProteinBar`, `CarbsBar`, `FatBar`, `SaturatedBar`, `PolyBar`, `MonoBar`, `SodiumBar`, and the per-nutrient bar colours.

The blue `Paleta de cores - ignore` tokens are out of scope (D82).

## Shape and elevation

| Token (`Theme.kt`, `Color.kt`) | Value | Use |
| --- | --- | --- |
| small radius (`FitMeShapes` small/medium) | 7 dp | buttons, inputs, rows, food cards; top-only 7 dp on description areas; bottom-only 7 dp on nutrient bars, quantity rows and the meal action bar |
| large radius (`FitMeShapes` large/extraLarge) | 14 dp | counters and dialogs |
| ring radius | 100 dp | calorie ring (circle) |
| border | 1 dp | 1 px black (`Ink`) border on every surface |
| elevation | none | every surface is flat |
| meal-card description fill | opacity 0 | the description rectangle is transparent over `Paper` |

## Spacing and geometry

Page: 390 dp wide; 32 dp horizontal margins; content width 326 dp. Frame coordinates are absolute from the top-left of the 390 dp frame, so the 32 dp top bar occupies y=0..31.

### Shared pieces

| Element | Size and position | Notes |
| --- | --- | --- |
| top bar | 390 × 32 at y=0 | `TopBar #273620`; sits below the system status bar in the app |
| navbar | 390 × 64 | `Neutral #D9D9D9`; logo 56×56 at (8,4), 1×32 divider at x=184, two 48×48 mode buttons, two 32×32 context buttons (SPEC R39, D83) |
| back header | 248 × 31 | `voltar` link (`caption10`) at (86,0); separator 248×1 at (0,30) |
| visores header (`cabeçalho - visores`) | 320 × 175 | ring 128 dp at (96,0) with two concentric strokes (128 and 116); counters 64×64 at (0,32) and (256,32), double stroke with inner stroke at +4, radius 14 dp, value `counter12` 12 Light, caption `mini10` 10 ExtraLight (`prot.` / `carb.`); `clique aqui para ver tudo` (`caption10`) at (122,144); separator 248×1 at (36,174) |

### Components

| Component (`42:178`) | Size and geometry | Fill, border, radius | Code type |
| --- | --- | --- | --- |
| primary button | 326 × 48 | `Primary #ABE08E`, 1 px `Ink`, r7 | `button16` |
| secondary / selection button | 326 × 32 | `Secondary #B2CFA3`, 1 px `Ink`, r7 | `button16` |
| expanded meal-type selector | 326 × 156: closed row 32 dp + four options at y=31, 62, 93, 124 (32 dp rows); closed row and current-type header show label + 16×16 downward-pointing outlined triangle (no fill, 1 px `Ink` stroke) 4 dp after the label, group centered in the 326 dp row (`42:320`/`42:359`); option rows text only | `Secondary`, selected option `MenuSelected #E0FFCF`, 1 px `Ink`, r7 | `button16` |
| text input | 326 × 32 | `Secondary #B2CFA3`, 1 px `Ink`, r7 | `label12` |
| number input | 239 value + 4 gap + 83 unit | value `Secondary #B2CFA3` r 7/0/0/7, unit `UnitChip #3F6929` white text r 0/7/7/0, 1 px `Ink` | `label12` |
| nutrient input | 191 label + 4 gap + 64 value + 4 gap + 63 unit | label `PanelLight #EDFFE3` r 7/0/0/7, unit `Neutral #D9D9D9` r 0/7/7/0, 1 px `Ink` | `label12` |
| nutrient row | 326 × 47: header 32 dp r top 7 + bar 326×16 at y=31 r bottom 7 | header `Paper`, bar `NutrientBar #BEBEBE`, 1 px `Ink` stroke, star 18×18 `StarYellow` with black stroke at (300,7); over goal bar `ErrorRed` | `label12` |
| reduced nutrient row | 326 × 32 | 1 px `Ink`, r7, no bar | `label12` |
| meal card | 326 × 164: description 326×117, text at (16,16); action bar 326×48 at (0,116) | description fill opacity 0 with 1 px `Ink` border and top r7; action bar `Secondary #B2CFA3`, 1 px `Ink`, bottom corners r7, top corners straight as drawn in Figma; `Calorias: X kcal` at (16,13) relative to action bar; icons 24 dp at x=230/258/286 | `description14`, `title16` |
| meal description card | 326 × 96, text at (16,16) | `PanelLight #EDFFE3`, 1 px `Ink`, r7 | `counter12` |
| food row | 326 × 48; name at (8,8), brand at (8,27), delete icon 24 dp at (286,12) | `PanelLight #EDFFE3`, 1 px `Ink`, r7 | `description14`, `caption10` |
| select-food row | row container 326 × 48; food card 286×48, edit pencil 24 dp at (254,12), multi-select ellipse 32×32 at (294,8) | food card transparent fill, 1 px `Ink`, r7 | `description14`, `caption10` |
| selected food | 326 × 70: card 286×48 with top r7; quantity row 286×24 at (0,46); `400 g` at (8,51); multi-select 32×32 outline with 26×26 black inner at (294,8)/(297,11) | card `Neutral #D9D9D9`, quantity row `Paper` bottom r7, 1 px `Ink` border | `caption10` |
| delete-meal dialog (`caixa de diálogo - confirmar exclusão`) | 320 wide, ~196 tall; title at (24,24), message at (24,62), actions at (24,116) with 48 dp action areas `cancelar`/`excluir` | `PanelLight #EDFFE3`, 1 px `Ink`, r14 | `title16`, `message14`, `button16` |
| error dialog (`caixa de diálogo - erro`) | 320 wide, ~139 tall in component `42:178` (measured 320×138.8); message at (24,24), `ok` action area 44×48 at right | `PanelLight #EDFFE3`, 1 px `Ink`, r14 | `message14`, `button16` |

Notes:
- The meal card description (326×117) and action bar (326×48 at y=116) sum to 165 dp but the frame is 326×164; as drawn, the action bar starts 1 dp before the description ends. The action bar rectangle carries bottom-only 7 dp corners in Figma; the description keeps top-only 7 dp corners.
- The nutrient input value-field fill is not stated in this extraction; its geometry is 64 dp between the two 4 dp gaps.
- Frame `16:456` places the error dialog at 320×158 while component `42:178` measures 320×138.8; the width is fixed at 320 and the height difference is consistent with message wrapping (recorded as observed in DESIGN.md D-25).

### Frame geometry

| Frame | Geometry |
| --- | --- |
| Home (`1:3`) | topbar y=0; visores y=57 (320×175); primary button y=280 (326×48); first section title y=360; first meal card y=398 (326×164); section pitch 234 (title `title16` 22 dp, 16 gap, card 164, 32 gap between sections); navbar 390×64 |
| Nutrient detail (`4:14`, `16:456`) | visores y=57 (320×175); first nutrient row y=264; row pitch 63; row block 326 wide; navbar 390×64 |
| Reduced nutrients | y=255; pitch 40; 326 wide |
| Forms and goals inputs | pitch 40; 32 dp tall |
| Edit meal (`13:208`) | food rows start y=288, pitch 56 (326×48); reduced nutrients y=255 pitch 40 |
| Add food (`20:28`) | selected food y=288; next row y=374 |
| Goals (`16:28`) | title y=68; subtitle y=94 (`caption10` 10 Regular); inputs y=173; save y=518 (326×48) |
| Food form (`4:383`, `13:20`) | inputs y=127, 167, 207; nutrients y=255..535, pitch 40 (8 rows); save y=600 (326×48) |

## Icons and assets

Existing vector drawables in `app/src/main/res/drawable/` (no new assets in this migration):

| Asset | Size | Geometry verified from frames |
| --- | --- | --- |
| `ic_eye.xml` | 24 dp | view graphic 22×15 at (1,4.5) inside the 24 dp viewport; meal action bar view action |
| `ic_edit.xml` | 24 dp | edit graphic 18×18 at (3,3); edit pencil |
| `ic_delete.xml` | 24 dp | delete graphic 14×18 at (5,3); delete action |
| `ic_star_filled.xml` | 18×17 dp | `StarYellow #FFCC00` fill with 2 px black stroke; pinned star |
| `ic_star_outline.xml` | 18×17 dp | transparent fill with 2 px black stroke; unpinned star |

- Figma vector icons are 24 dp; the star in frames is 18×18 with a black stroke (placed at (300,7) in the nutrient row).
- Font asset: `app/src/main/res/font/source_serif_4.ttf`, licence `docs/licenses/source-serif-4-OFL.txt` (`OFL-1.1`).
- Icon geometry was verified from the frames: view 22×15, edit 18×18, delete 14×18, all inside a 24 dp box. The repo's star drawables are 18×17 dp viewports; the frame draws the star as an 18×18 box.
