# Architecture

## Runtime ownership

PogoWordboundGame loads the offline dictionary once, owns the versioned GameProgress checkpoint, creates battle engines, and performs screen transitions on the LibGDX application thread.

## Domain layer

BattleEngine is renderer-independent and owns:
- 4 × 5 board generation (20 row-major cells), including an embedded valid seed word and consumed-cell-only random refills.
- Tap-ordered, non-adjacent letter selection and duplicate-word rules.
- Equal base value per letter, word-length damage, and combo progression.
- Enemy turns, heavy strikes, boss encounters, rewards, and level-ups.
- Terminal defeat state and deterministic restart behavior.

The engine accepts an injected kotlin.random.Random instance so combat and board behavior can be tested deterministically.

## Persistence

GameProgress uses local LibGDX Preferences with schema version 5. In addition to score and wave, it persists the exact 4 × 5 board, enemy health, used words, HP, combo, level, and XP. Migration preserves progression from earlier versions, removes obsolete tactical-resource values, and regenerates the incompatible 7 × 5 board saved by version 4.

## Presentation

MainMenuScreen and BattleScreen use a portrait ExtendViewport with a centered 480 × 854 composition. The forest backdrop computes a cover crop for the actual extended viewport width and height, so both wide and tall device ratios remain filled without stretching artwork or exposing clear-colour bands. Scene2D controls live in an offset root group, and HUD text is measured and scaled to its available width. The shared UI skin uses locally vendored CC0 Kenney and OpenGameArt assets: larger square beveled gold/blue tiles in a 4 × 5 board, dark-wood panel surfaces, a gold ornamental frame, sword/shield HUD icons, raised action controls, and three-piece hero/enemy health bars. The menu and battle environments use a CC0 portrait watercolor forest/ruins plate, Kenney Retina foreground foliage, and locally bundled Pixor three-quarter creature sheets. Pogo's locally bundled Pixor directional sheet drives tested idle, attack, hit and run presentation states. The opening Shadow Wolf reuses the bundled quadruped sheet with a dark-purple tint and red eye glows, plus breathing, lunge and recoil motion; later encounters keep the existing Pixor creature rotation. A dark wood texture and gilded border frame the 4×5 board; Kenney sword, shield and refresh glyphs are wired into combat UI controls. Static screen framing, character art, table surfaces, tiles and controls are texture-backed; neither main screen uses ShapeRenderer. Typography uses density-aware Roboto Condensed glyph atlases generated from the bundled open font. Selected letters animate from their original board cells into miniature textured word-tray slots. Shared BoardTileLayout, BattleSceneLayout and MenuSceneLayout contracts own grid, panel and control geometry and are regression-tested without a GL context. The board uses 64-unit square cells with six-unit gutters; the separate 15-slot word tray remains fully inside the framed well. Battle action controls use explicit Group bounds rather than a spanning Table cell, and character sprites use proportion-preserving breathing, layered contact shadows and hit/lunge feedback. Taps on either the original selected cell or its word-tray slot undo that pick and later picks consistently. Tile actor labels and styles are only changed when their underlying state changes, avoiding redundant Scene2D invalidation in the render loop. Button labels are measured and uniformly scaled to their inner width; text is never stretched horizontally. Board input is hit-tested against the fixed 4 × 5 grid before Scene2D dispatch so even visually blank selected tiles remain reliable undo targets.

Each screen owns and disposes its Stage, SpriteBatch, fonts, and UI theme. PixorGameArt is shared by the game and disposed once on application shutdown. The dictionary is never loaded from the render loop.

## CI

Android CI runs core unit tests, Android lint, debug APK assembly, native ABI verification, and the APK launch-contract checks. It is emulator-free.
