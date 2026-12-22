Pogo: Wordbound — Pixor 2.5D sprite sheets

Source: Pixor free library — https://pixor.art/library/
Pixor library assets are CC0 1.0 Universal. The Wolf model page explicitly
identifies its sprite sheet as CC0 (no credit required). Assets are copied into
the Android asset tree at build time; the running game never downloads art.

Bundled sprite sheets:
- red-panda-villager-64.png — 64 px cells, Pogo; eight directions and blink set.
- wolf-56.png — 56 px cells, Shadow Wolf; twelve columns of animation frames,
  eight directional rows and matching blink rows.
- mushroom-man-48.png — 48 px cells, woodland enemy animation/directions.
- frog-32.png — 32 px cells, alternate swamp/woodland enemy animation.
- birch-tree-112.png — 112 px cells, animated sway in eight directions.
- bush-56.png — 56 px cells, animated sway in eight directions.

Public sprite downloads:
https://pixor.art/library/files/red-panda-villager/red-panda-villager-selout-64.png
https://pixor.art/library/files/wolf/wolf-selout-56.png
https://pixor.art/library/files/mushroom-man/mushroom-man-selout-48.png
https://pixor.art/library/files/frog/frog-selout-32.png
https://pixor.art/library/files/birch-tree/birch-tree-selout-112.png
https://pixor.art/library/files/bush/bush-selout-56.png

Wolf model and CC0 terms:
https://pixor.art/library/creatures/wolf/

The CI runs scripts/vendor-pixor-wolf.py before the offline art verifier.
The vendor script checks PNG signature, dimensions, all chunk CRCs and file size.
The resulting sprite is packaged in the APK; runtime loading uses internal files.
