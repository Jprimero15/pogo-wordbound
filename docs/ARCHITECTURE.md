# Architecture

## Modules

- `:core`: renderer-independent dictionary, battle rules, save/progression model, and LibGDX screens.
- `:android`: Android lifecycle, portrait-only manifest, and packaging of LibGDX native libraries.
- `assets/data/dictionary`: offline official ESDB/SCOWL wordlist and attribution.

## Runtime flow

`PogoWordboundGame` loads the word dictionary once at startup and owns the `GameProgress` preferences-backed checkpoint. It presents `MainMenuScreen`, then creates a `BattleEngine` and `BattleScreen` for a new or continued run.

`BattleEngine` owns the 5 × 7 letter board, ordered tap selection, dictionary recognition, word scoring, enemy turns, and wave state. It has no rendering or Android dependencies. The portrait battle screen stages the hero and enemy above the board, keeps controls below it, reads `canSubmitWord` to update Attack as letters change, and animates selected glyphs from their board cells into the word tray.

## Word selection

A word is built in the exact order letters are tapped. Any board position can be selected next; adjacency and diagonal checks are intentionally absent. Tapping a selected letter removes it and rebuilds the sequence. Only unused, dictionary-recognized words of 3–15 letters can deal damage. Every ordinary letter has equal value; damage is `word.length × 8`, so only word length affects attack strength. Special gem tiles are deliberately excluded from this milestone.

## Persistence

`GameProgress` stores a checkpoint in Android preferences: wave, score, gold, player health, enemy health, words used in the current fight, and a small save version. It is local and offline. The board is regenerated on continue, while combat state is restored.

## Rendering and performance

Screens own and dispose their SpriteBatch, ShapeRenderer, BitmapFont, and viewport. `GameAssets` owns shared textures and sprite animations for the life of the game session; screens keep only local animation clocks. Textures are loaded once, use linear filtering, and are disposed when the game exits. If the optional art files are absent, `GameAssets` builds lightweight fallback textures from Pixmaps so a clean checkout does not crash.
