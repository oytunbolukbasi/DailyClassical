# Verification: Albinoni – Concerto in B-flat major, Op. 7 No. 3

Piece id `albinoni-concerto-op-7-3`. Checked on 2026-12-02 (batch 2026-12a, group A).
Files: `content/drafts/en/albinoni-concerto-op-7-3.md`, `content/drafts/tr/albinoni-concerto-op-7-3.md`.
Shared-file additions (paintings.yaml, one new glossary term "Piccolo trumpet", the new composer `albinoni`, re-time rows): `content/research/albinoni-concerto-op-7-3.shared.md`.

**How the checks were done.** Spotify track/album pages and album embeds (`__NEXT_DATA__`) read with curl/Python from a Turkish network; Spotify search in the built-in browser for the alternative; Grappa (Simax's distributor) product page and WordPress API; MusicBrainz API; MusicWeb International; the Brilliant Classics liner notes for *Oboe Concertos* (95410); Wikipedia EN (raw: Tomaso Albinoni, List of compositions by Tomaso Albinoni, Natural trumpet, Piccolo trumpet, Tine Thing Helseth); Commons API; Wikidata; Yale Center for British Art collection record. Status key OK / SECONDARY / UNVERIFIED. No personal data sent; User-Agent `DailyClassical/1.0 (+https://dailyclassical.co)` where an API asked for one.

---

## 1. Reference recording: Tine Thing Helseth, Norwegian Chamber Orchestra (Simax, 2007)

**How the album was found.** The product owner's track `3bjPSox5gv1xpoeimhM251` ("Albinoni: Concerto In B Flat, Op 7 No.3 - Ii Adagio"; artists Tomaso Albinoni, Tine Thing Helseth; 2007). Its page https://open.spotify.com/track/3bjPSox5gv1xpoeimhM251 has `music:album` = https://open.spotify.com/album/4wL0H6UyrYeyRk4Sg9kARN, `music:album:track` 5; the album embed lists the id as track 5. The concerto is tracks 4–6.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album | *Trumpet Concertos* (Haydn, Albinoni, Neruda, Hummel) | Embed "Trumpet Concertos", 12 tracks; album page "© 2007 Simax Classics", release date 2007-11-12 | https://open.spotify.com/album/4wL0H6UyrYeyRk4Sg9kARN ; https://open.spotify.com/embed/album/4wL0H6UyrYeyRk4Sg9kARN | VERIFIED |
| Soloist | Tine Thing Helseth, trumpet | Spotify credits (Albinoni and Helseth only) | embed | VERIFIED |
| Orchestra / conductor | Norwegian Chamber Orchestra; `conductor: null` | Grappa: "Tine Thing Helseth, trumpet · Norwegian Chamber Orchestra · Atle Sponberg, leader · Terje Tønnesen, leader"; no conductor named anywhere found. Which leader directed the Albinoni is not stated. Grappa's artist tags also list a "Jørn Pedersen" (role unknown) | https://grappa.no/en/albums/simax-classics/tine-thing-helseth-trumpet-concertos-by-haydn-hummel-neruda-and-albinoni/ ; https://grappa.no/en/wp-json/wp/v2/product/640 | OK |
| Label / catalogue | Simax Classics PSC1292 | Grappa "Cat.No.: PSC1292", EAN 7033662012923; MusicWeb "Simax PSC1292" | Grappa; https://www.musicweb-international.com/classrev/2009/Jan09/Balsom_2162130.htm | VERIFIED |
| Venue | Jar Church, Oslo | Grappa: "captured in transparent and brilliant SACD sound in Jar church, Oslo" (Jar kirke is in Bærum, just west of Oslo; the guide says "near Oslo") | Grappa | OK |
| Recorded | `null` | No recording date found (Grappa, MusicBrainz release b9d4912f-23bf-4d90-be99-c3185a9fd0a0 has no relations; Gramophone and Presto pages refused automated reads) | | UNKNOWN |
| Release | 2007 | Grappa product date 2007-11-12; Spotify 2007-11-12 | | VERIFIED |
| Helseth born 1987 (Oslo); debut album at 20 | Grappa ("Born in 1987"; "At 20 … The classic trumpet concertos – at 20!"; "Debut"); Wikipedia (born 18 August 1987, Oslo) | https://en.wikipedia.org/wiki/Tine_Thing_Helseth | OK |
| The Albinoni is a transcription of an oboe concerto | MusicWeb: "a transcription of an Albinoni oboe concerto" | MusicWeb | OK |
| Which trumpet Helseth plays here (piccolo or B-flat) | not stated in the guide | not found | not used |

### Durations and playability (Spotify embed, read from Turkey, 2026-12-02)

| Track | Title | id | ms | Time | isPlayable |
| --- | --- | --- | --- | --- | --- |
| 4 | Albinoni: Concerto In B Flat, Op 7 No.3 - I Allegro | 0drjx36dtx7uUtK3roWv5C | 161520 | 2:41 | true |
| 5 | … - Ii Adagio | 3bjPSox5gv1xpoeimhM251 | 162720 | 2:42 | true |
| 6 | … - Iii Allegro | 13OdICpZz9PBUNyK1eyvad | 126386 | 2:06 | true |
| | Total | | 450626 | 7:30 → `duration_min: 8` | |

Other tracks on the album (all `isPlayable: true`): 1–3 Haydn, 7–9 Neruda, 10–12 Hummel.

---

## 2. Also recommended: Heinz Holliger, I Musici (Philips, rec. 1990), on the oboe

Found by Spotify search ("Albinoni Op. 7 No. 3 oboe"). Chosen so that the listener can hear the concerto on its own instrument.

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album | "Albinoni: 12 Concerti Op. 7; 2 Sonatas Op. 2" | Embed; tracks 7–9 "Concerto a 5 in B flat, Op. 7, No. 3 for Oboe, Strings and Continuo", credits "Tomaso Albinoni, Heinz Holliger, I Musici"; album page release 1992-08-17, "℗ 1992 Universal International Music B.V." | https://open.spotify.com/embed/album/5Q6zVtHTx0bEs4ln7AjhPM | VERIFIED |
| Catalogue | Philips 432 115-2 | MusicBrainz release 4b4b1eb5-29de-44f9-b522-9554d3fa506d: Philips Digital Classics 432 115-2, 1992 (reissued as 475 7757) | https://musicbrainz.org/release/4b4b1eb5-29de-44f9-b522-9554d3fa506d | OK |
| Recorded / venue | July 1990, Temple Farel, La Chaux-de-Fonds | MusicBrainz recording relations: "recorded at Temple Farel", 1990-07; producer Michael Bremner, engineer Ko Witteveen | same | OK (secondary) |
| Tracks 7–9 | 3:10 / 2:45 / 2:16, all `isPlayable: true` (190000 / 165506 / 136000 ms) | embed | | VERIFIED |

Also seen: Paul Dombrecht / Il Fondamento, *Concerti con oboe* (Outhere 2009, album `797IjJEv8C7EmawSFfgTqH`, tracks 1–3, period instruments, playable).

---

## 3. Painting: Marco Ricci, *Rehearsal of an Opera*, c. 1709

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist | Marco Ricci (Belluno 1676 – Venice 1729/1730; YCBA gives both years in different fields); Venetian landscape painter and stage designer, in London 1708–10 and 1711–16 (Google Art Project metadata on Commons). Not yet used in `content/paintings.yaml` | Commons file page | OK |
| Title / date / medium / size | *Rehearsal of an opera*, ca. 1709, oil on canvas, 48.3 × 55.9 cm | YCBA record https://collections.britishart.yale.edu/catalog/tms:1007 | VERIFIED |
| Collection / number | Yale Center for British Art, Paul Mellon Collection, B1981.25.523 | YCBA; Wikidata Q23699904 | VERIFIED |
| Subject | One of a series of small pictures of musical performances in domestic interiors that Ricci made in London; traditionally read as a rehearsal for an Italian opera, possibly a private concert by opera musicians; the man with the outstretched arm "is thought to be Nicola Grimaldi" (Nicolini), the castrato. Instruments tagged: harpsichord, cello, double bass, violin, chitarrone (no oboe) | YCBA | OK. The pairing note says only "Italian opera singers and players around 1709, painted by a Venetian" |
| Rights | Artist d. 1729/30. YCBA: "Public Domain", CC0 1.0; Commons `{{PD-Art|PD-old-100-1923|deathyear=1729}}` | YCBA; Commons | VERIFIED |
| Image | `File:Marco_Ricci_-_Rehearsal_of_an_opera_-_Google_Art_Project_(2328395).jpg`, 5431 × 4507 (Google Art Project). Checked visually on a 1280 px thumbnail: canvas only, no frame, natural colour | Commons API | OK |
| Pairing | Op. 7 (c. 1715) is built on the model of the opera aria (Brilliant notes); Albinoni was above all an opera composer; Ricci was a Venetian working for Italian opera; the years match | | OK |

The second YCBA version (B1981.25.524 per Wikidata Q23699891, `File:Marco_Ricci_-_Rehearsal_of_an_opera_-_Google_Art_Project.jpg`, 5173 × 4101, with a dog in the foreground) is a near-equal alternative.

---

## 4. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Albinoni a Venetian, eldest son of a wealthy paper merchant | Wikipedia ("His father was Antonio Albinoni, a wealthy paper merchant") https://en.wikipedia.org/wiki/Tomaso_Albinoni ; Brilliant notes (father "obtained the rights to manufacture paper and playing cards"; "firstborn sons such as Tomaso would take over their father's business") https://www.brilliantclassics.com/media/1551306/95410-Oboe-Concertos-Liner-Notes-Download.pdf | OK |
| Signed himself "dilettante", a gentleman not living from music | Brilliant notes ("correctly described himself on his compositions as a Dilettante … 'without making it their main occupation' (H. C. Koch). Albinoni did not shed this label until 1709"); Giazotto's 1945 title "musico di violino dilettante veneto" (Wikipedia reference) | OK |
| Famous above all for operas, staged across Italy | Wikipedia ("famous in his day as an opera composer"; Venice, Genoa, Bologna, Mantua, Udine, Piacenza, Naples) | OK |
| Op. 7, *Concerti a cinque*, printed in Amsterdam by Estienne Roger around 1715; 12 concertos; Nos. 3, 6, 9, 12 for one oboe, 2, 5, 8, 11 for two; 1, 4, 7, 10 strings | Wikipedia list (Amsterdam 1715; numbering); Brilliant notes (Roger; "the 1715 Concerti a cinque, Op.7"; the same numbering); IMSLP (Estienne Roger, c. 1715) https://imslp.org/wiki/12_Concerti_a_cinque,_Op.7_(Albinoni,_Tomaso) | OK. The Brilliant notes also say "Opp. 7 (1717)" in one sentence; the guide says "around 1715" |
| "Five-part" ensemble (*a cinque*) | Wikipedia list: for solo violin, 1 or 2 oboes, 2 violins, viola, cello and basso continuo | OK |
| Among the first oboe concertos printed; the first Italian known to give the oboe a solo role in a concerto | Wikipedia ("He is the first Italian known to employ the oboe as a solo instrument in concerti (c. 1715, in his op. 7) and publish such works", citing Buelow 2004, p. 467; "although earlier concerti featuring solo oboe were probably written by German composers such as Telemann or Händel"); Brilliant notes ("among the earliest representatives of the genre, and were the first oboe concertos … to appear in printed form") | OK (cautious "among the first") |
| Modelled on the opera aria: oboe silent during the opening ritornello, then short phrases answered by strings; slow movement a long line over accompaniment; oboe above the violins | Brilliant notes ("like the solo voice in the operatic aria, the solo oboe is silent during the opening orchestral ritornello … leads in with mostly short solo phrases, which are answered by the strings"; slow movement "devoting it entirely to the accompaniment of the oboe line, which often resembles a through-composed cantilena"; "set the line in a tessitura above that of the violins") | OK |
| Fast–slow–fast, helped to make it standard | Brilliant notes ("contributed to the establishment of this form as the standard") | OK |
| Natural trumpet: no valves; full scale only in the highest register | Wikipedia "Natural trumpet" (valveless, harmonic series; diatonic scales by playing in the extreme upper register) https://en.wikipedia.org/wiki/Natural_trumpet | OK |
| Trumpeters often borrow Baroque oboe concertos, many on the piccolo trumpet | Wikipedia "Piccolo trumpet" (Scherbaum and André, transcriptions of Baroque works) https://en.wikipedia.org/wiki/Piccolo_trumpet ; MusicWeb (this disc's Albinoni "a transcription of an Albinoni oboe concerto") | SECONDARY (general; the guide does not say which instrument Helseth uses) |
| Roger's editions carried Albinoni's music beyond Italy | Brilliant notes ("Roger's distribution network reached far and wide … as far afield as England") | OK |
| Bach wrote keyboard fugues on his themes | Wikipedia (BWV 950 and 951) | OK |
| *Adagio in G minor* largely by Remo Giazotto | Wikipedia ("attributed to him but largely written by Remo Giazotto"; Mangano's find of a Dresden-stamped transcription "has cast some doubt") | OK ("largely") |
| Movement order Allegro – Adagio – Allegro | Spotify titles (both recordings) | VERIFIED |
| Inner layout of each movement (ritornello lengths, number of solos, the mid-movement ritornello in another key) | General Albinoni/Op. 7 practice from the Brilliant notes; no score read (an IMSLP download was not possible from this session) | UNVERIFIED (details); see Re-time |
| Key of the Adagio | not given (table uses `Tempo | Duration` only) | not found |

---

## 5. Re-time (every stop is ≈)

Reference: Helseth / Norwegian Chamber Orchestra, Spotify `4wL0H6UyrYeyRk4Sg9kARN`, tracks 4–6. No score read. Stops placed from the ritornello plan described in the Brilliant notes and the track lengths; all three tracks are short, so errors of 10–20 s matter.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Allegro | 2:41 | 0:00, 0:20, 0:35–1:20, 1:20, 1:35–2:20, Last 20 seconds | Length of the opening ritornello (soloist ≈ 0:20, ± 10 s); whether there is a clear mid-movement ritornello at ≈ 1:20 |
| II Adagio | 2:42 | 0:00, 0:15, 0:50–1:50, Last 30 seconds | Whether the strings introduce the solo at all (the trumpet may enter at once) |
| III Allegro | 2:06 | 0:00, 0:15, 0:30–1:45, Last 15 seconds | Soloist's entry (± 10 s) |
