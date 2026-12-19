#!/usr/bin/env python3
"""Spotify track of every movement, for "Spotify'da aç" on the panel's Timings tab.

  cd backend && npm run content:build && cd .. && python3 content/research/spotify-tracks.py

Run it after adding pieces or changing a reference recording, and commit backend/data/spotify-tracks.json
(backend/test/timings.test.ts fails while a piece is missing or points at an old album). Only new pieces and
changed albums are looked up, on the album's public embed page. Anything it can't match for certain is printed
as CHECK: look at the track names there and write the entry by hand.
"""
import json
import os
import re
import sys
import time
import urllib.request

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "backend", "data", "spotify-tracks.json")
TOLERANCE = 3  # seconds between the movement's duration and the track's


def album_tracks(album):
    req = urllib.request.Request(f"https://open.spotify.com/embed/album/{album}", headers={"User-Agent": "Mozilla/5.0"})
    for attempt in range(3):
        try:
            page = urllib.request.urlopen(req, timeout=30).read().decode()
            data = json.loads(re.search(r'<script id="__NEXT_DATA__" type="application/json">(.*?)</script>', page, re.S)[1])
            tracks = data["props"]["pageProps"]["state"]["data"]["entity"]["trackList"]
            return [(t["uri"].split(":")[-1], t["duration"] / 1000, t["title"]) for t in tracks]
        except Exception as e:  # noqa: BLE001 - the page is retried, then reported
            error = e
            time.sleep(5 * (attempt + 1))
    raise SystemExit(f"Could not read album {album}: {error}")


def match(tracks, durs):
    """The one run of consecutive tracks whose lengths fit every movement; None when there is none or several."""
    n = len(durs)
    runs = [s for s in range(len(tracks) - n + 1) if all(abs(tracks[s + k][1] - durs[k]) <= TOLERANCE for k in range(n))]
    if len(runs) == 1:
        return [tracks[runs[0] + k][0] for k in range(n)]
    if runs:
        return None
    single = []  # excerpts (a ballet suite) are not consecutive: each length must fit exactly one track
    for d in durs:
        fit = [t[0] for t in tracks if abs(t[1] - d) <= TOLERANCE]
        if len(fit) != 1:
            return None
        single.append(fit[0])
    return single if len(set(single)) == n else None


pieces = json.load(open(os.path.join(ROOT, "content", "build", "tr.json"), encoding="utf-8"))["pieces"]
old = json.load(open(OUT, encoding="utf-8")) if os.path.exists(OUT) else {}
new, failed = {}, 0
for p in sorted(pieces, key=lambda p: p["meta"]["id"]):
    pid, movements = p["meta"]["id"], p["document"]["movements"]
    album = p["meta"]["referenceRecording"]["spotifyUrl"].split("?")[0].rsplit("/", 1)[-1]
    if pid in old and old[pid]["album"] == album and set(old[pid]["tracks"]) == {m["numeral"] for m in movements}:
        new[pid] = old[pid]
        continue
    tracks = album_tracks(album)
    time.sleep(0.4)
    found = match(tracks, [m["durationSec"] for m in movements])
    if found:
        new[pid] = {"album": album, "tracks": {m["numeral"]: [t] for m, t in zip(movements, found)}}
        print(pid, "ok")
    else:
        failed += 1
        print(f"CHECK {pid} (album {album})")
        for m in movements:
            print(f"   {m['numeral']} {m['durationSec']} s  {m['heading']}")
        for t in tracks:
            print(f"      {t[0]} {t[1]:.0f} s  {t[2]}")
with open(OUT, "w", encoding="utf-8") as f:
    f.write("{\n" + ",\n".join(f"{json.dumps(k)}: {json.dumps(v)}" for k, v in new.items()) + "\n}\n")
print(f"{len(new)} pieces" + (f", {failed} to write by hand" if failed else ""))
sys.exit(1 if failed else 0)
