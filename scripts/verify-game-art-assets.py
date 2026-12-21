#!/usr/bin/env python3
"""Validate the committed CC0 sprite sheets without network access."""
from pathlib import Path
import struct

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "assets" / "images" / "2.5d"
EXPECTED = {
    "red-panda-villager-64.png": (512, 1024),
    "mushroom-man-48.png": (288, 768),
    "frog-32.png": (192, 512),
    "birch-tree-112.png": (1792, 896),
    "bush-56.png": (672, 448),
}

def png_size(path: Path) -> tuple[int, int]:
    data = path.read_bytes()
    if len(data) < 24 or data[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit(f"Invalid or truncated PNG: {path.relative_to(ROOT)}")
    return struct.unpack(">II", data[16:24])

for filename, expected in EXPECTED.items():
    path = ART / filename
    if not path.is_file():
        raise SystemExit(f"Missing vendored art asset: {path.relative_to(ROOT)}")
    if path.stat().st_size < 1024:
        raise SystemExit(f"Unexpectedly small art asset: {path.relative_to(ROOT)}")
    actual = png_size(path)
    if actual != expected:
        raise SystemExit(
            f"Wrong dimensions for {filename}: got {actual[0]}x{actual[1]}, "
            f"expected {expected[0]}x{expected[1]}"
        )
    print(f"Verified {filename}: {actual[0]}x{actual[1]} ({path.stat().st_size} bytes)")

readme = ART / "README.txt"
if not readme.is_file() or "CC0" not in readme.read_text(encoding="utf-8"):
    raise SystemExit("Missing Pixor CC0 provenance and licensing note")
print("All required 2.5D sprite sheets are vendored locally and verified; no download required.")
