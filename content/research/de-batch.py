#!/usr/bin/env python3
"""German catalogue batches (1.6): plan, status, agent prompts and merge, resumable across sessions.

    python3 content/research/de-batch.py plan             # once: writes de-batches.json (groups, waves)
    python3 content/research/de-batch.py status           # where we are and what to do next
    python3 content/research/de-batch.py prompt g07       # the agent prompt for one group
    python3 content/research/de-batch.py merge g07 g08 …  # publish checked drafts of finished groups

State lives in the files, not in a session: a group is
  published  every piece is in content/de/pieces/
  ready      every draft is in content/drafts/de/ and the group's shared file exists (agent finished)
  partial    some drafts but no shared file (agent stopped mid-way): run the group again
  todo       nothing yet
de-batches.json only holds the plan plus what a person decides (reviewed notes), so a new session
can pick up from `status` alone. The protocol is in de-batch-brief.md › "Running the batches".
"""
import json, pathlib, re, subprocess, sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
CONTENT = ROOT / "content"
PLAN = CONTENT / "research/de-batches.json"
GROUP_SIZE, WAVE_SIZE = 3, 6


def composers_yaml():
    """{id: {"match": full English name, "has_de": bool}} from composers.yaml (no PyYAML here)."""
    text = (CONTENT / "composers.yaml").read_text()
    out = {}
    for block in re.split(r"(?m)^(?=- id: )", text)[1:]:
        cid = re.match(r"- id: (\S+)", block).group(1)
        match = re.search(r"(?m)^  match: (.+)$", block).group(1).strip()
        names = re.search(r"(?ms)^  names:\n(.*?)(?=^  \S)", block)
        out[cid] = {"match": match, "has_de": bool(names and re.search(r"(?m)^    de:", names.group(1)))}
    return out


def piece_composer(pid):
    text = (CONTENT / f"en/pieces/{pid}.md").read_text()
    return re.search(r"(?m)^composer: (.+)$", text).group(1).strip()


def schedule_order():
    text = (CONTENT / "schedule.yaml").read_text()
    order = text.split("order:", 1)[1]
    return [m.group(1) for m in re.finditer(r"(?m)^\s+- ([a-z0-9-]+)\s*$", order)]


def published(pid):
    return (CONTENT / f"de/pieces/{pid}.md").exists()


def drafted(pid):
    return (CONTENT / f"drafts/de/{pid}.md").exists()


def shared(gid):
    return CONTENT / f"research/de-{gid}.shared.md"


def plan():
    if PLAN.exists():
        sys.exit(f"{PLAN.relative_to(ROOT)} exists; delete it to re-plan (published pieces are skipped anyway)")
    all_ids = sorted(p.stem for p in (CONTENT / "en/pieces").glob("*.md"))
    scheduled = [p for p in dict.fromkeys(schedule_order()) if p in all_ids]
    # Scheduled pieces first, in schedule order (German readers meet these first), then the rest
    # grouped by composer, so one agent writes a composer's bio next to their pieces.
    rest = sorted((p for p in all_ids if p not in scheduled), key=lambda p: (piece_composer(p), p))
    todo = [p for p in scheduled + rest if not published(p)]
    by_match = {v["match"]: k for k, v in composers_yaml().items()}
    groups, bio_owner = [], {}
    for i in range(0, len(todo), GROUP_SIZE):
        gid = f"g{len(groups) + 1:02d}"
        pieces = todo[i:i + GROUP_SIZE]
        bios = []
        for p in pieces:
            cid = by_match.get(piece_composer(p))
            if cid and not composers_yaml()[cid]["has_de"] and cid not in bio_owner:
                bio_owner[cid] = gid
                bios.append(cid)
        groups.append({"id": gid, "wave": len(groups) // WAVE_SIZE + 1, "pieces": pieces, "composers": bios, "notes": ""})
    PLAN.write_text(json.dumps({"group_size": GROUP_SIZE, "wave_size": WAVE_SIZE, "groups": groups}, ensure_ascii=False, indent=2) + "\n")
    print(f"✓ {len(todo)} pieces → {len(groups)} groups, {groups[-1]['wave']} waves → {PLAN.relative_to(ROOT)}")


def load():
    if not PLAN.exists():
        sys.exit("no plan yet: run `de-batch.py plan`")
    return json.loads(PLAN.read_text())


def state(g):
    if all(published(p) for p in g["pieces"]):
        return "published"
    if all(drafted(p) or published(p) for p in g["pieces"]) and shared(g["id"]).exists():
        return "ready"
    if any(drafted(p) for p in g["pieces"]) or shared(g["id"]).exists():
        return "partial"
    return "todo"


def status():
    data = load()
    counts = {}
    for g in data["groups"]:
        counts[state(g)] = counts.get(state(g), 0) + 1
    pieces = sum(len(g["pieces"]) for g in data["groups"])
    done = sum(published(p) for g in data["groups"] for p in g["pieces"])
    print(f"pieces {done}/{pieces} published · groups " + ", ".join(f"{k} {v}" for k, v in sorted(counts.items())))
    ready = [g["id"] for g in data["groups"] if state(g) == "ready"]
    partial = [g["id"] for g in data["groups"] if state(g) == "partial"]
    if ready:
        print(f"→ review and merge: {' '.join(ready)}   (de-batch.py merge {' '.join(ready)})")
    if partial:
        print(f"→ rerun (agent stopped mid-way): {' '.join(partial)}")
    open_waves = sorted({g["wave"] for g in data["groups"] if state(g) in ("todo", "partial")})
    if open_waves:
        w = open_waves[0]
        todo = [g["id"] for g in data["groups"] if g["wave"] == w and state(g) in ("todo", "partial")]
        print(f"→ next wave {w}: launch {' '.join(todo)}   (de-batch.py prompt <group>; skip groups whose agents are still running in this session)")
    elif not ready:
        print("✓ all groups published")


def prompt(gid):
    g = next((g for g in load()["groups"] if g["id"] == gid), None) or sys.exit(f"unknown group {gid}")
    owners = {c: x["id"] for x in load()["groups"] for c in x["composers"]}
    cids = {v["match"]: k for k, v in composers_yaml().items()}
    others = sorted({cids.get(piece_composer(p)) for p in g["pieces"]} - set(g["composers"]) - {None})
    lines = [
        f"German translation batch, group {gid}. Follow content/research/de-batch-brief.md exactly (read it first, then everything it lists).",
        f"Pieces: {', '.join(g['pieces'])}.",
        f"Composer sheets to write in §2: {', '.join(g['composers']) if g['composers'] else 'none'}.",
    ]
    if others:
        lines.append("Composers in your pieces whose sheet another group writes or that are done already (do not write them): "
                     + ", ".join(f"{c} ({owners.get(c, 'done')})" for c in others) + ".")
    lines.append(f"Write the drafts to content/drafts/de/ and your shared file to content/research/de-{gid}.shared.md (write the shared file last: it marks the group as finished).")
    lines.append("Glossary: add a row only for keys not yet in content/de/glossary.md; other groups run in parallel, duplicates are resolved at merge.")
    print("\n".join(lines))


def table_rows(text):
    sec = text.split("## 1", 1)[1].split("## 2", 1)[0] if "## 1" in text else ""
    rows = {}
    for line in sec.splitlines():
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if line.startswith("|") and len(cells) == 4 and cells[0] not in ("Key", "") and not set(cells[0]) <= set("-: "):
            rows[cells[0]] = line.strip()
    return rows


def merge(gids):
    data = load()
    groups = [g for g in data["groups"] if g["id"] in gids]
    for g in groups:
        if state(g) != "ready":
            sys.exit(f"{g['id']} is {state(g)}, not ready")
    ids = [p for g in groups for p in g["pieces"] if not published(p)]
    check = subprocess.run([sys.executable, str(CONTENT / "research/check-de.py"), *ids], capture_output=True, text=True)
    print(check.stdout.strip())
    failed = [l.split()[1] for l in check.stdout.splitlines() if l.startswith("✗")]
    if check.returncode or failed:
        sys.exit(f"check-de failed ({' '.join(failed) or 'see above'}): fix the drafts, then merge again")
    # Glossary: first definition wins; keys already published stay as they are.
    gpath = CONTENT / "de/glossary.md"
    lines = gpath.read_text().splitlines()
    head = next(i for i, l in enumerate(lines) if l.startswith("| Key"))
    rows = {l.split("|")[1].strip(): l for l in lines[head + 2:] if l.startswith("| ")}
    added = []
    for g in groups:
        for key, row in table_rows(shared(g["id"]).read_text()).items():
            if key not in rows:
                rows[key] = row
                added.append(key)
    tail = [l for l in lines[head + 2:] if not l.startswith("| ")]
    gpath.write_text("\n".join(lines[:head + 2] + [rows[k] for k in sorted(rows, key=str.lower)] + tail) + "\n")
    subprocess.run([sys.executable, str(CONTENT / "research/apply-de-composers.py"), *(str(shared(g["id"])) for g in groups)], check=True)
    for p in ids:
        (CONTENT / f"drafts/de/{p}.md").rename(CONTENT / f"de/pieces/{p}.md")
    print(f"✓ merged {' '.join(gids)}: {len(ids)} pieces, glossary +{len(added)} ({', '.join(added) or '–'})")
    print("next: cd backend && npm run -s content:build && npm run -s fixtures")


if __name__ == "__main__":
    cmd, *args = sys.argv[1:] or ["status"]
    {"plan": lambda: plan(), "status": lambda: status(), "prompt": lambda: prompt(args[0]), "merge": lambda: merge(args)}[cmd]()
