# Batch brief: Bestecinin Serüveni (The Composer's Journey), December 2026

The owner approved the pilot's tone and format on 12 Dec 2026. Every agent writing Serüven content reads this brief first.

## What to read
1. **Template (follow it exactly):** `content/drafts/quiz-seruven-pilot/seruven-beethoven.md`, plus its `sources.md`. Same headings, same card structure, same per-card fields:
   - EN / TR / DE text
   - Status: D / P / L
   - Visual
2. **Product plan and decisions:** `project-knowledge/quiz-ve-seruven-arastirma.md`.
3. **Writing rules:** `project-knowledge/project_information.md` §6 (6.3, 6.5, 6.7 Turkish, 6.7a German) and §8.6.
   - No invented anecdotes; legends are told as legends.
   - Every claim must be checked against reputable sources.
   - Turkish body text uses the polite form. Serüven stays polite; only the quiz uses "sen".
   - Typography: ’ “ ” · – …
4. **Illustration prompt format:** `design/quiz-seruven/ILLUSTRATION-PROMPTS.md` §1 (style guide) and §2 (scenes A–D). The hook card's illustration prompt must use the same blocks as those scenes:
   - SCENE, MOOD, LIGHT, COMPOSITION, RED (exactly one red element)
   - A reference list of period-appropriate public-domain portraits: Commons file page plus the age shown
   - Write only the scene part. The style, framing and negative blocks are added automatically.
   - Not part of the hook prompt: no text in images, top 30% calm, no legible notation.
5. **Composer facts:** `content/composers.yaml`, the composer's pieces in `content/en/pieces/`, and the notes in `content/research/`.

## Format rules
- **One "moment":**
  - 6–9 cards, each 25–45 words (EN).
  - 200–350 words EN in total, from the hook to "Listen now".
  - Card order: Hook → Narrative ×3–6 → Quote (optional, only from a PD translation or the original language, with the original line) → "Listen now" → Sources.
- **Moment order:** chronological within each composer. The first moment of each composer is marked "Free moment" (the free one).
- **"Listen now"** links a piece id that exists in `content/en/pieces/`. Prefer a piece that is tied to the moment. If none is, use the composer's most fitting piece.
- **Visuals:**
  - ILLUSTRATION only on the hook card.
  - Other cards: ARCHIVE (Commons file page, licence and pixel size checked), APP (an image already in `composers.yaml` / `paintings.yaml`), or none.
  - Do not download files.
- **Turkish names:** composers.yaml spellings and genitives (Beethoven’ın, Çaykovski’nin…), plus "Napolyon".
- **Twentieth-century composers and translations still in copyright:** paraphrase and cite; quote at most one short line.
- **Myth or fact items:** 3 cards (claim, verdict, why/sources), like item D in the pilot.

## Output
- One file per composer: `content/drafts/seruven/<composer-id>.md`.
- One file per myth group: `content/drafts/seruven/myths-<n>.md`.
- Sources go at the end of the same file, under `## Sources`, with URLs and statuses, PD notes and open points.
- Do not edit any other file, do not commit, do not run builds, do not touch databases.

## Assignments (wave 1, Tier A: about 7 moments each)
Suggested topics come from the research; replace any topic that turns out to be weak or poorly documented.

| Composer id | Count | Suggested moments |
|---|---|---|
| beethoven | 4 new (pilot already has Heiligenstadt, Eroica, Ninth) | Bonn youth and the Vienna move / meeting Haydn; "Immortal Beloved" letter 1812; the conversation books and deafness in daily life; Fidelio's three versions; Schubert at his funeral 1827 (or another strong one) |
| mozart | 7 | Child prodigy tour, the London sonatas; copying Allegri's *Miserere* from memory 1770; the "Bäsle" letters; his mother's death in Paris 1778; dismissed by Colloredo 1781; *Figaro* / Prague success; Requiem commission and death, plus the "pauper's grave" correction |
| bach | 7 | Arnstadt brawl with Geyersbach 1705; the 400 km walk to Buxtehude; Weimar arrest 1717; the Marchand duel (P); Leipzig: Thomaskantor, quarrels with the council; Frederick the Great and the *Musical Offering* 1747; the eye operations and death 1750 |
| tchaikovsky | 7 | Law clerk turned composer; Nikolai Rubinstein's attack on Piano Concerto 1 (1874); von Meck's letters, never meeting; the 1877 marriage; the Fourth Symphony "fate" programme letter; Carnegie Hall opening 1891; the Pathétique premiere and death (cholera vs. legend, told carefully) |
| brahms | 7 | Hamburg childhood playing in taverns (P, told carefully); meeting the Schumanns 1853 and "Neue Bahnen"; Robert's breakdown and Clara; the 21-year First Symphony ("giant's footsteps"); German Requiem after his mother's death; friendship with Joachim and the rift; burning drafts and his last years |
| schubert | 7 | *Erlkönig* in one afternoon and Goethe's silence; the Schubertiades; the "Unfinished" left in Hüttenbrenner's drawer; illness 1823; Beethoven's funeral, Schubert as torchbearer; the only public concert, March 1828; last weeks and *Winterreise* proofs |
| haydn | 7 | Choirboy in Vienna, expelled; 30 years at Esterházy; the *Farewell* Symphony 1772; meeting Mozart ("the greatest composer known to me"); London triumph with Salomon; the *Surprise* (P); his skull stolen 1809 and returned 1954 |
| mahler | 7 | Converting to take the Vienna Opera; the summer composing huts; marrying Alma and the "ban" letter; the 1907 "three blows"; New York; the Freud walk in Leiden 1910; the Eighth premiere 1910 and the "curse of the ninth" (as myth) |

Waves 2 and 3 (Tier B, 3–4 moments each; Tier C, 1 each; myth items) follow the same brief and get their own table later.

## Owner decisions after wave 1 (12 Dec)
- **"Listen now" may link a piece that isn't scheduled yet.** The app hides the button until the piece is published. Choose the piece that fits the moment best, as long as it exists in `content/en/pieces/`; the schedule doesn't matter.
- **Sensitive topics** (suicide theories, illness, mental health, scandal) **stay**: tell them carefully, mark the status, no sensationalism.
- **Each hook prompt gets one more line, `PERIOD:`**, giving place and decade (e.g. "PERIOD: Paris, 1910s"). The image pipeline puts this line in place of the style block's fixed "Vienna, early 19th century".
- If a composer's first moment comes before an already-planned one, the first one chronologically is the free one.

## Wave 2 (Tier B: 3–4 moments each)
Same template, rules and output (`content/drafts/seruven/<id>.md`). Pick the strongest, best-documented moments; avoid duplicating what the app's piece texts already tell at length.

Twentieth-century composers whose letters and memoirs are still in copyright (Shostakovich, Prokofiev, Rachmaninoff, Sibelius, Ravel, Elgar): paraphrase and cite. Testimony (Volkov) is disputed and may only be mentioned as disputed.

| Composer ids | Moments |
|---|---|
| mendelssohn, schumann | 4 + 4 |
| chopin, liszt | 4 + 4 |
| dvorak, grieg | 3 + 3 |
| shostakovich, prokofiev | 4 + 3 |
| rachmaninoff, sibelius | 4 + 3 |
| ravel, debussy | 3 + 4 |
| elgar, saint-saens | 3 + 3 |
| bruckner, handel | 3 + 4 |

## Wave 3: one moment for every remaining composer, plus "Myth or fact?" items
**Composers.** Every composer in `composers.yaml` not covered in waves 1–2 gets exactly ONE moment, marked "Free moment".
- Pick that composer's single strongest, best-documented story, ideally tied to a piece in the catalogue.
- Output: `content/drafts/seruven/<id>.md`, same template.
- 20th-century composers (copyright): paraphrase and cite.

| Group | Composer ids |
|---|---|
| 1 | vivaldi, corelli, albinoni, pachelbel, allegri, tallis, palestrina |
| 2 | pergolesi, boccherini, salieri, rossini, berlioz, bizet, lalo |
| 3 | smetana, borodin, mussorgsky, rimsky-korsakov, franck, faure, bruch |
| 4 | wagner, dukas, respighi, holst, vaughan-williams, falla, rodrigo |
| 5 | stravinsky, schoenberg, bartok, gershwin, barber, khachaturian, erkin |

**Myths.**
- Output: `content/drafts/seruven/myths.md`.
- About 15 items. Each item has 3 cards (claim, verdict, why/sources), with EN/TR/DE, status and an illustration prompt for the claim card (PERIOD line included). Same model as item D of the pilot.
- The pilot's "Fate knocks at the door" item goes first, copied unchanged from `content/drafts/quiz-seruven-pilot/seruven-beethoven.md`.
- Suggested topics:
  1. Salieri poisoned Mozart
  2. Albinoni's Adagio is by Albinoni
  3. "Für Elise" was written for Therese Malfatti
  4. The "Mozart effect" makes babies smarter
  5. Mozart wrote without ever correcting
  6. The curse of the ninth
  7. Paganini sold his soul
  8. The Rite of Spring premiere was a full riot
  9. Bach was forgotten until Mendelssohn
  10. Pachelbel's Canon was famous in his lifetime
  11. Allegri's Miserere was a papal secret
  12. Chopin's "Minute Waltz" lasts a minute
  13. Vivaldi wrote the same concerto 500 times (Stravinsky's/Dallapiccola's quip)
  14. Beethoven used an ear trumpet to compose
  15. The 1812 Overture's cannons at the premiere

  Replace any topic that's weak, and don't repeat a verdict that a wave 1–2 moment already gives in full.

## Wave 4 (13 Dec): one more moment for 51 composers, plus 4 myths
The owner approved about 55 new illustrations (Higgsfield credits). Every new moment is a **second, third… moment for a composer who already has some**. Same template, rules and visuals as waves 1–3.

**Where to write.**
- Append to the composer's existing file `content/drafts/seruven/<id>.md`. Do not touch the existing moments or their cards.
- The new moment gets the next free letter: B after A, E after D, and so on. Its heading has the same shape as the others.
- Put it in chronological order among the file's moments. If it comes before an existing moment, place it before that moment in the file, but keep the letters already in use.
- The new moment is **not** the free one: keep the existing "Free moment" marker where it is, and don't mark the new one free.
- Add its sources at the end of the existing `## Sources` section, under `### Wave 4 – <letter>`.
- Add the word count line for the new moment next to the existing one in the file header.

**What to pick.**
- The composer's strongest, best-documented story that the file's existing moments and the app's piece texts (`content/*/pieces/<id>.md`, `content/composers.yaml` bio) don't already tell.
- Ideally tied to a different piece than the existing moments' "Listen now".
- If no well-documented second story exists, don't invent one. Write `**Wave 4: no moment**` with a two-line reason in the file header and stop for that composer.

**Myths.**
- Append four items (letters T, U, V, W) to `content/drafts/seruven/myths.md`, same 3-card model.
- Suggested topics:
  - T: the king stood for the *Hallelujah* chorus (Handel)
  - U: Chopin's heart is buried in Warsaw (Chopin)
  - V: Ravel thought *Boléro* his best work (Ravel)
  - W: "Lisztomania": women fainted at Liszt's recitals (Liszt)
- Check the existing items D–S for overlap and the composers' moments for verdicts already given in full; replace a weak topic and say so.

| Group | Composer ids (one new moment each) |
|---|---|
| 1 | vivaldi, corelli, albinoni, pachelbel, allegri, tallis, palestrina |
| 2 | pergolesi, boccherini, salieri, rossini, berlioz, bizet, lalo |
| 3 | smetana, borodin, mussorgsky, rimsky-korsakov, franck, faure, bruch |
| 4 | wagner, dukas, respighi, holst, vaughan-williams, falla, rodrigo |
| 5 | stravinsky, schoenberg, bartok, gershwin, barber, khachaturian, erkin |
| 6 | bruckner, dvorak, elgar, grieg, prokofiev, ravel, saint-saens, sibelius |
| 7 | chopin, debussy, handel, liszt, mendelssohn, rachmaninoff, schumann, shostakovich |
| 8 | myths T–W |
