#!/bin/zsh
# Renders coda.html to out/coda-<variant>.jpg (1200×900) with headless Chrome.
#   ./render.sh          the two shipped images: out/coda-tr.jpg and out/coda-en.jpg (Monet + price badge)
#   ./render.sh a b c    the badge-less candidates
#   ./render.sh ig       the Instagram feed post, 1080×1350 → out/coda-instagram.jpg
#   ./render.sh story    the Instagram story, 1080×1920 → out/coda-story.jpg
cd "$(dirname "$0")"
# ./render.sh video [frames dir]   the animated story, 13 s → out/coda-story.mp4 (frames go to a temp dir, not the repo)
if [[ "$1" == video ]]; then
  frames="${2:-${TMPDIR:-/tmp}/coda-story-frames}"; rm -rf "$frames"; mkdir -p out
  node ../../instagram/daily/render-frames.mjs "coda.html?v=story-video" 1080 1920 "$frames" 30 &&
  swift ../../../design/app-store/video/encode.swift "$frames" out/coda-story.mp4 1080 1920 30 && echo out/coda-story.mp4
  exit
fi
mkdir -p out
vs=($@); [[ $# -eq 0 ]] && vs=(tr en)
for v in $vs; do
  png="${TMPDIR:-/tmp}/coda-$v.png"; size=1200,900; name=$v
  [[ $v == ig ]] && size=1080,1350 && name=instagram
  [[ $v == story ]] && size=1080,1920
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files \
    --force-device-scale-factor=1 --window-size=$size --virtual-time-budget=4000 --screenshot="$png" "file://$PWD/coda.html?v=$v" >/dev/null 2>&1
  sips -s format jpeg -s formatOptions 90 "$png" --out "out/coda-$name.jpg" >/dev/null && echo "out/coda-$name.jpg"
  rm -f "$png"
done
