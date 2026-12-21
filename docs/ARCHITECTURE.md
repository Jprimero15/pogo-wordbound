# Architecture

## Runtime ownership

PogoWordboundGame loads the offline dictionary once, owns the versioned GameProgress checkpoint, creates battle engines, and performs screen transitions on the LibGDX application thread.

## Domain layer

BattleEngine is renderer-independent and owns:
- 5 × 7 board generation, including an embedded valid seed word.
- Tap-ordered, non-adjacent letter selection and duplicate-word rules.
- Word damage and combo progression.
- Enemy turns, heavy strikes, boss encounters, rewards, level-ups, mana, spell casting, and healing tonics.
- Terminal defeat state and deterministic restart behavior.

The engine accepts an injected kotlin.random.Random instance so combat and board behavior can be tested deterministically.

## Persistence

GameProgress uses local LibGDX Preferences with schema version 2. In addition to score and wave, it persists the exact board, enemy health, used words, HP, mana, tonics, combo, level, and XP. The migration step upgrades older prototype saves with safe defaults.

## Presentation

MainMenuScreen and BattleScreen use a portrait ExtendViewport with a centered 480 × 854 composition, so the game fills different device resolutions without distorting the artwork. Scene2D controls live in an offset root group, and all HUD text is measured and scaled to its available width. The shared UI skin uses 4x supersampled, nine-sliced button and tile textures so rounded corners and bevels remain consistent across control sizes. Typography uses density-aware Roboto Condensed glyph atlases generated from the bundled open font. CharacterRenderer owns the original layered vector characters. Selected letters jump from their board positions into miniature parchment slots in the word tray. Tile actor labels and styles are only changed when their underlying state changes, avoiding redundant Scene2D invalidation in the render loop. Button labels are measured and uniformly scaled to their inner width; text is never stretched horizontally. Board input is hit-tested against the fixed 5 × 7 grid before Scene2D dispatch so even visually blank selected tiles remain reliable undo targets. Battle characters use opposing mirrored side-profile vector poses to create a face-to-face duel composition.

Each screen owns and disposes its Stage, SpriteBatch, ShapeRenderer, fonts, and UI theme. The dictionary is never loaded from the render loop.

## CI

Android CI runs core unit tests, Android lint, debug APK assembly, native ABI verification, and the APK launch-contract checks. It is emulator-free.
