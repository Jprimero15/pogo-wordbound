Pogo: Wordbound — character art
=================================

These two locally bundled PNGs are original AI-generated character artwork
prepared specifically for this project; they are not downloaded third-party
sprite packs and are not represented as CC0 assets.

- wordbound-characters.png: 512x768 transparent PNG atlas. The upper 512x512
  region contains Pogo's four columns by four rows of 128px square frames.
  Rows are idle, sword attack, hit/recovery, and run. The 256x256 Shadow Wolf
  cutout is centered at atlas pixel offset (128, 512).

The sprite pipeline loads these files with LibGDX Texture/TextureRegion and
uses linear filtering. No character art is fetched at runtime. Keep these
provenance notes separate from the CC0 licences for the Kenney and Pixor packs.
