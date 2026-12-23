# Roadmap

## Rebuilt playable foundation
- [x] Offline SCOWL/ESDB word validation and free-order 4 × 5 board (20 tiles).
- [x] Playable-word seed guarantee on generated and recovered boards.
- [x] Equal base value per letter, word-length damage, combo scaling, and duplicate prevention.
- [x] Enemy turns, heavy strikes, chapter scaling, and fifth-wave bosses.
- [x] Word-only combat, consumed-tile refills, XP, levels, and gold rewards.
- [x] Exact board and combat checkpoint persistence with save migration and `MAX_WAVE`/`MAX_LEVEL` clamping.
- [x] Illustrated ruins redesign with bundled sprites, portraits, ornate board frame, UI textures, and VFX.
- [x] Shared `GameUiTheme` / `PixorGameArt` ownership and single-pass `SpriteBatch` battle world/HUD rendering.
- [x] Adaptive top HUD (`topHudLift`) and rebalanced main menu layout.
- [x] Deterministic unit tests for gameplay, persistence, dictionary, and layout geometry.
- [x] Dead legacy asset cleanup (~2.6 MB removed from APK).
- [x] Emulator-free Android CI with asset invariants, tests, lint, native ABI checks, stable debug signing, and APK smoke tests.

## Near-term polish
- [ ] Surface `gold` in the HUD and add a between-wave camp/shop choice.
- [ ] Audio mute toggle and optional light haptics persisted in `GameProgress`.
- [ ] Decompose `BattleScreen.kt` (tile-flight animator and HUD renderer helpers).
- [ ] Add a CI build check for release R8 shrinking / ProGuard rules.

## Production content and release
- [ ] Dedicated chapter map, story scenes, and dialogue.
- [ ] Multi-frame character animations and bespoke boss artwork.
- [ ] Equipment, passive upgrades, inventory, and status effects.
- [ ] Accessibility and low-end Android profiling.
- [ ] Release signing, AAB pipeline, and store assets.
