# Battle board and HUD layout

## Current layout (480 × 854 portrait base frame)

- Orientation: Android portrait (`ExtendViewport`, 480 × 854 logical world).
- Board: 4 columns × 5 rows, 20 tiles, row-major engine indexing (`BoardTileLayout`).
- Tile cells: 64 × 64 logical units with 6-unit gutters (`BOARD_X = 103`, `BOARD_Y = 160`).
- Ornate board frame: 344 × 376 logical units (`BOARD_PANEL_X = 68`, `BOARD_PANEL_Y = 144`).
- Word tray: up to 15 square 20 × 20 slots with 2-unit gaps (`WordTrayLayout.CENTER_Y = 548`) inside a 388 × 48 wooden bar.
- Top HUD cluster (`BattleSceneLayout`), additionally raised by `topHudLift()` (`72%` of `ExtendViewport` vertical bleed) on tall displays:
  - Center chapter badge: `120 × 50` at `y = 800`.
  - Wave / score pill: `96 × 44` at `y = 756`.
  - Hero / enemy portraits: `66 × 66` at `y = 782`.
  - Hero / enemy nameplates: `112 × 34` at `y = 812`.
  - Hero / enemy HP bars: `112 × 24` at `y = 786`.
- Pause button: circular `48 × 48` on the left margin (`x = 11`, `y = 456`).
- Status strip: `396 × 44` at `y = 94` below the board, with golden glow streak when a valid word is ready.
- Action bar (`y = 12`, `height = 78`): `CLEAR` button (`86 × 62`), emerald `ATTACK` button (`264 × 74`) with ready glow, and `WORDS` counter badge (`86 × 62`).

## Visual treatment

- Illustrated ruins backdrop (`backdrop-ruins.jpg`) with subtle per-chapter atmospheric tinting.
- Ivory wooden tiles (`tile-ivory.png`), depressed pressed state (`tile-ivory-pressed.png`), and gold selected state (`tile-gold-selected.png`) with soft offset shadows (`round_brown_dark.png`).
- High-contrast white/gold fitted Roboto Condensed typography with subtle drop shadows and no horizontal stretching.
- NinePatch health bar tracks/fills and ornate modal panel.
- Distinct illustrated character sprites and HUD portraits for Pogo and all four enemy archetypes (`shadow-wolf`, `mossback`, `duskwing`, `thornroot`).
- Kenney CC0 slash/star combat VFX and six OGG sound cues.

## Offline asset rule

All runtime art, fonts, audio, and dictionary data are vendored under `assets/`. No asset is fetched at runtime, and legacy unused `forest/`, `2.5d/`, and old `ui/` image packs have been removed. `scripts/verify-game-art-assets.py` verifies every active asset and invariant without network access.

## Save migration

Save schema version 5 uses the 4 × 5 (20-letter) board format. Wave, score, gold, HP, enemy HP, used-word history, level, and XP carry over from earlier versions. Any saved board string with an incompatible length or invalid characters is discarded and regenerated on Continue, and persisted wave/level values are clamped to `BattleEngine.MAX_WAVE` / `BattleEngine.MAX_LEVEL`.
