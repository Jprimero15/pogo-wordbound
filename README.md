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
- Original layered vector-rendered forest-fantasy interface and character illustrations, beveled Scene2D controls, and animated letter tiles that leap into the word tray. No external art or generated mock assets are required by the runtime.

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

The battle action row uses Scene2D `Table` layout so button widths and spacing are resolved together instead of being positioned independently. Tapping a selected letter rolls that letter and every later pick back to the board; there is no separate clear action.

Text uses the bundled open-source Roboto Condensed variable TTF through `gdx-freetype`. The narrower family removes excessive letter width, while glyphs are rasterized at 2x the active display density and linearly filtered. Button and tile surfaces use 4x supersampled textures sliced with Scene2D NinePatch drawables so their bevels and corner radii do not stretch with the control size. The font is distributed under the SIL Open Font License 1.1; see `assets/fonts/RobotoCondensed-OFL.txt`.
