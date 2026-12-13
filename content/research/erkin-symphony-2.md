# Verification: Erkin – Symphony No. 2

Piece id `erkin-symphony-2`. Checked on 2026-12-13 (batch 2026-12b, group B). Composer `erkin` already in `content/composers.yaml` (nothing to add).
Files: `content/drafts/{en,tr,de}/erkin-symphony-2.md`. `python3 content/research/check-de.py erkin-symphony-2` → ✓.

**How the checks were done:** Spotify embed `__NEXT_DATA__` and album page from a Turkish network (2026-12-13); Discogs release 5273148 (via search snippets: the page and the API refused unauthenticated access) and Apple Music for the Hungaroton disc; the Naxos booklet 8.572831 (Aydın Büke's notes, https://cdn.naxosmusiclibrary.com/sharedfiles/booklets/NAC/booklet-8.572831.pdf), the main source on the symphony; The Classical Reviewer's movement-by-movement description of the Naxos recording; MusicWeb International; Ümit Fışkın's analysis of Erkin's scales (2025). Very little has been published on this symphony: no bar-by-bar analysis was found, so the stops are broad.

## 1. Reference recording (product owner's choice): Şimşek / Budapest Philharmonic (Hungaroton, 1992)

| Field | File value | Verified value | Source URL | Status |
| --- | --- | --- | --- | --- |
| Performers | Hikmet Şimşek / Budapest Philharmonic Orchestra | Spotify credits on tracks 1–3; Apple Music; Discogs | https://open.spotify.com/embed/album/1ct1ij5n6w3ZaJQnQ3oGqM ; https://classical.music.apple.com/de/album/388383216 | OK. Verda Erman is credited on every track by Spotify and Apple, but she is the soloist of the Sinfonia concertante only (Discogs: "Piano – Verda Erman (tracks: 4–6)"); not listed for the symphony |
| Label / catalogue | Hungaroton HCD 31528 | Discogs "Hungaroton – HCD 31528"; retail listing of the 2014 reissue "Catalogue No: HCD31528" | https://www.discogs.com/release/5273148 (search snippet) | OK (snippets only; page 403) |
| Recorded / venue | 1992; venue `null` | Discogs: "Recorded 1992 [1-6], 1976 [7]"; no venue stated anywhere found | Discogs; Park Foundation mirror of the Discogs data, https://parkfoundation.vercel.app/releases/5273148 | OK / venue UNVERIFIED |
| Release | 1992 | Discogs: ℗ 1992 Hungaroton on booklet and inlay, ℗ 1993 on the disc, released 1993; Apple Music: ℗ 1992 Hungaroton Records Ltd., 18 August 1992. Spotify page: release 2014-11-01, ℗/© 2014 Hungaroton (digital reissue) | Discogs; Apple; https://open.spotify.com/album/1ct1ij5n6w3ZaJQnQ3oGqM | NOTE: 1992 (℗ year) used; the disc itself may have appeared in 1993 |
| Spotify | 1ct1ij5n6w3ZaJQnQ3oGqM | "Erkin: Sinfonia Concertante for Piano and Orchestra - Symphony No. 2 - Köcekce-Dance Rhapsody", 7 tracks | embed | OK (fixed by the brief) |

| Track | Movement (Spotify title) | ms | Time | isPlayable |
| --- | --- | --- | --- | --- |
| 1 | Symphony No. 2: I. Allegro | 593866 | 9:53 | true |
| 2 | Symphony No. 2: II. Adagio | 544000 | 9:04 | true |
| 3 | Symphony No. 2: III. Allegro | 562160 | 9:22 | true |
| | Total | 1700026 | 28:20 → `duration_min: 28` | |

Other tracks: 4–6 Sinfonia concertante (11:28 / 8:38 / 7:23), 7 *Köçekçe* (9:13), all playable.

## 2. Also recommended: Kuchar / Istanbul State SO (Naxos 8.572831, 2014)

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Spotify | `3hutoSfFnioz549Sy7cNbn`, symphony = tracks 5–7: "I. Allegro non troppo" 9:58 (598026 ms), "II. Adagio" 8:30 (510413), "III. Allegro "Alla köçekçe"" 9:11 (551173), all `isPlayable: true` (2026-12-13) | https://open.spotify.com/embed/album/3hutoSfFnioz549Sy7cNbn | OK |
| Label, recorded, venue, release | Naxos 8.572831; 29–30 November 2014, Fulya Cultural Centre, Istanbul; ℗ 2016 | booklet; already verified for `erkin-violin-concerto` (content/research/erkin-violin-concerto.md) | OK |

## 3. Facts in the guide

| Claim | Source | Status |
| --- | --- | --- |
| Erkin 1906–1972, one of the Turkish Five | composers.yaml; Naxos booklet | OK |
| Symphony No. 1 completed (and performed) in 1946; No. 2 begun 1948, completed 1951, orchestration finished only in 1958; no further symphony; "the peak of his output in this sphere" | Naxos booklet (Büke); The Classical Reviewer ("finished in 1951 it was not orchestrated until 1958"); MusicWeb (1948–1958) | OK. Other datings: Discogs tracklist "1951–1954"; Turan 2025 lists "İkinci Senfoni (1951)"; Daniels "1948–1951; rev (orchd) 1958". `year: 1958` = completion of the orchestration and premiere |
| First performance 2 July 1958, Munich, Munich Philharmonic | Naxos booklet ("first performed on 2nd July 1958 in Munich, by the Munich Philharmonic Orchestra, conducted by Karl Öhring"); The Classical Reviewer repeats it | NOTE: single source (the review follows the booklet); no Turkish or German source found. The guide says "according to the notes for the Naxos recording" and leaves out the conductor's name, which could not be checked |
| Modal melodies in Western forms | Naxos booklet ("melodies emerging in modal style are expertly combined with Western forms") | OK |
| Erkin's own synthetic scales, some derived from makams | Fışkın, Ü. (2025), "Analysing Synthetic Scale Structures in Ulvi Cemal Erkin's Piano Sonata, 1st and 2nd Symphonies", *Konservatoryum* 12 (1): 1–13, https://doi.org/10.26650/CONS2025-1613880 (I: theme begins on D in the violins, a rotation of the Hungarian minor; bars 161–171 a mode "abstracted from Makam Hüzzam"; rotations of Saygun's Alaca Dor scale) | OK |
| Three movements, Allegro / Adagio / Allegro – Alla köçekçe | Fışkın ("Allegro, Adagio, Allegro alla köçekçe"); Naxos booklet ("The beginning of the third movement is titled Allegro – Alla Köçekçe"). Spotify (Hungaroton) gives only "III. Allegro"; the Naxos edition "I. Allegro non troppo" | OK; I is given as on the reference tracks ("Allegro") |
| II: theme and eight variations, like a passacaglia; theme in the bass instruments recalls a prayer from a Mevlevi dervish ceremony; orchestra joins gradually; explosion of sound in the middle; decreases until silence | Naxos booklet | OK |
| II: opens slowly in the basses; instruments added; a Turkish melody appears; inexorable forward motion; percussion, then brass; melancholy passage, "more a stasis than peace"; hushed coda | The Classical Reviewer, 4 Sept 2016, https://theclassicalreviewer.blogspot.com/2016/09/theodore-kuchar-and-istanbul-state.html | OK (one review, of the Naxos recording) |
| I: dancing Turkish-inflected theme with quieter contrasting passages; gentle flute and oboe idea over a hushed orchestra, taken by muted brass; timpani herald a pounding, raucous section, "even angrily"; quieter woodwind passages; dramatic surges; pulls back, then a sudden dynamic end | The Classical Reviewer | OK (one review; the order of events is the reviewer's, the times are mine) |
| III: köçek = young male dancer in women's clothing; Erkin includes dance melodies collected from all over Anatolia, as in *Köçekçe* | Naxos booklet | OK |
| III: strong repeated string motif pointed up by brass; quieter woodwind melody; developed with percussion; faster passage of woodwinds over pizzicato strings; timpani pounding; series of variations; clarinet arabesques; opening idea returns to drive to the end | The Classical Reviewer | OK (one review) |
| III shares rhythms (not tunes) with *Köçekçe* | MusicWeb, https://musicweb-international.com/classrev/2016/Jul/Erkin_sy2_8572831.htm ("similarities, but not identities, in the final movement, based on the same rhythms") | OK |
| Where the finale's tunes come from | Booklet: "In answer to the assertion that he had taken the themes he used in Köcekçe from folk tunes, the final movement … consists entirely of folk tunes he had discovered for himself." Ambiguous: it may mean tunes he collected himself (MusicWeb reads it so) or tunes he invented in folk style (interlude.hk: "folk tunes he himself discovered") | NOTE: the guide says only "dance tunes from all over Anatolia", which the booklet states plainly a sentence earlier |
| Hikmet Şimşek 1924–2001, trained at the Ankara conservatory (graduated 1953) | en Wikipedia, https://en.wikipedia.org/wiki/Hikmet_%C5%9Eim%C5%9Fek | OK. Erkin taught at the same conservatory (composers.yaml); no teacher–pupil link is claimed |
| Sinfonia concertante with Verda Erman, *Köçekçe* on the disc | Spotify; Discogs | OK |
| *Köçekçe* 1943 | composers.yaml; Turan 2025 ("Köçekçeler Süiti (1943)") | OK |
| Keys | Modal; Fışkın's analysis shows no major/minor home key: `key: null`, no Key column | – |

Sources consulted, not used: Turan (2025, Yegah Musicology Journal, on the string quartet; only lists the symphony); interlude.hk review (one sentence); Hacettepe and YÖK theses on *Köçekçe* (not on the symphony).

## 4. Painting: Osman Hamdi Bey, *Two Musician Girls* (*İki Müzisyen Kız*), 1880

| Field | Value | Source URL | Status |
| --- | --- | --- | --- |
| Artist / title / date | Osman Hamdi Bey (1842–1910), *Two Musician Girls*, oil on canvas, 1880 (signed "Hamdy Bey 1880" lower right; GAP earliest and latest date 1880) | https://artsandculture.google.com/asset/SwEhRGp3ripP_w | OK |
| Collection | Pera Museum, Istanbul; Suna and İnan Kıraç Foundation, Orientalist Paintings Collection (PM_GAP_PC.029) | GAP data on the Commons page | OK |
| Painter | Studied law in Paris from 1860, turned to painting under Jean-Léon Gérôme and Gustave Boulanger, back in Constantinople in 1869; "pioneering painter" | https://en.wikipedia.org/wiki/Osman_Hamdi_Bey | OK ("one of the first Turkish painters trained in Paris"; Erkin studied in Paris 1925–1930, composers.yaml) |
| Rights | Artist died 1910 → PD; Commons {{PD-Art\|PD-old-100-1923\|deathyear=1910}}; Google Art Project file 2419 × 3527 | https://commons.wikimedia.org/wiki/File:Osman_Hamdi_Bey_-_Two_Musician_Girls_-_Google_Art_Project.jpg | OK. Larger gallery photos exist (shakko, 4608 × 3456, CC BY-SA; Pera 2015 photo 2939 × 3998) but the GAP scan is the clean, PD one |
| Not reused | No Osman Hamdi Bey in `content/paintings.yaml` (checked 2026-12-13) | – | OK |
| Titles | TR *İki Müzisyen Kız* (the usual Turkish title), DE *Zwei Musikantinnen* (translation) | – | OK |

**Pairing.** Two young women in an Ottoman interior, one tuning a long-necked lute, the other kneeling with a tambourine: music-making of the kind the köçekçe tradition belongs to, painted in the European academic manner by an Ottoman painter trained in Paris, as Erkin was a Paris-trained Turkish composer writing a European symphony on Turkish material. The pairing note says only that.

## 5. Re-time (all stops are ≈; derived from the booklet's description of II, The Classical Reviewer's sequence of events for all three movements and the track lengths, not heard)

The Classical Reviewer describes the Naxos recording (9:58 / 8:30 / 9:11); the Hungaroton tracks are of similar length (9:53 / 9:04 / 9:22), so the order of events is taken over and the times placed by proportion. For II the booklet's "theme and eight variations" gives nine roughly equal units of ≈ 1:00, with the climax "in the middle" (≈ variations 4–5).

| Mvt | Track length | Stops (≈) | Least certain |
| --- | --- | --- | --- |
| I Allegro | 9:53 | 0:00, 1:45, 2:30, 3:15–4:30, 4:30–6:00, 6:00–9:00, Last 30 seconds | Everything after 0:00: the flute-and-oboe idea (± 45 s) and the timpani section (± 1 min) |
| II Adagio | 9:04 | 0:00, 1:00–3:00, 3:00–4:30, 4:30–5:30, 5:30–8:00, Last minute | The climax (≈ 4:30–5:30, ± 45 s) |
| III Allegro – Alla köçekçe | 9:22 | 0:00, 0:40, 1:30–3:00, 3:30, 4:15, 5:00–7:00, 7:15, Last minute | The pizzicato passage (≈ 3:30) and the clarinet arabesque (≈ 7:15), ± 1 min |
