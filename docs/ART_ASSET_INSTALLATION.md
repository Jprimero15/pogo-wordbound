# Character art asset installation

The character renderer now supports the generated Pogo animation sheet and Shadow Wolf sprite.

1. Download the generated asset archive linked in the project handoff.
2. Extract the archive contents into the repository root `assets/` directory.
3. Confirm these paths exist:
   - `assets/sprites/pogo-sheet.png`
   - `assets/sprites/shadow-wolf.png`
4. Rebuild with `./gradlew :core:testDebugUnitTest :android:lintDebug :android:assembleDebug`.

Pogo's sheet is a 4×4 grid: idle, attack, hurt, and victory rows. Shadow Wolf is currently a full-body sprite with lunge, recoil, squash, and fade motion supplied by the battle renderer.

The generated UI collage is preserved as `assets/ui/generated-ui-source-atlas.png` for the UI slicing pass. It is source artwork, not a sliced LibGDX UI atlas, so it is not drawn as a single texture.
