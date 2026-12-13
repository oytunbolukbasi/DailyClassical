# Verification: Richard Strauss – Piano Quartet in C minor, Op. 13

Piece id `richard-strauss-piano-quartet`. Checked on 2026-12-13 (batch 2026-12b, group A).
Files: `content/drafts/en/richard-strauss-piano-quartet.md`, `content/drafts/tr/richard-strauss-piano-quartet.md`, `content/drafts/de/richard-strauss-piano-quartet.md` (`check-de.py` ✓).
Shared-file additions (paintings.yaml, no new glossary terms, new composer `richard-strauss`): `content/research/richard-strauss-piano-quartet.shared.md`.

**How the checks were done:** Spotify embed page `__NEXT_DATA__` fetched with curl from a Turkish network (2026-12-13); MusicBrainz API (release and url relations); MusicWeb International review header; en.wikipedia (a Good Article that summarises the 2021 Henle preface by Peter Jost, which itself returned 404); LA Phil / Hollywood Bowl note (Eric Bromberger); Villa Musica Kammermusikführer (Karl Böhmer); the movement incipits on Commons (`Strauss - Piano Quartet - I. Allegro.svg` etc., rendered and read for tempo, metre and key signature). The IMSLP scores could not be opened (IMSLP now shows a CAPTCHA to scripts; not bypassed), so no bar counts were used. Status key: OK = matches a primary or reliable source; VERIFIED = checked directly in the embed / API; UNVERIFIED = not confirmed.

## 1. Reference recording: Fauré Quartett (Sony Classical, 2013)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album / performers | Fauré Quartett | Embed: album "Strauss & Mahler - Piano Quartets & Lieder", tracks 1–4 credited "Richard Strauss, Fauré Quartett" | https://open.spotify.com/embed/album/77lQ5xe4s9qXfM1v9isbdw | VERIFIED |
| Members (yaml comment) | Erika Geldsetzer, Sascha Frömbling, Konstantin Heidrich, Dirk Mommertz | en.wikipedia "Fauré Quartet": founded 1995 at the Karlsruhe Musikhochschule, first concert January 1996, line-up unchanged | https://en.wikipedia.org/wiki/Faur%C3%A9_Quartet | OK |
| Label / catalogue | Sony Classical 88843 023672 | MusicWeb header "Sony Classical 88843 023672"; Wikipedia recordings table "Sony 88843023672, 2014, 37:05" | https://musicweb-international.com/classrev/2014/Jun14/Mahler_Strauss_qts_88843023672.htm | OK |
| Recorded / venue | 3–6 November 2013, Gustav-Mahler-Saal, Toblach | MusicWeb header: "Recorded 3–6 November 2013, Gustav Mahler-Saal, Toblach, Italy" | same | OK (secondary; booklet not seen) |
| Release | 2014 | MusicBrainz release c58bdce8-e4cb-4d29-809c-1f78d890ca92: Sony Classical, 2014-03-17, barcode 886444337304; its url relations link this Spotify album | https://musicbrainz.org/release/c58bdce8-e4cb-4d29-809c-1f78d890ca92 | OK |
| Spotify | 77lQ5xe4s9qXfM1v9isbdw | product owner's choice; linked from MusicBrainz | embed | VERIFIED |

| Track | Movement (Spotify title) | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 1 | Klavierquartett in C-Moll Op. 13: I. Allegro | 814494 | 13:34 | true |
| 2 | II. Scherzo | 377050 | 6:17 | true |
| 3 | III. Andante | 464385 | 7:44 | true |
| 4 | IV. Finale - Vivace | 570073 | 9:30 | true |
| | Total | 2226002 | 37:06 → `duration_min: 37` | |

Tracks 5–10 are Strauss songs (Cäcilie, Die Nacht, Morgen, Zueignung, Heimliche Aufforderung, Allerseelen) with Simone Kermes; 11–12 Mahler songs; 13 Mahler, Klavierquartett a-Moll (12:15). All 13 tracks `isPlayable: true`. The guide says only "songs by Strauss and Mahler with the soprano Simone Kermes" (the arranger, reportedly Dietrich Zöllner, is not used).

**Exposition repeat.** The Commons incipit of movement I shows a start-repeat sign after bar 1, so the exposition carries a repeat. Movement I lasts 13:34 here against 11:10 (Sawallisch and colleagues, Arts) and 10:41 (Menuhin Festival Piano Quartet) on MusicBrainz, while the Fauré Quartett is *faster* than Sawallisch in II–IV (23:31 against 27:35). Nash Ensemble (Hyperion) takes 13:55. The guide therefore says the Fauré Quartett plays the repeat. Inference from timings, not heard: if wrong, the stop "≈ 3:50 repeat" and everything after it in movement I must be re-timed.

**Also recommended:** none given. Spotify's catalogue could not be searched from this session (the web search tool does not index open.spotify.com album pages for this work, and MusicBrainz has no Spotify links for other recordings). Candidates to check by hand: Nash Ensemble (Hyperion CDA67574, rec. April 2006, Henry Wood Hall, London, 40:30); Mozart Piano Quartet (MDG 643 1355).

## 2. Painting: Carl Spitzweg, *Spanish Serenade* (*Spanisches Ständchen*), c. 1856

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist / title / date | Carl Spitzweg (Munich 1808 – Munich 1885), *Spanisches Ständchen*, about 1856 ("um 1856"); Commons gives the full title *Spanisches Ständchen. Serenade aus dem „Barbier von Sevilla“* | https://www.sammlung.pinakothek.de/de/artwork/ZKGPQPd4gA/carl-spitzweg-1808/spanisches-staendchen-11560 | OK |
| Collection | Bayerische Staatsgemäldesammlungen, Sammlung Schack, Munich (Saal 10), inv. 11560; acquired by Count Adolf Friedrich von Schack in 1864; oil on canvas, 67.8 × 53.3 cm | Pinakothek collection API (`/api/search?phrase=Spanisches Ständchen`); Commons file page | OK |
| Image | `File:Carl-spitzweg-spanisches-staendchen.jpg`, 4487 × 5742, source bavarikon (BSG-OBJ-0000000000000277), {{PD-old-auto-expired\|deathyear=1885}} | https://commons.wikimedia.org/wiki/File:Carl-spitzweg-spanisches-staendchen.jpg | OK |
| Rights | Spitzweg died 23 September 1885: public domain worldwide. The museum's own web image is CC BY-SA; the Commons file is a faithful reproduction of a 2-D PD work (no new right, EU DSM art. 14), handled like the Schwind entry from the same museum | Commons | OK |
| Not reused | No Spitzweg in `content/paintings.yaml` or any `*.shared.md` (grep) | – | OK |

**Pairing (facts).** The quartet's first edition appeared in July 1886 from Jos. Aibl in Munich, owned by Eugen Spitzweg (en.wikipedia, Piano Quartet, citing the Henle preface: "Strauss received a payment of 200 marks from his publisher Eugen Spitzweg, owner of the Aibl Publishing House"). IMSLP (Aibl): management passed in 1837 to Eduard Spitzweg (1811–1884); his son Eugen Spitzweg (1840–1914) later ran it (https://imslp.org/wiki/Aibl). de.wikipedia "Carl Spitzweg": Carl had two brothers, the youngest Eduard; "Eduard Spitzwegs Sohn und damit Carl Spitzwegs Neffe Eugen Spitzweg"; Carl died in Munich on 23 September 1885, 18 months after Eduard (https://de.wikipedia.org/wiki/Carl_Spitzweg). The autograph of the quartet is dated 1 January 1885, so "the year Strauss finished it" is correct.

## 3. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Written 1884, autograph dated 1 January 1885; Strauss aged 20 | en.wikipedia "Piano Quartet (Strauss)" (Background, citing Henle 2021) | OK. Sources differ: Bromberger (LA Phil) "began the quartet in Berlin in spring 1884"; Böhmer (Villa Musica) "1883/84", "des 19jährigen Strauss". The guide says only "in 1884 … finished on 1 January 1885"; yaml `year: 1885` = completion |
| "Brahmsschwärmerei" period; Brahms's G minor and C minor piano quartets as models; similar opening devices | en.wikipedia (Grove; Gilliam 1997, pp. 5–7) | OK |
| Berliner Tonkünstlerverein competition "a few weeks after the work's completion"; first prize, 300 marks, 24 entries (= 23 others); judges Dorn, Rheinberger, Wüllner | en.wikipedia (Henle); LA Phil: "won first prize among 24 entrants … 1886" | OK |
| Premiere Weimar, 8 December 1885, Strauss at the piano (Halíř, Hagel, Grützmacher) | en.wikipedia; LA Phil | OK |
| Dedicated to Duke Georg II of Saxe-Meiningen | en.wikipedia infobox and Background | OK |
| Strauss joined Meiningen in 1885 as Bülow's assistant | en.wikipedia "Richard Strauss" (body; the lead's "1883" refers to the start of his career and contradicts the body); Encyclopaedia Universalis "Meiningen (1885–1886)" https://www.universalis.fr/encyclopedie/richard-strauss/2-meiningen-1885-1886/ ; several biographies: October 1885 | OK (month not used) |
| Jost: Strauss later embarrassed by the Brahms likeness; programmed it until the 1920s | en.wikipedia (Henle) | OK, attributed to Jost |
| I: low unison subject in the strings, pause on a chord, piano erupts fortissimo in triplets; large theme groups, not concise motifs; second theme "one of the first great Strauss cantilenas" (Finscher, via Böhmer) | en.wikipedia (Structure); Villa Musica https://www.kammermusikfuehrer.de/werke/2291 | OK |
| I: Kennedy: "the real Strauss … in the Till-like way in which he switches moods" | en.wikipedia, citing Kennedy's Hyperion notes (CDA67574) | OK (paraphrased) |
| I metre 4/4 (C), tempo Allegro ♩ = 120 (editorial), exposition repeat sign | Commons incipit `Strauss - Piano Quartet - I. Allegro.svg` | OK |
| II: Scherzo Presto, E-flat major, 3/4 (dotted minim = 104 in the incipit); leaping motif in variants; octave drops; trio lyrical, instruments take turns; trio in B major (Böhmer: "H-Dur"); trio recalled in the coda; Prestissimo close | en.wikipedia; LA Phil; Villa Musica; incipit; trio marking *Molto meno mosso* from the Nash and Sawallisch track titles on MusicBrainz | OK (B major from one source only) |
| II: Pohl, Musikalisches Wochenblatt, 14 July 1887 (Cologne, ADMV festival): scherzo so difficult rhythmically that "you must be able to keep time very well just to listen to it" | en.wikipedia (Reception), citing https://anno.onb.ac.at/cgi-content/anno?aid=muw&datum=18870714&seite=6 | OK in English (paraphrased). German original not checked: the DE text paraphrases without quotation marks |
| III: Andante in F minor, 4/4; gentle string introduction ("Vorhang", Böhmer); long elegiac piano theme, strings take it up tentatively; lyrical second subject in the viola; both developed | en.wikipedia; Villa Musica; LA Phil; incipit (4 flats, F–A♭–C arpeggios in the piano's left hand under the melody) | OK |
| III: triplet figure foreshadows *Ariadne auf Naxos* (Kennedy) | en.wikipedia | OK; where it occurs is not known, so it is a "Things to notice" item without a time |
| IV: Vivace, 2/4, C minor; turbulent; first theme "sharp edges", syncopated; second theme in the cello *molto con espressione*; ends on a C minor chord | en.wikipedia; LA Phil; incipit (f, accents in viola and cello) | OK |
| Fauré Quartett founded 1995 in Karlsruhe, unchanged line-up | en.wikipedia "Fauré Quartet" | OK |

Not used: the duke's letter of thanks; the Vossische Zeitung review (1886); Johnstone (1904); Strauss to Bülow, "by no means a pleasant and flattering piece" (German original not found).

## 4. Re-time (all stops are ≈; derived from the movement structure in the sources above, the incipits and the exact track lengths, not heard)

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Allegro | 13:34 | 0:00, 0:30, 1:40, 3:00, 3:50, 7:40, 9:40, 11:00, Last minute | Everything after 3:00 depends on the exposition repeat being played (inferred from timings, see §1). Exposition ≈ 3:50 assumed from the Fauré/Sawallisch tempo ratio (0.85) and Sawallisch's 11:10 without repeat; development ≈ 7:40 and recapitulation ≈ 9:40 (± 45 s). Second theme ≈ 1:40 (± 30 s) |
| II Scherzo: Presto | 6:17 | 0:00, 0:40, 2:10, 3:40, 5:30, Last 20 seconds | Start and end of the trio (≈ 2:10, ≈ 3:40, ± 30 s); the coda's recall of the trio (≈ 5:30) |
| III Andante | 7:44 | 0:00, 0:15, 1:20, 2:30, 3:45–5:30, 5:30, Last minute | The viola's second theme (≈ 2:30) and the return (≈ 5:30), ± 45 s |
| IV Finale: Vivace | 9:30 | 0:00, 1:30, 2:45, 3:45–5:45, 5:45, 7:00, Last 30 seconds | Whether the finale has an exposition repeat is unknown (no score seen); second theme ≈ 1:30 and recapitulation ≈ 5:45 (± 1 min) |
