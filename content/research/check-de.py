#!/usr/bin/env python3
"""Structural check of German piece drafts against the English pieces (German localization, 1.6).

    python3 content/research/check-de.py [<id> …]     (default: every content/drafts/de/*.md)

Per piece: same headings count, same movements, same stop times in the same order, same bullet
and numbered-item counts per section, glossary links whose key exists in content/en/glossary.md,
German labels present, no straight double quotes in prose, and a few German key spellings
(`B-Dur`/`H-Dur` flagged for a second look against the English key). Exit 1 on any problem.
"""
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
C = os.path.join(ROOT, "content")
LABELS = ["### Überblick", "### Sätze", "**Zusammenfassung.**", "**Hauptgedanken**", "**Hörstationen**"]


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def body(text):
    return re.sub(r"```yaml\n.*?```", "", text, flags=re.S)


def sections(text):
    """[(heading, text)] split at ### headings."""
    parts = re.split(r"^(### .*)$", body(text), flags=re.M)
    return [(parts[i].strip(), parts[i + 1]) for i in range(1, len(parts), 2)]


def stop_times(sec):
    rows = [l for l in sec.split("\n") if l.startswith("|") and not re.match(r"^\|\s*-", l)]
    times = []
    for r in rows:
        first = r.strip("|").split("|")[0].strip()
        if re.match(r"^[\d:–≈ ]+$", first):
            times.append(first)
    return times


def counts(sec):
    bullets = len(re.findall(r"^- ", sec, re.M))
    numbered = len(re.findall(r"^\d+\. ", sec, re.M))
    rows = len([l for l in sec.split("\n") if l.startswith("|") and not re.match(r"^\|\s*-", l)])
    return bullets, numbered, rows


def glossary_keys():
    text = read(os.path.join(C, "en", "glossary.md"))
    return {l.split("|")[1].strip().lower() for l in text.split("\n") if l.startswith("|") and not re.match(r"^\|\s*-", l)}


def check(pid, keys):
    problems = []
    de_path = os.path.join(C, "drafts", "de", f"{pid}.md")
    if not os.path.exists(de_path):
        de_path = os.path.join(C, "de", "pieces", f"{pid}.md")
    en_path = os.path.join(C, "en", "pieces", f"{pid}.md")
    if not os.path.exists(en_path):  # a new piece: its English is still a draft
        en_path = os.path.join(C, "drafts", "en", f"{pid}.md")
    de, en = read(de_path), read(en_path)
    sde, sen = sections(de), sections(en)
    if len(sde) != len(sen):
        problems.append(f"{len(sde)} ### sections, English has {len(sen)}")
    for (hd, td), (he, te) in zip(sde, sen):
        rd, re_ = re.match(r"### ([IVX]+)\.", hd), re.match(r"### ([IVX]+)\.", he)
        if bool(rd) != bool(re_) or (rd and rd.group(1) != re_.group(1)):
            problems.append(f"heading mismatch: {hd!r} vs {he!r}")
        if stop_times(td) != stop_times(te):
            problems.append(f"{hd}: stop times differ\n      de {stop_times(td)}\n      en {stop_times(te)}")
        cd, ce = counts(td), counts(te)
        if cd != ce:
            problems.append(f"{hd}: bullets/numbered/table rows {cd}, English {ce}")
    english_labels = {"**Hauptgedanken**": "**Main ideas**", "**Zusammenfassung.**": "**Summary.**"}
    for label in LABELS:
        if label in english_labels and english_labels[label] not in en:
            continue  # the English piece has no such section either
        if label not in de:
            problems.append(f"label missing: {label}")
    for k in re.findall(r"\[\[([^\]|]+)(?:\|[^\]]*)?\]\]", de):
        if k.lower() not in keys:
            problems.append(f"glossary key not in English glossary: {k}")
    if de.count("[[") != en.count("[["):
        problems.append(f"glossary links: {de.count('[[')}, English {en.count('[[')}")
    for line in body(de).split("\n"):
        if '"' in line:
            problems.append(f"straight quote in prose: {line.strip()[:80]}")
    yaml_block = re.search(r"```yaml\n(.*?)```", de, re.S)
    for line in (yaml_block.group(1).splitlines() if yaml_block else []):
        m = re.match(r"^\s*[a-z_]+:\s+(.+)$", line)
        value = re.split(r"\s+#", m.group(1))[0] if m else ""
        if m and value[0] not in "\"'{[|>#" and ": " in value:
            problems.append(f"yaml: quote this value (it contains ': '): {line.strip()[:70]}")
    en_key = re.search(r"^key:\s*(.+)$", en, re.M)
    de_key = re.search(r"^key:\s*(.+)$", de, re.M)
    if en_key and de_key:
        ek, dk = en_key.group(1).strip(), de_key.group(1).strip()
        m = re.match(r"([A-G])(-flat|-sharp)? (major|minor)", ek)
        if m:
            note, acc, mode = m.groups()
            name = {"": note, "-flat": {"B": "B", "E": "Es", "A": "As"}.get(note, note + "es"), "-sharp": note + "is"}[acc or ""]
            if note == "B" and not acc:
                name = "H"
            expect = (name.capitalize() + "-Dur") if mode == "major" else (name.lower() + "-Moll")
            if dk.split(" (")[0] != expect:  # "cis-Moll (endet in D-Dur)" keeps the English note
                problems.append(f"key: {dk!r}, expected {expect!r} for {ek!r}")
    return problems


def main(ids):
    if not ids:
        d = os.path.join(C, "drafts", "de")
        ids = sorted(f[:-3] for f in os.listdir(d) if f.endswith(".md")) if os.path.isdir(d) else []
    keys, bad = glossary_keys(), False
    for pid in ids:
        problems = check(pid, keys)
        print(f"{'✓' if not problems else '✗'} {pid}")
        for p in problems:
            print(f"    {p}")
        bad |= bool(problems)
    sys.exit(1 if bad else 0)


if __name__ == "__main__":
    main(sys.argv[1:])
