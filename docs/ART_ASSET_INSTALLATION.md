# Character art asset installation

The character renderer now supports the generated Pogo animation sheet and Shadow Wolf sprite.

1. Download the generated asset archive linked in the project handoff.
2. Extract the archive contents into the repository root `assets/` directory.
3. Confirm these paths exist:
   - `assets/sprites/pogo-sheet.png`
   - `assets/sprites/shadow-wolf.png`
   - `assets/ui/attack-button.png`
   - `assets/ui/clear-button.png`
4. Rebuild with `./gradlew :core:testDebugUnitTest :android:lintDebug :android:assembleDebug`.

Pogo's sheet is a 4×4 grid: idle, attack, hurt, and victory rows. Shadow Wolf is currently a full-body sprite with lunge, recoil, squash, and fade motion supplied by the battle renderer.

The attack and clear button PNGs are loaded as individual textures, including their embedded labels. The remaining screen panels, letter tiles, HUD, and decorative elements are still rendered by the existing custom drawing code and are not yet replaced by the complete reference UI skin.
