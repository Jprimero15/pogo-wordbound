# Pogo: Wordbound

An Android-only, landscape word-powered fantasy RPG built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Current playable build

**Milestone 3 — storybook adventure battle.** The game now opens to an original storybook-style main menu and a persistent adventure loop.

- 7 × 5 weighted English letter board, selected by tapping tiles in any order. There is no adjacency, path, or diagonal rule; tile order is the order tapped.
- The Attack button turns green immediately when the selected letters form an unused dictionary word. Invalid and incomplete selections cannot trigger enemy turns.
- Offline validation uses the official US English SCOWL/ESDB size-60 wordlist, pinned to release `rel-2026.02.25`. The project adds no custom or Pogo-specific dictionary words.
- Scoring combines letter values and a word-length bonus. Successful attacks trigger enemy turns; victories advance the wave, award gold, and restore health.
- Storybook-inspired parchment, carved-wood frames, bevelled letter tiles, character panels, health bars, and original procedural Pogo/creature art replace the first rough prototype UI.
- Main menu includes New Adventure and Continue. Local preferences save wave, score, gold, health, enemy health, and words already used in the current fight.
- Four original chapter names rotate as the adventure advances, with enemy health and attacks scaling over time.

This remains a gameplay milestone, not the finished campaign. Equipment, consumables, story scenes, additional original enemy art, audio, animation, and release polish remain future work.

## Technology baseline

| Component | Version |
|---|---|
| Kotlin (AGP built-in) | 2.2.10 |
| LibGDX | 1.14.2 |
| Android Gradle Plugin | 9.4.1 |
| Gradle | 9.9.4 |
| JDK | 17 |
| Compile SDK | 36 |
| Target SDK | 36 |
| Minimum SDK | 24 |

## Build

Install JDK 17 and Android SDK Platform 36 / Build Tools 36.0.0.

```bash
./gradlew :core:testDebugUnitTest
./gradlew :android:lintDebug
./gradlew :android:assembleDebug
```

Debug APK: `android/build/outputs/apk/debug/android-debug.apk`.

## Architecture

- `:core`: word dictionary, turn-based battle rules, local progression, and LibGDX screens.
- `:android`: Android launcher, lifecycle, manifest, and native packaging.
- `assets/data/dictionary/`: offline SCOWL/ESDB wordlist and attribution.
- `docs/`: architecture and roadmap.
- `.github/workflows/`: Android CI.

Gameplay rules are renderer-independent and deterministically testable with a seeded random source. The screen reacts to `BattleEngine.canSubmitWord` on every render so its Attack affordance reflects the currently selected letters without a delay or extra dictionary scan when the user presses it.

## Dictionary source and policy

The bundled list is generated from the official American English wordlist in the English Speller Database (formerly SCOWLv2), release `rel-2026.02.25`, at [en-wl/wordlist-diff](https://github.com/en-wl/wordlist-diff). The generated in-game data keeps lowercase alphabetic words of 3–15 characters, excluding capitalized proper names, abbreviations, punctuation forms, and entries too long for the selection limit. No hand-written additions or Pogo-specific words are included. The upstream redistribution notice is at `assets/data/dictionary/SCOWL-LICENSE.txt`.

The source data is a general-purpose spelling dictionary rather than a bespoke game word list. The game uses its included spellings and inflections as-is within the supported character and length constraints.

## LibGDX native packaging

The Android module resolves LibGDX 1.14.2 native JARs and extracts shared libraries into generated Android JNI directories before `preBuild`. The APK includes `libgdx.so` for `arm64-v8a`, `armeabi-v7a`, and `x86_64`. CI inspects the assembled APK and fails if any configured ABI is missing its LibGDX native library.

## Visual and creative direction

The interface uses familiar word-adventure conventions—letter board, character-versus-creature framing, health bars, score, and a clear attack action—while all Pogo characters, interface artwork, chapter names, and visual assets are original. Do not copy Bookworm Adventures artwork, characters, animations, story, music, or proprietary assets.

## CI

GitHub Actions runs core unit tests, Android lint, and a debug APK build on pushes and pull requests to `main`. The APK is uploaded as a workflow artifact.

