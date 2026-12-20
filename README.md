# Pogo: Wordbound

An Android-only, portrait word-powered fantasy RPG built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Current playable build

**Portrait RPG battle milestone.** Pogo and each enemy face off in a vertical battle scene, with the word board and combat controls arranged for one-handed mobile play.

- Portrait-only Android orientation with a 480 × 854 virtual world and FitViewport scaling.
- 5 × 7 English letter board (35 equal-value tiles), selected by tapping tiles in any order. There is no adjacency, path, or diagonal rule; tile order is the order tapped.
- The Attack button turns green immediately when the selected letters form an unused dictionary word. Invalid and incomplete selections cannot trigger enemy turns.
- Offline validation uses the official US English SCOWL/ESDB size-60 wordlist, pinned to release `rel-2026.02.25`. The project adds no custom or Pogo-specific dictionary words.
- All ordinary letters have equal value; damage scales only with word length. Successful attacks trigger enemy turns; victories advance the wave, award gold, and restore health.
- Original forest-fantasy 2D presentation, character-versus-creature staging, health bars, score, illustrated beveled letter tiles, animated tile-to-word-tray selection, and combat feedback.
- Main menu includes New Adventure and Continue. Local preferences save wave, score, gold, health, enemy health, and words already used in the current fight.
- Four original chapter names rotate as the adventure advances, with enemy health and attacks scaling over time.

This remains a playable gameplay milestone, not the finished campaign. Ordinary tiles are intentionally uniform; future special gem tiles will add distinct effects and buffs. A dedicated production sprite-sheet art pipeline, additional original enemy illustrations, audio, and deeper animation remain future work.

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

- `:core`: word dictionary, battle rules, local progression, and LibGDX screens.
- `:android`: Android portrait-only launcher, lifecycle, manifest, and native packaging.
- `assets/data/dictionary/`: offline SCOWL/ESDB wordlist and attribution.
- `docs/`: architecture and roadmap.
- `.github/workflows/`: Android CI.

Gameplay rules are renderer-independent and deterministically tested with a seeded random source. `WordScoring` uses word length only. The screen reacts to `BattleEngine.canSubmitWord` on every render so its Attack affordance reflects the currently selected letters. Selected letter glyphs animate from their board cells into the word-building tray.

## Dictionary source and policy

The bundled list is generated from the official American English wordlist in the English Speller Database (formerly SCOWLv2), release `rel-2026.02.25`, at [en-wl/wordlist-diff](https://github.com/en-wl/wordlist-diff). The generated in-game data keeps lowercase alphabetic words of 3–15 characters, excluding capitalized proper names, abbreviations, punctuation forms, and entries too long for the selection limit. No hand-written additions or Pogo-specific words are included. The upstream redistribution notice is at `assets/data/dictionary/SCOWL-LICENSE.txt`.

The source data is a general-purpose spelling dictionary rather than a bespoke game word list. The game uses its included spellings and inflections as-is within the supported character and length constraints.

## LibGDX native packaging

The Android module resolves LibGDX 1.14.2 native JARs and extracts shared libraries into generated Android JNI directories before `preBuild`. The APK includes `libgdx.so` for `arm64-v8a`, `armeabi-v7a`, and `x86_64`. CI inspects the assembled APK and fails if any configured ABI is missing its LibGDX native library.

## Visual and creative direction

Pogo: Wordbound is an original word-powered adventure RPG. Bookworm Adventures is a mechanical inspiration only: word formation drives combat, but Pogo uses its own world, characters, enemies, story, interface, and visual identity. Do not copy Bookworm artwork, characters, animations, story, music, or proprietary assets.

## CI

GitHub Actions runs core unit tests, Android lint, and a debug APK build on pushes and pull requests to `main`. The APK is uploaded as a workflow artifact.
