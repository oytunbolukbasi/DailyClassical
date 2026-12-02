# Verification: Schoenberg – Verklärte Nacht, Op. 4

Piece id `schoenberg-verklarte-nacht`. Checked on 2026-12-02 (batch 2026-12a, group B).
Files: `content/drafts/en/schoenberg-verklarte-nacht.md`, `content/drafts/tr/schoenberg-verklarte-nacht.md`.
Shared-file additions: `content/research/schoenberg-verklarte-nacht.shared.md`.

**How the checks were done:** Spotify embed `__NEXT_DATA__` (track and album) fetched with curl from a Turkish network; the album was found from the given track by opening `https://open.spotify.com/track/2ph5YjerC0iYMzu5l7gE0D` in the built-in browser (the track page links its album; the curl-served page and the embed do not). Album ℗ line read from the album page in the same browser. Other facts from the web pages listed below. Status key: OK / SECONDARY / UNVERIFIED. No personal data was sent anywhere.

---

## 1. Reference recording: Jansen, Brovtsyn, Grosz, Rysanov, Thedéen, Maintz (Decca, 2012). Product owner's choice

Given track: `2ph5YjerC0iYMzu5l7gE0D`, "Verklärte Nacht, Op. 4: 1. Sehr langsam (bar 1)", artists Schoenberg, Janine Jansen, Boris Brovtsyn, Amihai Grosz, Maxim Rysanov, Torleif Thedéen, Jens-Peter Maintz, release date 2012, `isPlayable: true`. The track page links the album **"Schubert: String Quintet - Schoenberg: Verklärte Nacht"**, `3UryiawoJI8M3Q0EE9EkIE`; the album embed lists the given id as track 1. Album page: "2012 · 9 songs · 1 hr 22 min", "℗ 2012 Decca Music Group Limited".

| Field | Value in guide | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Players | Jansen, Brovtsyn (vn); Grosz, Rysanov (va); Thedéen, Maintz (vc) | Spotify credits all six on tracks 1–5 (Rysanov is not credited on the Schubert); instruments: DG/Decca product page and MusicWeb review | https://open.spotify.com/embed/album/3UryiawoJI8M3Q0EE9EkIE ; https://www.deutschegrammophon.com/en/catalogue/products/schoenberg-schubert-janine-jansen-11698 ; https://www.musicweb-international.com/classrev/2013/July13/Schubert_quintet_4783551.htm | OK |
| Label / catalogue | Decca 478 3551 | MusicWeb heading "Decca 478 3551"; DG page UPC 00028947835516, label Decca | as above | OK |
| Recorded | 18–20 May 2012, Konzerthaus Dortmund | MusicWeb: "Konzerthaus, Dortmund, 18-20 May 2012"; Presto (search extract): "Recorded: 2012-05-20, Konzerthaus, Dortmund"; DG page: "recorded live in Dortmund in May 2012". The guide does not call it live (sources differ) | as above; https://www.prestomusic.com/classical/products/8028896--janine-jansen-plays-schoenberg-schubert (403 to scripts; search extract) | OK |
| Release | 2012 | Spotify ℗ 2012; AllMusic: 2 November 2012 (https://www.allmusic.com/album/MW0002467201, search extract); DG page: 1 April 2013 (international); janinejansen.com: 7 March 2013. `release_year: 2012` follows ℗ and the first release | | OK (note) |
| Tenth anniversary of Jansen's Utrecht festival | "In this recording" | DG page notes | DG page | OK |
| Five tracks follow tempo markings | "In this recording" | Track titles "1. Sehr langsam (bar 1)", "2. Breiter (bar 200)", "3. Schwer betont (bar 201)", "4. Sehr breit und langsam (bar 229)", "5. Sehr ruhig (bar 370)". **"bar 200" for track 2 is a Spotify/Decca typo for bar 100**: Henle's critical report (HN 1565) gives "100: … the tempo indication *Breiter* was altered … to *Viel breiter*", and Karajan's DG album on Spotify labels the same division "II. Molto rallentando (Bar 100)" (`2bzUcEVAaw7IT75pbxULGz`). Track 2 lasting 6:28 confirms it cannot start at bar 200 | https://www.henle.de/media/2c/65/fd/1708325837/1565_(1).pdf | OK |

### Durations (Spotify embed, album 3UryiawoJI8M3Q0EE9EkIE)

| Track | Title | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 1 | Verklärte Nacht, Op. 4: 1. Sehr langsam (bar 1) | 401373 | 6:41 | true |
| 2 | 2. Breiter (bar "200", = 100) | 387746 | 6:28 | true |
| 3 | 3. Schwer betont (bar 201) | 155946 | 2:36 | true |
| 4 | 4. Sehr breit und langsam (bar 229) | 580813 | 9:41 | true |
| 5 | 5. Sehr ruhig (bar 370) | 262706 | 4:23 | true |
| | Total | 1788584 | 29:49 → `duration_min: 30` | |

Tracks 6–9 are Schubert's String Quintet (not used). MusicWeb gives 29:50 for the Schoenberg.

---

## 2. Also recommended: Hollywood String Quartet with Alvin Dinkin and Kurt Reher (1950)

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Why | First recording of the sextet version, made under Schoenberg's supervision; the Testament CD reissue entered Gramophone's Hall of Fame | https://www.thestrad.com/playing-hub/masterclass-schoenbergs-verklärte-nacht/16540.article (search extract); https://gramophone.co.uk/review/the-hollywood-string-quartet | OK |
| Recorded | 21–22 August 1950, Hollywood | AllMusic performance page (search extract): https://www.allmusic.com/performance/verklärte-nacht-for-string-sextet-op-4-mq0000623812 ; The Strad: "In August 1950" | SECONDARY |
| Original label | Capitol; `release_year: 1951` | Capitol is confirmed (The Strad); the LP's catalogue number (often given as P-8118) and exact release year were not confirmed from a primary source, so `catalogue_number: null`; 1951 is the usual date of the LP | UNVERIFIED (year) |
| Spotify | https://open.spotify.com/album/7E65T2BJu6hnDXoNd74M6n "Schoenberg: Verklärte Nacht, Op. 4 & Pelleas und Melisande, Op. 5 (Remastered 2021)", ℗ 2021 JPK Musik. Tracks 1–5: 3:05 / 9:41 / 2:31 / 9:32 / 4:26, all `isPlayable: true`, credits "Hollywood String Quartet, Alvin Dinkin, Kurt Reher" | embed + album page | VERIFIED |
| Alternative found | `2FgqpwKlxpe5qu7DJcK235` (same performance, one track of 28:40, compilation labelled "(1955)") | embed | not used |

---

## 3. Painting: Edvard Munch, *Summer Night. The Voice*, 1896

| Field | Value | Source | Status |
| --- | --- | --- | --- |
| Object | *Summer Night. The Voice* (*Sommernatt. Stemmen*), oil on unprimed canvas, 90 × 119.5 cm, Munch Museum (MUNCH), Oslo, MM.M.00044, Woll M 394; dated 1896 by the museum | https://www.munch.no/en/object/MM.M.00044 (search extract); Wikidata Q18890989 | OK |
| Date | Secondary sources sometimes give 1894 or 1894–95 for this version; the earlier version (1893) is in the Museum of Fine Arts, Boston. The guide uses the museum's 1896 | search results; https://collections.mfa.org/objects/33634/summer-nights-dream-the-voice | OK (note) |
| Image | File:Edvard Munch - The Voice , Summer Night - Google Art Project.jpg, 4589 × 3467, Google Art Project, `{{PD-Art|PD-old-auto-1923|deathyear=1944|country=Norway}}` | https://commons.wikimedia.org/wiki/File:Edvard_Munch_-_The_Voice_,_Summer_Night_-_Google_Art_Project.jpg | OK |
| Rights | Munch died 1944 (> 70 years); faithful reproduction of a 2-D PD work | – | OK |
| Image check | Downloaded at 960 px: correct colours (blue night, brown trunks, pale yellow moon pillar), canvas only, no frame | – | OK |
| Pairing: 1896 | Dehmel's *Weib und Welt*, with "Verklärte Nacht", appeared in 1896 (Schönberg Center introduction) | https://schoenberg.at/en/schoenberg/kompositionen/transfigured-night-op-4 | OK |
| Pairing: same Berlin circle | eMunch (Munch Museum): the Zum schwarzen Ferkel circle "during the early 1890s … consisted of … the German poet Richard Dehmel"; Munch arrived in Berlin in October 1892 and became a regular. The guide says only that they belonged to the same circle, not that they were close | https://emunch.no/ENGART_ferkel_eng.xhtml ; https://en.wikipedia.org/wiki/Zum_schwarzen_Ferkel | OK |
| Subject | A woman standing among tree trunks by the shore, moon and its reflection behind; first shown in Berlin in 1893 (Boston version) as part of a series "Love" | search extract (MFA / Munch Museum) | OK |

---

## 4. Facts in the guide

Main sources: Arnold Schönberg Center, work page with introduction by Therese Muxeneder and Schoenberg's 1950 programme notes (German text) (ASC) https://schoenberg.at/en/schoenberg/kompositionen/transfigured-night-op-4 (read in the built-in browser; scripted fetches get a bot check); Wikipedia https://en.wikipedia.org/wiki/Verkl%C3%A4rte_Nacht (W); Andre de Cillo Rodrigues, "A Forma da Noite: uma proposta de análise formal da Noite Transfigurada", *Revista Música* 21/2 (2021), pp. 183–210, http://revistas.usp.br/revistamusica/article/download/190211/178473/532434 (R); Henle HN 1565 critical report (H).

| Claim | Source | Status |
| --- | --- | --- |
| Composed in about three weeks, September 1899, on holiday at Payerbach (Semmering) with Zemlinsky and his sister Mathilde; manuscript dated 1 December 1899 | ASC ("in just three weeks in September 1899, while vacationing in Payerbach at Semmering"); W ("just three weeks") | OK |
| Schoenberg 25 | born 13 September 1874 | OK |
| Married Mathilde 1901 | W (Schoenberg article: October 1901) | OK |
| Dehmel's poem in *Weib und Welt*, 1896; five stanzas: forest scene (1, 3, 5), woman (2), man (4); she carries a child by another man; he accepts it | ASC; W | OK |
| Poem lines quoted: "Zwei Menschen gehn durch kahlen, kalten Hain" (first line), "Das Kind, das du empfangen hast, / sei deiner Seele keine Last", "die Wärme flimmert von dir in mich, von mir in dich", "du wirst es mir, von mir gebären", "Zwei Menschen gehn durch hohe, helle Nacht" (last line) | Dehmel (d. 1920, public domain); lines as quoted in Schoenberg's 1950 notes (ASC). Translations made for the guide | OK |
| Five sections matching the stanzas; rondo-like (narrator's walks framing the speeches) | ASC (Muxeneder: "parallel in rondo form"); R (Wellesz, Dahlhaus: rondo ABA'CA'') | OK |
| Programme music for chamber group; "restricts itself to sketching nature and expressing human emotions"; can be appreciated as "pure" music | ASC (1950 notes) | OK |
| Wagner's model-and-sequence + Brahms's developing variation | R quoting Schoenberg ("na minha Noite Transfigurada a construção temática se baseia no modelo Wagneriano de modelo e sequência … e na técnica Brahmsiana de Variação em Desenvolvimento"); W (Brahms's structure, Wagner's harmony; *Tristan* chromaticism) | OK |
| Rejected by a Viennese society because of a "nonexistent" inverted ninth chord; "one cannot perform that which does not exist" | W (names the "Vienna Music Society"); Schoenberg's *Harmonielehre* is usually cited as naming the Wiener Tonkünstlerverein. The guide says "a Viennese musicians' society" | OK (cautious) |
| Premiere 18 March 1902, Musikverein, Rosé Quartet + Franz Jelinek (va) and Franz Schmidt (vc) | W | OK |
| Hissing, fist fights at the premiere; soon a great success | ASC 1950 notes: "bei seiner Erstaufführung in Wien ausgezischt wurde und Unruhe und Faustkämpfe verursachte. Aber es hatte sehr bald großen Erfolg." Told as Schoenberg's recollection | OK |
| "One of his most played" | W: the string orchestra version "is the one most often recorded and performed"; general | SECONDARY |
| String orchestra version 1917, revised 1943 | ASC; W | OK |
| D minor to D major; first half ends in E-flat minor, one note left as a bridge to "the extreme contrast" of D major | ASC 1950 notes ("endet auf es-Moll … mit dem äußersten Gegensatz D-Dur zu verbinden"); R (bars 219–228 E-flat minor, 229 D major) | OK |
| Tonic pedal at the start; theme A bars 1–28; woman's speech from bar 29 (first theme in D minor), fermata, second theme in B-flat minor (bar 50: loneliness), third theme in C minor (fidelity; R: theme L in C minor bar 75), fourth theme in E major (bar 100), development, caesura, "contrasting, homogenous passage, with new shadings of timbre" as bridge (R: bar 188, theme Q), third section from the opening motive (bar 201) | ASC (Muxeneder); R tables 2–8 | OK |
| Chorale-like cadence ≈ bar 41 | R ("tem início um tema coral", theme G "cadência estendida", bars 41–45) | OK |
| Climactic rise: she accuses herself of a great sin | ASC 1950 notes ("Ein höhepunktartiger Aufstieg … wie sie sich selber ihrer großen Sünde bezichtigt") | OK |
| E-flat return of the E major theme's ending (bars 169–174) | R (N in E-flat, bars 169–174) | OK |
| Man's section: muted runs and harmonics = moonlight; secondary theme over a shimmering accompaniment, becoming a violin–cello duet; transition to a new theme of "warmth"; another new theme for his resolve; climax repeating the man's theme | ASC (1950 notes; Muxeneder: "Mutes and harmonics express … the 'beauty of the moonlight'") | OK |
| D-flat major surprise (bar 320) before the return of D (bar 337) | R ("modulação surpreendente para Réb maior (compassos 319-320)"; return 16 bars later) | OK |
| Coda: opening theme in D major (bars 370–390, 401–406), new texture from bar 407 | R; ASC (fifth section "based … on the opening motive, now transformed to major") | OK |
| Total 418 bars | R | OK (not in guide) |
| Instruments in individual stops (violins for the outburst, violin–cello duet) | The duet is from Schoenberg's notes; "violins" for the outburst is a reasonable reading of the score, not checked bar by bar | SECONDARY |

---

## 5. Re-time

All stops are estimates (≈), placed from the bar positions in Rodrigues's tables and Schoenberg's notes, scaled to each track's exact length, with the Hollywood Quartet's track splits as a cross-check (their track 1, 3:05, ends at about bar 33). Nobody has listened against these tracks.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Sehr langsam (bars 1–99) | 6:41 | 0:00, 1:00–2:40, 2:45, 3:35, 4:00, 5:15, Last 30 seconds | Bar 29 outburst (≈ 2:45, ± 20 s) and bar 75 C minor theme (≈ 5:15, ± 30 s) |
| II Breiter (bars 100–200) | 6:28 | 0:00, 1:20, 2:00–4:30, 4:30, 5:40, Last 20 seconds | Peak of the climb and the E-flat return (≈ 4:30, ± 40 s) |
| III Schwer betont (bars 201–228) | 2:36 | 0:00, 1:00, 1:40, Last 15 seconds | E-flat minor cadence (≈ 1:40) |
| IV Sehr breit und langsam (bars 229–369) | 9:41 | 0:00, 0:40, 1:20, 2:00, 3:15, 4:10–6:00, 6:10, 7:20, Last minute | Duet (≈ 2:00), D-flat theme (≈ 6:10) and climax (≈ 7:20), ± 45 s |
| V Sehr ruhig (bars 370–418) | 4:23 | 0:00, 0:45–1:50, 2:45, 3:15, Last 30 seconds | Coda texture (≈ 3:15, ± 30 s) |
