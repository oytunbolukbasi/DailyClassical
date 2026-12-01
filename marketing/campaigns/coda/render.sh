#!/bin/zsh
# Renders coda.html to out/coda-<variant>.jpg (1200×900) with headless Chrome.
#   ./render.sh          the two shipped images: out/coda-tr.jpg and out/coda-en.jpg (Monet + price badge)
#   ./render.sh a b c    the badge-less candidates
cd "$(dirname "$0")"
mkdir -p out
vs=($@); [[ $# -eq 0 ]] && vs=(tr en)
for v in $vs; do
  png="${TMPDIR:-/tmp}/coda-$v.png"
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files \
    --force-device-scale-factor=1 --window-size=1200,900 --virtual-time-budget=4000 --screenshot="$png" "file://$PWD/coda.html?v=$v" >/dev/null 2>&1
  sips -s format jpeg -s formatOptions 90 "$png" --out "out/coda-$v.jpg" >/dev/null && echo "out/coda-$v.jpg"
  rm -f "$png"
done
