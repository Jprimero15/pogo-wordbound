# Architecture

## Modules

- `:core`: renderer-independent dictionary, battle rules, save/progression model, and LibGDX screens.
- `:android`: Android lifecycle, landscape manifest, and packaging of LibGDX native libraries.
- `assets/data/dictionary`: offline official ESDB/SCOWL wordlist and attribution.

## Runtime flow

`PogoWordboundGame` loads the word dictionary once at startup and owns the `GameProgress` preferences-backed checkpoint. It presents `MainMenuScreen`, then creates a `BattleEngine` and `BattleScreen` for a new or continued run.

`BattleEngine` owns the 7 × 5 letter board, ordered tap selection, dictionary recognition, word scoring, enemy turns, and wave state. It has no rendering or Android dependencies. The screen reads `canSubmitWord` to update the Attack button as the selected letters change.

## Word selection

A word is built in the exact order letters are tapped. Any board position can be selected next; adjacency and diagonal checks are intentionally absent. Tapping a selected letter removes it and rebuilds the sequence. Only unused, dictionary-recognized words of 3–15 letters can deal damage.

## Persistence

`GameProgress` stores a checkpoint in Android preferences: wave, score, gold, player health, enemy health, words used in the current fight, and a small save version. It is local and offline. The board is regenerated on continue, while combat state is restored.

## Rendering and performance

Screens own and dispose their SpriteBatch, ShapeRenderer, BitmapFont, and viewport. Colors, text layout helpers, and character/tile drawing parameters are reused. The main render loop performs no asset loading, file I/O, or dictionary construction.
