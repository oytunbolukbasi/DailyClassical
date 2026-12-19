#!/usr/bin/env python3
"""Write ear-timed stops from the Durak Zamanlayıcı page into content/{en,tr,de}/pieces/<id>.md.

  apply-timings.py <id> <doc.json> [--write]

<doc.json> is the piece's document from the page's `timings` collection ({"movements": {"I": {"stops": [...]}}}).
An empty stop means the estimate was accepted. Every timed stop loses its ≈, worded labels ("Last minute") stay.
Without --write it only reports. Exit 1 = something to look at by hand first (CHECK lines): nothing is
published without asking then. PROSE lines list times quoted in running text, which are edited by hand.
"""
import json
import os
import re
import sys

C = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
pid, doc = sys.argv[1], json.load(open(sys.argv[2], encoding="utf-8"))
doc = doc.get("data", doc)
write = "--write" in sys.argv
sec = lambda s: sum(int(v) * 60 ** i for i, v in enumerate(reversed(s.split(":"))))
CLOCK = r"\d+:\d\d(?::\d\d)?"
checks, prose, out, report = [], [], {}, []


def fmt(t):
    t = int(t + 0.5)
    return f"{t // 3600}:{t % 3600 // 60:02}:{t % 60:02}" if t >= 3600 else f"{t // 60}:{t % 60:02}"


for lang in ("en", "tr", "de"):
    path = os.path.join(C, lang, "pieces", f"{pid}.md")
    lines = open(path, encoding="utf-8").read().split("\n")
    durs = {m[1]: sec(m[2]) for l in lines if (m := re.match(rf"^\| ([IVX]+) \|.*\| (?:≈ )?({CLOCK}) \|$", l))}
    mv, rows = None, {}
    for i, l in enumerate(lines):
        if m := re.match(r"^### ([IVX]+)\. ", l):
            mv = m[1]
        elif l.startswith("### "):
            mv = None
        elif mv and l.startswith("| ") and not l.startswith("| ---") and l.count(" | ") == 2 and i and lines[i - 1].startswith("|"):
            rows.setdefault(mv, []).append(i)
    if not rows and len(doc["movements"]) == 1:  # one-movement pieces may have no "I." heading
        rows["I"] = [i for i, l in enumerate(lines) if re.match(rf"^\| (≈ )?{CLOCK}", l)]
        first, last = rows["I"][0], rows["I"][-1]
        while last + 1 < len(lines) and lines[last + 1].startswith("| "):
            last += 1
        rows["I"] = list(range(first, last + 1))
    moved = {}
    for n, r in doc["movements"].items():
        idx, stops = rows.get(n, []), r["stops"]
        if len(idx) != len(stops):
            checks.append(f"{lang} {n}: {len(idx)} stops in the file, {len(stops)} on the page")
            continue
        prev, last = -1, None  # last = (old start, old end, new start, new end) of the stop before
        for k, (i, s) in enumerate(zip(idx, stops), 1):
            cell = lines[i].split(" | ")[0][2:]
            m = re.match(rf"^(?:≈ )?({CLOCK})(?:(?:–| to | bis )({CLOCK}))?(.*)$", cell)
            here = f"{n} #{k}"
            if lang == "en" and s.get("note"):
                checks.append(f"{here}: note: {s['note']}")
            if s.get("keep"):
                if m and lang == "en":
                    checks.append(f"{here}: marked as not heard (estimate {cell})")
                continue
            if not m:
                if s.get("t") is None:
                    tail = re.match(r"^Last (\d+) seconds$|^(Last minute)$", cell) if lang == "en" else None
                    if tail and last and durs.get(n) and max(last[2], last[3] or 0) > durs[n] - int(tail[1] or 60):
                        checks.append(f"{here}: '{cell}' starts at {fmt(durs[n] - int(tail[1] or 60))}, before the end of the stop above ({fmt(max(last[2], last[3] or 0))})")
                    continue
                a, b, rest, old, oldb = s["t"], s.get("t2"), "", None, None
                if lang == "en":
                    checks.append(f"{here}: '{cell}' now has a time, {fmt(a)}: keep the words or the time?")
                continue
            old, oldb, rest = sec(m[1]), m[2] and sec(m[2]), m[3]
            a = old if s.get("t") is None else s["t"]
            b = oldb if s.get("t2") is None else s["t2"]
            if oldb and s.get("t2") is None and k < len(idx):  # an empty end that met the next stop follows it
                nx = re.match(rf"^\| (?:≈ )?({CLOCK})", lines[idx[k]])
                if nx and sec(nx[1]) == oldb and stops[k].get("t") is not None:
                    b = stops[k]["t"]
            new = fmt(a) + (f"–{fmt(b)}" if b is not None else "") + rest
            lines[i] = "| " + new + lines[i][2 + len(cell):]
            if int(a + .5) != old:
                moved[(n, old)] = int(a + .5)
            if oldb and int(b + .5) != oldb:
                moved[(n, oldb)] = int(b + .5)
            if lang == "en":
                dur = durs.get(n)
                if a <= prev:
                    checks.append(f"{here}: {fmt(a)} is not after the stop before it ({fmt(prev)})")
                if b is not None and b <= a:
                    checks.append(f"{here}: ends at {fmt(b)}, before it starts ({fmt(a)})")
                if dur and max(a, b or 0) >= dur:
                    checks.append(f"{here}: {fmt(max(a, b or 0))} is past the end of the movement ({fmt(dur)})")
                if s.get("t") is not None and abs(a - old) > max(30, .08 * (dur or 0)):
                    checks.append(f"{here}: {fmt(old)} → {fmt(a)}, a big move")
                if last and s.get("t") is not None and old - last[0] >= 45 and a - last[2] < (old - last[0]) / 3:
                    checks.append(f"{here}: only {fmt(a - last[2])} after the stop before it, the estimate was {fmt(old - last[0])}")
                if last and last[1] and last[1] == old and a - last[3] > 15:
                    checks.append(f"{here}: starts {fmt(a - last[3])} after the stop before it ends, they used to meet")
                prev, last = a, (old, oldb, a, b)
                report.append(f"{here}: {cell} → {new}" + ("" if s.get("t") is not None else "  (accepted)"))
    table = {i for v in rows.values() for i in v}
    head = False
    for i, l in enumerate(lines):
        head = not head if l.startswith("```") else head
        if head or l.startswith("| I") or l.startswith("| V") or l.startswith("| X"):
            continue
        text = l.split(" | ", 1)[1] if i in table and " | " in l else l
        if "≈" in text or any(re.search(rf"(?<![\d:]){fmt(o)}(?![\d:])", text) for _, o in moved if o):
            prose.append(f"{lang}:{i + 1}: {text[:220]}")
    out[path] = "\n".join(lines)

print("\n".join(report))
print("\n".join("PROSE " + p for p in prose))
print("\n".join("CHECK " + c for c in checks) or "No suspicious times.")
if write:
    for p, t in out.items():
        open(p, "w", encoding="utf-8").write(t)
    print("Written: en, tr, de")
sys.exit(1 if checks else 0)
