#!/usr/bin/env python3
"""Insert German composer values into content/composers.yaml (German localization, 1.6).

    python3 content/research/apply-de-composers.py content/research/de-composers-sample-1.md [more.md …]

Each input holds ```yaml blocks, one per composer:

    - id: brahms
      names.de: { name: Johannes Brahms, short: Brahms, short_genitive: Brahms’ }
      nationality.de: deutsch
      facts.born.de: "7. Mai 1833, Hamburg"
      bio.de: |-
        Paragraph …

        Paragraph …
      portrait.title.de: "Johannes Brahms"

A path's parent is found inside that composer's entry. Inline maps (`{ en: …, tr: … }`) get
`, de: …` before the closing brace; block maps get a `de:` line after their last child (block
scalars re-indented). Values are copied as written, so quote them in the input where YAML needs it.
An existing `de` is left alone and reported. Edits are text-only: comments and layout stay.
"""
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
COMPOSERS = os.path.join(ROOT, "content", "composers.yaml")


def snippets(text):
    """{composer id: [(path parts, value lines)]} from the input's yaml blocks."""
    out = {}
    for block in re.findall(r"```yaml\n(.*?)```", text, re.S):
        lines = block.split("\n")
        head = re.match(r"- id:\s*(\S+)", lines[0])
        if not head:
            continue
        items, i = [], 1
        while i < len(lines):
            line = lines[i]
            m = re.match(r"^  ([a-z_]+(?:\.[a-z_]+)*\.de):\s?(.*)$", line)
            if not m:
                i += 1
                continue
            path, value = m.group(1).split("."), m.group(2)
            if value in ("|-", "|", ">-"):
                body, i = [], i + 1
                while i < len(lines) and (lines[i].startswith("    ") or lines[i].strip() == ""):
                    body.append(lines[i][4:] if lines[i].strip() else "")
                    i += 1
                while body and not body[-1]:
                    body.pop()
                items.append((path, [value] + body))
                continue
            items.append((path, [value]))
            i += 1
        out[head.group(1)] = items
    return out


def indent(line):
    return len(line) - len(line.lstrip(" "))


def find_parent(lines, start, end, parents):
    """Line index of the key at the end of `parents` (e.g. ["facts", "born"]) in lines[start:end]."""
    lo, hi, level = start, end, 2
    idx = None
    for key in parents:
        idx = next((j for j in range(lo, hi) if indent(lines[j]) == level and re.match(rf"^\s*{key}:", lines[j])), None)
        if idx is None:
            return None
        lo, hi = idx + 1, block_end(lines, idx, hi)
        level += 2
    return idx


def block_end(lines, idx, hi):
    """First line after the block that starts at idx (trailing blank lines excluded)."""
    base, j, last = indent(lines[idx]), idx + 1, idx
    while j < hi:
        if lines[j].strip() and indent(lines[j]) <= base:
            break
        if lines[j].strip():
            last = j
        j += 1
    return last + 1


def apply(lines, cid, items, report):
    start = next((i for i, l in enumerate(lines) if re.match(rf"^- id: {re.escape(cid)}\s*$", l)), None)
    if start is None:
        report.append(f"{cid}: not in composers.yaml")
        return lines
    end = next((i for i in range(start + 1, len(lines)) if lines[i].startswith("- id:")), len(lines))
    done = []
    for path, value in items:
        parents = path[:-1]
        p = find_parent(lines, start + 1, end, parents)
        if p is None:
            report.append(f"{cid}: {'.'.join(parents)} not found")
            continue
        line = lines[p]
        if re.search(r"\{.*\}\s*$", line):  # inline map
            if re.search(r"[{,]\s*de:", line):
                report.append(f"{cid}: {'.'.join(path)} exists")
                continue
            lines[p] = re.sub(r"\s*\}\s*$", f", de: {value[0]} }}", line)
        else:
            stop = block_end(lines, p, end)
            if any(re.match(r"^\s*de:", lines[j]) and indent(lines[j]) == indent(line) + 2 for j in range(p + 1, stop)):
                report.append(f"{cid}: {'.'.join(path)} exists")
                continue
            pad = " " * (indent(line) + 2)
            new = [f"{pad}de: {value[0]}"] + [(pad + "  " + v) if v else "" for v in value[1:]]
            lines[stop:stop] = new
            end += len(new)
        done.append(".".join(parents))
    report.append(f"{cid}: +de {', '.join(done)}")
    return lines


def main(paths):
    lines = open(COMPOSERS, encoding="utf-8").read().split("\n")
    report = []
    for path in paths:
        for cid, items in snippets(open(path, encoding="utf-8").read()).items():
            lines = apply(lines, cid, items, report)
    open(COMPOSERS, "w", encoding="utf-8").write("\n".join(lines))
    print("\n".join(report))


if __name__ == "__main__":
    main(sys.argv[1:])
