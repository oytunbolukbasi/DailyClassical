# Verification: Tchaikovsky – Souvenir d'un lieu cher, Op. 42

Piece id `tchaikovsky-souvenir-dun-lieu-cher`. Checked on 2026-12-02 (batch 2026-12a, group A).
Files: `content/drafts/en/tchaikovsky-souvenir-dun-lieu-cher.md`, `content/drafts/tr/tchaikovsky-souvenir-dun-lieu-cher.md`.
Shared-file additions (paintings.yaml, one new glossary term "Song without words", re-time rows; composer `tchaikovsky` exists): `content/research/tchaikovsky-souvenir-dun-lieu-cher.shared.md`.

**How the checks were done.** Spotify track and album pages (`music:album` meta) and the album embed `__NEXT_DATA__`, read with curl/Python from a Turkish network; Spotify search in the built-in browser for the alternative; MusicBrainz API (release and recording relations); MusicWeb International review; Mahler Chamber Orchestra recordings page; the BIS-SACD-1432 booklet (PDF on eclassical.textalk.se); the Henle preface to HN 1275 (Alexander Komarov, 2019); Tchaikovsky Research (wiki raw text of the work page and of Letter 798); Wikipedia EN (raw); Commons API; Tretyakov Gallery Magazine. Status key OK / SECONDARY / UNVERIFIED. No personal data sent; User-Agent `DailyClassical/1.0 (+https://dailyclassical.co)` where an API asked for one.

---

## 1. Reference recording: Jansen / Harding / Mahler Chamber Orchestra (Decca, 2008)

**How the album was found.** The product owner's track `2jCMomN1jo4Pgg9VvhMFHi` ("Souvenir d'un lieu cher, Op. 42 (Arr. Lascae for Violin & String Orchestra): I. Méditation"; artists Tchaikovsky, Janine Jansen, Mahler Chamber Orchestra, Daniel Harding; 2008). Its page https://open.spotify.com/track/2jCMomN1jo4Pgg9VvhMFHi has `<meta name="music:album" content="https://open.spotify.com/album/1E7V8YSMBzpyuGVHrXT7ZW">` and `music:album:track` 4. The album embed lists the track id as track 4. The work is tracks 4–6; tracks 1–3 are the Violin Concerto.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album | Tchaikovsky: Violin Concerto & Souvenir, Op. 42 | Embed title; album page "album · 2008 · 6 songs" | https://open.spotify.com/album/1E7V8YSMBzpyuGVHrXT7ZW ; https://open.spotify.com/embed/album/1E7V8YSMBzpyuGVHrXT7ZW | VERIFIED |
| Performers | Janine Jansen (violin) / Daniel Harding / Mahler Chamber Orchestra | Spotify credits on all six tracks | embed | VERIFIED |
| Arrangement | "arr. Alexandru Lascae for violin and string orchestra" | Track titles "(Arr. Lascae for Violin & String Orchestra)"; MCO page: "Three pieces for violin and piano arranged for violin and strings by Alexandru Lascae"; MusicWeb: Lascae "orchestrated the piece for soloist and strings". Nothing further found about Lascae; the guide gives only his name | https://mahlerchamber.com/play/recordings/tchaikovsky-album ; https://musicwebinternational.com/2026/01/tchaikovsky-violin-concerto-souvenir-dun-lieu-cher-decca/ | OK |
| Label / catalogue | Decca 478 0651 | Album page "© 2008 Decca Music Group Limited / ℗ 2008 Decca Music Group Limited"; MusicBrainz release 8f6d6aa7-1d60-4c6a-8f10-fea4bdf0e5d5 (barcode 028947806516): Decca Records, 478 0651, 2008-10-17; MusicWeb "Decca 478 0651" | https://musicbrainz.org/release/8f6d6aa7-1d60-4c6a-8f10-fea4bdf0e5d5 | VERIFIED |
| Recorded / venue | 21–24 July 2008; Auditorio de Galicia, Santiago de Compostela | MusicBrainz recording relations on all six tracks: "recorded at Auditorio de Galicia", 2008-07-21 to 2008-07-24. MusicWeb header: "rec. live, 21-24 July 2008, Auditorio de Galicia, Santiago de Compostela, Spain" | MusicBrainz; MusicWeb | OK (two secondary sources agree; booklet not seen). "Live" not stated in the guide |
| Release | release_year 2008 | Spotify release date 2008-01-01 (digital placeholder); MusicBrainz 2008-10-17 (DE); search snippets give October 2008 (AllMusic 27 Oct, DG site 10 Oct) | | OK |
| Reception | not in guide | Gramophone Editor's Choice 2009 (search snippet from the MCO page only) | | not used |

### Durations and playability (Spotify embed, read from Turkey, 2026-12-02)

| Track | Title | id | ms | Time | isPlayable |
| --- | --- | --- | --- | --- | --- |
| 1 | Violin Concerto in D Major, Op. 35: I. Allegro moderato | 7rNf7BpfP7Qtf31WJLWVX7 | 1113346 | 18:33 | true |
| 2 | … II. Canzonetta. Andante | 1NT35QAygDAf5eerCRK0bW | 384986 | 6:24 | true |
| 3 | … III. Finale. Allegro vivacissimo | 7kkmA8UCbQY4kgGS6NA7G2 | 619880 | 10:19 | true |
| 4 | Souvenir d'un lieu cher, Op. 42 (Arr. Lascae …): I. Méditation | 2jCMomN1jo4Pgg9VvhMFHi | 589480 | 9:49 | true |
| 5 | … II. Scherzo | 1RWkshf4MrQ4GBtQSLay1h | 211733 | 3:31 | true |
| 6 | … III. Mélodie | 1fWeZQfdmAoi3HWpHcn4tM | 232680 | 3:52 | true |
| | Total (4–6) | | 1033893 | 17:13 → `duration_min: 17` | |

Times truncated to whole seconds, as Spotify shows them.

---

## 2. Also recommended: Gluzman / Litton / Bergen Philharmonic (BIS, 2008), Glazunov's orchestration

Found by Spotify search ("Tchaikovsky Souvenir d'un lieu cher Glazunov") in the built-in browser.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album / performers | Vadim Gluzman / Andrew Litton / Bergen Philharmonic Orchestra | Embed: "Tchaikovsky: Violin Concerto in D Major / Souvenir D'Un Lieu Cher / Glazunov: Violin Concerto in A Major"; credits on all tracks | https://open.spotify.com/embed/album/1KMcfKRKcHgpF0yhrIlZdl | VERIFIED |
| Arrangement | Glazunov | Track titles "(Arr. A.K. Glazunov for violin and orchestra)"; booklet: "an arrangement, included here, for violin and orchestra by Alexander Glazunov" | embed; booklet https://eclassical.textalk.se/shop/art12/BIS-SACD-1432_booklet.pdf-a4482a.pdf | VERIFIED |
| Label / catalogue | BIS-SACD-1432 | Booklet running head "BIS-SACD-1432"; album page "© 2008 BIS / ℗ 2008 BIS Records" | booklet; album page | VERIFIED |
| Recorded / venue | August 2007, Grieg Hall, Bergen | Booklet "RECORDING DATA: Recorded in August 2007 at the Grieg Hall, Bergen, Norway" | booklet | VERIFIED |
| Tracks 2–4 | 9:54 / 3:57 / 3:50, all `isPlayable: true` (594333 / 237666 / 230333 ms) | embed | | VERIFIED |

Also seen: Ilya Kaler / Yablonsky / Russian Philharmonic (Naxos 2007, album `3PWLJ2kMM6LWu08mUCTObs`, Glazunov orchestration, tracks 5–7 playable). Not used.

---

## 3. Painting: Mikhail Vrubel, *Lilac* (*Сирень*), 1900

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist | Mikhail Vrubel (1856–1910); not yet used in `content/paintings.yaml` | Commons Creator template | OK |
| Title / date / medium | *Lilac* (*Сирень*), 1900, oil on canvas. Commons: 160 × 177 cm; Tretyakov Gallery Magazine caption: "Mikhail VRUBEL. Lilac. 1900. Oil on canvas. 161.5 × 179.5 cm. © Tretyakov Gallery, Moscow" | https://commons.wikimedia.org/wiki/File:Vrubel_Siren.jpg ; https://www.tretyakovgallerymagazine.com/node/8025 | OK (dimensions differ slightly; not used in the guide) |
| Collection | State Tretyakov Gallery, Moscow. Inventory number not found | same | OK |
| Where and what | "In 1900 and 1901, Vrubel worked in a farmstead belonging to Nikolai Ge" in Chernigov Governorate (today northern Ukraine), where he painted two *Lilacs* (1900 and the unfinished 1901), both in the Tretyakov; "the lilac is shown at night"; a dark-haired girl, possibly "the embodiment of the night", among the bushes | Tretyakov Gallery Magazine, "Paintings, like Music…" (node 8025); search snippet from the same | OK (guide says only "painted on a farmstead in Ukraine", "at night") |
| Rights | Vrubel d. 1910: PD by age. Commons `{{PD-Art|PD-old-auto-expired|deathyear=1910}}`; uploader "own work" (a reproduction of a 2D work) | Commons file page | VERIFIED |
| Image | 2229 × 2025 JPEG. Checked visually on a 1280 px thumbnail: canvas only, no frame; it looks like a scan from a printed reproduction, with flat, slightly warm (pinkish) colour and a soft paper-like tone. Acceptable, but a better photo would be welcome | Commons API | Note (yaml comment) |
| Pairing | Tchaikovsky finished Op. 42 at Brailov (Podolia, today Brailiv in Vinnytsia Oblast, Ukraine) and wrote to von Meck that "the lilacs were in full bloom" when he began the fair copy (Henle's translation). Vrubel's lilac is also Ukrainian and also a nocturne-like, songful image; 22 years later, but the motif is the same | Henle preface; Wikipedia "Brailiv" | OK |

Alternatives (in the shared note): Vasily Polenov, *Grandmother's Garden* (1878, Tretyakov; Commons 2048 × 1818, Yorck) for the year and the old-estate nostalgia (Polenov is already used once, for *Moscow Courtyard*); Vrubel, *Lilacs* (1901, unfinished, Tretyakov; Commons 3040 × 1958).

---

## 4. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Op. 42, three pieces for violin and piano, composed March–May 1878 | https://en.tchaikovsky-research.net/pages/Souvenir_d%27un_lieu_cher (raw); https://en.wikipedia.org/wiki/Souvenir_d%27un_lieu_cher | OK |
| Clarens, March 1878; with his brother Modest and the violinist Iosif Kotek; they played violin works together; the idea possibly came from that music-making | Henle preface (HN 1275), https://www.henle.de/media/c4/d9/96/1697725865/1275-1697725865-sync.pdf ; BIS booklet (Kotek joined the brothers from Berlin on 14 March; "hours of music-making together") | OK |
| Recovering from his disastrous marriage of the year before | BIS booklet ("ill-considered marriage … flight from his wife"); Hollywood Bowl note (married July 1877, left her about two months later) https://www.hollywoodbowl.com/musicdb/pieces/3621/souvenir-dun-lieu-cher-op-42-no-1-meditation | OK |
| Kotek a former pupil | BIS booklet (Kotek "had attended Tchaikovsky's theory class" at the Moscow Conservatory, graduated 1876); Wikipedia "Iosif Kotek" | OK |
| Concerto written "within weeks" | Booklet: sketched within eleven days; concerto finished "about a month" (`tchaikovsky-violin-concerto` research) | OK |
| The first slow movement did not satisfy him, nor Kotek and Modest | Booklet: "he came to agree with the reservations both his brother and Kotek expressed about the slow movement"; Henle: "did not, however, satisfy him" | OK |
| Quote "Today I wrote another andante … will become an independent violin piece" | Letter 798 to von Meck, 24 March/5 April 1878, Tchaikovsky Research translation: "Today I wrote another andante, more suited to the other two complex movements of the concerto. The earlier of these will become an independent violin piece, which I shall add to two other violin pieces that I have conceived." https://en.tchaikovsky-research.net/pages/Letter_798 | VERIFIED |
| *Méditation* = the discarded movement; replaced by the Canzonetta | Tchaikovsky Research (written 11/23–13/25 March 1878 at Clarens); Wikipedia; Henle | OK |
| Scherzo and song finished at Brailov, von Meck's estate in Ukraine, late May 1878; two weeks as her guest | Henle ("finished only at the end of May 1878, when Tchaikovsky was living on von Meck's idyllic country estate in the Ukrainian village of Brailov"; letter of 29–30 May/10–11 June 1878: "Now the two weeks have flown past"); Wikipedia ("two-week vacation", finished by 31 May) | OK. Dates are New Style in Wikipedia; the guide says only "late May" |
| Left the manuscript there for her | Tchaikovsky Research ("handed over the completed pieces to the estate manager, Marcel, to be conveyed to Nadezhda von Meck"); Henle ("Tchaikovsky gave the autograph to Nadezhda von Meck") | OK |
| Leaving made him sad; lilacs in full bloom when he began the fair copy; roses in bud | Henle translation of the same letter: "Sending off these pieces now made me infinitely sad. It was only a short time ago that I began the fair copy; the lilacs were in full bloom then, the grass was not yet mown, the roses had just displayed their first buds!" | VERIFIED |
| Title means "Memory of a dear place"; dedication "B******" hides Brailov | Henle (letter to Jurgenson 10/22 December 1878: "dédiés à B******", 7 asterisks in Russian, 6 in French); Tchaikovsky Research | OK. Henle also refutes the claim that the French title is posthumous |
| Published 1879 | Tchaikovsky Research and Wikipedia: Jurgenson, May 1879 | OK |
| Glazunov's arrangement for violin and orchestra, 1896 | Tchaikovsky Research ("In 1896, Jurgenson published all three pieces in an arrangement by Aleksandr Glazunov"); Wikipedia; BIS booklet | OK |
| Keys and tempo markings: D minor *Andante molto cantabile*; C minor *Presto giocoso*; E-flat major *Moderato con moto* | Tchaikovsky Research ("D minor, 188 bars"; "C minor, 288 bars"; "E-flat major, 82 bars"); BIS track list | VERIFIED |
| No. 3 first called *Chant sans paroles* | Tchaikovsky Research note 2 ("Originally Tchaikovsky called No. 3 Chant sans paroles") and the Brailov letter ("the third – Chant sans paroles") | VERIFIED |
| *Méditation* the longest and most serious; "the first of these is the best, but it gave me the most trouble" (not quoted in the guide) | Tchaikovsky Research (letter) | OK |
| *Méditation*: dark song over a pulsing, "mock-strummed" accompaniment that crests in several waves, "ever more urgently" | John Henken, LA Phil / Hollywood Bowl note | SECONDARY (wording kept general) |
| Inner structure of the three pieces (introduction, middle sections, returns, the *Mélodie*'s reprise "now higher") | Not checked against a score (an IMSLP download was not possible from this session). Placed from the bar counts, the markings, the usual ternary layout of such pieces and the track lengths | UNVERIFIED (details); see Re-time |
| Jansen recorded the *Souvenir* in the same sessions as the concerto | MusicBrainz relations: same dates and venue for all six tracks | OK |

Avoided: which brother Tchaikovsky told "my work is going well" (Wikipedia says Modest, Tchaikovsky Research says Anatoly); the exact arrival date at Brailov; the Kotek–Tchaikovsky relationship.

---

## 5. Re-time (every stop is ≈)

Reference: Jansen / Harding / MCO, Spotify `1E7V8YSMBzpyuGVHrXT7ZW`, tracks 4–6. No score was read. Stops were placed from the bar counts (188 / 288 / 82 bars), the markings, Henken's description of the *Méditation* (waves "ever more urgently") and the track lengths. Jansen's *Méditation* (9:49 for 188 bars, about 3.1 s a bar) is slow; the Scherzo's 3:31 for 288 bars (0.74 s a bar) suggests a slower middle section.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Méditation | 9:49 | 0:00, 0:20, 1:45–2:45, 3:15, 4:30–5:30, 6:15, Last minute | Length of the introduction (violin entry ≈ 0:20, ± 15 s); start of the middle section (≈ 3:15) and the climax (± 45 s); the return (≈ 6:15, ± 45 s) |
| II Scherzo | 3:31 | 0:00, 0:40, 1:10–2:10, 2:15, Last 20 seconds | Boundaries of the slower middle section (± 20 s); whether it is a single block |
| III Mélodie | 3:52 | 0:00, 0:45, 1:20–2:10, 2:15, Last 30 seconds | The middle section and the return (± 20 s); whether the reprise is really an octave higher |
