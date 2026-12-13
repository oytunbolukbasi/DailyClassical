# Verification: Say – Istanbul Symphony

Piece id `say-istanbul-symphony`. Checked on 2026-12-13 (batch 2026-12b, group B). New composer `say` (Fazıl Say, living): entry and sources in `content/research/say-istanbul-symphony.shared.md`.
Files: `content/drafts/{en,tr,de}/say-istanbul-symphony.md`. `python3 content/research/check-de.py say-istanbul-symphony` → ✓.

**How the checks were done:** Spotify embed `__NEXT_DATA__` and album page from a Turkish network (2026-12-13); the Naïve booklet V 5315 (PDF on the Naxos Music Library CDN: https://cdn.naxosmusiclibrary.com/sharedfiles/booklets/NVE/booklet-V5315.pdf), whose notes on each movement are **Fazıl Say's own words**; the composer's website; Aynur Elhan Nayir's analysis of the score and recording (2017, peer-reviewed, with tempo markings, metres, makams and form of each movement); MusicWeb International's review of the disc.

**Fazıl Say's own words / the YouTube introduction.** The product owner's video (hr-Sinfonieorchester, Frankfurt, 10 Nov 2012, https://www.youtube.com/watch?v=8ZtMVdnnm_Q, spoken introduction in German) has no subtitles and **was not used**; nothing in the guide is reconstructed from it. The guide uses one short attributed quote, "Ben kendim eski İstanbul'la yaşıyorum" ("I live with the old Istanbul"), which Nayir (2017, p. 2049) prints in Turkish from the documentary on the symphony (*İstanbul Senfonisi* Belgeseli, A.K. Müzik Yapım, 2010; the Naïve DVD also carries a documentary by Anıl Çelik). EN and DE translate it; TR gives Say's own Turkish. Everything else Say said is paraphrased from the booklet (no further quotation marks).

## 1. Reference recording (product owner's choice): Karadağ, Güngör, Köselerli / Aykal / Borusan Istanbul Philharmonic (Naïve, live 2010)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Performers | Burcu Karadağ (ney), Hakan Güngör (kanun), Aykut Köselerli (Turkish percussion) / Gürer Aykal / Borusan Istanbul Philharmonic Orchestra | Booklet p. 16: "Borusan Istanbul Philharmonic Orchestra / Burcu Karadağ - Ney / Hakan Güngör - Kanun / Aykut Köselerli - Kudüm, Bendir, Darbuka / Gürer Aykal - Conductor"; back cover "Aykut Köselerli – Turkish Percussions". Spotify credits on tracks 1–7: Fazıl Say, Gürer Aykal, Borusan Istanbul Philharmonic Orchestra | booklet ; https://open.spotify.com/embed/album/1UuKNluWWlNe8ioP6gL1i5 | OK. The brief's "Fazıl Say (piano)" is a Spotify artist credit for the composer: Say does not play in the symphony (no piano in the score; see §3), so he is not listed as a soloist. |
| Label / catalogue | Naïve, V 5315 | Booklet back: "Naïve V 5315", "© 2012 NAÏVE"; DVD EDV Naïve 1057; MusicWeb header "NAÏVE V5315" | booklet ; https://musicweb-international.com/classrev/2013/May13/Say_V5315.htm | OK |
| Recorded / venue | 25 December 2010, live; Lütfi Kırdar International Convention and Exhibition Center, Istanbul | Booklet p. 4: "Recorded in concert 25 December 2010 / Lütfi Kırdar International Convention and Exhibition Center / Istanbul, Turkey". Nayir: Turkish premiere 25 Dec 2010, Borusan / Aykal, same soloists | booklet ; Nayir 2017, p. 2048 | OK |
| Release | 2012 | Booklet © 2012; Spotify album page `music:release_date` 2012-11-02; AllMusic (search snippet) 5 Nov 2012 | https://open.spotify.com/album/1UuKNluWWlNe8ioP6gL1i5 | OK |
| Spotify | 1UuKNluWWlNe8ioP6gL1i5 | "İstanbul Senfonisi (Hezarfen Ney Konçertosu)", 11 tracks, ℗/© 2024 Say Productions (a reissue with Turkish titles; same timings as the Naïve edition `2dfKurp23K9Lrr43tjzipR`, ℗ 2010 naïve, where tracks 10–11 are `isPlayable: false` in Turkey) | embed | OK (fixed by the brief) |
| Award | ECHO Klassik 2013, special jury award | en.wikipedia (Fazıl Say, Honours: "ECHO Klassik 2013 Special Jury Award with Istanbul Symphony Album"); IDSO page (ECHO 2013 jüri özel ödülü) | https://en.wikipedia.org/wiki/Faz%C4%B1l_Say ; https://idso.ktb.gov.tr/TR-436471/istanbul-devlet-senfoni-orkestrasi.html | OK (two sources, one secondary) |

| Track | Movement (Spotify title) | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 1 | I. Nostalji | 576973 | 9:36 | true |
| 2 | II. Tarikat | 221973 | 3:41 | true |
| 3 | III. Sultanahmet Camii | 423600 | 7:03 | true |
| 4 | IV. Hoş Giyimli Genç Kızlar Adalar Vapurunda | 249373 | 4:09 | true |
| 5 | V. Haydarpaşa Garı'ndan Anadoluya Gidenler Üzerine | 254026 | 4:14 | true |
| 6 | VI. Alem Gecesi | 441306 | 7:21 | true |
| 7 | VII. Final | 373520 | 6:13 | true |
| | Total | 2540771 | 42:21 → `duration_min: 42` | |

Tracks 8–11 (*Hezarfen*, Mannheim / Ettinger) also `isPlayable: true` on this edition. The booklet prints 9:37 / 3:42 / 7:04 / 4:09 / 4:14 / 7:21 / 6:14; the guide uses the Spotify times. Spotify writes "Anadoluya"; the TR file uses the correct "Anadolu'ya" (as on fazilsay.com and in Nayir).

**Seven movements:** `movement_count: 7`, allowed by the brief (as for Holst's Planets). One movement = one track.

## 2. Also recommended: none

No second commercial recording was found. Presto, AllMusic and Schott list only the Naïve disc (Spotify has it twice, `1UuKNluWWlNe8ioP6gL1i5` and `2dfKurp23K9Lrr43tjzipR`, the same recording). Schott's site mentions "Istanbul Symphony ∙ hr-Sinfonieorchester ∙ Howard Griffiths", which is the hr concert video, not an album. `also_recommended: []` (the parser accepts an empty list).

## 3. Facts in the guide

| Claim | Source | Status |
| --- | --- | --- |
| Say born 1970 in Ankara | en/tr Wikipedia (14 January 1970, Ankara) | OK |
| Composed 2008–2009; begun 6 February 2008; `year: 2009` | fazilsay.com ("Year of composition: 2008–2009"); Nayir p. 2048 ("6 Şubat 2008 tarihinde yazmaya başlamıştır"); booklet ("op. 28 (2009)") | OK |
| Commissioned by WDR and the Konzerthaus Dortmund; Say's residency there; 2010 Istanbul and Ruhr European Capitals of Culture | Booklet p. 3 ("Commissioned by Westdeutscher Rundfunk and Konzerthaus Dortmund"); fazilsay.com (five-year residency at Dortmund; Istanbul and the Ruhr area 2010 European Cultural Capitals); en Wikipedia (Dortmund 2005–2010) | OK |
| World premiere 13 March 2010, Konzerthaus Dortmund, WDR Sinfonieorchester Köln, Howard Griffiths | Booklet p. 3 (date and place); fazilsay.com (orchestra, conductor); Nayir p. 2048 (all, and the three Turkish soloists) | OK |
| Seven movements, a portrait of the city | fazilsay.com ("a portrait of the city in seven movements"); booklet | OK. Nayir links the number to Istanbul's seven hills; not used (no source by Say) |
| Orchestra + ney, kanun, Turkish percussion (kudüm, bendir, darbuka) | fazilsay.com instrumentation; booklet; Nayir | OK. Descriptions of the instruments are general knowledge (ney = end-blown reed flute; kanun = plucked zither on the knees; kudüm = small paired kettledrums; bendir = frame drum; darbuka = goblet drum) |
| "I live with the old Istanbul" / the Istanbul of 2009 speaks to him less than dreams | Nayir p. 2049, quoting the documentary: "2009 yılının İstanbul'u, bana fazla hitap etmiyor, bana daha çok hayaller hitap ediyor. Ben kendim eski İstanbul'la yaşıyorum." | OK (the one quote) |
| Makams Hicaz (I, VII), Segâh (III), Karcığar (VI); uneven metres 13/8 (I), 9/8 (I, VI), 12/8 3+2+2+2+3 and limping 3/4+3/4+3/4+2/4 waltz (IV), 7/8 (V), 7/4 (VI) | Nayir pp. 2049–2052; booklet (Segah, Karcığar, hijaz) | OK |
| Tempo markings Adagio / Allegro assai / Adagio mistico / Prestissimo / Andante moderato / Allegro assai / Andante maestoso | Nayir (from the score) | OK (single source; not on Spotify or in the booklet) |
| I: "ocean waves" instrument, Sea of Marmara, rises from and returns to the sea; nostalgia for the 1940s or 1910s | Booklet (Say) | OK |
| I: Hicaz theme in cellos then all strings; kanun enters freely, ney imitates; music moves lower and pauses "like a question"; kudüm; 1453 conquest; 13/8 counted 3/4 + 2/4 + 3/8; brass explosions; 9/8 percussion; mehter march *Ceddin Deden* in the brass; return of the theme on B-flat; ney over the sea at the end | Nayir pp. 2049–2050 ("1453, İstanbul'un Fethini tasvir ederek" in Say's own words; "Ceddin Deden"); booklet mentions "the Conquest of Istanbul" among the city's symbols | OK. "3 + 2 + 1½ of an ordinary beat" = 6 + 4 + 3 eighths, a listener's rendering of 3/4 + 2/4 + 3/8 |
| II: zikr, "la ilahe illallah", repetition and rhythm attract Say | Booklet (Say) | OK |
| II: A–B–A; percussion predominant; atonal; anger at religion used for political ends; B = timpani glissando, trombone and tuba archaic melody, developed fugally | Nayir p. 2050 (citing Say 2010); MusicWeb ("percussion strongly predominant") | OK. The anger is attributed to Nayir "drawing on the composer's own comments" (she cites "Say F.-2010"), not quoted |
| III: Sultan Ahmed Mosque; "infinitely meditative" interior; "like a ney concerto"; Segah first theme gives way to the violas' second theme; large explosions with ney and kudüm | Booklet (Say); Nayir (shifting 2/4, 3/4 metres; Sufi-like ney melody; second theme the most memorable; tutti climax; return of the ney theme) | OK (paraphrased, no quotation marks) |
| IV: islands as summer retreat where Greeks, Jews, Alevi and Sunni Turks lived together | Booklet (Say) | OK |
| IV: scherzo; four girls = flute, oboe, clarinet, bassoon; young man = kanun; tuba = ferry horn, four times; marimba brings back the theme; kanun in hicaz; quarrel with darbuka | Nayir pp. 2050–2051; MusicWeb ("Scherzo") | OK |
| V: Haydarpaşa a symbol of Istanbul; Say's childhood in Ankara and the night train | Booklet (Say) | OK |
| V: 7/8 aksak, bendir like a train, leads "like a conductor"; first portrait, loving second; middle with string tremolos and siren-like brass; dramatic portrait; outburst; train approaches and moves away | Nayir p. 2051; MusicWeb ("a gentle, somewhat naïve train piece in 7/8") | OK. Haydarpaşa on the Asian shore, trains to Anatolia and the Middle East: booklet ("Anatolia, Asia, and the Middle East") |
| VI: opens with a kanun improvisation, the only part not by Say; köçekçe; final köçekçe his own in Karcığar; middle theme from a well-known song used as a metaphor | Booklet (Say) | OK |
| VI: the song is "Dök zülfünü meydana gel" by Tanburi Mustafa Çavuş (Hisar-Buselik); 7/4 then 9/8; bendir; Romani style; trumpet cries, "as if drunk"; kanun Lento; attacca into the Final; a Sulukule tavern | Nayir pp. 2051–2052; MusicWeb ("opens and closes with an improvised kanun solo", "quite frenetic") | OK (the song's name from Nayir only) |
| VII: fff opening, the modern city (15 million, stress, traffic); main theme in ney, strings and high bassoon; flashes of all movements' themes; ends in the sea with the hijaz theme; the ney and everyone in search of the old Istanbul | Nayir p. 2052; booklet (Say, "Final"; and the pull quote "The ney reed flute is making a plaintive attempt to remember the past … everyone, is in search of beautiful Istanbul") | OK |
| Recording live at the Turkish premiere with the world-premiere soloists | Booklet; Nayir p. 2048 | OK |

Sources consulted, not used: Hürriyet Daily News on the 2009 interview and the 2010 premiere (instrument list only); Anadolu Agency report on the Dortmund premiere; the İKSV 2022 programme (movement list).

## 4. Painting: Fausto Zonaro, *Amusement on the Caique*, c. 1891–1910

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist / title / date | Fausto Zonaro (1854–1929), *Amusement on the Caique*, oil on canvas, "Late 19th Century – Early 20th Century" (GAP earliest 1891, latest 1910) | https://artsandculture.google.com/asset/FwF1BJ1MzIzcnA | OK. No exact year found; `c. 1891–1910` follows GAP's range (Zonaro lived in Istanbul from 1891/92 to 1909). GAP's "610 × 380 cm" is surely mm (61 × 38 cm); size not used |
| Collection | Pera Museum, Istanbul; Orientalist Paintings Collection; Suna and İnan Kıraç Foundation | GAP page | OK |
| Context | Reproduced in Adolphe Thalasso's *Deri Se'adet ou Stamboul, porte du bonheur* (Paris, 1925), in the section on caiques | GAP page text | NOTE, not used in the guide |
| Zonaro | Born 1854 near Padua, died 1929 in Sanremo; in Istanbul from the early 1890s to 1909; court painter to Abdülhamid II from 1896 ("Ressam-ı Hazret-i Şehriyari") | https://en.wikipedia.org/wiki/Fausto_Zonaro | OK ("almost twenty years" = 1891/92–1909) |
| Rights | Artist died 1929 → PD; Commons {{PD-Art-two-auto\|1929}}; Google Art Project file, 5869 × 3649 | https://commons.wikimedia.org/wiki/File:Fausto_Zonaro_-_Amusement_on_the_Caique_-_Google_Art_Project.jpg | OK |
| Not reused | No Zonaro in `content/paintings.yaml` (checked 2026-12-13) | – | OK |
| Titles | TR *Kayıkta Eğlence*, DE *Vergnügen im Kaik*: faithful translations; no Turkish museum title was found | – | NOTE |

**Pairing.** Three veiled women with a parasol sit in a long rowing caique on the Bosphorus; behind them sailing boats, smoking steamers and a skyline of domes and minarets. It matches Say's fourth movement (young women on an Istanbul boat), the sea that frames the symphony, and the old Istanbul Say says he lives with, painted by a European who lived in the city.

## 5. Re-time (all stops are ≈; derived from Nayir's movement-by-movement description of the score, the booklet and the track lengths, not heard)

Nayir gives the form of each movement (I A–B–A with the 1453 battle as B; II A–B–A; III A–B–A; IV A–B–A–B1–A; V A–B–A; VI A–B–A after the taksim; VII A–B) but no bar numbers or timings, so every stop is placed by proportion. There is little published analysis: the stops are kept broad, and these are the least certain in the batch.

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Nostalgia | 9:36 | 0:00, 0:30, 1:45–3:00, 3:15, 4:00–6:30, 7:00, Last minute | The start of the battle (≈ 3:15, ± 1 min) and the return of the theme (≈ 7:00, ± 1 min) |
| II Religious Order | 3:41 | 0:00, 1:00, 1:30–2:30, 2:30, Final bars | The middle section (≈ 1:00, ± 30 s) |
| III Blue Mosque | 7:03 | 0:00, 0:30, 2:30, 3:30–5:00, 5:15, Last minute | The violas' second theme (≈ 2:30, ± 1 min) |
| IV Ferry to the Princes' Islands | 4:09 | 0:00, 0:30–1:10, 1:10, 1:50, 3:00–3:40, Last 15 seconds | The waltz (≈ 1:10) and the quarrel (≈ 3:00), ± 30 s |
| V Haydar Pasha train station | 4:14 | 0:00, 0:15, 0:50, 1:40–2:30, 2:30–3:20, Last 45 seconds | The middle section and the outburst, ± 30 s |
| VI Oriental Night | 7:21 | 0:00, 1:20, 2:15–3:45, 3:45–5:00, 5:00–6:15, Last minute | The length of the improvised kanun taksim (≈ 1:20, could be 0:45–2:00), which shifts every later stop |
| VII Final | 6:13 | 0:00, 0:20, 1:30–3:00, 3:00–4:15, 4:30, Last minute | The flashes of earlier themes (≈ 1:30–3:00) and the return of the Hicaz theme (≈ 4:30), ± 1 min |
