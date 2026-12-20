# Pogo: Wordbound

An Android-only, landscape word-powered fantasy RPG built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Current playable build

**Milestone 2/3 — first playable battle.** The app now opens directly into a complete first-encounter loop instead of the original static title mock-up:

- A 7 × 5 letter board with tap-to-select and drag-to-connect input. Consecutive tiles must touch horizontally, vertically, or diagonally; a tile cannot be reused in the same word.
- Offline English word validation using the US size-35 SCOWL / English Speller Database list, plus a small curated Pogo vocabulary layer.
- Word scoring combines letter values and a length bonus. Longer words hit harder.
- Enemies take turns after valid attacks. Defeating an enemy advances the wave, awards gold, and restores some health.
- Player health, enemy health, score, wave progression, word reuse protection, defeat, and restart are implemented.
- Pogo and the first grove creatures are drawn from lightweight LibGDX primitives, so the first playable build needs no network or external art downloads.

This is a **playable vertical slice**, not yet the full campaign. Equipment, save data, chapter progression, audio, animations, and final character/creature illustrations remain future milestones.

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

Build scripts use Gradle Kotlin DSL and a centralized version catalog.

## Build

Install JDK 17 and Android SDK Platform 36 / Build Tools 36.0.0.

```bash
./gradlew :core:testDebugUnitTest
./gradlew :android:lintDebug
./gradlew :android:assembleDebug
```

The Gradle Wrapper downloads the pinned Gradle 9.9.4 distribution and verifies its SHA-256 checksum. Debug APK: `android/build/outputs/apk/debug/android-debug.apk`.

## Architecture

- `:core`: renderer-independent battle rules, word scoring, dictionary access, and LibGDX screens.
- `:android`: Android launcher, lifecycle, manifest, and native packaging.
- `assets/`: offline dictionary and future original art/audio.
- `docs/`: architecture and roadmap.
- `.github/workflows/`: Android CI.

The battle engine is deterministic when supplied a seeded random source and a dictionary implementation. Its unit tests cover board paths, adjacency, word validation, combat turns, and scoring. Rendering code does not own battle rules.

## Offline dictionary and attribution

The bundled base list is the US size-35 English Speller Database (formerly SCOWLv2), generated from [wordlist.aspell.net](https://wordlist.aspell.net/). The file is kept in `assets/data/dictionary/scowl-us-35.txt`; a small hand-curated additions file supplies common three-letter words and Pogo-world terms. The loader normalizes case, accepts alphabetic entries only, applies a conservative length window, and excludes a starter set of profanity. The upstream notice is included at `assets/data/dictionary/SCOWL-LICENSE.txt`.

The SCOWL/ESDB list is a general spelling resource, not a game-specific official tournament dictionary. Its contents and regional variants will be reviewed and tuned as the campaign and word tiers grow.

## LibGDX native packaging

The Android module resolves LibGDX 1.14.2 native JARs and extracts shared libraries into generated Android JNI directories before `preBuild`. The APK includes `libgdx.so` for `arm64-v8a`, `armeabi-v7a`, and `x86_64`. CI inspects the assembled APK and fails if any configured ABI is missing its LibGDX native library.

## Engineering principles

1. Keep gameplay logic independent of Android and rendering APIs.
2. Keep word validation, scoring, and combat deterministic and unit-tested.
3. Package the complete playable dictionary for offline use.
4. Avoid allocations and expensive work inside the frame-render loop.
5. Use a 1280 × 720 virtual world with `FitViewport` for landscape scaling.
6. Keep the project Android-only unless the product direction changes.
7. Use original Pogo characters, story, artwork, music, and game assets.

## CI

GitHub Actions runs core unit tests, Android lint, and a debug APK build on pushes and pull requests to `main`. The APK is uploaded as a workflow artifact.

## Creative/IP boundary

Pogo: Wordbound is an original game inspired by the broad word-puzzle RPG genre. Do not copy or redistribute Bookworm Adventures characters, names, artwork, music, story, or other protected assets.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/ROADMAP.md](docs/ROADMAP.md), and [CONTRIBUTING.md](CONTRIBUTING.md).
