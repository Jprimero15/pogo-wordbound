# Pogo: Wordbound

An Android-only, landscape word-powered fantasy RPG built with Kotlin and LibGDX.

> Every word has power. Every adventure tells a story.

## Status

**Milestone 1 — Android foundation.** This repository contains the Android application shell, a procedural title-screen prototype, modular game architecture, and automated CI. Word gameplay, combat, campaign content, and final artwork are not implemented yet.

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

Build scripts use Gradle Kotlin DSL and a centralized version catalog. AGP 9.6 supplies built-in Kotlin support, avoiding the deprecated `org.jetbrains.kotlin.android` plugin.

## Build

Install JDK 17 and Android SDK Platform 36 / Build Tools 36.0.0.

```bash
./gradlew :core:testDebugUnitTest
./gradlew :android:lintDebug
./gradlew :android:assembleDebug
```

The Gradle Wrapper downloads the pinned Gradle 9.9.4 distribution and verifies its SHA-256 checksum. Debug APK: `android/build/outputs/apk/debug/android-debug.apk`.

## Architecture

- `:core`: Android library module containing game rules, screens, rendering, and future word/combat/progression systems. Gameplay logic must not depend on Android APIs.
- `:android`: Android launcher, lifecycle, manifest, and native packaging.
- `assets/`: original art, audio, and data; packaged from the repository root.
- `docs/`: architecture and roadmap.
- `.github/workflows/`: CI.

## LibGDX native packaging

The Android module resolves LibGDX 1.14.2 native JARs and extracts the shared libraries into generated Android JNI directories before `preBuild`. The APK includes `libgdx.so` for `arm64-v8a`, `armeabi-v7a`, and `x86_64`. CI inspects the assembled APK and fails if any configured ABI is missing its LibGDX native library.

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
