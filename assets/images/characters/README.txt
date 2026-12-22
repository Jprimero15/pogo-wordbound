Pogo: Wordbound — character animation pipeline
================================================

Runtime character sprites are loaded from the repository's locally bundled
CC0 Pixor sheets in ../2.5d/:
- red-panda-villager-64.png supplies Pogo's directional idle frames.
- frog-32.png supplies the first encounter's quadruped silhouette, rendered as
  a purple Shadow Wolf with red eye glows and lunge/recoil feedback.
- mushroom-man-48.png and frog-32.png continue to provide later enemy variety.

CharacterAnimationLayout maps tested animation states to existing directional
rows. The renderer uses linear filtering for enlarged character sprites and
reuses shared textures/effects; no new character art is downloaded at runtime.
This file documents the rendering pipeline; the actual image data remains
under ../2.5d/ with its CC0 provenance notes.
