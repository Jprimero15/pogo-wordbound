#!/usr/bin/env python3
"""Validate all runtime game art from the repository; never uses the network."""
from pathlib import Path
import re
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "assets" / "images"
SPRITES = ART / "2.5d"
UI = ART / "ui"
EFFECTS = ART / "effects"
AUDIO = ROOT / "assets" / "audio" / "sfx"
FOREST = ART / "forest"
FOREST_BACKGROUND = "oga-trees-ruins-background.png"
FOREST_BACKGROUND_DIMENSIONS = (768, 1024)
FOREST_PROPS = {
    "kenney-tree-retina.png": (188, 408),
    "kenney-tree-pine-retina.png": (212, 508),
    "kenney-bush-retina.png": (240, 120),
}

SPRITE_SHEETS = {
    "red-panda-villager-64.png": (512, 1024),
    "mushroom-man-48.png": (288, 768),
    "frog-32.png": (192, 512),
    "birch-tree-112.png": (1792, 896),
    "bush-56.png": (672, 448),
}

def validate_jpeg(path: Path) -> None:
    data = path.read_bytes()
    if len(data) < 100_000 or data[:3] != b"\xff\xd8\xff":
        raise SystemExit(f"Invalid or truncated JPEG: {path.relative_to(ROOT)}")


def validate_png(path: Path) -> tuple[int, int]:
    data = path.read_bytes()
    if len(data) < 45 or data[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit(f"Invalid or truncated PNG: {path.relative_to(ROOT)}")
    width, height = struct.unpack(">II", data[16:24])
    pos = 8
    found_iend = False
    while pos + 12 <= len(data):
        length = struct.unpack(">I", data[pos:pos + 4])[0]
        chunk_type = data[pos + 4:pos + 8]
        end = pos + 12 + length
        if end > len(data):
            raise SystemExit(f"Truncated PNG chunk in {path.relative_to(ROOT)}")
        chunk_data = data[pos + 4:pos + 8 + length]
        stored_crc = struct.unpack(">I", data[pos + 8 + length:end])[0]
        if zlib.crc32(chunk_data) & 0xFFFFFFFF != stored_crc:
            raise SystemExit(f"PNG CRC mismatch in {path.relative_to(ROOT)}")
        pos = end
        if chunk_type == b"IEND":
            found_iend = True
            break
    if not found_iend:
        raise SystemExit(f"PNG has no IEND chunk: {path.relative_to(ROOT)}")
    return width, height

for filename, expected in SPRITE_SHEETS.items():
    path = SPRITES / filename
    if not path.is_file():
        raise SystemExit(f"Missing vendored sprite sheet: {path.relative_to(ROOT)}")
    actual = validate_png(path)
    if actual != expected:
        raise SystemExit(
            f"Wrong dimensions for {filename}: {actual[0]}x{actual[1]}, "
            f"expected {expected[0]}x{expected[1]}"
        )
    print(f"Verified 2.5D sprite {filename}: {actual[0]}x{actual[1]} ({path.stat().st_size} bytes)")

WOLF_SPRITE = SPRITES / "wolf-56.png"
if not WOLF_SPRITE.is_file():
    raise SystemExit("Missing vendored Pixor Wolf: assets/images/2.5d/wolf-56.png")
wolf_dimensions = validate_png(WOLF_SPRITE)
if wolf_dimensions[0] != 672 or wolf_dimensions[1] < 896 or wolf_dimensions[1] % 56 != 0:
    raise SystemExit(f"Invalid Pixor Wolf frame grid: {wolf_dimensions}; expected 672px width and 56px cells")
wolf_readme = (SPRITES / "README.txt").read_text(encoding="utf-8")
if "wolf-56.png" not in wolf_readme or "CC0" not in wolf_readme:
    raise SystemExit("Missing CC0 Pixor Wolf source/license provenance")

forest_path = FOREST / FOREST_BACKGROUND
if not forest_path.is_file():
    raise SystemExit(f"Missing vendored OGA forest/ruins background: {forest_path.relative_to(ROOT)}")
forest_dimensions = validate_png(forest_path)
if forest_dimensions != FOREST_BACKGROUND_DIMENSIONS:
    raise SystemExit(
        f"Wrong dimensions for OGA forest background: {forest_dimensions[0]}x{forest_dimensions[1]}, "
        f"expected {FOREST_BACKGROUND_DIMENSIONS[0]}x{FOREST_BACKGROUND_DIMENSIONS[1]}"
    )
visual_sources = UI / "POGO-VISUAL-REFRESH-SOURCES.txt"
if not visual_sources.is_file():
    raise SystemExit("Missing visual refresh source/license notes")
visual_source_text = visual_sources.read_text(encoding="utf-8")
for source_term in ("Fuzzy portrait backgrounds", "Dark wood textures", "Golden border", "Board Game Icons", "CC0"):
    if source_term not in visual_source_text:
        raise SystemExit(f"Missing visual asset source/license entry: {source_term}")
forest_readme = FOREST / "README.txt"
if not forest_readme.is_file() or FOREST_BACKGROUND not in forest_readme.read_text(encoding="utf-8"):
    raise SystemExit("Missing OGA forest background source/provenance note")
rendering_path = ROOT / "core/src/main/java/com/pogo/wordbound/rendering/PixorGameArt.kt"
rendering_source = rendering_path.read_text(encoding="utf-8")
if FOREST_BACKGROUND not in rendering_source or "ForestBackdropLayout.centerCrop" not in rendering_source:
    raise SystemExit("PixorGameArt must load and aspect-crop the vendored OGA forest background")
if "CharacterAnimationLayout.heroFacingRow" not in rendering_source:
    raise SystemExit("Pogo must retain its tested East-facing combat row")
if ("drawShadowWolf" not in rendering_source or "shadowWolfTint" not in rendering_source or
        "wolf-56.png" not in rendering_source or
        "CharacterAnimationLayout.wolfFacingRow" not in rendering_source or
        "drawShadowWolf(batch, frog" in rendering_source):
    raise SystemExit("Shadow Wolf must use its own CC0 Pixor sprite sheet and tested West-facing rows")
for filename in FOREST_PROPS:
    if filename not in rendering_source:
        raise SystemExit(f"PixorGameArt must load the bundled Kenney forest prop {filename}")
print(f"Verified Pixor Wolf sprite wolf-56.png: {wolf_dimensions[0]}x{wolf_dimensions[1]} ({WOLF_SPRITE.stat().st_size} bytes)")
print(f"Verified OGA forest/ruins background {FOREST_BACKGROUND}: {forest_dimensions[0]}x{forest_dimensions[1]} ({forest_path.stat().st_size} bytes)")

for filename, expected in FOREST_PROPS.items():
    path = FOREST / filename
    if not path.is_file():
        raise SystemExit(f"Missing bundled Kenney forest prop: {path.relative_to(ROOT)}")
    actual = validate_png(path)
    if actual != expected:
        raise SystemExit(f"Wrong dimensions for {filename}: {actual}; expected {expected}")
    print(f"Verified Kenney forest prop {filename}: {actual[0]}x{actual[1]} ({path.stat().st_size} bytes)")

props_license = FOREST / "KENNEY-BACKGROUND-ELEMENTS-REMASTERED-LICENSE.txt"
if not props_license.is_file() or "CC0 1.0" not in props_license.read_text(encoding="utf-8"):
    raise SystemExit("Missing CC0 1.0 licence for Kenney Background Elements Remastered")
if "Background Elements Remastered" not in forest_readme.read_text(encoding="utf-8"):
    raise SystemExit("Missing Kenney Background Elements Remastered provenance note")

theme_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameUiTheme.kt"
theme = theme_path.read_text(encoding="utf-8")
loaded_textures = sorted(set(re.findall(r'texture\("([^"]+)"\)', theme)))
if not loaded_textures:
    raise SystemExit("No runtime UI textures are declared in GameUiTheme.kt")
for filename in loaded_textures:
    path = UI / filename
    if not path.is_file():
        raise SystemExit(f"GameUiTheme references missing texture: {path.relative_to(ROOT)}")
    if path.suffix.lower() in (".jpg", ".jpeg"):
        validate_jpeg(path)
        print(f"Verified UI texture {filename}: JPEG ({path.stat().st_size} bytes)")
    else:
        width, height = validate_png(path)
        print(f"Verified UI texture {filename}: {width}x{height} ({path.stat().st_size} bytes)")

for filename in ("oga-dark-wood-board.jpg", "oga-golden-border.png",
                 "kenney-sword.png", "kenney-shield.png", "kenney-refresh.png"):
    if filename not in theme:
        raise SystemExit(f"GameUiTheme must load the new fantasy UI asset {filename}")
if "drawWoodPanel" not in theme or "drawWoodPanel" not in (
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt"
).read_text(encoding="utf-8"):
    raise SystemExit("The battle UI must use its bundled dark-wood/gold frame treatment")

# Verify the runtime particle sprites and their provenance.
effect_source = (ROOT / "core/src/main/java/com/pogo/wordbound/rendering/PixorGameArt.kt").read_text(encoding="utf-8")
for filename in ("slash-01.png", "star-01.png"):
    path = EFFECTS / filename
    if not path.is_file():
        raise SystemExit(f"Missing runtime particle sprite: {path.relative_to(ROOT)}")
    dimensions = validate_png(path)
    if dimensions != (512, 512):
        raise SystemExit(f"Unexpected particle sprite dimensions for {filename}: {dimensions}")
    if filename not in effect_source:
        raise SystemExit(f"PixorGameArt does not reference particle sprite {filename}")
    print(f"Verified Kenney particle {filename}: 512x512 ({path.stat().st_size} bytes)")
effect_readme = EFFECTS / "README.txt"
if not effect_readme.is_file() or "CC0" not in effect_readme.read_text(encoding="utf-8"):
    raise SystemExit("Missing CC0 Kenney Particle Pack provenance")

# Audio uses the original OGG files from Kenney's CC0 Interface/Impact packs.
audio_source = ROOT / "core/src/main/java/com/pogo/wordbound/audio/GameAudioSfx.kt"
if not audio_source.is_file():
    raise SystemExit("Missing GameAudioSfx implementation")
audio_text = audio_source.read_text(encoding="utf-8")
audio_files = sorted(set(re.findall(r'load\("([^"]+\.ogg)"\)', audio_text)))
if len(audio_files) < 6:
    raise SystemExit(f"Expected at least six sound cues; found {len(audio_files)}")
for filename in audio_files:
    path = AUDIO / filename
    if not path.is_file():
        raise SystemExit(f"Missing bundled sound: {path.relative_to(ROOT)}")
    if path.stat().st_size < 256 or path.read_bytes()[:4] != b"OggS":
        raise SystemExit(f"Invalid/truncated OGG sound: {path.relative_to(ROOT)}")
    print(f"Verified sound {filename}: {path.stat().st_size} bytes")
audio_readme = ROOT / "assets/audio/README.txt"
if not audio_readme.is_file() or "CC0" not in audio_readme.read_text(encoding="utf-8"):
    raise SystemExit("Missing CC0 Kenney sound provenance")
if "drawBattleEffects" not in effect_source:
    raise SystemExit("PixorGameArt must render the vendored particle effects")
if "audio.attack()" not in (ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt").read_text(encoding="utf-8"):
    raise SystemExit("BattleScreen must trigger shared audio cues")

for license_name in (
    "KENNEY-UI-PACK-ADVENTURE-LICENSE.txt",
    "KENNEY-UI-PACK-RPG-EXPANSION-LICENSE.txt",
):
    path = UI / license_name
    if not path.is_file() or "CC0" not in path.read_text(encoding="utf-8"):
        raise SystemExit(f"Missing/invalid CC0 UI licence: {path.relative_to(ROOT)}")

for readme_path in (SPRITES / "README.txt", UI / "README.txt", EFFECTS / "README.txt", ROOT / "assets/audio/README.txt"):
    if not readme_path.is_file():
        raise SystemExit(f"Missing asset provenance file: {readme_path.relative_to(ROOT)}")
    content = readme_path.read_text(encoding="utf-8")
    if "CC0" not in content:
        raise SystemExit(f"Missing CC0 provenance in {readme_path.relative_to(ROOT)}")

for screen in (
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/MainMenuScreen.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt",
):
    source = screen.read_text(encoding="utf-8")
    if "ShapeRenderer" in source:
        raise SystemExit(f"Static screen art must use textures, not ShapeRenderer: {screen.name}")

battle_screen = (ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt").read_text(encoding="utf-8")
if "BoardTileLayout.hitTest(localX, localY)" not in battle_screen:
    raise SystemExit("BattleScreen must route board touches through BoardTileLayout")
if "if (engine.isSelected(index)) continue" in battle_screen:
    raise SystemExit("Selected board tiles must remain tappable undo targets")

# Verify explicit menu/battle geometry and character grounding.
battle_layout_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/BattleSceneLayout.kt"
menu_layout_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/MenuSceneLayout.kt"
if not battle_layout_path.is_file() or not menu_layout_path.is_file():
    raise SystemExit("Missing tested menu/battle layout contracts")
battle_layout = battle_layout_path.read_text(encoding="utf-8")
menu_layout = menu_layout_path.read_text(encoding="utf-8")
if "private val actionBar = Group()" not in battle_screen:
    raise SystemExit("Battle footer must use explicit Group bounds, not a spanning Table cell")
for token in ("ATTACK_HEIGHT", "MENU_WIDTH", "STATUS_PANEL_Y"):
    if token not in battle_layout:
        raise SystemExit(f"Battle layout contract is missing {token}")
for token in ("CONTENT_PANEL_WIDTH", "TITLE_PANEL_WIDTH", "STATS_PANEL_HEIGHT", "CHARACTER_SIZE"):
    if token not in menu_layout:
        raise SystemExit(f"Menu layout contract is missing {token}")
shadow_path = UI / "round_brown_dark.png"
if not shadow_path.is_file():
    raise SystemExit("Missing character contact-shadow texture")
validate_png(shadow_path)
if "characterShadow" not in effect_source or "heroBreath" not in effect_source:
    raise SystemExit("PixorGameArt must ground characters and render subtle idle breathing")

# Guard the mobile board's square-cell geometry and dedicated square tile art.
config_source = (ROOT / "core/src/main/java/com/pogo/wordbound/config/GameConfig.kt").read_text(encoding="utf-8")
board_layout_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/BoardTileLayout.kt"
board_layout = board_layout_path.read_text(encoding="utf-8")
if not re.search(r"const val BOARD_COLUMNS = 7\s+const val BOARD_ROWS = 5", config_source):
    raise SystemExit("GameConfig must define seven columns and five rows")
if not re.search(r"const val COLUMNS = GameConfig.BOARD_COLUMNS\s+const val ROWS = GameConfig.BOARD_ROWS", board_layout):
    raise SystemExit("The visual board must share GameConfig's dimensions rather than duplicate them")
if "centeredSevenByFiveBoardMatchesReferenceWithoutClippingOrOverlap" not in (ROOT / "core/src/test/java/com/pogo/wordbound/ui/BattleSceneLayoutTest.kt").read_text(encoding="utf-8"):
    raise SystemExit("The 7x5 board must preserve tested centered geometry and clear tray space")
if not re.search(r"const val TILE_WIDTH = TILE_SIZE\s+const val TILE_HEIGHT = TILE_SIZE", board_layout):
    raise SystemExit("Board tile width and height must use one shared square size")
if ("val tileUp = LayeredTileDrawable(" not in theme or
        "rim, TextureRegionDrawable(TextureRegion(goldTile))" not in theme or
        "val selectedUp = LayeredTileDrawable(" not in theme or
        "rim, TextureRegionDrawable(TextureRegion(blueTile))" not in theme or
        'texture("round_brown.png")' not in theme):
    raise SystemExit("Board tiles must use the layered CC0 timber-rim and inset gold/blue square textures")
if "NinePatch(goldFrame, 44, 44, 44, 44)" not in theme:
    raise SystemExit("The ornate board frame must preserve its corners with a nine-patch")
tray_layout_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/WordTrayLayout.kt"
if "const val SLOT_HEIGHT = SLOT_WIDTH" not in tray_layout_path.read_text(encoding="utf-8"):
    raise SystemExit("Assembled word tray cells must remain square")
battle_screen_source = (ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt").read_text(encoding="utf-8")
if "val drawSize = BoardTileLayout.TILE_SIZE +" not in battle_screen_source:
    raise SystemExit("Flying board tiles must preserve square aspect ratio")
if ("Texture.TextureFilter.Nearest" not in rendering_source or
        "Texture.TextureFilter.Linear" not in rendering_source or "smooth = true" not in rendering_source):
    raise SystemExit("Pixor environment sprites must remain crisp while character sheets use smooth sampling")
font_source = (ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameFonts.kt").read_text(encoding="utf-8")
if "SUPERSAMPLE = 4f" not in font_source:
    raise SystemExit("Runtime typography must rasterize at 4x display density")
if 'texture("round_brown_dark.png")' not in theme or "drawBoardTileShadows" not in battle_screen_source:
    raise SystemExit("Square board cells must render a bundled soft shadow")
core_sources = (
    ROOT / "core/src/main/java/com/pogo/wordbound/game/BattleEngine.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/PogoWordboundGame.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameUiTheme.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/audio/GameAudioSfx.kt",
)
combined_core = "\\n".join(path.read_text(encoding="utf-8") for path in core_sources)
for forbidden in (
    "castSpell(", "usePotion(", "spellButton", "potionButton", "SPELL", "TONIC",
    "drawManaBar", "canCastSpell", "canUsePotion", "initialMana", "initialPotions",
):
    if forbidden.lower() in combined_core.lower():
        raise SystemExit(f"Obsolete spell/tonic code remains: {forbidden}")

# The v3 migration intentionally removes legacy resource keys from existing
# saves, but no longer exposes or writes those values as active game state.
progress_source = (ROOT / "core/src/main/java/com/pogo/wordbound/progression/GameProgress.kt").read_text(encoding="utf-8")
for obsolete_property in ("val continueMana:", "val continuePotions:"):
    if obsolete_property in progress_source:
        raise SystemExit(f"Obsolete saved resource property remains: {obsolete_property}")

tile_texture_dimensions = validate_png(UI / "depth-gold-square.png")
if tile_texture_dimensions != (128, 128):
    raise SystemExit(f"Expected 128x128 square tile source, got {tile_texture_dimensions}")
if forest_dimensions[1] < 1024:
    raise SystemExit("Portrait forest backdrop must retain at least 1024px of source height")

print(
    f"Verified {len(SPRITE_SHEETS) + 1} Pixor sprite sheets and {len(loaded_textures)} locally bundled UI textures. "
    "Seven-by-five square board and tray geometry is enforced; runtime art is packaged locally."
)
