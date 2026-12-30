#!/usr/bin/env python3
"""Validate all runtime game art, audio, and layout invariants without network access."""
from pathlib import Path
import re
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "assets" / "images"
ILLUSTRATED = ART / "illustrated"
ILLUSTRATED_UI = ILLUSTRATED / "ui"
EFFECTS = ART / "effects"
AUDIO = ROOT / "assets" / "audio" / "sfx"


def validate_jpeg(path: Path) -> None:
    data = path.read_bytes()
    if len(data) < 40_000 or data[:3] != b"\xff\xd8\xff":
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


# 1. Illustrated backdrop, characters, portraits, and board frame
backdrop = ILLUSTRATED / "backdrop-ruins.jpg"
if not backdrop.is_file():
    raise SystemExit(f"Missing illustrated backdrop: {backdrop.relative_to(ROOT)}")
validate_jpeg(backdrop)
print(f"Verified illustrated backdrop {backdrop.name} ({backdrop.stat().st_size} bytes)")

illustrated_pngs = (
    "pogo-hero.png",
    "enemy-shadow-wolf.png",
    "enemy-mossback.png",
    "enemy-duskwing.png",
    "enemy-thornroot.png",
    "portrait-pogo.png",
    "portrait-shadow-wolf.png",
    "portrait-mossback.png",
    "portrait-duskwing.png",
    "portrait-thornroot.png",
    "board-frame-ornate.png",
)
for filename in illustrated_pngs:
    path = ILLUSTRATED / filename
    if not path.is_file():
        raise SystemExit(f"Missing illustrated asset: {path.relative_to(ROOT)}")
    w, h = validate_png(path)
    print(f"Verified illustrated PNG {filename}: {w}x{h} ({path.stat().st_size} bytes)")

if not (ILLUSTRATED / "README.txt").is_file():
    raise SystemExit("Missing assets/images/illustrated/README.txt provenance file")

# 2. Validate every runtime UI texture referenced by GameUiTheme.kt and its AssetManager catalog
theme_source = (ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameUiTheme.kt").read_text(encoding="utf-8")
catalog_source = (ROOT / "core/src/main/java/com/pogo/wordbound/assets/GameAssetCatalog.kt").read_text(encoding="utf-8")
catalog_textures = set(re.findall(r'"(images/[^"]+)"', catalog_source))
loaded_textures = sorted(set(re.findall(r'texture\("([^"]+)"\)', theme_source)))
missing_catalog = sorted(set(loaded_textures) - catalog_textures)
if missing_catalog:
    raise SystemExit(f"AssetManager catalog omits runtime UI textures: {missing_catalog}")
if not loaded_textures:
    raise SystemExit("No runtime UI textures declared in GameUiTheme.kt")
tile_states_atlas = ILLUSTRATED_UI / "tile-states.png"
if not tile_states_atlas.is_file():
    raise SystemExit("Missing five-state board tile atlas: tile-states.png")
if validate_png(tile_states_atlas) != (960, 192):
    raise SystemExit("Unexpected dimensions for five-state board tile atlas: expected 960x192")

for rel_path in loaded_textures:
    path = ROOT / "assets" / rel_path
    if not path.is_file():
        raise SystemExit(f"GameUiTheme references missing texture: {rel_path}")
    if path.suffix.lower() in (".jpg", ".jpeg"):
        validate_jpeg(path)
    else:
        w, h = validate_png(path)
        print(f"Verified UI texture {rel_path}: {w}x{h}")

# 3. Validate runtime particle VFX and provenance
rendering_source = (ROOT / "core/src/main/java/com/pogo/wordbound/rendering/PixorGameArt.kt").read_text(encoding="utf-8")
art_textures = set(re.findall(r'loadLinear\("([^"]+)"\)', rendering_source))
missing_art_catalog = sorted(art_textures - catalog_textures)
if missing_art_catalog:
    raise SystemExit(f"AssetManager catalog omits runtime character/art textures: {missing_art_catalog}")
if "ForestBackdropLayout.centerCrop" not in rendering_source:
    raise SystemExit("PixorGameArt must aspect-crop the portrait backdrop")
if "enemySpriteKey" not in rendering_source:
    raise SystemExit("PixorGameArt must select enemies by enemySpriteKey so Wave 9 Shadow Wolf stays a wolf")
for filename in ("slash-01.png", "star-01.png"):
    path = EFFECTS / filename
    if not path.is_file():
        raise SystemExit(f"Missing combat VFX sprite: {path.relative_to(ROOT)}")
    if validate_png(path) != (512, 512):
        raise SystemExit(f"Unexpected dimensions for {filename}")
    if filename not in rendering_source:
        raise SystemExit(f"PixorGameArt does not reference {filename}")
if "CC0" not in (EFFECTS / "README.txt").read_text(encoding="utf-8"):
    raise SystemExit("Missing CC0 Kenney Particle Pack provenance")

# 4. Validate bundled CC0 OGG sound cues
audio_text = (ROOT / "core/src/main/java/com/pogo/wordbound/audio/GameAudioSfx.kt").read_text(encoding="utf-8")
audio_files = sorted(set(re.findall(r'load\("([^"]+\.ogg)"\)', audio_text)))
if len(audio_files) < 6:
    raise SystemExit(f"Expected at least six sound cues; found {len(audio_files)}")
for filename in audio_files:
    path = AUDIO / filename
    if not path.is_file() or path.stat().st_size < 256 or path.read_bytes()[:4] != b"OggS":
        raise SystemExit(f"Invalid/missing OGG sound: {filename}")
if "CC0" not in (ROOT / "assets/audio/README.txt").read_text(encoding="utf-8"):
    raise SystemExit("Missing CC0 Kenney sound provenance")

# 5. Screen & board architecture guards
for screen in (
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/MainMenuScreen.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt",
):
    if "ShapeRenderer" in screen.read_text(encoding="utf-8"):
        raise SystemExit(f"Static screen art must use textures, not ShapeRenderer: {screen.name}")

battle_screen = (ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt").read_text(encoding="utf-8")
input_controller = (ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleInputController.kt").read_text(encoding="utf-8")
if "BoardTileLayout.hitTest(local.x, local.y)" not in input_controller:
    raise SystemExit("BattleInputController must route board touches through BoardTileLayout")
if "touchable = Touchable.disabled" not in battle_screen:
    raise SystemExit("Overlay icons on buttons must disable touch handling so clicks never get swallowed")
if "private val actionBar = Group()" not in battle_screen:
    raise SystemExit("Battle footer must use explicit Group bounds")
if "audio.attack()" not in battle_screen:
    raise SystemExit("BattleScreen must trigger shared audio cues")

config_source = (ROOT / "core/src/main/java/com/pogo/wordbound/config/GameConfig.kt").read_text(encoding="utf-8")
board_layout = (ROOT / "core/src/main/java/com/pogo/wordbound/ui/BoardTileLayout.kt").read_text(encoding="utf-8")
if not re.search(r"const val BOARD_COLUMNS = 4\s+const val BOARD_ROWS = 5", config_source):
    raise SystemExit("GameConfig must define four columns and five rows")
if "const val TILE_SIZE = 64f" not in board_layout:
    raise SystemExit("BoardTileLayout must preserve the 64-unit square tile target")
if not re.search(r"const val COLUMNS = GameConfig.BOARD_COLUMNS\s+const val ROWS = GameConfig.BOARD_ROWS", board_layout):
    raise SystemExit("BoardTileLayout must share GameConfig's 4x5 dimensions")
if "const val SLOT_HEIGHT = SLOT_WIDTH" not in (ROOT / "core/src/main/java/com/pogo/wordbound/ui/WordTrayLayout.kt").read_text(encoding="utf-8"):
    raise SystemExit("Assembled word tray cells must remain square")
if "SUPERSAMPLE = 4f" not in (ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameFonts.kt").read_text(encoding="utf-8"):
    raise SystemExit("Runtime typography must rasterize at 4x display density")

# 6. Keep obsolete spell/tonic logic out of the word-only combat core
core_sources = (
    ROOT / "core/src/main/java/com/pogo/wordbound/game/BattleEngine.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/screens/BattleScreen.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/PogoWordboundGame.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameUiTheme.kt",
    ROOT / "core/src/main/java/com/pogo/wordbound/audio/GameAudioSfx.kt",
)
combined_core = "\n".join(path.read_text(encoding="utf-8") for path in core_sources)
for forbidden in (
    "castSpell(", "usePotion(", "spellButton", "potionButton", "SPELL", "TONIC",
    "drawManaBar", "canCastSpell", "canUsePotion", "initialMana", "initialPotions",
):
    if forbidden.lower() in combined_core.lower():
        raise SystemExit(f"Obsolete spell/tonic code remains: {forbidden}")

progress_source = (ROOT / "core/src/main/java/com/pogo/wordbound/progression/GameProgress.kt").read_text(encoding="utf-8")
for obsolete_property in ("val continueMana:", "val continuePotions:"):
    if obsolete_property in progress_source:
        raise SystemExit(f"Obsolete saved resource property remains: {obsolete_property}")

print(
    f"Verified illustrated backdrop, {len(illustrated_pngs)} sprites/portraits/frame, "
    f"{len(loaded_textures)} UI textures, VFX, and {len(audio_files)} OGG cues. All 4x5 offline invariants passed!"
)
