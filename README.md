# Pogo: Wordbound

A portrait, offline-first word-powered fantasy RPG for Android, built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Game loop

Pogo explores a sequence of forest-ruins encounters. Each encounter is a 4-column × 5-row (4 × 5) letter board with 20 tiles and a creature duel. Tap any letters in any order to build an English word. Valid words deal damage based on length and build a combo; the creature retaliates after a surviving hit. After a word is used, only the tiles that formed it receive new random letters—the rest of the puzzle stays put. Defeating an enemy grants gold and experience, restores some health, and advances the adventure. Every fifth encounter is a boss.

Every newly generated board embeds a dictionary-approved playable seed word. This prevents a randomized board from becoming unwinnable simply because its letters contain no valid word.

## Features

- Offline SCOWL/ESDB US English word library; no network access is required.
- Free-order letter selection with numbered pick order, tap-to-remove (on either the selected board cell or its word-tray slot), live dictionary validation, and duplicate prevention per encounter.
- Equal base value for every letter; word-length damage and combo scaling, enemy counterattacks, bosses, XP, levels, gold, and encounter scaling.
- Save schema version 6 persists the exact 4 × 5 board, enemy health, used words, HP, level, XP, combo, and the enemy heavy-strike turn cycle. A victory checkpoint resumes at the next wave without paying the reward twice. Older saves migrate cleanly, remove obsolete resource keys, and regenerate incompatible 7 × 5 boards.
- Adaptive full-screen portrait composition based on a 480 × 854 virtual stage and `ExtendViewport`: the illustrated ruins backdrop recalculates its cover crop for extended viewport axes with no clear-color bands or stretching.
- Top HUD layout anchored higher on both 16:9 and tall phones (`topHudLift` scales with `ExtendViewport` vertical bleed), placing hero/enemy nameplates, portraits, HP bars, chapter badge, and wave/score pill prominently at the top of the screen.
- Illustrated ruins visual theme: bundled backdrop, Pogo hero sprite, distinct enemy sprites and portraits (`shadow-wolf`, `mossback`, `duskwing`, `thornroot`), gilded ornate 4 × 5 board frame, large carved timber-and-gold tiles, emerald `ATTACK` button with ready glow, beveled blue controls, glossy HP bars, and a balanced main menu layout.
- Five 2D letter-tile states in one compact sprite atlas: normal, pressed, numbered selected, valid-word green, and brief invalid-word red feedback.
- Responsive combat presentation: independent hero lunge / enemy recoil / enemy counterattack timelines, uniform-scale idle breathing, ground-contact shadows, golden boss aura, Kenney CC0 slash/spark combat VFX, and modal victory/defeat cards.
- Local CC0 audio cues for tile selection/undo, UI clicks, invalid words, attacks, victories, and defeats. Sound mute and optional light haptics are persisted from the pause menu.
- Victory/defeat presentations sequence the attack, counterattack where applicable, character fade, and modal. Pause provides Resume, Sound, Haptics, and Main Menu. Android Back pauses combat and exits from the menu.
- AssetManager loads bundled textures asynchronously with mipmap filtering. The offline dictionary is parsed on a worker thread while the loading screen reports progress.
- A single game-owned SpriteBatch is shared by both main screens and their Scene2D stages. `BattleScreen` delegates input, tile flights, HUD text and modal overlays to dedicated classes.
- Runtime performance instrumentation reports rolling frame-time percentiles and draw-call counts; startup time is logged after the dictionary and art become ready.
- Offline-first art pipeline: every runtime asset is bundled under `assets/`; the game never downloads art at runtime, and unused legacy 2.5D/forest/UI packs have been removed.

## Technology

| Component | Version |
|---|---|
| Kotlin | 2.2.10 |
| LibGDX | 1.14.2 |
| Android Gradle Plugin | 9.4.1 |
| Gradle | 9.9.4 |
| JDK | 17 |
| Compile / Target SDK | 36 |
| Minimum SDK | 24 |

## Debug APK updates

The debug variant uses package name `com.pogo.wordbound.debug`, version code 2, and is signed with the repository-pinned **debug-only** key in `config/pogo-wordbound-debug.keystore`. Future CI debug APKs share this signing identity so Android can install them with `adb install -r` over earlier builds signed with the same key. Release builds never fall back to the debug key.

Release signing uses `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` environment variables (optionally `RELEASE_STORE_TYPE`). CI accepts a PKCS#12 keystore through the `RELEASE_KEYSTORE_BASE64` secret plus the password and alias secrets. Without a complete release signing set, CI still builds unsigned minified release APK/AAB artifacts for verification.

## Build & verification

```bash
python3 scripts/verify-game-art-assets.py
./gradlew --no-daemon :core:testDebugUnitTest :android:lintDebug :android:assembleDebug :android:assembleRelease :android:bundleRelease
```

Debug APK: `android/build/outputs/apk/debug/android-debug.apk`.

Android CI runs `verify-game-art-assets.py`, unit tests, lint, a debug APK, minified release APK and AAB builds, native ABI checks (`arm64-v8a`, `armeabi-v7a`, `x86_64`), debug signing identity verification, APK smoke tests, and artifact upload without booting an emulator. Version code and name are read from `gradle.properties`.

## Architecture

- **`core`**: dictionary, deterministic battle domain model (`BattleEngine`), progression persistence (`GameProgress`), AssetManager loading, shared fonts/theme/art, layout contracts, and Scene2D screens. Battle presentation is split across `BattleInputController`, `TileFlightAnimator`, `BattleHudRenderer`, and `BattleOverlayRenderer`.
- **`android`**: Android launcher, portrait manifest, lifecycle, and native packaging.
- **`assets/data/dictionary`**: offline SCOWL/ESDB wordlist and license.
- **`assets/images/illustrated`**: ruins backdrop, character sprites, portraits, ornate board frame, five-state tile atlas, and UI textures.
- **`assets/images/ui`**: `round_brown_dark.png` shadow texture and license.
- **`assets/images/effects`**: Kenney CC0 slash/star combat VFX sprites.
- **`assets/audio/sfx`**: Kenney CC0 OGG sound cues.
- **CI (`.github/workflows/android-ci.yml`)**: asset invariants, unit tests, lint, debug assembly, native ABI checks, signing identity, launch-contract smoke test, and APK upload.

## Word library

The bundled SCOWL/ESDB size-60 wordlist is pinned to release `rel-2026.02.25`. The game uses lowercase alphabetic entries between 3 and 15 letters. The upstream license is included at `assets/data/dictionary/SCOWL-LICENSE.txt`.

## UI and typography

`BoardTileLayout`, `BattleSceneLayout`, `WordTrayLayout`, and `MenuSceneLayout` own all portrait composition geometry and are regression-tested without a GL context. The 4 × 5 board uses 72 × 72 logical tile cells with 6-unit horizontal and 4-unit vertical gutters; the 15-slot word tray uses 22 × 22 cells. Board touches are hit-tested against `BoardTileLayout` before Scene2D dispatch, showing the pressed sprite on press and committing selection on release inside the same tile. Selected letters show their tap order; valid words turn green and rejected words briefly flash red. The five 192 × 192 regions are sliced from `tile-states.png` (960 × 192).

Text uses the bundled Roboto Condensed variable TTF via `gdx-freetype`, rasterized at 4× display density with linear filtering and uniform scaling (never horizontally stretched). NinePatch drawables preserve corners for health bars and ornate modal panels. The font is distributed under the SIL Open Font License 1.1 (`assets/fonts/RobotoCondensed-OFL.txt`).

## Vendored assets and licenses

- **Illustrated ruins art & UI:** locally bundled under `assets/images/illustrated/` (see `assets/images/illustrated/README.txt`).
- **Ground & tile shadow:** `assets/images/ui/round_brown_dark.png` with license `assets/images/ui/KENNEY-UI-PACK-ADVENTURE-LICENSE.txt`.
- **Kenney Particle Pack:** CC0 `slash-01.png` and `star-01.png` under `assets/images/effects/`.
- **Kenney audio:** CC0 Interface Sounds and Impact Sounds OGG clips under `assets/audio/sfx/`.

`scripts/verify-game-art-assets.py` checks JPEG/PNG integrity and CRCs, the 960 × 192 five-state tile atlas, every texture referenced by `GameUiTheme.kt` and its AssetManager catalog, character/art catalog wiring, VFX, OGG headers, 4 × 5 and tray invariants, and obsolete spell/tonic guards with no network access.

## Original creative direction

Pogo and Wordbound use an original red-panda adventurer, woodland/ruins creatures, and fantasy setting. Classic word-combat games are a mechanical inspiration only, not an asset, character, story, or brand reference.
