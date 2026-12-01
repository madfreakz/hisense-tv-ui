#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
SRC_BASE="$ROOT_DIR/assets/backdrops"
DEST_BASE="$ROOT_DIR/android/app/src/main/assets/backdrops"

mkdir -p "$DEST_BASE/sf" "$DEST_BASE/ski"
rm -f "$DEST_BASE/sf/"* "$DEST_BASE/ski/"*

MODE="copy"
if command -v cwebp >/dev/null 2>&1; then
  MODE="cwebp"
elif command -v ffmpeg >/dev/null 2>&1 && ffmpeg -hide_banner -encoders 2>/dev/null | grep -q "libwebp"; then
  MODE="ffmpeg"
fi

convert_pool() {
  local pool="$1"
  for src in "$SRC_BASE/$pool/"*.jpg; do
    [ -e "$src" ] || continue
    local stem
    stem="$(basename "$src" .jpg)"
    if [ "$MODE" = "cwebp" ]; then
      cwebp -quiet -q 82 "$src" -o "$DEST_BASE/$pool/$stem.webp"
    elif [ "$MODE" = "ffmpeg" ]; then
      ffmpeg -y -loglevel error -i "$src" -vf "scale=1920:1080:force_original_aspect_ratio=increase,crop=1920:1080" -c:v libwebp -quality 82 "$DEST_BASE/$pool/$stem.webp"
    else
      cp "$src" "$DEST_BASE/$pool/$stem.jpg"
    fi
  done
}

convert_pool "sf"
convert_pool "ski"

echo "Synced backdrops to $DEST_BASE (mode=$MODE):"
ls -lh "$DEST_BASE/sf" "$DEST_BASE/ski"
