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

MainMenuScreen and BattleScreen use a portrait FitViewport, Scene2D controls, and a small shared generated texture theme. CharacterRenderer owns the original code-rendered character shapes. Tile actor labels and styles are only changed when their underlying state changes, avoiding redundant Scene2D invalidation in the render loop.

Each screen owns and disposes its Stage, SpriteBatch, ShapeRenderer, fonts, and UI theme. The dictionary is never loaded from the render loop.

## CI

Android CI runs core unit tests, Android lint, debug APK assembly, and native ABI verification. It deliberately does not start an emulator; device-level verification is separate from the required build pipeline.
