# Verification: Richard Strauss – Sinfonia domestica, Op. 53

Piece id `richard-strauss-sinfonia-domestica`. Checked on 2026-12-13 (batch 2026-12b, group A).
Files: `content/drafts/en/richard-strauss-sinfonia-domestica.md`, `content/drafts/tr/richard-strauss-sinfonia-domestica.md`, `content/drafts/de/richard-strauss-sinfonia-domestica.md` (`check-de.py` ✓).
Shared-file additions: `content/research/richard-strauss-sinfonia-domestica.shared.md` (painting, no new glossary terms). The composer entry `richard-strauss` is in `content/research/richard-strauss-piano-quartet.shared.md` §3.

**How the checks were done:** Spotify embed `__NEXT_DATA__` via curl (2026-12-13); MusicBrainz API; MusicWeb International's Strauss orchestral discography (PDF); Warner Classics release page; Carnegie Hall Data Lab; en/de.wikipedia; Boston Symphony Orchestra programme note; American Symphony Orchestra note (Peter Laki); Michael Nonnenmann's article in *Die Musikforschung* (PDF, German; the most detailed source, quoting the original headings and letters). No score was used (IMSLP blocks scripts with a CAPTCHA; not bypassed).

**Title.** The first edition (Bote & Bock, 1904) reads *Symphonia domestica*; the brief, Spotify and most current programmes use *Sinfonia domestica*. The guide keeps the brief's title.

**Continuous.** Strauss's score is one movement in four connected sections (Laki: "one continuous piece, though it follows a four-movement layout"; Nonnenmann: Strauss's particell names the sections „Exposition“, „Scherzo“, „Adagio“, „Finale“). The guide says so in the big picture and in "In this recording" (the four tracks run into each other).

## 1. Reference recording: Karajan · Berliner Philharmoniker (EMI, 1973)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album / performers | Herbert von Karajan, Berliner Philharmoniker | Embed: album "R. Strauss: Ein Heldenleben, Op. 40 & Sinfonia domestica, Op. 53", tracks 10–13 credited "Richard Strauss, Herbert von Karajan, Berlin Philharmonic" | https://open.spotify.com/embed/album/2ZKd7IKkjzUYPVFfBQ6hir | VERIFIED |
| Recorded / venue | 23–25 June 1973, Salle Wagram, Paris | MusicBrainz release 9bfa97f5-9302-48a7-8d77-7a77c77597e9 (EMI Classics 4 76903 2, 2005): recording relationships "1973-06-23 – 1973-06-25", place Salle Wagram; producer Michel Glotz, balance engineer Paul Vavasseur | https://musicbrainz.org/release/9bfa97f5-9302-48a7-8d77-7a77c77597e9 | OK |
| Label / catalogue | EMI; HMV ASD 2955 (LP), Angel S-36973 (US LP) | MusicWeb discography: "EMI CLASSICS 476903-2 (2 CDs) (2005) (original LP release: HMV ASD 2955/ANGEL S-36973) (1973)" | https://musicwebinternational.com/wp-content/uploads/2023/05/Strauss-symphonies.pdf | OK (secondary) |
| Release year | 1973 | MusicWeb gives 1973 with the LP numbers; the LP sleeve was not seen; it may have appeared in early 1974 | same | UNVERIFIED (year of LP) |
| Spotify album | 2ZKd7IKkjzUYPVFfBQ6hir | product owner's choice; Warner Classics release page (20 Feb 2026) links to it | https://www.warnerclassics.com/release/r-strauss-ein-heldenleben-op-40-sinfonia-domestica-op-53 | VERIFIED |

| Track | Spotify title | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 10 | Sinfonia domestica, Op. 53: Thema I. Bewegt - Thema II. Sehr lebhaft - Thema III. Ruhig | 316373 | 5:16 | true |
| 11 | Scherzo. Munter - Wiegenlied. Mässig langsam | 715973 | 11:55 | true |
| 12 | Adagio. Langsam | 774120 | 12:54 | true |
| 13 | Finale. Sehr lebhaft | 818280 | 13:38 | true |
| | Total | 2624746 | 43:45 → `duration_min: 44` | |

Tracks 1–9 are Karajan's 1974 EMI *Ein Heldenleben*; all 13 tracks `isPlayable: true`. The MusicBrainz EMI CD has the same Scherzo length (715973 ms) and near-identical others (317800/775133/827333: the 2026 remaster trims silence), so this is the same 1973 recording.

**Movement table.** Four tracks = four sections, each with the German tempo words of the score as Spotify gives them (Mässig spelt Mäßig). Titles: "The family" (Strauss's „Exposition“, introducing the three themes), "Scherzo and Lullaby" (Scherzo + „Wiegenlied“), "Adagio", "Finale". No Key column: the work moves constantly; the yaml key F major is the husband's key and the key of the ending.

**Also recommended:** none. Spotify search was not available from this session; MusicBrainz gives no Spotify links for other recordings of the work. Candidates to check by hand: Sawallisch/Philadelphia Orchestra (EMI 5 55185 2); Kempe/Staatskapelle Dresden (EMI); Szell/Cleveland Orchestra (CBS/Sony).

## 2. Painting: Carl Larsson, *Breakfast under the Big Birch* (*Frukost under stora björken*), 1896

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist / title | Carl Larsson (1853–1919), *Frukost under stora björken*, from the series *Ett hem* (26 akvareller) | Commons file page (title field) | OK |
| Date | 1896 | Wikidata Q18587186 (inception 1896); Commons date field reads "unknown"; the birch in the picture is carved "CK 1894" | https://www.wikidata.org/wiki/Q18587186 | OK (from Wikidata; museum page not opened) |
| Collection | Nationalmuseum, Stockholm, NMB 279; watercolour, glazed, 32 × 43 cm | Commons | OK |
| Image | `File:Breakfast under the Big Birch. From A Home (26 watercolours) (Carl Larsson) - Nationalmuseum - 24220.tif`, 3536 × 2414; photo Erik Cornelius / Nationalmuseum | https://commons.wikimedia.org/wiki/File:Breakfast_under_the_Big_Birch._From_A_Home_(26_watercolours)_(Carl_Larsson)_-_Nationalmuseum_-_24220.tif | OK |
| Rights | {{Licensed-PD-Art\|PD-old-auto\|PD-Nationalmuseum_Stockholm\|deathyear=1919}}: Larsson died 1919, museum releases its photographs of PD works into the public domain | Commons | OK |
| Not reused | No Larsson in `content/paintings.yaml` or other `*.shared.md` (grep) | – | OK |
| Pairing | en.wikipedia "Carl Larsson": "principally known for his watercolors of idyllic family life"; family home Lilla Hyttnäs at Sundborn, given in 1888; Bonnier published his watercolours as *A Home* (*Ett hem*, 1899). The 26 *Ett hem* watercolours were painted 1894–97 at Sundborn; the garden setting is the house at Sundborn | https://en.wikipedia.org/wiki/Carl_Larsson | OK |

Larsson is Swedish and the link is thematic (an artist making his own family his subject, a few years before Strauss), not biographical: there is no known contact between them.

## 3. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Sketched from May 1902; score finished 31 December 1903 in Charlottenburg | Nonnenmann (sketches May 1902–June 1903, „Partitur … am 31. Dezember 1903 abgeschlossen“) https://mf.publia.org/mf/article/download/457/2671 ; en.wikipedia "finishing it on New Year's Eve, in Charlottenburg" https://en.wikipedia.org/wiki/Symphonia_Domestica | OK |
| Strauss conductor at the Berlin Court Opera | en.wikipedia "Richard Strauss" (1898–1913) | OK |
| Franz Strauss (son) born 1897, so six in 1903 | en.wikipedia "Richard Strauss" | OK |
| Dedication „Meiner lieben Frau und unserem Jungen“ | de.wikipedia "Sinfonia domestica" https://de.wikipedia.org/wiki/Sinfonia_domestica | OK |
| Intended as a sequel to *Ein Heldenleben* | en.wikipedia: "he intended it to be the sequel to Ein Heldenleben" | OK |
| Premiere 21 March 1904, Carnegie Hall, Strauss conducting the Wetzler Symphony Orchestra | Carnegie Hall Data Lab https://data.carnegiehall.org/works/20699/about ; en.wikipedia | OK. **Conflict:** de.wikipedia and Nonnenmann give 31 March 1904. Carnegie Hall's own performance archive is taken as decisive |
| Fifteen rehearsals | en.wikipedia; Nonnenmann („15 Proben“) | OK |
| Wanamaker's: 16 and 18 April 1904, fee $1,000; press scorn; Strauss's reply | en.wikipedia (quote in English: "True art ennobles this Hall, and a respectable fee for his wife and child is no disgrace even for an artist") | OK (paraphrased in all languages; DE paraphrase without quotation marks) |
| Strauss refused a printed programme; headings allowed later (via Schattmann/Specht); called the work a musical picture of married life | BSO note https://bso.org/works/symphonia-domestica ; Laki https://americansymphony.org/concert-notes/richard-strauss-symphonia-domestica/ ; Nonnenmann | OK. The guide says the headings were allowed "for the German premiere, in Frankfurt in June 1904": Nonnenmann reports the German premiere on 1 June 1904 at the ADMV Tonkünstlerfest in Frankfurt and the headings transmitted through the analyses by Schattmann (1904) and Specht. Medium confidence that they first appeared exactly for Frankfurt |
| German headings: „Wiegenlied“, „Liebesszene“, „Träume und Sorgen“, „Lustiger Streit“, „Schaffen und Schauen“, „Kindliches Spiel, Elternglück“, „Ganz der Papa!“, „Ganz die Mama!“, „Versöhnung und fröhlicher Beschluss“ | Nonnenmann (German, quoted in DE verbatim); English renderings from the 1904 Berlin programme in en.wikipedia | OK. "Happy conclusion" (EN) / „Fröhlicher Beschluss“ (DE) shortened from „Versöhnung und fröhlicher Beschluss“ |
| Orchestra: 8 horns, oboe d'amore, 4 saxophones (ad lib.); over a hundred players; about three quarters of an hour | en.wikipedia scoring; de.wikipedia (saxophones „nur im äußersten Notfall“); Nonnenmann („weit über hundert Musikern“, „Dreiviertelstunde“) | OK |
| Husband F major, wife B major (tritone apart, as far as possible) | BSO; Laki ("B major, the most distant key from F") | OK. Child's key not stated (BSO says D major; notation in en.wikipedia suggests D minor at first) |
| Husband: cellos; gemächlich, träumerisch, mürrisch, feurig | en.wikipedia (1904 programme); Laki (father's theme "first in the cellos") | OK |
| Wife: flutes, oboes, violins; sehr lebhaft, grazioso | Laki; en.wikipedia | OK |
| Child: oboe d'amore | Laki; en.wikipedia "Oboe d'amore" ("fell into disuse for about 100 years until composers such as Richard Strauss (Symphonia Domestica, where the instrument represents the child)…"; Bach "wrote many pieces … for the instrument") https://en.wikipedia.org/wiki/Oboe_d%27amore | OK |
| Aunts "Just like Papa!" (trumpets, father's theme), uncles "Just like Mama!" (horns and trombones, mother's theme) | Laki; Nonnenmann („Ganz der Papa“, „Ganz die Mama“) | OK |
| Scherzo: childish play, parents' happiness; two versions of the child's theme at once; mother's bedtime call; lullaby quoting Mendelssohn's *Venetian Boat Song* Op. 19b No. 6 (*Songs without Words*); parents say goodnight; glockenspiel strikes seven in the evening | Laki; en.wikipedia | OK. "Two versions … at different speeds" is Laki's "two variants … at once"; "at different speeds" is my reading of the augmentation, medium confidence |
| Adagio: „Schaffen und Schauen“, love scene, dreams and cares; clock strikes seven in the morning | en.wikipedia; Laki; Nonnenmann | OK |
| Love-scene climax: *Tristan*, step towards *Salome* | Laki | OK (attributed to "commentators") |
| Finale: awakening and merry quarrel as a double fugue on husband's and wife's themes; climax with shrill woodwind trills and dissonance; child's quasi-folksong in the winds; seems to end more than once; ends fortissimo with the father's theme | Laki; en.wikipedia | OK |
| Father's letter, 20 November 1903: „Im Hause (Domus) darf man keinen solchen Lärm machen!“ | Nonnenmann (German quoted verbatim in DE; translated in EN/TR) | OK |
| Karajan recorded it for EMI in June 1973 in the Salle Wagram; Spotify album is a 2026 Warner Classics reissue with *Ein Heldenleben* (tracks 1–9) | MusicBrainz; Warner Classics page; embed | OK |

Not used: Romain Rolland's reaction (letters of 1905), the "knife and fork" and "what could be more serious than married life" remarks (BSO, sources not traced), Mahler's Vienna performance (23 or 24 November 1904, sources disagree), *Parergon* Op. 73.

## 4. Re-time (all stops are ≈; estimated from the section proportions of a published split recording, the descriptions above and the exact track lengths, not heard)

Proportions: Sawallisch/Philadelphia (EMI 5 55185 2) splits the work into Thema I 1:01, Thema II 2:31, Thema III 1:45, Scherzo 6:07, Wiegenlied 5:03, Adagio 12:23, Finale 14:09. Karajan's track 10 (5:16) matches Sawallisch's sum (5:17); track 11 (11:55) is 45 s longer than Sawallisch's 11:10. The internal points were scaled from Sawallisch's splits by the ratio of the track lengths.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I The family | 5:16 | 0:00, 1:00, 3:30, 4:20–4:50, Last 20 seconds | Wife's entry ≈ 1:00 and child's ≈ 3:30 are scaled from Sawallisch (± 15 s); the relatives' passage 4:20–4:50 is a guess within the child's section (± 30 s) |
| II Scherzo and Lullaby | 11:55 | 0:00, 1:30–5:00, 5:30, 6:30, 9:30, Near the end | Start of the lullaby ≈ 6:30 (Sawallisch's Wiegenlied split scaled: ≈ 6:30 ± 30 s); bedtime ≈ 5:30 and goodnight ≈ 9:30 (± 1 min) |
| III Adagio | 12:54 | 0:00, 3:30, 5:30–8:30, 9:00, Near the end | Entry of the love scene ≈ 3:30 and the climax 5:30–8:30 (± 1 min); "Dreams and cares" ≈ 9:00 (± 1 min) |
| IV Finale | 13:38 | 0:00, 0:30–3:30, 4:00–5:30, 6:00, 7:30–12:30, Last minute | Least certain of all: the quarrel climax 4:00–5:30 and the child's reconciliation tune ≈ 6:00 (± 1 min 30 s) |
