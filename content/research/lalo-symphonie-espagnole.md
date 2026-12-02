# Verification: Lalo – Symphonie espagnole, Op. 21

Piece id `lalo-symphonie-espagnole`. Checked on 2026-12-02 (batch 2026-12a, group A).
Files: `content/drafts/en/lalo-symphonie-espagnole.md`, `content/drafts/tr/lalo-symphonie-espagnole.md`.
Shared-file additions (paintings.yaml, one new glossary term "Habanera", the new composer `lalo`, re-time rows): `content/research/lalo-symphonie-espagnole.shared.md`.

**How the checks were done.** Spotify track/album pages and album embeds (`__NEXT_DATA__`) read with curl/Python from a Turkish network; Spotify search in the built-in browser for the alternative; Deutsche Grammophon product page; WPR album note; search snippets of Presto's listing (Presto refuses automated reads); MusicBrainz API; Henle preface to HN 709 (Peter Jost, 2001); Chicago Symphony Orchestra programme note by Phillip Huscher (Wayback copy); Runyan programme note; BIS-SACD-1432 booklet (Andrew Huth) for Tchaikovsky's letter; MusicWeb International (Heifetz, Naxos 8.111363); Wikipedia EN (raw: Symphonie espagnole, Édouard Lalo, Le roi d'Ys, María Dueñas (violinist)); Wikipedia ES (La vicaría); Commons API. Status key OK / SECONDARY / UNVERIFIED. No personal data sent; User-Agent `DailyClassical/1.0 (+https://dailyclassical.co)` where an API asked for one.

---

## 1. Reference recording: Dueñas / Dudamel / Simón Bolívar Symphony Orchestra (DG, 2026)

**How the album was found.** The product owner's track `2xHvsR402Hr8Cb6oSA6D4R` ("Symphonie espagnole, Op. 21: IV. Andante"; artists Lalo, María Dueñas, Simón Bolívar Symphony Orchestra of Venezuela, Gustavo Dudamel; 2026). Its page https://open.spotify.com/track/2xHvsR402Hr8Cb6oSA6D4R has `music:album` = https://open.spotify.com/album/2G6BxZBQ8C3QA0PqgPdS09 ("Homage to Heifetz"), `music:album:track` 4; the album embed lists the id as track 4. The work is tracks 1–5. (A single-track release of movement I also exists, album `5EQgHlE2nSD2GCNH7PDwIv`; not used.)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album / performers | *Homage to Heifetz*; María Dueñas (violin), Gustavo Dudamel, Simón Bolívar Symphony Orchestra of Venezuela | Embed and Spotify credits on tracks 1–9; DG product page | https://open.spotify.com/embed/album/2G6BxZBQ8C3QA0PqgPdS09 ; https://www.deutschegrammophon.com/en/catalogue/products/homage-to-heifetz-mara-dueas-gustavo-dudamel-14205 | VERIFIED |
| Label | Deutsche Grammophon | Album page "© 2026 / ℗ 2026 Deutsche Grammophon GmbH, Berlin" | album page | VERIFIED |
| Catalogue | "486 7488" | DG page gives only UPC 00028948674886. DG catalogue numbers are the seven digits after the 00028 prefix (compare Decca 478 0651 = UPC 0028947806516 on the Jansen album), so 486 7488 is derived, not printed on a page read | DG page | SECONDARY (derived) |
| Venue | Abbey Road Studios, London | DG: Korngold, Lalo and the Debussy arrangement "were recorded with the orchestra … at London's legendary Abbey Road Studios"; the three pieces with Itamar Golan in Berlin | DG page | VERIFIED |
| Recorded | 25 August 2025 | Presto listing as quoted in two search summaries: "Recorded: 2025-08-25 - Recording Venue: Abbey Road Studios" (orchestral tracks); Berlin tracks 4 November 2025. Presto pages returned 403 to a direct read | https://www.prestomusic.com/classical/products/9869994--homage-to-heifetz | SECONDARY (search snippet only) |
| Release | 2026 | DG: 28 August 2026; Spotify release 2026-08-28 | | VERIFIED |
| Dueñas born 2002 in Granada | Wikipedia (born 4 December 2002, Granada; Menuhin Competition first prize 2021; DG contract 2022) | https://en.wikipedia.org/wiki/Mar%C3%ADa_Due%C3%B1as_(violinist) | OK |
| Homage to Heifetz; she heard his recording as a child | DG ("Through his recordings, and notably the interpretations of Lalo and Korngold he set down in the early 1950s … a role model for Dueñas"); WPR (her family owned his RCA Victor LP with the Korngold and the *Symphonie espagnole*); Apple Music album notes in a search summary ("which she first heard as a child") | https://www.wpr.org/music/wpr-music-album-of-the-week-homage-to-heifetz | OK |
| Instrument | not in the guide | WPR: the 1731 "Heifetz, Piel" Stradivarius was lent "for the recording of the last three pieces" (the Berlin pieces), so not for the Lalo | WPR | not used |

### Durations and playability (Spotify embed, read from Turkey, 2026-12-02)

| Track | Title | id | ms | Time | isPlayable |
| --- | --- | --- | --- | --- | --- |
| 1 | Symphonie espagnole, Op. 21: I. Allegro non troppo | 6gRV3pgeFWwPGRrip3GcsK | 504733 | 8:24 | true |
| 2 | II. Scherzando. Allegro molto | 7uPkyT3yEFzgupFM5OpuN7 | 269493 | 4:29 | true |
| 3 | III. Intermezzo. Allegretto non troppo | 3magwCnlgPD9jlK7VYbtBG | 389426 | 6:29 | true |
| 4 | IV. Andante | 2xHvsR402Hr8Cb6oSA6D4R | 394160 | 6:34 | true |
| 5 | V. Rondo. Allegro | 4I7I8TH5BoVgdcrsLE5Adu | 514573 | 8:34 | true |
| | Total (1–5) | | 2072385 | 34:32 → `duration_min: 35` | |

Tracks 6–8 Korngold Violin Concerto, 9 Debussy (arr. Spindler), 10–12 with Itamar Golan; all `isPlayable: true`.

---

## 2. Also recommended: Perlman / Previn / London Symphony Orchestra (RCA, 1968)

Found by Spotify search ("Lalo Symphonie espagnole"); all five movements.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album / performers | Itzhak Perlman / André Previn / London Symphony Orchestra | Embed "Lalo: Symphonie espagnole - Ravel: Tzigane", credits on tracks 1–5; album page "℗ Originally Recorded 1968 … Sony Music Entertainment", release 1968 | https://open.spotify.com/embed/album/0AvdqRaDrqFtGLjEza94S3 | VERIFIED |
| Recorded / venue | 3–4 September 1968, Kingsway Hall | MusicBrainz release 67c2ddb8-062f-4c85-9a1c-14f349c1ad5a (RCA 6520-2-RG, 1987), recording relations "recorded at Kingsway Hall", 1968-09-03 to 1968-09-04 | https://musicbrainz.org/release/67c2ddb8-062f-4c85-9a1c-14f349c1ad5a | OK (secondary) |
| Catalogue | "6520-2-RG (CD, 1987)" | as above; the original LP number was not found | | OK |
| Tracks 1–5 | 7:36 / 4:10 / 5:59 / 6:47 / 7:57, all `isPlayable: true` (456893 / 250173 / 359893 / 407320 / 477853 ms) | embed | | VERIFIED |

Also seen: Anne-Sophie Mutter / Ozawa / Orchestre National de France (EMI/Parlophone 1985, album `1GYqEL4ryS5MfhhmFNE574`, five movements, playable). Both older albums title the Intermezzo "Allegro non troppo"; DG and Wikipedia give "Allegretto non troppo", used here.

---

## 3. Painting: Marià Fortuny, *The Spanish Wedding* (*La Vicaría*), 1870

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist | Marià (Mariano) Fortuny (Reus 1838 – Rome 1874); not yet used in `content/paintings.yaml` | Commons PD-Art template (deathyear 1874) | OK |
| Title / date / medium / size | *La vicaría*, 1870; oil on panel ("Óleo sobre tabla, 60 x 93,5 cm" in the MNAC-sourced Commons title; the Google Art Project record says "Oil on wood"; es.wikipedia's infobox says canvas) | Commons; https://es.wikipedia.org/wiki/La_vicar%C3%ADa | OK (panel) |
| Collection / number | Museu Nacional d'Art de Catalunya, Barcelona, 010698-000 | Google Art Project metadata on Commons; MNAC link in es.wikipedia | OK |
| Story | Signing of a marriage contract in a vicarage office, in 18th-century costumes; the painter Eduardo Zamacois posed as the bullfighter. Bought from the artist by the Paris dealer Goupil for 25,000 francs and sold a few days later for 70,000 francs; a great success across Europe | es.wikipedia (citing an MNAC leaflet, 2010) | SECONDARY. The guide says "sold through a Paris dealer in 1870 for a very high price" |
| Setting | The guide says only "a Spanish wedding"; the place of the vicarage (often said to be Madrid) is not given in the sources read (es.wikipedia: "las oficinas eclesiásticas") | | OK |
| Rights | Artist d. 1874: PD by age. Commons `{{PD-Art|PD-old-100-1923|deathyear=1874}}` | https://commons.wikimedia.org/wiki/File:Mari%C3%A0_Fortuny_-_The_Spanish_Wedding_-_Google_Art_Project.jpg | VERIFIED |
| Image | 4873 × 2950 (Google Art Project). Checked visually on a 1280 px thumbnail: panel only, no frame, natural colour; signature and date lower left | Commons API | OK |
| Pairing | Spanish subject, Paris market, 1870; Fortuny died in November 1874, weeks before Lalo finished the score (16 December 1874) | | OK |

---

## 4. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Lalo French, born in Lille; surname of Spanish origin; family settled in Flanders and northern France since the 16th century | CSO note (Huscher) https://web.archive.org/web/20180717070722/https://cso.org/uploadedFiles/1_Tickets_and_Events/Program_Notes/ProgramNotes_Lalo_Symphonieespagnole.pdf ; Wikipedia | OK |
| Sarasate (from Pamplona) premiered Lalo's Violin Concerto, Op. 20, on 18 January 1874 in Paris (Châtelet, Colonne), "the first triumphant success for a composer still largely unknown" | Henle preface HN 709 https://www.henle.de/media/47/13/f6/1690886048/0709-1690886048-sync.pdf . Sarasate born in Pamplona: general knowledge (Wikipedia "Pablo de Sarasate") | OK |
| Written for Sarasate in 1874, with closer affinity to Spanish (folk or pseudo-folk) music | Henle ("prompted Lalo to plan another concerto likewise written for and dedicated to Sarasate, but with a much closer affinity to Spanish folk music (or pseudo-folk music)"; spring to 16 December 1874; "no evidence in support of the year 1873") | VERIFIED. `year: 1874` |
| Premiere 7 February 1875, Paris (Cirque d'hiver), Sarasate, Jules Pasdeloup; breakthrough; Sarasate made it famous across Europe | Henle | VERIFIED |
| *Carmen* opened a month later; the work came first in the French fashion for Spain | CSO note ("premiered … the month before Carmen opened at the Opéra-Comique"; "Edouard Lalo got there first"; launched "a celebrated series of French portraits" of Spain); Wikipedia | OK |
| Called a symphony because of the orchestra's role and the five movements; the violin leads; treated as a concerto | Henle ("emphasizing the symphonic aspect"; "fully deserves the term 'symphony'"); CSO ("a Spanish symphony that's really more of a concerto"; the violin "is rarely silent"); Wikipedia ("considered a violin concerto by musicians today") | OK |
| Spanish colour: dance rhythms; two-plus-three pulse; folk-style melodies; pizzicato strings and harp like guitars | CSO (duplet followed by triplet "lends a Spanish quality"; scherzo "with soaring violin lines over pizzicato strings and harp, like the sound of guitars in the night"); Henle ("borrow characteristic folk melodies and dances"); Runyan ("characteristic Spanish alternation between a two and a three-beat feel") https://runyanprogramnotes.com/?p=131 | OK |
| Intermezzo omitted for decades, until the mid-20th century | Wikipedia (citing Huscher); CSO ("used to be routinely omitted … Yehudi Menuhin apparently was the first violinist to restore it") | OK |
| Heifetz's recording of the early 1950s omitted it | MusicWeb (Naxos 8.111363, Hollywood 1951–54, RCA Victor SO/Steinberg): "performed without the Intermezzo, in accordance with the practice of almost all students of Leopold Auer"; classite.com listing "Intermezzo omitted" (1951 Steinberg session, search snippet) https://www.musicweb-international.com/classrev/2011/Mar11/heifetz_lalo_8111363.htm | OK. WPR calls the RCA LP "1953"; the guide says "early 1950s" (DG's wording) |
| I: most symphonic; material from the opening fanfare; two-plus-three rhythm; violin enters in the fourth bar with the motto and is rarely silent | CSO | VERIFIED |
| I: main and second theme, development, recapitulation, coda (sonata layout) | General description; Runyan: "dynamic, dark and forceful", "in the minor mode" | UNVERIFIED (layout and times); see Re-time |
| II: scherzo, seguidilla rhythm as in *Carmen*'s aria, serenade over pizzicato strings and harp | CSO ("colored by the same seguidilla dance rhythm that dominates Carmen's famous aria and sung like a grand serenade") | VERIFIED |
| III: one of the most Spanish movements; habanera rhythm; theme "dug" out of the low G string | CSO ("some of Lalo's most colorful, virtuosic, and decidedly Spanish music"); Runyan ("familiar habanero rhythm"; main theme "dug" out of the low g-string) | OK. The calmer middle melody (≈ 3:15) is a guess |
| IV: darkly seductive; violin melody "as natural and indelible as folk song"; ends gently | CSO; Runyan ("concludes gently") | OK. The solemn orchestral chords at the start: from memory of the work, not checked against a score |
| V: atmospheric opening with bell-like sonorities; 30-bar introduction, expanded from 20 bars; rondo; slower hushed melody midway; malagueña; final fireworks | CSO ("bell-like sonorities"; "The pace slows midway, for a hushed melody … before the final fireworks"); Henle ("The thirty-bar introduction to the finale, expanded from the original twenty bars"); Runyan (middle "reminiscent of the traditional Spanish dance, the malagueña") | VERIFIED |
| Movement headings | Spotify track titles (DG); Wikipedia | VERIFIED |
| Keys of II, III, V | Not stated in the guide (the table uses `Tempo | Duration`); "a major key", "a minor key" only. The work's key D minor (I) from Wikipedia and IMSLP | OK |
| Tchaikovsky and Kotek played it in March 1878 in Switzerland; soon after he began his Violin Concerto; quote "freshness, lightness … piquant rhythms" | BIS booklet (Huth): "one of the pieces they played was a violin and piano arrangement of the recently published Symphonie espagnole … 'It has a lot of freshness, lightness, of piquant rhythms, of beautiful and excellently harmonised melodies', wrote Tchaikovsky to Mme von Meck"; three days after Kotek's arrival he began the concerto https://eclassical.textalk.se/shop/art12/BIS-SACD-1432_booklet.pdf-a4482a.pdf ; Wikipedia (Influence on Tchaikovsky) | VERIFIED |

---

## 5. Re-time (every stop is ≈)

Reference: Dueñas / Dudamel / Simón Bolívar SO, Spotify `2G6BxZBQ8C3QA0PqgPdS09`, tracks 1–5. No score read. Stops placed from the programme notes (CSO, Runyan, Henle) and the track lengths. The finale's 30-bar introduction and the first movement's soloist entry in bar 4 are the only structural anchors from sources; everything else is proportion.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Allegro non troppo | 8:24 | 0:00, 0:10, 0:30–1:40, 1:45, 3:15–4:45, 4:45, 6:00, Last minute | Second theme ≈ 1:45 (± 30 s); development and recapitulation boundaries (± 45 s) |
| II Scherzando | 4:29 | 0:00, 0:15, 1:30–2:30, 2:45, Last 20 seconds | The middle section and the return (± 30 s); how the movement ends |
| III Intermezzo | 6:29 | 0:00, 0:35, 1:45–3:00, 3:15, 4:30, Last 30 seconds | Length of the introduction (violin entry ≈ 0:35); whether there is a calmer middle melody at ≈ 3:15 |
| IV Andante | 6:34 | 0:00, 0:50, 2:15–3:45, 4:00, Last minute | Violin entry ≈ 0:50 (± 20 s); the return ≈ 4:00 |
| V Rondo | 8:34 | 0:00, 0:50, 1:30–3:30, 4:00–5:30, 5:45, Last minute | Violin entry after the 30-bar introduction (≈ 0:50, ± 20 s); the slower middle section (± 45 s) |
