Pogo: Wordbound — character rendering pipeline
===============================================

Runtime character sprites and HUD portraits are loaded from ../illustrated/ via
AssetManager and GameAssetCatalog:
- pogo-hero.png & portrait-pogo.png render Pogo facing East.
- enemy-shadow-wolf.png & portrait-shadow-wolf.png render Shadow Wolf (and
  Moonveil Warden) facing West.
- enemy-mossback.png & portrait-mossback.png render Mossback (and Bog
  Matriarch).
- enemy-duskwing.png & portrait-duskwing.png render Duskwing (and The
  Archivore) with a subtle hovering animation.
- enemy-thornroot.png & portrait-thornroot.png render Thornroot.

PixorGameArt maps each encounter via BattleEngine.enemySpriteKey, uses mipmapped
linear filtering, and drives idle breathing, staggered lunge/recoil motion, boss
auras, and contact shadows. Legacy ../2.5d/ sprite sheets have been removed.
