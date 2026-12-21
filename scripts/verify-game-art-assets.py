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

SPRITE_SHEETS = {
    "red-panda-villager-64.png": (512, 1024),
    "mushroom-man-48.png": (288, 768),
    "frog-32.png": (192, 512),
    "birch-tree-112.png": (1792, 896),
    "bush-56.png": (672, 448),
}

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

theme_path = ROOT / "core/src/main/java/com/pogo/wordbound/ui/GameUiTheme.kt"
theme = theme_path.read_text(encoding="utf-8")
loaded_textures = sorted(set(re.findall(r'texture\("([^"]+)"\)', theme)))
if not loaded_textures:
    raise SystemExit("No runtime UI textures are declared in GameUiTheme.kt")
for filename in loaded_textures:
    path = UI / filename
    if not path.is_file():
        raise SystemExit(f"GameUiTheme references missing texture: {path.relative_to(ROOT)}")
    width, height = validate_png(path)
    print(f"Verified UI texture {filename}: {width}x{height} ({path.stat().st_size} bytes)")

for license_name in (
    "KENNEY-UI-PACK-ADVENTURE-LICENSE.txt",
    "KENNEY-UI-PACK-RPG-EXPANSION-LICENSE.txt",
):
    path = UI / license_name
    if not path.is_file() or "CC0" not in path.read_text(encoding="utf-8"):
        raise SystemExit(f"Missing/invalid CC0 UI licence: {path.relative_to(ROOT)}")

for readme_path in (SPRITES / "README.txt", UI / "README.txt"):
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

print(
    f"Verified {len(SPRITE_SHEETS)} Pixor sprite sheets and {len(loaded_textures)} Kenney UI textures. "
    "All are vendored locally; no art download is required by CI or runtime."
)
