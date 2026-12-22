# Pogo: Wordbound forest background assets

## Active fantasy backdrop
- `oga-trees-ruins-background.png` — 768 × 1024 portrait watercolor forest,
  tree canopy, ruins and stone path.
- Source pack: OpenGameArt, “Fuzzy portrait backgrounds”.
- Source page: https://opengameart.org/content/fuzzy-portrait-backgrounds
- Curated source mirror: https://github.com/Tiddybub/2d-assets/tree/main/fantasy/oga-fuzzy-portrait-backgrounds
- License: CC0 (public domain equivalent; commercial use permitted).

The game center-crops this portrait image to the active ExtendViewport aspect ratio, using the 480 × 854 world aspect ratio as its baseline. It fills extended width and height without stretching the source art.
It is bundled locally and never downloaded at runtime.

## Retained Kenney forest assets
The original Kenney Background Elements Redux 1024 × 1024 forest plate is
retained as an unused fallback, with its original CC0 license. The high-resolution
Kenney Background Elements Remastered props remain active foreground detail:
- `kenney-tree-retina.png` (188 × 408 px)
- `kenney-tree-pine-retina.png` (212 × 508 px)
- `kenney-bush-retina.png` (240 × 120 px)

The game loads all artwork locally via Gdx.files.internal.