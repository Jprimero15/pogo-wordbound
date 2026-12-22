# Pogo: Wordbound

A portrait, offline-first word-powered fantasy RPG for Android, built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Game loop

Pogo explores a sequence of forest-fantasy encounters. Each encounter is a 4-column × 5-row (4 × 5) letter board with 20 tiles and a creature duel. Tap any letters in any order to build an English word. Valid words deal damage based on length and build a combo; the creature retaliates after a surviving hit. After a word is used, only the tiles that formed it receive new random letters—the rest of the puzzle stays put. Defeating an enemy grants gold and experience, restores some health, and advances the adventure. Every fifth encounter is a boss.

Every newly generated board embeds a dictionary-approved playable seed word. This prevents a randomized board from becoming unwinnable simply because its letters contain no valid word.

## Features

- Offline SCOWL/ESDB US English word library; no network access is required.
- Free-order letter selection, tap-to-remove, live word validation, and duplicate prevention per encounter.
- Equal base value for every letter; word-length damage and combo scaling, enemy counterattacks, bosses, XP, levels, gold, and encounter scaling.
- Continue restores the exact 4 × 5 board, enemy health, used words, health, level, combo, and encounter checkpoint. Existing 7 × 5 checkpoints preserve run progression and safely regenerate their incompatible board.
- Save schema version 5 migrates older checkpoints, removes obsolete tactical-resource values, and regenerates old 7 × 5 boards while retaining run progression.
- Adaptive, full-screen portrait composition based on a 480 × 854 virtual stage and ExtendViewport; the watercolor backdrop recalculates its cover crop for both extended viewport axes, eliminating exposed clear-colour bands without stretching the art.
- A locally vendored CC0 watercolor forest-and-ruins backdrop, center-cropped for portrait screens without stretching, with Kenney high-resolution foreground trees and foliage.
- Layered forest/ruins scenes with Kenney Retina foreground trees and animated Pixor foliage. Pogo's bundled Pixor directional sheet keeps the hero facing East during combat, with tested blink rows and lunge/recoil motion. The opening Shadow Wolf uses its own Pixor wolf sprite sheet, faces West, and adds dark-purple tint, red eye glows, breathing, walk frames and lunge/recoil motion; later encounters retain the Pixor frog/mushroom creature rotation.
- Revamped board interface: 64-unit square beveled gold tiles, blue selected states, a compact 15-letter tray, dark timber well, gilded frame, softer shadows, and larger letter faces. All source assets are CC0 and locally bundled.
- Clearer battle HUD: dark nameplates behind Pogo and enemy labels, brighter success/error/prompt colors, and larger fitted text for chapter, progression, health and status.
- Responsive combat presentation: character lunge/recoil, uniform-scale idle breathing, ground-contact shadows, sprite-based slash/impact effects with expanding spark bursts, higher-contrast HUD text, and result cards that replace the hidden board.
- Twenty square 4 × 5 letter cells with 128px rounded Kenney tile sources, six-unit gutters, a protected word-tray lane, soft offset shadows, center-origin selection pulses, and animated return flights when undoing a word.
- Local CC0 audio cues for tile selection/undo, UI taps, invalid words, word attacks, and encounter results.
- Offline-first art pipeline: every runtime PNG is bundled under `assets/images`; the game never downloads art at runtime. Original character artwork is documented separately from CC0 third-party packs and is not mislabelled as CC0.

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

The debug variant keeps the package name `com.pogo.wordbound.debug`, now uses version code 2, and is signed with the repository-pinned **debug-only** key in `config/pogo-wordbound-debug.keystore`. This gives future CI debug APKs a stable signing identity so Android can install them with `adb install -r` over earlier builds signed with this same key. Do not use this key for release builds. A previously installed debug APK signed with a different certificate must be uninstalled once before installing this stable-key build.

## Build

Vendor the CC0 Wolf sprite before a local build; the running game remains offline.

~~~bash
python3 scripts/vendor-pixor-wolf.py
./gradlew --no-daemon :core:testDebugUnitTest :android:lintDebug :android:assembleDebug
~~~

Debug APK: android/build/outputs/apk/debug/android-debug.apk.

## Architecture

- **core:** dictionary, deterministic battle domain model, progression persistence, rendering, and Scene2D screens.
- **android:** Android launcher, portrait manifest, lifecycle, and native packaging.
- **assets/data/dictionary:** offline SCOWL/ESDB wordlist and license.
- **CI:** unit tests, Android lint, APK assembly, native ABI verification, and APK artifact upload. CI does not boot an emulator.

## Word library

The bundled SCOWL/ESDB size-60 wordlist is pinned to release rel-2026.02.25. The game uses lowercase alphabetic entries between 3 and 15 letters. The upstream license is included at assets/data/dictionary/SCOWL-LICENSE.txt.

## Original creative direction

Pogo and Wordbound use an original red-panda adventurer, woodland creatures, and forest-fantasy setting. Classic word-combat games are a mechanical inspiration only, not an asset, character, story, or brand reference.


## UI and typography

The battle footer uses explicit, centrally tested `Group` bounds for a full-width ATTACK action and a centered menu control. The board, status strip, footer and menu panels each have shared geometry contracts with unit tests, preventing accidental overlap or off-screen buttons. Selected letters animate from their original board cells into textured word-tray slots. Tapping either a selected board cell or its word-tray slot removes that pick and every later pick while preserving the earlier selection prefix.

Text uses the bundled open-source Roboto Condensed variable TTF through `gdx-freetype`. Glyphs are rasterized at 4x the active display density and linearly filtered; all text is fitted with a single uniform scale factor rather than stretched horizontally. A requested minimum display size is never allowed to force long labels beyond their available width. Pixor hero and creature sheets use smooth sampling at battle scale; smaller foliage sheets keep nearest-neighbour sampling, while the portrait watercolor backdrop, wood, and VFX sources retain smooth filtering. NinePatch drawables preserve the Kenney control corners when panels, buttons, and tiles change size. The font is distributed under the SIL Open Font License 1.1; see `assets/fonts/RobotoCondensed-OFL.txt`.

## Vendored art and licences

- **Fantasy forest background:** CC0 OpenGameArt watercolor trees-and-ruins portrait backdrop, with its source and license recorded in `assets/images/forest/README.txt` and `assets/images/ui/POGO-VISUAL-REFRESH-SOURCES.txt`. Kenney Background Elements Redux remains bundled as a fallback; Kenney Retina trees and bushes add foreground depth.
- **Pixor 2.5D sprites:** CC0 sprite sheets for Pogo, the dedicated Shadow Wolf, woodland enemies, birch trees, and bushes. The Wolf sheet is vendored at build time and bundled locally; the app has no runtime art-download code. Sources and license details are recorded in `assets/images/2.5d/README.txt`.
- **Kenney UI textures:** CC0 UI Pack depth-gradient controls and Adventure panels, with licence/provenance under `assets/images/ui/`.
- **Kenney Particle Pack:** CC0 slash and star sprites under `assets/images/effects/`.
- **Kenney audio:** CC0 Interface Sounds and Impact Sounds OGG clips under `assets/audio/sfx/`.

All art and sound are loaded through LibGDX internal files. The current board uses a locally bundled OpenGameArt dark-wood texture and ornamental gold frame; Kenney Board Game Icons provide the sword, shield and refresh glyphs. Their CC0 sources are recorded in `assets/images/ui/POGO-VISUAL-REFRESH-SOURCES.txt`. The OGA background, dark wood, golden border, and Kenney HUD icons are documented in assets/images/ui/POGO-VISUAL-REFRESH-SOURCES.txt. The asset verifier checks PNG integrity, sprite-sheet dimensions, UI/VFX wiring, OGG headers, portrait crop wiring, and local licence/provenance files without network access.
