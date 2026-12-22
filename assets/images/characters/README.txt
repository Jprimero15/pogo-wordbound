Pogo: Wordbound — character art
=================================

These two locally bundled PNGs are original AI-generated character artwork
prepared specifically for this project; they are not downloaded third-party
sprite packs and are not represented as CC0 assets.

- pogo-hero-4x4.png: 512x512 PNG, four columns by four rows, 128px square
  frames. Rows are idle, sword attack, hit/recovery, and run. Character art
  was downsampled and palette-optimized while preserving transparent pixels.
- shadow-wolf.png: 256x256 PNG cutout for the first encounter. The source is an
  original generated battle illustration aligned with the saved Pogo visual
  reference; its background was removed for runtime sprite rendering.

The sprite pipeline loads these files with LibGDX Texture/TextureRegion and
uses linear filtering. No character art is fetched at runtime. Keep these
provenance notes separate from the CC0 licences for the Kenney and Pixor packs.
