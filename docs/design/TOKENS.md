# Design tokens

Extracted from Figma file [`9TBBQ2lWnEekdEn5FJJkrJ`](https://www.figma.com/design/9TBBQ2lWnEekdEn5FJJkrJ/Fit.me) on 2026-12-05. Code lives in `app/src/main/java/dev/georgejr/fitme/ui/theme/` (`Color.kt`, `Type.kt`, `Theme.kt`).

## Typography

Family: **Source Serif 4** (variable font, `wght` axis), bundled at `app/src/main/res/font/source_serif_4.ttf`. Licence: SIL Open Font License 1.1, `docs/licenses/source-serif-4-OFL.txt`.

Every style uses `letter-spacing: 0.08em`.

| Style | Size | Weight | Used for |
| --- | --- | --- | --- |
| `title16` | 16 px | Regular 400 | screen and section titles (`metas`, `Café da manhã`, `Nutrientes da refeição`) |
| `button16` | 16 px | Light 300 | buttons, meal type, meal-view description |
| `description14` | 14 px | Light 300 | meal card description, form help |
| `label12` | 12 px | Regular 400 | form labels and values, nutrient rows, `Calorias: …`, counters |
| `counter12` | 12 px | Light 300 | day counter values |
| `caption10` | 10 px | ExtraLight 200 | `voltar`, field placeholders, error text, `clique aqui para ver tudo` |

Material `Typography` slots map onto these six styles so dialogs and text fields stay in the family; the custom UI uses `FitMeType` directly.

## Colour

| Token | Hex | Use |
| --- | --- | --- |
| `Ink` | `#000000` | text, 1 px borders, ring, black banner |
| `Paper` | `#FFFFFF` | page and fields |
| `Panel` | `#EBEBEB` | selected picker card, meal action bar |
| `TopBar` | `#D9D9D9` | chrome / navbar strip, compact form actions |
| `NavCurrent` | `#404040` | current bottom-bar square |
| `NavIdle` | `#787878` | idle bottom-bar square |
| `ErrorRed` | `#FF0000` | validation text, over-goal bar, banner text |
| `StarYellow` | `#FFCC00` | pinned star fill (black stroke from the vector) |

Nutrient strip colours, in canonical order:

| Nutrient | Hex |
| --- | --- |
| Calories | `#90D9E2` |
| Protein | `#CBE290` |
| Carbohydrates | `#E29090` |
| Total fat | `#90E2B2` |
| Saturated fat | `#90BDE2` |
| Polyunsaturated fat | `#909FE2` |
| Monounsaturated fat | `#CF90E2` |
| Sodium | `#E2909B` |

An exceeded nutrient uses `ErrorRed` instead of its strip colour (AC-7; see DESIGN.md D-19 for the carb-colour conflict).

## Shape and elevation

| Token | Value | Use |
| --- | --- | --- |
| field / row radius | 7 dp | all 32 dp form rows, nutrient rows, banner |
| card radius | 14 dp | meal type button, picker card |
| pill radius | 100 dp | (reserved) |
| elevation | none | every surface is flat |

Meal cards are square-cornered (0 dp) as drawn.

## Spacing and geometry

Page: 390 dp wide; content padding 32 dp horizontal. Frame coordinates include a 32 dp top bar, which the app replaces with the 24 dp status bar, so BackHeader screens sit about 8 dp higher than the frame's absolute `y`; Goals and Home align to the frame's absolute `y`.

| Element | Size |
| --- | --- |
| bottom bar | 64 dp; squares 32×32 at x=16 and x=64; 48 dp touch |
| Home ring | 128 dp, two concentric black strokes, no progress arc |
| Home counters | 64 dp |
| new-meal button | 48 dp |
| meal card | 326×164 = 117 description + 48 action bar |
| short divider | 248 dp |
| nutrient row | 48 dp = 32 label + 16 strip |
| star | 18 dp inside 48 dp |
| form row | 32 dp; 191 label + 4 + 64 value + 4 + 63 unit |
| reference row | 239 + 83 unit |
| meal type / add food | 48 dp |
| picker card | 286 wide + 8 gap + 32 radio |
| compact actions | 32 dp |

## Icons

Exported from the file as vector drawables: `ic_eye.xml`, `ic_edit.xml`, `ic_delete.xml`, `ic_star_filled.xml`, `ic_star_outline.xml`. Action icons live in 48 dp boxes.
