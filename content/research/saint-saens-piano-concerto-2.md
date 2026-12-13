# Verification: Saint-Saëns – Piano Concerto No. 2 in G minor, Op. 22

Piece id `saint-saens-piano-concerto-2`. Checked on 2026-12-13 (batch 2026-12b, group C).
Files: `content/drafts/en/saint-saens-piano-concerto-2.md`, `content/drafts/tr/saint-saens-piano-concerto-2.md`, `content/drafts/de/saint-saens-piano-concerto-2.md` (`check-de.py`: ✓).
Shared-file additions (paintings.yaml, re-time rows): `content/research/saint-saens-piano-concerto-2.shared.md`. No new glossary terms; composer `saint-saens` exists.

**How the checks were done:** Spotify embed `__NEXT_DATA__` fetched with curl from a Turkish network (2026-12-13); Deezer public API (track lists, UPC); BIS/eClassical product page; MusicWeb International review header; Qobuz album page; Wikipedia (en, fr); Palazzetto Bru Zane media base; LA Phil / Hollywood Bowl programme note (John Henken); The Met collection API; Wikimedia Commons API. Status key: OK = matches a primary or reliable source; VERIFIED = checked directly in the embed / API; UNVERIFIED = not confirmed.

## 1. Reference recording: Alexandre Kantorow / Tapiola Sinfonietta / Jean-Jacques Kantorow (BIS, 2021)

Chosen per the brief (product owner: "a recent, clean recording"; first candidate Kantorow). Complete album on Spotify, every track playable.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album | Saint-Saëns: Works for Piano & Orchestra, Spotify `2vVKUGa9CZuRkTpqV0YBVt` | Embed: 10 tracks, all credit "Alexandre Kantorow, Tapiola Sinfonietta, Jean-Jacques Kantorow"; concerto = tracks 1–3 | https://open.spotify.com/embed/album/2vVKUGa9CZuRkTpqV0YBVt | VERIFIED |
| Label / catalogue | BIS-2400 (SACD) | BIS/eClassical: "BIS-2400 SACD", EAN 7318599924007, release April 2022 (Deezer: 2022-04-01, label BIS, same UPC) | https://bis.eclassical.com/performers/kantorow-alexandre/saint-saens-piano-concertos-nos-1-2.html ; https://api.deezer.com/album/531194242 | OK |
| Recorded / venue | September 2021, Tapiola Hall, Espoo | MusicWeb header: "rec. 2018-21, Tapiola Hall, Espoo, Finland"; review text: Concerto No. 2 recorded in September 2021 | https://www.musicweb-international.com/classrev/2022/Jun/Saint-Saens-PCs-BIS2400.htm | OK (month from the review text; booklet not seen) |
| Soloist | Alexandre Kantorow, b. 20 May 1997, Clermont-Ferrand; 2019 Tchaikovsky Competition: first prize, gold medal and Grand Prix, first French winner; father Jean-Jacques Kantorow, violinist and conductor | https://en.wikipedia.org/wiki/Alexandre_Kantorow | OK |
| Cycle | Concertos 3–5: BIS-2300 (rec. 2016 and 2018, Tapiola Concert Hall), with the same orchestra and conductor; BIS-2400 completes the five | https://www.musicweb-international.com/classrev/2019/May/Saint-Saens_PCs_BIS2300.htm ; search summary of the BIS page ("capstone ... complete recording of the piano concertos") | OK |

| Track | Movement | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 1 | I. Andante sostenuto | 756786 | 12:36 | true |
| 2 | II. Allegro scherzando | 351213 | 5:51 | true |
| 3 | III. Presto | 383986 | 6:23 | true |
| | Total | 1491985 | 24:51 → `duration_min: 25` | |

(BIS's own page gives 12'30 / 5'48 / 6'12; the yaml and stops follow the Spotify durations.) Tracks 4–10 (Wedding Cake, Allegro appassionato, Concerto No. 1, Rhapsodie d'Auvergne, Africa) are all playable.

## 2. Also recommended: Bertrand Chamayou / Orchestre National de France / Emmanuel Krivine (Erato, 2018)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Spotify | `2udvYAtqbDuQN3o6EnhJE1` | "Saint-Saëns: Piano Concertos Nos 2, 5 & Piano Works", 13 tracks; concerto tracks 1–3 credit Chamayou, Krivine, Orchestre national de France; 10:14 / 5:34 / 6:37, all `isPlayable: true` | https://open.spotify.com/embed/album/2udvYAtqbDuQN3o6EnhJE1 | VERIFIED |
| Label / catalogue | Erato 9029563426 | Gramophone and search summaries: Erato 90295 63426, barcode 0190295634261; Deezer: Warner Classics, 2018-09-07, UPC 190295634254 (another barcode of the same release) | https://gramophone.co.uk/review/saint-saens-piano-concertos-lortie-chamayou ; https://api.deezer.com/album/72282032 | OK |
| Recorded / venue | December 2017 and April 2018, Auditorium de Radio France | Qobuz: recorded 4–7 December 2017 and 19–20 April 2018, Auditorium Radio France, Paris (for the album; which sessions were the concertos is not stated) | https://www.qobuz.com/be-nl/album/saint-sans-piano-concertos-nos-2-5-piano-works/ozwwpzksjoqmb | OK (album-level) |
| Award | Gramophone Award 2019, Recording of the Year and Concerto | https://gramophone.co.uk/awards/gramophone-classical-music-awards-2019/recording-of-the-year-concerto-award | OK (not in the guide) |

## 3. Painting: *Marie Joséphine Charlotte du Val d'Ognes* (The Met, 1801)

**Product owner's decision (coordinator message, 13 Dec):** use this painting as final; do not mention the painter, the Villers name or the dedication link in the guide or the `pairing_note`; the pairing note stands on the painting alone. Done: the prose (EN/TR/DE) names neither the painter nor the dedicatee. The yaml field `painting.artist` still reads "Marie-Denise Villers", because it is the credit the app shows and the Met's attribution; drop or change it at merge if the decision covers that field too.

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Object | "Marie Joséphine Charlotte du Val d'Ognes (1786–1868)", Marie Denise Villers (French, Paris 1774–1821 Paris (?)), 1801, oil on canvas, 161.3 × 128.6 cm, Bequest of Isaac D. Fletcher, 1917, 17.120.204, `isPublicDomain: true` | https://collectionapi.metmuseum.org/public/collection/v1/objects/437903 ; https://www.metmuseum.org/art/collection/search/437903 | VERIFIED |
| Image | `File:Portrait_of_Charlotte_du_Val_d'Ognes,_attributed_to_Marie-Denise_Villers.jpg`, 5000 × 6250, {{PD-old-70}}; Met Open Access CC0 | https://commons.wikimedia.org/wiki/File:Portrait_of_Charlotte_du_Val_d%27Ognes,_attributed_to_Marie-Denise_Villers.jpg | OK |
| **Reuse clash** | **This painting is already in `content/paintings.yaml` as the painting of `beethoven-violin-concerto`** (switched there at merge on 11 Oct 2026; published in en/tr/de). §6.3 says "Do not reuse a painting". Kept as first choice because the product owner decided so; the merge must either accept the duplicate or move Beethoven's concerto to another painting (its research note lists alternatives) | `content/paintings.yaml` (key `beethoven-violin-concerto`) | FLAG |
| Pairing | Written to differ from the Beethoven note (which speaks of stillness, concentration and the violin's line): here the poise and luminous clarity of a French portrait and the salon world of the concerto. A further true link, not used: the sitter died in 1868, the year of the concerto (Met title) | – | OK |

**The dedication (research only; not in the guide).** The first edition (G. Hartmann, Paris, 1868; IMSLP) is dedicated "à Madame A. de Villers, née de Haber" (en/fr Wikipedia; IMSLP). The dedicatee is almost certainly **Clémence de Haber**, daughter of Maurice de Haber and granddaughter of the banker Baron Salomon von Haber, who in 1844 married **Auguste Legrand de Villers** (1816–1890), a financier, treasury official and from 1868 a regent of the Banque de France (fr.wikipedia, "Auguste Legrand de Villers"). In French usage of the time, "Madame A. de Villers" is a married woman named after her husband's first name, Auguste; and "de Villers" was added to the family name Legrand only in 1861, by court decision, after the family's commune of origin. This identification is an inference from the matching names (no source found that names her in connection with Saint-Saëns). **No family link to the painter:** Marie-Denise Villers was born Marie-Denise Lemoine (1774–1821) and took the name of her husband, the architecture student Michel-Jean-Maximilien Villers; the Legrand de Villers name is unrelated and only dates from 1861. So the shared name is a coincidence.
Sources: https://fr.wikipedia.org/wiki/Auguste_Legrand_de_Villers ; https://imslp.org/wiki/Piano_Concerto_No.2,_Op.22_(Saint-Sa%C3%ABns,_Camille) ; https://fr.wikipedia.org/wiki/Concerto_pour_piano_no_2_de_Saint-Sa%C3%ABns ; https://en.wikipedia.org/wiki/Marie-Denise_Villers.

## 4. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Rubinstein in Paris in 1868 wanted to make his Paris conducting debut with Saint-Saëns as soloist; date about three weeks away; concerto finished in 17 days | Henken, LA Phil note: https://www.hollywoodbowl.com/musicdb/pieces/2750/piano-concerto-no-2 ; Bru Zane: https://bruzanemediabase.com/en/node/1858 ; Wikipedia ("three weeks") | OK |
| Premiere 13 May 1868, Salle Pleyel, Saint-Saëns soloist, Rubinstein conducting | Henken; Bru Zane (Salle Pleyel); Wikipedia | OK |
| Little time to practise; not a success at first | Henken ("did not have enough time to practice"); Wikipedia | OK |
| Saint-Saëns's account: only the Scherzo well received at once; first part "incoherent", finale "a complete failure" | Bru Zane (quoting Saint-Saëns, in English translation) | OK (paraphrased, not quoted, in all three languages; French original not checked) |
| Later very popular | Bru Zane ("at one point rivaling Grieg's piano concerto") | OK |
| No slow movement; tempos rise movement by movement; "a symphony without its first movement" | Henken; Wikipedia; Bru Zane | OK |
| "begins with Bach and ends with Offenbach", attributed to Zygmunt Stojowski | Wikipedia (Stojowski); Bru Zane ("a contemporary critic"). Stojowski was born in 1870, so not a critic of 1868: the guide says "attributed to" | OK (attribution cautious) |
| I opens with a solo piano prelude/cadenza in the style of a Bach fantasia; orchestra then enters; main theme by the soloist; main theme returns fortissimo, then a long cadenza; Bach-like opening returns in the coda, orchestra creeps in | Wikipedia; Henken ("The movement ends with another cadenza. The orchestra creeps in as the soloist returns to the opening material") | OK |
| Theme said to come from Fauré's abandoned *Tantum ergo* (a student work) | Wikipedia; Bru Zane; Henken ("said to derive from an exercise by Gabriel Fauré") | OK as tradition ("is said to") |
| I sonata form, G minor; II E-flat major, sonata form, *leggieramente*; III G minor, sonata form | Wikipedia | OK |
| II opens with a soft plucked chord in the strings and a brief timpani figure; cheerful piano tune; second theme first heard in bassoons and low strings | Henken | OK |
| III: tarantella (Henken, Bru Zane) / saltarello (Wikipedia), strong triplet figure; four bars of rumbling introduction begun by the soloist, which returns many times; ends in a whirlwind of G minor arpeggios | Henken; Wikipedia; Bru Zane | OK (the guide gives both dance names) |
| Instrumentation includes timpani (and cymbals per Wikipedia) | Wikipedia; Henken | OK |

Not confirmed without the score: the "second theme" of I (≈ 4:30) and of III (≈ 1:00) as described (calmer/brighter melody; piano decorating). Both are standard for the movements' sonata forms (Wikipedia), but the character words are generic and should be checked by ear. Metre column omitted.

## 5. Re-time (all stops are ≈; derived from the programme notes, the movements' forms and the exact track lengths, not heard; Kantorow is broad in I: 12:36 against 10:14 for Chamayou)

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Andante sostenuto | 12:36 | 0:00, 1:55, 2:30, 3:30–4:30, 4:30, 5:45–8:00, 8:30, 9:45–11:30, Last minute | Length of the opening prelude (orchestra ≈ 1:55, ± 30 s; MusicWeb notes Kantorow "lingers" in the opening bars); second theme ≈ 4:30 and the climax ≈ 8:30 (± 1 min); cadenza ≈ 9:45 |
| II Allegro scherzando | 5:51 | 0:00, 0:05, 1:00, 1:45–3:00, 3:00, 4:00, Last 30 seconds | Second theme ≈ 1:00 and the return ≈ 3:00 (± 30 s) |
| III Presto | 6:23 | 0:00, 0:10, 1:00, 2:00, 2:15–3:45, 4:00, Last minute | Second theme ≈ 1:00 and the rumble's return ≈ 2:00; recapitulation ≈ 4:00 (± 30 s) |
