#!/usr/bin/env python3
"""Vendor the CC0 Pixor Wolf sprite at build time; the Android game stays offline."""
from hashlib import sha256
from pathlib import Path
import struct
from urllib.request import Request, urlopen
import zlib

ROOT = Path(__file__).resolve().parents[1]
TARGET = ROOT / "assets" / "images" / "2.5d" / "wolf-56.png"
SOURCE_URL = "https://pixor.art/library/files/wolf/wolf-selout-56.png"
MAX_BYTES = 2 * 1024 * 1024
CELL = 56
COLUMNS = 12
MIN_ROWS = 16
EXPECTED_SHA256 = "a1673e98ac9bd7dc9b0536e4634274bd5df1755eb09277710ad1fc66d33a2d47"


def validate_png(data: bytes) -> tuple[int, int]:
    if len(data) < 45 or data[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit("Pixor Wolf download is not a valid PNG.")
    width, height = struct.unpack(">II", data[16:24])
    position = 8
    found_iend = False
    while position + 12 <= len(data):
        length = struct.unpack(">I", data[position:position + 4])[0]
        chunk_type = data[position + 4:position + 8]
        end = position + length + 12
        if end > len(data):
            raise SystemExit("Pixor Wolf PNG contains a truncated chunk.")
        chunk_data = data[position + 4:position + 8 + length]
        expected_crc = struct.unpack(">I", data[position + 8 + length:end])[0]
        if zlib.crc32(chunk_data) & 0xFFFFFFFF != expected_crc:
            raise SystemExit("Pixor Wolf PNG failed its CRC check.")
        position = end
        if chunk_type == b"IEND":
            found_iend = True
            break
    if not found_iend:
        raise SystemExit("Pixor Wolf PNG is missing its IEND chunk.")
    if width != COLUMNS * CELL or height < MIN_ROWS * CELL or height % CELL != 0:
        raise SystemExit(f"Unexpected Pixor Wolf sprite dimensions: {width}x{height}.")
    return width, height


def main() -> None:
    request = Request(SOURCE_URL, headers={"User-Agent": "Pogo-Wordbound-Asset-Vendor/1.0"})
    try:
        with urlopen(request, timeout=45) as response:
            data = response.read(MAX_BYTES + 1)
    except Exception as error:
        raise SystemExit(f"Could not download the CC0 Pixor Wolf sprite: {error}") from error
    if len(data) > MAX_BYTES:
        raise SystemExit(f"Pixor Wolf sprite exceeds the {MAX_BYTES}-byte safety limit.")
    digest = sha256(data).hexdigest()
    if digest != EXPECTED_SHA256:
        raise SystemExit(
            f"Pixor Wolf asset checksum changed: {digest}; expected {EXPECTED_SHA256}. "
            "Review the upstream asset and license before updating this pin."
        )

    width, height = validate_png(data)
    TARGET.parent.mkdir(parents=True, exist_ok=True)
    temporary = TARGET.with_suffix(".png.part")
    temporary.write_bytes(data)
    temporary.replace(TARGET)
    print(f"Vendored pinned CC0 Pixor Wolf {width}x{height}, {len(data)} bytes, sha256={digest}")


if __name__ == "__main__":
    main()
