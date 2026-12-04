# German translation batch: brief

Brief for agents translating DailyClassical content into German (de, version 1.6). One agent per group; the group's piece ids and composer ids are given in the prompt.

## Read first

1. `project-knowledge/project_information.md` §6 (content format) and **§6.7a German**: every rule there is binding.
2. Reference translations, already reviewed: every file in `content/de/pieces/` (sample sets 1 and 2: Beethoven 3, Rachmaninoff 2, Brahms Requiem, Mozart 21, Schubert Trout, Tchaikovsky 6, La Mer, Vivaldi Spring); composer values in `content/composers.yaml` (`de:` keys) and the format in `content/research/de-composers-sample-1.md`; glossary `content/de/glossary.md`. Match their voice; read at least two of them in full before you start.
3. For each piece: `content/en/pieces/<id>.md` (the source) and, only as a cross-check, `content/tr/pieces/<id>.md`.

## Write

- `content/drafts/de/<id>.md` per piece: the English file translated. Same yaml keys and order; translate `title`, `catalogue`, `key`, `hook`, `painting.title`, `painting.year`, `painting.collection`, `painting.pairing_note`; add `composer_display` after `form`, as in the published files, (= the composer's `names.de.name`); copy `composer`, `form`, numbers, `reference_recording`, `also_recommended` and `painting.artist` unchanged. Body: same sections, stops, times, bullet counts, glossary links (same keys, same order) as the English.
- `content/research/de-<group>.shared.md` (write it **last**: its existence marks the group as finished) with:
  - `## 1. Glossary (DE)`: a table `| Key | Begriff | Kurz | Definition |` with one row for every glossary key your pieces use that is **not yet** in `content/de/glossary.md` (Key = English term exactly as in `content/en/glossary.md`; Kurz ≤ ~60 characters, no full stop). Translate the English definition; keep facts.
  - `## 2. Composers (DE)`: one ```yaml block per composer in the format of `content/research/de-composers-sample-1.md` (`- id: x`, then `path.de: value` for every key that is `{en, tr}` in `content/composers.yaml`; skip composers that already have `names.de`).
  - `## 3. Decisions`: only choices §6.7a does not settle, each one line, with the alternative.
  - `## 4. Sources`: where you checked sung or quoted texts (original-language texts must be quoted from a source, never back-translated).

## Check before you finish

- `python3 content/research/check-de.py <ids…>` must print ✓ for every piece (structure, times, counts, glossary keys, straight quotes, keys).
- Keys: B-flat = B, B = H. Re-read every key.
- No straight quotes in German prose; „…“ and ’.
- Don't edit any other file; don't run git or npm.

Report: files written, check-de result, the decisions list, anything you could not verify.

## Running the batches (for the coordinating session)

The plan is `content/research/de-batches.json` (70 groups of 3, 12 waves of 6; scheduled pieces first). Progress is read from the files, so any session can resume:

1. `python3 content/research/de-batch.py status`: published / ready / partial / todo, and the next step.
2. **ready** groups: read the drafts (spot-check at least one piece per group in full, skim the rest, read every §3 decision), fix what the rules don't allow, then `de-batch.py merge <groups…>`, then `cd backend && npm run -s content:build && npm run -s fixtures`. Add new rules to §6.7a when a decision should bind later groups.
3. **partial** groups (an agent stopped, e.g. at a session limit): launch them again; the agent overwrites its drafts.
4. Next wave: one background agent per group with the text of `de-batch.py prompt <group>` as its prompt, plus "Group notes" (original-language quotes to verify, transliteration, published pieces to follow as models) and the closing self-check paragraph used in earlier waves (ask agents to list factual errors in the English under "Source errors"; fix confirmed ones in en/tr too). Launch a wave only after the previous one is merged, so later agents see the newer glossary and composer sheets.
5. Log each merged wave in `content/research/de-batches.log.md` (date, groups, notable fixes).

The user asked (4 Dec) to keep going wave after wave and to commit each merged wave on branch `german-1-6` (never marketing/ or content/drafts/).
