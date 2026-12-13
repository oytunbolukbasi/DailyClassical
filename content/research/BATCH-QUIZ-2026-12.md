# Batch brief: quiz question pool, December 2026

The owner approved the quiz format on 12 Dec 2026. The pool will be about 1,300 questions:
- about 5 per piece × 217 pieces (`content/drafts/quiz/pieces/`)
- about 300 general questions (`content/drafts/quiz/general/`)

The pool feeds the daily quiz: Q1 comes from the day's piece, Q2–Q5 from the rest of the pool. It also feeds the premium quick quiz and the archive.

## Read first
- **Product decisions:** `project-knowledge/quiz-ve-seruven-arastirma.md` §1 and §5, plus "Tur 2 sonrası kararlar".
- **Pilot questions** (tone and depth; their markdown format is NOT the output format): `content/drafts/quiz-seruven-pilot/quiz-2026-12-16.md` and `quiz-2026-12-17.md`.
- **Writing rules:** `project-knowledge/project_information.md` §6 (6.3, 6.5, 6.7 Turkish, 6.7a German).

## Hard rules
1. **Facts come from the app first.**
   - Every per-piece question must be answerable from, and checked against, `content/en/pieces/<id>.md` and `content/research/<id>.md` (if present).
   - TR/DE names and titles follow `content/tr|de/pieces/<id>.md` and `content/composers.yaml`, exactly as the app writes them.
   - Add an outside fact only with a reputable URL in `source`.
   - No invented anecdotes; legends are told as legends ("Myth or fact?" exists for this).
2. **Turkish addresses the player as "sen"** (quiz only), e.g. "Besteciyi bul", "Sırala", "Hangisi?". Never "siz" forms.
   - German uses "du" in the quiz, e.g. "Wer ist es?", "Bring … in die richtige Reihenfolge".
   - English is plain.
   - Typography: ’ “ ” · – …
3. **Fair distractors.**
   - The three wrong options must be plausible and unambiguously wrong.
   - No trick wording, no "all of the above", no negatives ("Which is NOT…").
   - One clearly correct answer.
4. **Difficulty mix per piece:** about 3 `friendly`, 1–2 `medium`, at most 1 `hard`.
   - `friendly` is answerable by anyone who read today's piece page.
5. **Length.**
   - prompt ≤ 160 characters (EN)
   - options ≤ 40 characters each
   - `fact` (the "Did you know" line shown after answering) is 1 sentence, ≤ 200 characters, and adds something new rather than repeating the answer
6. **No audio questions.** No questions that need listening.

## Formats (`format` field)
| format | What it is | Fields |
|---|---|---|
| `four` | Classic, 4 options | `options` (4), `answer` (0-based index) |
| `myth` | Myth or fact? | `answer: myth` or `fact`, plus `verdict` (1 short sentence, shown with the result) |
| `timeline` | Put 4 items in order (earliest first) | `items` (4, in CORRECT order), each with `year` and an optional `piece` id |
| `portrait` | Portrait unblurs; name the composer (3 guesses) | `image` (key from `composers.yaml` or a Commons file page), `clue`, `options` (4), `answer` |
| `painting` | Which piece does this app painting go with? | `image` (`content/paintings.yaml` id or the piece's painting), `options` (4 pieces), `answer` |
| `letter` | Who wrote this letter or line? | `quote` (PD original or PD translation; ≤ 200 characters), `options` (4 composers), `answer` |

Per piece, use mostly `four`, plus a `myth` or `painting` where natural. Portraits and timelines mostly go in the general pool.

## Output format (YAML, one file per piece)
`content/drafts/quiz/pieces/<piece-id>.yaml`:

```yaml
piece: bach-brandenburg-concerto-5
questions:
  - id: bach-brandenburg-concerto-5-q1
    format: four
    difficulty: friendly
    prompt:
      en: "In the Brandenburg Concerto No. 5, one instrument starts in the background and ends up playing alone for minutes. Which one?"
      tr: "5. Brandenburg Konçertosu’nda bir çalgı arka planda başlıyor ve sonunda dakikalarca tek başına çalıyor. Hangisi?"
      de: "Im Brandenburgischen Konzert Nr. 5 beginnt ein Instrument im Hintergrund und spielt am Ende minutenlang allein. Welches?"
    options:
      - { en: Flute, tr: Flüt, de: Flöte }
      - { en: Violin, tr: Keman, de: Violine }
      - { en: Harpsichord, tr: Klavsen, de: Cembalo }
      - { en: Cello, tr: Viyolonsel, de: Violoncello }
    answer: 2
    fact:
      en: "Bach probably played the part himself, perhaps on a new harpsichord bought for the Köthen court in 1719."
      tr: "…"
      de: "…"
    links: [bach-brandenburg-concerto-5]
    source: "app: content/en/pieces/bach-brandenburg-concerto-5.md"
```

- **Prompts need no "today's" wording.** The app adds "Today's piece:" when the question is Q1.
- **Unique ids:** `<piece-id>-q<n>`.
- **Valid YAML:** quote strings that contain `:` or `#`. Run `python3 -c "import yaml,sys; yaml.safe_load(open(sys.argv[1]))" file` on each file. If PyYAML is missing, check with `ruby -ryaml -e 'YAML.load_file(ARGV[0])'`.

## General pool
`content/drafts/quiz/general/<topic>.yaml` has the same schema, with `piece:` replaced by `topic:`.

Topics:
- `composers`: lives, nationalities, teachers, contemporaries; uses composers.yaml
- `portraits`: one per composer that has a portrait
- `timelines`: works or composers in order
- `periods`: periods and forms
- `glossary`: app glossary terms; `content/{en,tr,de}/glossary.md`
- `paintings`: app paintings
- `letters`: PD letters and quotes
- `myths`: famous legends; may reuse the Serüven myth topics
- `instruments`

## Don't
- Don't edit files outside your assigned output.
- Don't commit, build or touch any database.
- Don't download anything.
