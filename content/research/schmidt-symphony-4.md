# Verification: Schmidt – Symphony No. 4 in C major

Piece id `schmidt-symphony-4`. Checked on 2026-12-13 (batch 2026-12b, group C).
Files: `content/drafts/en/schmidt-symphony-4.md`, `content/drafts/tr/schmidt-symphony-4.md`, `content/drafts/de/schmidt-symphony-4.md` (`check-de.py`: ✓).
Shared-file additions (paintings.yaml, new composer `schmidt` with portrait, sources, re-time rows): `content/research/schmidt-symphony-4.shared.md`. No new glossary terms.

**How the checks were done:** Spotify embed page `__NEXT_DATA__` fetched with curl from a Turkish network (2026-12-13); DG product page; MusicWeb International review header (Feb 2021); the score preface by Christoph Schlüren for the Musikproduktion Höflich reprint of the 1980 critical edition (German original and English translation, with Schmidt's own words); IMSLP work page; Österreichisches Musiklexikon; Wikipedia; Wikimedia Commons API; the Staatliche Museen zu Berlin online collection. The score itself (IMSLP, UE 1934) was not downloaded. Status key: OK = matches a primary or reliable source; VERIFIED = checked directly in the embed / API; UNVERIFIED = not confirmed.

## 1. Reference recording: Paavo Järvi / Frankfurt Radio Symphony (DG, live 2018)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Album | Franz Schmidt: Complete Symphonies, Spotify `4fgMythJOoMzkzkcmA04eO` | Embed title "Franz Schmidt: Complete Symphonies", 16 tracks; symphony 4 = tracks 13–16 | https://open.spotify.com/embed/album/4fgMythJOoMzkzkcmA04eO | VERIFIED |
| Performers | Paavo Järvi / Frankfurt Radio Symphony Orchestra | Spotify credits on 13–16: "Frankfurt Radio Symphony Orchestra, Paavo Järvi"; track 13 and 16 add "Balázs Nemes"; track 14 adds "Ulrich Edelmann, Peter-Philipp Staemmler" | embed | VERIFIED |
| Soloists' roles | Nemes trumpet; Edelmann violin (concertmaster); Staemmler cello | **The brief's assumption that Edelmann is the cellist is wrong.** Ulrich Edelmann is the orchestra's "Erster Konzertmeister im Sinfonieorchester des Hessischen Rundfunks" (violin) (infranken.de interview, updated 20.07.2022). Peter-Philipp Staemmler is a cellist, "Principal Cellist of the Frankfurt Radio Symphony" since 2017 (GENUIN artist page). Balázs Nemes: principal trumpet of the hr orchestra (brawoo 2009 article). The cello solo in II is therefore almost certainly Staemmler's; Edelmann presumably has violin solo passages in the Adagio (not located without the score) | https://www.infranken.de/lk/bad-kissingen/profi-musiker-ulrich-edelmann-im-interview-dieses-erlebnis-hat-alles-veraendert-art-5504462 ; https://www.genuinclassics.com/artist267-peter-philipp-staemmler ; https://www.brawoo.de/wp-content/uploads/2009-6-30.pdf | OK (the guide says only what Spotify credits and their instruments) |
| Label / catalogue | Deutsche Grammophon 483 8336 (3 CDs) | DG product page: release 11 Sep 2020, UPC 00028948383368; MusicWeb: "DEUTSCHE GRAMMOPHON 4838336 [3 CDs: 180:43]" | https://www.deutschegrammophon.com/en/catalogue/products/franz-schmidt-complete-symphonies-paavo-jaervi-12080 ; https://www.musicweb-international.com/classrev/2021/Feb/Schmidt-sys-4838336.htm | OK |
| Recorded / venue | April 2018 (live), Alte Oper, Frankfurt | MusicWeb header: "rec. live, March 2013 (2), March 2017 (1), hr-Sendesaal, Frankfurt; February 2014 (3), April 2018 (4 & Intermezzo), Alte Oper, Frankfurt" (same in a UPenn library record found by search) | MusicWeb as above | OK (no exact day found) |
| Producer / engineer | not in yaml | Udo Wüstendorfer (producer), Philipp Knop (balance engineer) per Qobuz | https://www.qobuz.com/be-fr/album/franz-schmidt-complete-symphonies-paavo-jarvi/k9f4zdwpvjlqb | not used |

| Track | Movement (Spotify title) | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 13 | Symphony No. 4 in C Major: I. Allegro molto moderato - Passionato | 867013 | 14:27 | true |
| 14 | II. Adagio - Piu lento - Adagio | 753653 | 12:33 | true |
| 15 | III. Molto Vivace | 432426 | 7:12 | true |
| 16 | IV. Tempo primo un poco sostenuto - Passionato - Tempo primo. Allegro molto moderat[o] | 620573 | 10:20 | true |
| | Total | 2673665 | 44:33 → `duration_min: 45` | |

All other tracks of the album (symphonies 1–3, *Notre Dame* Intermezzo) are also `isPlayable: true`.

## 2. Also recommended: Zubin Mehta / Vienna Philharmonic (Decca)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Spotify | `6kTfKZEvdN4LX8DdTGv4Ek` | "Schmidt: Symphony No.4 / Schoenberg: Chamber Symphony", 5 tracks; Schmidt tracks 1–4 credit "Vienna Philharmonic, Zubin Mehta" (track 2 adds Emanuel Brabec, cello); 15:34 / 15:10 / 15:29 / 2:49, all `isPlayable: true`. Note the odd track split (the album's track 4 is only the last 2:49): fine for a recommendation, unusable as a reference | https://open.spotify.com/embed/album/6kTfKZEvdN4LX8DdTGv4Ek (album id from the `music:album` tag of track `1lRd1mXOim1ZmcQGKhInKu`) | VERIFIED |
| Label / catalogue | SXL 6544 (LP); 440 615-2 (CD) | Discogs mirror: Decca SXL 6544, UK, 1972; Gramophone review cites "SXL6544, 2/73"; BBC Music Magazine reissue review: Double Decca 440 615-2 with Mahler 2 | https://muzilla.ru/disco/release/4004854 ; https://www.classical-music.com/reviews/reissues/mahlerschmidt | OK |
| Recorded | 1971 | A reissue review gives 1971 (search result); BBC review "(1975/72)" without saying which is which | – | UNVERIFIED (1971 vs 1972) |
| Venue | Sofiensaal, Vienna | Discogs-mirror listing per search summary; Decca's usual Vienna venue then | – | UNVERIFIED (secondary only; comment in yaml) |

Not usable as references: Sinaisky / Malmö SO (Naxos 8.572118, Spotify `29KRAYrk8nRQk3yIKXY7Kh`): tracks 2 and 4 `isPlayable: false` from Turkey. Petrenko / Berliner Philharmoniker (Berlin Phil Media 2020): on Spotify only as a one-track single (`65YXvOj2IMdjx0obrtDSzw`, first movement).

## 3. Painting: Caspar David Friedrich, *Der Mönch am Meer* (*The Monk by the Sea*), 1808–10

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist / title / date | Caspar David Friedrich (1774–1840), *Mönch am Meer*, 1808–1810 | https://id.smb.museum/object/965511 (→ search.smb.museum/object/obj-965511) | OK |
| Collection / medium / size | Alte Nationalgalerie, Staatliche Museen zu Berlin, NG 9/85; oil on canvas, 110 × 171.5 cm | same | OK |
| Image | `File:Friedrich, Caspar David - Mönch am Meer - Alte Nationalgalerie in Berlin.jpg`, 3531 × 2270, source SMB; {{PD-Art\|PD-old-auto-expired\|deathyear=1840}} | https://commons.wikimedia.org/wiki/File:Friedrich,_Caspar_David_-_M%C3%B6nch_am_Meer_-_Alte_Nationalgalerie_in_Berlin.jpg | OK |
| Rights | Friedrich d. 1840. SMB states for this object's photo: "Fotonachweis: Staatliche Museen zu Berlin, Alte Nationalgalerie / Andres Kilger Public Domain Mark 1.0" (not the CC BY-NC-SA that ruled out the SMB photo of the pendant *Abtei im Eichwald* for `schubert-symphony-8`). Fallback: Google Art Project file (3543 × 2254, PD-Art), which shows the state before the 2016 restoration ("Zustand vor der Restaurierung") | SMB page ; https://commons.wikimedia.org/wiki/File:Caspar_David_Friedrich_-_Der_M%C3%B6nch_am_Meer_-_Google_Art_Project.jpg | OK |
| Not reused | *Mönch am Meer* is not in `content/paintings.yaml` (its pendant *Abtei im Eichwald* is, for `schubert-symphony-8`; a different painting). Friedrich appears four times already | grep | OK |

**Pairing.** No historical link to Schmidt; the link is the idea. The painting is famous for its almost empty composition: one small figure facing a vast sea and sky. Schmidt said of the solo trumpet that opens and closes the symphony that it is "the last music one takes across into the beyond" (preface, below). The pairing note says no more than that.

## 4. Facts in the guide

| Claim | Source URL | Status |
| --- | --- | --- |
| Composed 1932–33; Symphony No. 4 in C major; "Requiem für meine Tochter"; Emma died shortly after giving birth to her daughter Marianne | https://repertoire-explorer.musikmph.de/wp-content/uploads/vorworte_prefaces/1509.html (Schlüren, preface, May 2014); https://imslp.org/wiki/Symphony_No.4_(Schmidt,_Franz) ("Requiem für meine Tochter") | OK |
| Emma (1902–1932), only daughter, died 1932 after the birth of her first child (Marianne, 1932–1989) | https://www.musiklexikon.ac.at/ml/musik_S/Schmidt_Franz.xml ; https://en.wikipedia.org/wiki/Franz_Schmidt_(composer) ; BBC Music Magazine (Erik Levi, 2025): "His only daughter, Emma ..." https://www.classical-music.com/features/composers/franz-schmidt | OK ("only daughter": Schmidt also had a son, Ludwig Zirner, outside marriage (ÖML), so the guide says "only daughter", not "only child") |
| Premiere 10 January 1934, Golden Hall of the Musikverein, Vienna Symphony (Wiener Symphoniker), Oswald Kabasta, the dedicatee | Preface; IMSLP | OK (Wikipedia names no orchestra; one search summary said Vienna Philharmonic: not supported) |
| Single span, four sections played without a break; finale reprises the first movement | Preface ("einsätzige Form ... nach Adagio und Scherzo die Wiederaufnahme des Kopfsatzes ... als Finale"); Wikipedia (all four movements attacca) | OK |
| Schmidt on the trumpet theme: „Es ist sozusagen die letzte Musik, die man ins Jenseits hinübernimmt, nachdem man unter ihren Auspizien geboren und das Leben gelebt hat.“ EN and TR are our own translations of this German (not the preface's English) | Preface (German) | OK |
| Schmidt on the finale: „Nach dem eine Katastrophe andeutenden Abschluss der Durchführung (Scherzo) tritt die Reprise des ersten Satzes ein, in der alles gereifter und verklärter erscheint.“ → "suggesting a catastrophe", "everything appears more mature and transfigured" | Preface | OK |
| Second theme's return in the strings: „ein Sterben in Schönheit, wobei das ganze Leben noch einmal vorbeizieht“ | Preface | OK |
| Funeral march at the centre of the Adagio, in broadened tempo, symbolising the requiem | Preface; Michael Steinberg (SF Symphony note, quoted on theclassicalgirl.com): drumming that begins in the timpani and takes over the orchestra, cellos begin a mournful threnody, its climax the focal point of the symphony | OK |
| Wunderer discussion: solemn close vs fading with the symphony's beginning; Schmidt chose the meditative ending | Carl Nemeth, *Franz Schmidt* (1957), quoted in the preface | OK |
| Trumpet solo opens and closes the work; cello solos open the Adagio, the first beginning at the end of the first movement | Wikipedia; Apple Music Classical note; AllClassical | OK |
| Scherzo: strings enter in staggered groups, echoes from solo bassoon and cor anglais; builds to a climax, then fades | Apple Music Classical work note https://classical.music.apple.com/ca/work/franz-schmidt-1874-pp10 | OK |
| Main themes of the first part return in the scherzo; trumpet motto audible there | Preface; MusicWeb 2024 Somm review | OK |
| Finale opens with the trumpet theme on horn; relentless timpani strokes and crescendo; ends with lone trumpet | Apple Music Classical note; jpc listing (finale restates the trumpet theme on horn); preface ("Zum Schluss erklingt wieder das Trompetenthema des Beginns") | OK. One review (Classical Music Sentinel, MDG/Blunier) mentions a "final desolate note on the solo horn": the very last note may belong to a horn; the guide says only that the trumpet plays the melody and the music fades |
| Second theme in the finale: strings, harp glitter, horns above | MusicWeb 2009 (Chandos, N. Järvi) review | OK |
| Percussion includes cymbals, tam-tam | IMSLP instrumentation | OK (placing the tam-tam at the Adagio climax follows the classicalgirl description of "the shattering reverberating sound of the gong, the crashing cymbals"; exact bar UNVERIFIED) |
| Schmidt a cellist in the Court Opera orchestra 1896–1913/14 (Philharmonic to 1911), often under Mahler; later director (1925–27) and rector (1927–31) of the academy | ÖML; Wikipedia | OK |
| Duration under Schmidt c. 40 min, under Kabasta 45–46 | Preface | not used |

Keys: the movements table gives C major for I and IV only; keys of II and III not confirmed without the score ("–"). Metre column omitted (as in `sibelius-symphony-7`), for the same reason.

## 5. Re-time (all stops are ≈; derived from the preface's section layout (score pages: Allegro molto moderato p. 1, Adagio p. 39, Più lento p. 44, Poco a poco Tempo di Adagio p. 56, Molto vivace p. 63, Tempo I p. 118), programme notes and the exact track lengths, not heard)

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Allegro molto moderato | 14:27 | 0:00–1:45, 1:45, 3:00–5:00, 5:00, 7:30–10:30, 10:30–12:30, Last 2 minutes | End of the trumpet solo (≈ 1:45, ± 20 s); second theme (≈ 5:00, ± 1 min) and the *Passionato* (≈ 7:30, ± 1 min) are placed by proportion only |
| II Adagio | 12:33 | 0:00, 1:30–3:00, 3:00, 4:30–7:00, 7:00–8:00, 8:00–9:30, 9:30, Last minute | Start of *Più lento* (≈ 3:00; pages 39–44 of 63 suggest 2:30–3:30), the climax (≈ 7:00–8:00, ± 1 min) and the return (≈ 9:30; p. 56 suggests 9:00–10:00). Whether the track starts on the cello solo or just after it |
| III Molto vivace | 7:12 | 0:00, 0:45, 1:30–3:30, 3:30–5:30, 5:30–6:30, Last 40 seconds | All middle stops; the breakdown ≈ 5:30–6:30 (± 45 s) |
| IV Tempo primo | 10:20 | 0:00, 1:30–3:00, 3:00, 5:00–7:00, 7:00–8:30, Last 90 seconds | Second theme ≈ 3:00 (± 1 min), *Passionato* ≈ 5:00–7:00 (± 1 min); the final trumpet entry within the last 90 seconds |
