# Architecture

## Runtime ownership

`PogoWordboundGame` loads the offline dictionary and `AssetManager` textures directly on startup in `create()` and opens `MainMenuScreen` immediately (with no separate loading screen flash). It owns and shares these resources for the lifetime of the app:
- `WordDictionary` (loaded once from `assets/data/dictionary/scowl-us-60.txt`).
- `GameProgress` (LibGDX `Preferences` wrapper for `"pogo-wordbound-save-v1"`).
- `GameAudioSfx` (six locally bundled CC0 OGG cues with persisted mute and haptics preferences; vibration is permission-declared and guarded so unavailable device haptics fail closed).
- `SharedGameFonts` (regular + bold supersampled Roboto Condensed atlases).
- `GameUiTheme` (illustrated UI textures, proportionally scaled `NinePatch` drawables, Pixmap-generated neutral gray idle `ATTACK` pill, and Scene2D button styles).
- `PixorGameArt` (ruins backdrop, hero/enemy sprites, HUD portraits, combat VFX, reusing `GameUiTheme.characterShadowRegion`).
- One shared `SpriteBatch` and `AssetManager`, plus `GamePerformanceMetrics`.

Each screen owns and disposes only its own `Stage` and input multiplexer.

## Domain layer

`BattleEngine` is renderer-independent and owns:
- 4 × 5 board generation (20 row-major cells with 64-unit square presentation tiles), including an embedded valid seed word and consumed-cell-only random refills.
- Tap-ordered, non-adjacent letter selection and duplicate-word rules.
- Word-validity caching, equal base value per letter, word-length damage, and combo progression (capped at 8).
- Enemy turns, heavy-strike warnings (`enemyTurnsForSave`), wave/chapter scaling (`WAVES_PER_CHAPTER = 5`), fifth-wave bosses, rewards, `checkpointWave`, and level-ups (`MAX_LEVEL = 100`, `MAX_WAVE = 500`).
- Terminal defeat state and deterministic restart behavior.

The engine accepts an injected `kotlin.random.Random` instance so combat and board behavior can be tested deterministically.

## Persistence

`GameProgress` uses local LibGDX `Preferences` with schema version 6. It persists score, wave, gold, hero HP, enemy HP, words played, used words, exact 4 × 5 board, level, XP, combo, enemy heavy-strike turn counter (`continueEnemyTurns`), and best wave/score. Both `continueWave` and `continueLevel` are clamped to `BattleEngine.MAX_WAVE` and `BattleEngine.MAX_LEVEL`. Legacy migration preserves progression from earlier versions, removes obsolete spell/tonic keys, and discards incompatible 7 × 5 (35-letter) boards saved by version 4 so they regenerate cleanly on Continue.

## Presentation

`MainMenuScreen` and `BattleScreen` use a portrait `ExtendViewport` with a centered 480 × 854 virtual composition positioned via `SafeAreaComposition`. `PixorGameArt` recalculates the backdrop cover crop (`ForestBackdropLayout.centerCrop`) for the extended viewport dimensions so tall and wide screens stay filled without stretching or clear-color bands.

On `BattleScreen`:
- `drawWorld`, `drawArtPanels`, `drawHud`, and `drawFloatingDamage` share a single `SpriteBatch.begin()`/`end()` pass per frame before `stage.draw()` and `tileFlightAnimator.draw()`.
- `topHudLift()` (`72%` of `ExtendViewport` vertical bleed) lifts the top HUD cluster (nameplates, health bars, portraits, chapter badge, and wave/score pill) toward the real top edge on tall phones.
- `BattleInputController` hit-tests board touches directly against `BoardTileLayout` before Scene2D dispatch, showing the pressed sprite while held and committing selection on release inside the same tile.
- Word-tray taps undo that pick and every later pick via `WordTrayLayout.hitTest`; selected board cells show clean glowing tiles (no oversized order numbers overlaid on the board).
- `BattleHudRenderer`, `BattleOverlayRenderer`, and `TileFlightAnimator` handle HUD text/status, dimmed modal overlays (`VICTORY`, `DEFEAT`, `PAUSE` with smooth alpha fades), and selection/return/refill flights.
- `ATTACK` renders neutral gray while idle (with dimmed crossed swords) and emerald green with a ready glow when a valid word is formed.
- Combat timers (`attackElapsed`, `heroHitDelay`, `heroHitElapsed`, `screenShake`) stagger Pogo's lunge and the enemy's counterattack, and reset cleanly when pressing `CONTINUE` after a victory.

On `MainMenuScreen`:
- Pogo stands grounded above the scaled chapter-style title banner (`MenuSceneLayout.TITLE_PANEL_HEIGHT = 116f`) with centered `POGO`, `WORDBOUND`, and subtitle text.
- Fixed-width `NinePatch` buttons (`BEGIN ADVENTURE` / `CONTINUE JOURNEY`) stay crisp and un-stretched; `NO SAVED JOURNEY` disables `touchable`.
- All three info/hint lines sit cleanly inside `STATS_PANEL`.
- Tapping `BEGIN ADVENTURE` when a save exists dims the screen, hides the menu buttons, and shows the `START A NEW JOURNEY?` confirmation modal (dismissed on `CANCEL` or Android Back).

Typography uses `SharedGameFonts` (Roboto Condensed variable TTF rasterized at 4× display density with linear filtering and uniform scaling). `GameFonts.drawMidlineCentered` compensates for LibGDX's top-aligned Y anchor using libGDX 1.14's `GlyphLayout.setText` color overload. Static screen framing and controls are texture-backed; neither screen uses `ShapeRenderer`.

Shared geometry objects (`BattleSceneLayout`, `BoardTileLayout`, `WordTrayLayout`, `MenuSceneLayout`, `SafeAreaComposition`, `Scene2dFontScale`, `ForestBackdropLayout`) are all regression-tested without a GL context.

## CI

Android CI (`.github/workflows/android-ci.yml`) runs `scripts/verify-game-art-assets.py`, `:core:testDebugUnitTest`, `:android:lintDebug`, `:android:assembleDebug`, release APK/AAB builds, libGDX native ABI checks, stable debug keystore verification, APK launch-contract smoke tests (including the merged `android.permission.VIBRATE` declaration), and artifact upload. It is emulator-free.
