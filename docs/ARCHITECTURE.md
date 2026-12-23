# Architecture

## Runtime ownership

`PogoWordboundGame` initializes shared resources once on the LibGDX application thread, performs queued screen transitions, and disposes them on application shutdown:
- `WordDictionary` (loaded once from `assets/data/dictionary/scowl-us-60.txt`; never reloaded on screen transitions or render frames).
- `GameProgress` (LibGDX `Preferences` wrapper for `"pogo-wordbound-save-v1"`).
- `GameAudioSfx` (six locally bundled CC0 OGG cues).
- `SharedGameFonts` (regular + bold supersampled Roboto Condensed atlases).
- `GameUiTheme` (25 illustrated UI textures, NinePatches, and Scene2D button styles, shared across `MainMenuScreen` and `BattleScreen`).
- `PixorGameArt` (ruins backdrop, hero/enemy sprites, HUD portraits, combat VFX, reusing `GameUiTheme.characterShadowRegion` so `round_brown_dark.png` is loaded only once).

Each screen owns and disposes only its own `Stage`, `SpriteBatch`, and input multiplexer.

## Domain layer

`BattleEngine` is renderer-independent and owns:
- 4 × 5 board generation (20 row-major cells), including an embedded valid seed word and consumed-cell-only random refills.
- Tap-ordered, non-adjacent letter selection and duplicate-word rules.
- Equal base value per letter, word-length damage, and combo progression (capped at 8).
- Enemy turns, heavy strikes, wave/chapter scaling (`WAVES_PER_CHAPTER = 5`), fifth-wave bosses, rewards, and level-ups (`MAX_LEVEL = 100`, `MAX_WAVE = 500`).
- Terminal defeat state and deterministic restart behavior.

The engine accepts an injected `kotlin.random.Random` instance so combat and board behavior can be tested deterministically.

## Persistence

`GameProgress` uses local LibGDX `Preferences` with schema version 5. It persists score, wave, gold, hero HP, enemy HP, words played, used words, exact 4 × 5 board, level, XP, combo, and best wave/score. Both `continueWave` and `continueLevel` are clamped to `BattleEngine.MAX_WAVE` and `BattleEngine.MAX_LEVEL`. Legacy migration preserves progression from earlier versions, removes obsolete spell/tonic keys, and discards incompatible 7 × 5 (35-letter) boards saved by version 4 so they regenerate cleanly on Continue.

## Presentation

`MainMenuScreen` and `BattleScreen` use a portrait `ExtendViewport` with a centered 480 × 854 virtual composition. `PixorGameArt` recalculates the backdrop cover crop (`ForestBackdropLayout.centerCrop`) for the extended viewport dimensions so tall and wide screens stay filled without stretching or clear-color bands.

On `BattleScreen`:
- `drawWorld`, `drawArtPanels`, and `drawHud` share a single `SpriteBatch.begin()`/`end()` pass per frame before `stage.draw()` and `drawSelectionFlights()`.
- `topHudLift()` (`72%` of `ExtendViewport` vertical bleed) lifts the top HUD cluster (nameplates, health bars, portraits, chapter badge, and wave/score pill) toward the real top edge on tall phones.
- Board touches are hit-tested directly against `BoardTileLayout` before Scene2D dispatch; `pressedTileIndex`/`pressedPointer` drive `tileIvoryPressed` while held and commit selection on release inside the same tile.
- Word-tray taps undo that pick and every later pick via `WordTrayLayout.hitTest`.
- Combat timers (`attackElapsed`, `heroHitDelay`, `heroHitElapsed`, `screenShake`) stagger Pogo's lunge and the enemy's counterattack, and reset cleanly when pressing `CONTINUE` after a victory.
- `CLEAR` and `ATTACK` suppress the generic `uiClick()` sound so only their specific action/error SFX plays.

On `MainMenuScreen`:
- Pogo stands grounded above an expanded title banner (`MenuSceneLayout.TITLE_PANEL_HEIGHT = 116f`) with balanced spacing between `POGO`, `WORDBOUND`, and the subtitle.
- The continue button disables `touchable` when no saved journey exists.

Typography uses `SharedGameFonts` (Roboto Condensed variable TTF rasterized at 4× display density with linear filtering and uniform scaling). `GameFonts.pixelScale` guards against zero graphic dimensions, and `drawMidlineCentered` uses libGDX 1.14's `GlyphLayout.setText(font, text, color, ...)` overload. Static screen framing and controls are texture-backed; neither screen uses `ShapeRenderer`.

Shared geometry objects (`BattleSceneLayout`, `BoardTileLayout`, `WordTrayLayout`, `MenuSceneLayout`, `Scene2dFontScale`, `ForestBackdropLayout`) are all regression-tested without a GL context.

## CI

Android CI (`.github/workflows/android-ci.yml`) runs `scripts/verify-game-art-assets.py`, `:core:testDebugUnitTest`, `:android:lintDebug`, `:android:assembleDebug`, libGDX native ABI checks, stable debug keystore verification, APK launch-contract smoke tests, and APK artifact upload. It is emulator-free.
