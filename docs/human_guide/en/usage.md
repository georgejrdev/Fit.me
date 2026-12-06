# Usage

## Current state

The app covers the 12 MVP frames: Home, nutrient detail, Goals, meal add/edit/view, the food picker with inline quantity, and food create/edit. The interface follows the Figma file literally — Source Serif 4, black/white/grey, square meal cards and a 64 dp bottom bar with Home and Metas. There is no top bar.

## What works today

- **Home** — kcal ring, two pinned nutrient counters, "clique aqui para ver tudo", the new-meal button and one card per meal grouped by breakfast, lunch, dinner and other. Each card shows the meal description, its kcal and view/edit/delete actions.
- **Nutrients** — all eight nutrients with consumed/goal text and a colour strip; the strip turns red when the goal is exceeded. The star pins a nutrient to the Home counters (at most two). Pinning a third shows the black banner "Só é possível marcar dois nutrientes para serem exibidos nos widgets".
- **Goals** — eight numeric fields. Comma or dot is accepted, a blank field is saved as 0, and saving replaces today's goals. A nutrient with no goal reads "sem meta".
- **Meals** — add, edit, view and delete. The type selector expands inline and pushes the form down. The picker searches the catalog, opens one food at a time with an inline quantity, and adds it to the meal. Meal totals update as items change.
- **Food catalog** — create and edit from the picker: name, brand, reference quantity and unit, and the eight nutrients. A duplicate name warns but can still be saved. Editing exposes "arquivar alimento"; archiving keeps the food out of the picker while past meals keep their snapshot.
- **Offline** — everything is stored on the device; the app declares no `INTERNET` permission.

## Navigation

- The bottom bar switches between Home and Metas on every screen.
- "clique aqui para ver tudo" opens the nutrient detail.
- A meal card opens view, edit or delete from its three icons.
- `voltar` and the system back button leave a form; a dirty form asks "Descartar alterações?".
- Known limitation: tapping a bottom-bar tab while a form is dirty discards the draft without asking. Leave the form with `voltar` or back to get the confirmation.

## Not available yet

- Home-screen widgets.
- History, charts and data export.
- Cloud sync or accounts (by design; the app is offline only).

## Data

Meals, foods and goals are stored locally in Room. Uninstalling the app or clearing its data deletes them. There is no backup in this version.
