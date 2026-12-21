Pogo: Wordbound — vendored Pixor 2.5D sprite sheets

Source: Pixor free library — https://pixor.art/library/
All five assets below are CC0 1.0 Universal. They are shaded, three-quarter-view
sprite sheets rendered from low-poly 3D models. They are stored locally and are
loaded through Gdx.files.internal; the game and normal Android builds never
download art from the Internet.

Bundled sprite sheets:
- red-panda-villager-64.png — 64 px cells, Pogo protagonist; eight directions
  and a second blink set.
- mushroom-man-48.png — 48 px cells, woodland enemy animation/directions.
- frog-32.png — 32 px cells, alternate swamp/woodland enemy animation.
- birch-tree-112.png — 112 px cells, animated sway in eight directions.
- bush-56.png — 56 px cells, animated sway in eight directions.

The exact PNG sprite downloads use Pixor's public library file paths:
https://pixor.art/library/files/red-panda-villager/red-panda-villager-selout-64.png
https://pixor.art/library/files/mushroom-man/mushroom-man-selout-48.png
https://pixor.art/library/files/frog/frog-selout-32.png
https://pixor.art/library/files/birch-tree/birch-tree-selout-112.png
https://pixor.art/library/files/bush/bush-selout-56.png

The repository's scripts/verify-game-art-assets.py validates the PNG headers,
dimensions, source note, and the UI texture references without network access.
