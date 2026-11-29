#!/bin/zsh
# Renders week3.html posts to out/week3/<date>-post.jpg with headless Chrome.  ./week3-render.sh [key ...]
cd "$(dirname "$0")"
typeset -A DATE=(chopin 2026-11-29 beethoven 2026-11-30 bach 2026-12-01 tchaikovsky 2026-12-02 debussy 2026-12-03 mozart 2026-12-04 mahler 2026-12-05 sibelius 2026-12-06)
mkdir -p out/week3
for k in ${@:-${(k)DATE}}; do
  png="${TMPDIR:-/tmp}/w3-$k.png"
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files \
    --force-device-scale-factor=1 --window-size=1080,1350 --virtual-time-budget=4000 --screenshot="$png" "file://$PWD/week3.html?d=$k" >/dev/null 2>&1
  sips -s format jpeg -s formatOptions 92 "$png" --out "out/week3/${DATE[$k]}-post.jpg" >/dev/null && echo "out/week3/${DATE[$k]}-post.jpg"
  rm -f "$png"
done
