# Architecture

## Modules

- `:core`: Android library module containing game logic, screens, and rendering. Gameplay rules must remain independent of Android APIs.
- `:android`: Android application launcher, lifecycle, manifest, orientation, and native library packaging.

## Runtime flow

```text
AndroidLauncher
  └── PogoWordboundGame
        └── Screen lifecycle
              ├── TitleScreen
              ├── ChapterMapScreen (planned)
              ├── BattleScreen (planned)
              ├── InventoryScreen (planned)
              └── ResultsScreen (planned)
```

## Planned gameplay boundaries

```text
BattleScreen (input + presentation)
  ├── WordSelectionController
  ├── WordEngine (validation + scoring)
  ├── CombatEngine (turn and damage resolution)
  ├── EnemyBehavior (enemy decisions)
  └── BattleState
```

The UI submits player intent to domain systems and renders the resulting state. It must not calculate damage or decide whether a word is valid.

## Rendering

- Virtual resolution: 1280 × 720.
- Viewport: `FitViewport`.
- Orientation: landscape.
- Coordinates are world units, not physical pixels.
- Avoid allocations inside `render()`; reuse vectors, rectangles, layouts, and collections.

## Resource ownership

A screen disposes resources it creates. Shared assets belong to a future `AssetService` and must not be disposed by individual screens. LibGDX's `Game` lifecycle disposes the active screen.
