#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/assets/images/2.5d"
mkdir -p "$DEST"

fetch_png() {
  local name="$1" url="$2" expected_width="$3" expected_height="$4"
  local output="$DEST/$name"
  if [[ ! -s "$output" ]]; then
    echo "Fetching CC0 Pixor asset: $name"
    curl --fail --location --retry 3 --retry-delay 2 --connect-timeout 20 \
      --user-agent "PogoWordbound-AssetBuilder/1.0" "$url" --output "$output"
  fi
  python3 - "$output" "$expected_width" "$expected_height" <<'PY'
import pathlib, struct, sys
path = pathlib.Path(sys.argv[1])
expected = (int(sys.argv[2]), int(sys.argv[3]))
data = path.read_bytes()
if len(data) < 24 or data[:8] != b"\x89PNG\r\n\x1a\n":
    raise SystemExit(f"Invalid PNG asset: {path}")
actual = struct.unpack(">II", data[16:24])
if actual != expected:
    raise SystemExit(f"Unexpected sprite-sheet dimensions for {path.name}: {actual}, expected {expected}")
print(f"Verified {path.name}: {actual[0]}x{actual[1]}")
PY
}

# Pixor library assets are 3D models rendered to shaded three-quarter 2D sprites.
# Each source page declares CC0 1.0; assets are bundled locally into the APK.
fetch_png "red-panda-villager-64.png" \
  "https://pixor.art/library/files/red-panda-villager/red-panda-villager-selout-64.png" 512 1024
fetch_png "mushroom-man-48.png" \
  "https://pixor.art/library/files/mushroom-man/mushroom-man-selout-48.png" 288 768
fetch_png "frog-32.png" \
  "https://pixor.art/library/files/frog/frog-selout-32.png" 192 512
fetch_png "birch-tree-112.png" \
  "https://pixor.art/library/files/birch-tree/birch-tree-selout-112.png" 1792 896
fetch_png "bush-56.png" \
  "https://pixor.art/library/files/bush/bush-selout-56.png" 672 448

cat > "$DEST/README.txt" <<'EOF'
Pogo: Wordbound - bundled 2.5D-ready sprites

All sprite sheets in this folder are from the Pixor free library:
https://pixor.art/

Each library model is a low-poly 3D model rendered into shaded three-quarter
pixel-art sprite sheets. The library assets are dedicated under CC0 1.0
Universal; no attribution is required.

Included:
- Red panda villager (64px): Pogo protagonist; idle and idle-blink directions.
- Mushroom folk (48px): woodland enemy walk animation.
- Frog (32px): alternate woodland/swamp enemy hop animation.
- Birch tree (112px): 8-direction sway animation for layered forest dressing.
- Bush (56px): 8-direction sway animation for foreground foliage.

The fetch script validates the expected PNG sheet dimensions before Gradle
packages the assets into the offline Android APK.
EOF
