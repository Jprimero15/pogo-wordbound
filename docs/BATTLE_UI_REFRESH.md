# Battle board and HUD refresh

## Accepted layout

- Orientation: Android portrait.
- Virtual composition: 480 × 854.
- Board: 4 columns × 5 rows, 20 tiles, row-major engine indexing.
- Tile cells: 64 × 64 logical units with six-unit gutters.
- Word tray: up to 15 square 22 × 22 slots on a separate inset plank.
- Board frame: 380 × 430 logical units, dark timber surface with NinePatch gilded trim.

## Visual treatment

- Keep the existing locally bundled CC0 Kenney depth-gradient square tiles. Gold is idle; blue is selected.
- Retain the timber tile rim and soft offset tile shadows for a layered 2.5D surface.
- Use a dark wood nameplate behind each combatant label so text no longer competes with the watercolor forest.
- Increase HUD type sizes and use fitted, uniformly scaled Roboto Condensed glyphs. Do not stretch type horizontally.
- Use brighter green success, red invalid/error, and warm-gold prompt states on the dark status plank.
- Preserve the portrait watercolor background, Pixor 2.5D character sheets, animated foliage, contact shadows, slash/impact sprites, and existing footer button artwork.

## Asset provenance and offline rule

The refreshed layout reuses the project's locally vendored CC0 Kenney, OpenGameArt and Pixor assets. Sources and license notices remain beside the bundled files under assets/images. No asset is fetched at runtime. The build-time Wolf vendor script remains responsible for ensuring the dedicated Wolf sprite is present before packaging.

## Save migration

Save schema version 5 changes the board from the 7-column × 5-row (35-letter) checkpoint format back to 4 × 5 (20 letters). Wave, score, gold, HP, enemy HP, used-word history, level and XP remain available. A board string with the old size is discarded and regenerated when Continue constructs the engine; incompatible board data is never partially truncated.
