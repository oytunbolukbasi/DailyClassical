#!/usr/bin/env python3
"""The stops finished on the panel's Timings tab that the content does not have yet (GET /v1/timings).

  python3 content/research/pull-timings.py <folder>    (outside the repository)

Writes one <piece id>.json per piece, for apply-timings.py. TIMINGS_TOKEN comes from the environment or from
backend/.env of the main checkout. Read only: nothing has to be marked as published afterwards.
"""
import json
import os
import re
import subprocess
import sys
import urllib.request

out = sys.argv[1]
token = os.environ.get("TIMINGS_TOKEN")
if not token:
    here = os.path.dirname(os.path.abspath(__file__))
    common = subprocess.check_output(["git", "-C", here, "rev-parse", "--path-format=absolute", "--git-common-dir"], text=True).strip()
    env = open(os.path.join(os.path.dirname(common), "backend", ".env"), encoding="utf-8").read()
    found = re.search(r"^TIMINGS_TOKEN=(\S+)", env, re.M)
    if not found:
        raise SystemExit("TIMINGS_TOKEN is not set (backend/.env)")
    token = found[1]
url = os.environ.get("TIMINGS_URL", "https://api.dailyclassical.co/v1/timings")
request = urllib.request.Request(url, headers={"Authorization": f"Bearer {token}", "User-Agent": "DailyClassical/1.0 (+https://dailyclassical.co)"})
pieces = json.load(urllib.request.urlopen(request, timeout=30))["timings"]
os.makedirs(out, exist_ok=True)
for p in pieces:
    with open(os.path.join(out, p["pieceId"] + ".json"), "w", encoding="utf-8") as f:
        json.dump(p, f, ensure_ascii=False, indent=1)
    print(f"{p['pieceId']}  {p['day'] or 'no date'}  movements {', '.join(p['movements'])}  {'complete' if p['complete'] else 'PARTLY TIMED'}  saved {p['updatedAt']}")
    for n, m in p["movements"].items():
        for i, s in enumerate(m["stops"], 1):
            if s["note"]:
                print(f"   NOTE {n} #{i}: {s['note']}")
print(f"{len(pieces)} waiting")
