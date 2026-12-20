# Pogo: Wordbound

An Android-only, landscape word-powered fantasy RPG built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Status

**Milestone 1 — Android foundation.** This repository contains the Android application shell, a procedural title-screen prototype, modular game architecture, and automated CI. Word gameplay, combat, campaign content, and final artwork are not implemented yet.

## Technology baseline

| Component | Version |
|---|---|
| Kotlin (AGP built-in) | 2.5.0 |
| LibGDX | 1.14.2 |
| Android Gradle Plugin | 9.6.0 |
| Gradle | 9.9.4 |
| JDK | 17 |
| Compile SDK | 37 |
| Target SDK | 36 |
| Minimum SDK | 24 |

Build scripts use Gradle Kotlin DSL and a centralized version catalog. AGP 9.6 supplies built-in Kotlin support, avoiding the deprecated `org.jetbrains.kotlin.android` plugin.

## Requirements and build

Install JDK 17, Gradle 9.9.4, Android SDK Platform 37, and Build Tools 37.0.0.

```bash
gradle :core:testDebugUnitTest
gradle :android:lintDebug
gradle :android:assembleDebug
```

The CI workflow installs Gradle 9.9.4 automatically. Debug APK: `android/build/outputs/apk/debug/android-debug.apk`.

## Architecture

- `:core`: Android library module containing game rules, screens, rendering, and future word/combat/progression systems. Gameplay logic must not depend on Android APIs.
- `:android`: Android launcher, lifecycle, manifest, and native packaging.
- `assets/`: original art, audio, and data; packaged from the repository root.
- `docs/`: architecture and roadmap.
- `.github/workflows/`: CI.

## Engineering principles

1. Gameplay logic must not depend on Android APIs or rendering classes.
2. Keep word validation and combat deterministic and unit-tested.
3. Store chapters, enemies, equipment, and balance data in versioned JSON.
4. Offline-first: no login, ads, analytics, or network requirement.
5. Use a 1280×720 virtual world with `FitViewport` for landscape scaling.
6. Reuse rendering objects and avoid allocations inside the frame loop.
7. Screens dispose resources they own; shared assets belong to a future asset service.
8. Keep the project Android-only unless the product direction changes.

## CI

GitHub Actions runs core unit tests, Android lint, and a debug APK build on pushes and pull requests to `main`. The APK is uploaded as a workflow artifact.

## Creative/IP boundary

Pogo: Wordbound is an original game inspired by the broad word-puzzle RPG genre. Do not copy or redistribute Bookworm Adventures characters, names, artwork, music, story, or other protected assets.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/ROADMAP.md](docs/ROADMAP.md), and [CONTRIBUTING.md](CONTRIBUTING.md).
