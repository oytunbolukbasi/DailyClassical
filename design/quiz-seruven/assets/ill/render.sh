#!/bin/sh
# Rasterises every SVG in this folder to @2x PNG with headless Chrome (transparent ground).
#   sh render.sh            all files
#   sh render.sh a-mascot   one file
cd "$(dirname "$0")" || exit 1
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
for svg in ${1:+$1.svg} $([ -z "$1" ] && ls *.svg); do
  w=$(grep -o ' width="[0-9]*"' "$svg" | head -1 | tr -dc 0-9)
  h=$(grep -o ' height="[0-9]*"' "$svg" | head -1 | tr -dc 0-9)
  "$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=2 \
    --default-background-color=00000000 --window-size="$w,$h" \
    --user-data-dir="${TMPDIR:-/tmp}/dc-ill-chrome" \
    --screenshot="$PWD/${svg%.svg}.png" "file://$PWD/$svg" >/dev/null 2>&1
  echo "${svg%.svg}.png ${w}x${h}"
done
