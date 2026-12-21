# Pogo: Wordbound

A portrait, offline-first word-powered fantasy RPG for Android, built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Game loop

Pogo explores a sequence of forest-fantasy encounters. Each encounter is a 5 × 7 letter board and a creature duel. Tap any letters in any order to spell an English word. Valid words deal damage based on length and build a combo; the creature retaliates after a surviving hit. Defeating an enemy grants gold and experience, restores some health, replenishes supplies, and advances the adventure. Every fifth encounter is a boss.

The player also has two tactical resources:
- **Arcane Burst** spends 40 mana for a direct magical hit.
- **Healing Tonic** restores health but gives the enemy a chance to strike.

Every newly generated board embeds a dictionary-approved playable seed word. This prevents a randomized board from becoming unwinnable simply because its letters contain no valid word.

## Features

- Offline SCOWL/ESDB US English word library; no network access is required.
- Free-order letter selection, tap-to-remove, live word validation, and duplicate prevention per encounter.
- Word-length damage, combo scaling, mana, arcane spell, healing tonics, enemy counterattacks, bosses, XP, levels, gold, and encounter scaling.
- Continue restores the board, enemy health, used words, player resources, level, and encounter checkpoint.
- Save schema version 2 migrates the earlier prototype checkpoint format.
- Adaptive, full-screen portrait composition based on a 480 × 854 virtual stage and ExtendViewport; the art stays proportional while the background fills the full device resolution.
- A locally vendored Kenney CC0 forest backdrop (clouds, pine canopy, rolling hills, and ground), center-cropped for portrait screens without stretching and recolored into four wave-biome palettes.
- Layered 2.5D forest scenes with distant Kenney scenery, Pixor mid-ground birch trees, animated shrubs, and opposing animated character sprites from locally vendored Pixor low-poly 3D renders.
- Modern 2.5D interface: Kenney depth-gradient gold tiles, blue selected cells, color-coded raised action buttons, single-surface panels, and a larger word tray sized to support all 15-letter words.
- Responsive combat presentation: character lunge/recoil, uniform-scale idle breathing, ground-contact shadows, sprite-based slash/magic/impact effects with expanding spark bursts, higher-contrast HUD text, and result cards that replace the hidden board.
- Square letter board with 128px rounded Kenney tile sources, six-unit gutters, soft offset shadows, center-origin selection pulses, and animated return flights when undoing a word.
- Local CC0 audio cues for tile selection/undo, UI taps, invalid words, attacks, magic, healing, and encounter results.
- Offline-first art pipeline: every runtime PNG is bundled under `assets/images`; the game never downloads art at runtime.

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

~~~bash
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

The battle footer uses explicit, centrally tested `Group` bounds for the attack row and three lower actions. The board, status strip, footer and menu panels each have shared geometry contracts with unit tests, preventing accidental overlap or off-screen buttons. Selected letters animate from their original board cells into textured word-tray slots. Tapping either a selected board cell or its word-tray slot removes that pick and every later pick while preserving the earlier selection prefix.

Text uses the bundled open-source Roboto Condensed variable TTF through `gdx-freetype`. Glyphs are rasterized at 4x the active display density and linearly filtered; all text is fitted with a single uniform scale factor rather than stretched horizontally. A requested minimum display size is never allowed to force long labels beyond their available width. The 64px Pixor sprites use nearest-neighbour sampling to preserve their original pixel-art edges; the 1024px forest plate and 512px VFX sources retain smooth filtering. NinePatch drawables preserve the Kenney control corners when panels, buttons, and tiles change size. The font is distributed under the SIL Open Font License 1.1; see `assets/fonts/RobotoCondensed-OFL.txt`.

## Vendored art and licences

- **Kenney forest background:** CC0 Background Elements Redux forest scene used as the distant sky/canopy/hills/ground plate. The original licence and source note are stored in `assets/images/forest/`.
- **Pixor 2.5D sprites:** CC0 sprite sheets for Pogo, woodland enemies, birch trees, and bushes. Sources and file URLs are recorded in `assets/images/2.5d/README.txt`.
- **Kenney UI textures:** CC0 UI Pack depth-gradient controls and Adventure panels, with licence/provenance under `assets/images/ui/`.
- **Kenney Particle Pack:** CC0 slash, star and magic sprites under `assets/images/effects/`.
- **Kenney audio:** CC0 Interface Sounds and Impact Sounds OGG clips under `assets/audio/sfx/`.

All art and sound are loaded through LibGDX internal files. The asset verifier checks PNG integrity, sprite-sheet dimensions, UI/VFX wiring, OGG headers, portrait crop wiring, and local licence/provenance files without network access.
