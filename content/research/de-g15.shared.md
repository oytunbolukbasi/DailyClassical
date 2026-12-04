# German batch, group g15: shared additions and decisions

Pieces: `salieri-requiem`, `vivaldi-four-seasons-autumn`, `vivaldi-four-seasons-summer`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files. Composer sheet: `salieri` (Vivaldi already done).

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Requiem | Requiem | Die katholische Totenmesse und ihre Vertonung | Die Messe für die Verstorbenen in der katholischen Kirche, benannt nach ihren ersten Worten, „Requiem aeternam“ („die ewige Ruhe“). Anders als die gewöhnliche Messe lässt sie das freudige Gloria und das Credo aus und fügt Texte wie das Dies irae hinzu. |
| Cor anglais | Englischhorn | Tiefere Oboe mit dunklem, klagendem Ton | Ein Holzblasinstrument aus der Familie der Oboe, eine Quinte tiefer als die Oboe gestimmt, mit einem birnenförmigen Schallstück, das ihm einen dunkleren, schwermütigeren Klang gibt. Trotz seines Namens ist es weder englisch noch ein Horn. |
| Responsory | Responsorium | Wechselgesang mit wiederkehrendem Kehrvers des Chors | Eine Form des liturgischen Gesangs, bei der eine Solostimme oder eine kleine Gruppe Verse singt und der Chor mit einem wiederkehrenden Kehrvers antwortet. Das Libera me, das nach der Totenmesse am Sarg gesungen wird, ist ein Responsorium. |
| Homophony | Homophonie | Alle Stimmen im selben Rhythmus | Musik, in der alle Stimmen im selben Rhythmus fortschreiten, als Folge von Akkorden, sodass die Worte eines Chors deutlich zu verstehen sind. Das Gegenteil der Polyphonie. |

Surface forms used: `[[requiem|Requiem]]`, `[[cor anglais|Englischhorn]]` (Salieri, Überblick), `[[responsory|Responsorium]]` (VII), `[[homophony|Homophonie]]` (Rote Fäden). Keys already in `content/de/glossary.md`: ritornello, continuo, tremolo, double stop (`[[double stop|Doppelgriffen]]`), crescendo, fugue.

## 2. Composers (DE)

```yaml
- id: salieri
  names.de: { name: Antonio Salieri, short: Salieri, short_genitive: Salieris }
  nationality.de: italienisch
  facts.born.de: "18. August 1750, Legnago"
  facts.died.de: "7. Mai 1825, Wien"
  facts.symphonies.de: "Zwei, beide in D-Dur: *Il giorno onomastico* (1775) und *La Veneziana*"
  facts.best_known_for.de: "Opern (*Les Danaïdes*, *Tarare*, *Axur, re d’Ormus*), das *Requiem* c-Moll, Lehrer von Beethoven, Schubert und Liszt"
  bio.de: |-
    Salieri wurde 1750 in Legnago geboren, einer kleinen Stadt in der Republik Venedig, und erhielt den ersten Musikunterricht von seinem älteren Bruder Francesco. 1764 hatte er beide Eltern verloren, und ein venezianischer Adliger, Giovanni Mocenigo, nahm ihn bei sich auf. In Venedig wurde der Komponist Florian Leopold Gassmann auf ihn aufmerksam und nahm ihn im Juni 1766 mit nach Wien, wo er die Ausbildung des Jungen leitete und bezahlte. Der Dichter Pietro Metastasio unterrichtete ihn in italienischer Verskunst und Deklamation, und Christoph Willibald Gluck wurde sein Freund und Ratgeber. 1774, nach Gassmanns Tod, übernahm Salieri dessen Stelle als Hofkomponist und Leiter der italienischen Oper; er heiratete Therese Helferstorfer, mit der er acht Kinder hatte.

    Die Oper machte ihn in ganz Europa bekannt. *Les Danaïdes* (Paris, 1784) wurde zunächst als Werk Glucks vorgestellt; *Tarare* (1787), auf ein Libretto von Beaumarchais, wurde auf Italienisch zu *Axur, re d’Ormus* und 1788 in Wien mit einem Text von Lorenzo Da Ponte aufgeführt. Im selben Jahr wurde er Hofkapellmeister und damit für die Musik der kaiserlichen Hofkapelle verantwortlich; das Amt hatte er bis 1824 inne, länger als jeder andere vor oder nach ihm. Er war auch ein hingebungsvoller Lehrer: Bezahlen musste bei ihm nur, wer sehr wohlhabend war. Zu seinen Schülern gehörten Beethoven, der ihm seine ersten Violinsonaten op. 12 widmete, Schubert, der junge Liszt, Johann Nepomuk Hummel und Mozarts jüngerer Sohn Franz Xaver.

    1804 schrieb er für seine eigene Beerdigung ein *Requiem* c-Moll. Innerhalb von drei Jahren verlor er erst seinen einzigen Sohn und dann seine Frau; 1815 schrieb er seine 26 Variationen für Orchester über *La Folia*. Im November 1823 unternahm er einen Suizidversuch und verbrachte die letzten anderthalb Jahre seines Lebens in ärztlicher Pflege, an Demenz erkrankt. Er starb am 7. Mai 1825 in Wien, und sein *Requiem* erklang im Juni desselben Jahres zum ersten Mal, bei der Messe zu seinem Gedenken. Damals verbreitete sich bereits das Gerücht, er habe Mozart vergiftet; es gibt keinen Beleg dafür, doch Puschkins Drama *Mozart und Salieri* (1831) und Peter Shaffers *Amadeus* (1979) machten es zur bekanntesten Geschichte über ihn.
  birthday_note.de: "Bei Salieri musste nur bezahlen, wer sehr wohlhabend war, so wie einst Gassmann die Ausbildung des verwaisten Salieri übernommen hatte. Bei ihm lernten Beethoven, Schubert und der junge Liszt."
  birthday_line.de: "An diesem Tag im Jahr 1750 in Legnago geboren."
  portrait.title.de: "Bildnis Antonio Salieris"
  portrait.collection.de: "Gesellschaft der Musikfreunde, Wien"
  # portrait.artist is a plain string (Joseph Willibrord Mähler): no de key.
```

## 3. Decisions

### A. Titles, paintings, names

1. **Vivaldi titles** „Die vier Jahreszeiten: Der Sommer, Konzert g-Moll“ / „… Der Herbst, Konzert F-Dur“, catalogue „op. 8 Nr. 2, RV 315“ / „op. 8 Nr. 3, RV 293“: the pattern of the published *Frühling*. Overview bullet 1 reuses the *Frühling* wording for *Il cimento …* and its gloss.
2. **Salieri title** „Requiem c-Moll“ (no German original title; the Latin genre name stays). Movement headings: Latin text incipits unchanged; English connecting words translated („Introitus und Kyrie“, „Sequenz: Dies irae“, „Offertorium: Domine Jesu und Hostias“, „Agnus Dei und Communio“). Alternative: „Offertory“ → „Opferung“ (older German liturgical term).
3. **Giorgione** = „Das Gewitter“, the German Wikipedia lemma (established German title), not a literal „Der Sturm“. Collection „Gallerie dell’Accademia, Venedig“.
4. **Rubens** = „Herbstlandschaft mit Blick auf Het Steen am frühen Morgen“, a faithful translation (no established German title found). Collection „National Gallery, London“ without „The“, as in the published German files. Alternative: keep „The National Gallery“.
5. **Friedrich** = „Friedhofseingang“, the traditional German title, matching the English „The Cemetery Entrance“ and the gate in the pairing note. The Dresden collection's current online record (Deutsche Digitale Bibliothek, Inv. 2197 B) calls it „Der Friedhof“. Alternative: „Der Friedhof“ (museum title).
6. **Pushkin, Rimsky-Korsakov** = „Puschkin“, „Rimski-Korsakow“ (§6.7a transliteration); play title *Mozart und Salieri*; *The Magic Flute* = *Die Zauberflöte*; *Calm Sea and Prosperous Voyage* = *Meeresstille und glückliche Fahrt*; „Calouste Gulbenkian Foundation“ in prose = „Calouste-Gulbenkian-Stiftung“ (yaml venue unchanged).
7. **Salieri `nationality.de`** „italienisch“, mirroring the English „Italian“. Alternative: „italienisch-österreichisch“ (German Wikipedia), like `deutsch-britisch` for Händel.
8. **„pupils“ (Salieri bio, birthday note)**: „all but the wealthiest were taught for nothing“ rephrased neutrally („Bezahlen musste bei ihm nur, wer sehr wohlhabend war“) to avoid a generic masculine; „Zu seinen Schülern gehörten …“ kept masculine because every pupil named is a man.

### B. Sonnet lines, score captions, sung texts

9. **Sonnet lines rendered in German from the Italian 1725 text** (as decided for *Frühling*, de-2b §3 no. 14), only where the English quotes a line in English: Summer „In der harten, von der Sonne entflammten Jahreszeit ermatten Mensch und Herde“ (*Sotto dura Staggion dal Sole accesa / Langue l’huom, langue ’l gregge*), „Sanft weht der Zephir“ (*Zeffiro dolce Spira*; the English „Gentle breezes blow“), „Doch jäh fährt der Nordwind dazwischen“ (*mà contesa / Muove Borea improviso*; the English „sweeps them aside“), „die Angst vor Blitzen und wildem Donner“ (*Il timore de’ Lampi, e tuoni fieri*), „Ach, nur allzu wahr sind seine Ängste“ (*Ah, che pur troppo i suoi timor son veri*); Autumn „Mit Tänzen und Gesängen feiert der Bauer die Freude über die glückliche Ernte“, „vom Trank des Bacchus erhitzt“ (*del liquor de Bacco accesi*), „Die milde Luft, die Behagen schenkt, lässt alle von Tanz und Gesang ablassen“ (the Italian syntax: the air makes everyone leave off; the English splits it into two clauses), „Die Jäger ziehen beim neuen Morgengrauen zur Jagd hinaus, mit Hörnern, Flinten und Hunden“, „Das Wild flieht, und sie folgen seiner Spur“, „Der große Lärm der Flinten und Hunde“. Alternative: Italian line with German gloss.
10. **Score captions quoted in Italian with a German gloss**, as the published *Frühling* does for „Il cane che grida“, at the first mention only: Summer I Hauptgedanken „Languidezza per il caldo“ („Ermattung durch die Hitze“), Autumn II Zusammenfassung „Ubriachi dormienti“ („schlafende Betrunkene“); in the stops table German only („Ermattung durch die Hitze“, „Schlafende Betrunkene“), as *Frühling* does with „Hund“. Colon before the quotation after „schrieb“. Alternative: German rendering only (de-2b §3 no. 15). See §4 for how far the wording is verified.
11. **„The summer storm“** (Summer III stop) = „Stürmisches Sommerwetter“, rendered from the caption *Tempo impetuoso d’estate* (Hogwood track title), which the English renders. Alternative: „Das Sommergewitter“.
12. **„storm“** = „Unwetter“ throughout Summer (the sonnet's *borasca* and the hailstorm), „Gewitter“ reserved for the painting title; „flies and gnats“ = „Fliegen und Mücken“ (as the English; the Italian *mosche e mosconi* is flies and blowflies).
13. **„shepherd“** = „Hirte“ (the sonnet's *Pastorel*), **„peasant“** = „Bauer“ (*Vilanel*), **„beast/animal“** = „Wild“ in sonnet lines, „Tier“ in description, **„guns“** = „Flinten“ (*Schioppi*).
14. **Requiem texts:** Latin unchanged; the German glosses translate the Latin, close to the traditional German liturgical renderings („Herr, gib ihnen die ewige Ruhe, und das ewige Licht leuchte ihnen“; „Lamm Gottes, du nimmst hinweg die Sünden der Welt“; „Gepriesen sei, der da kommt im Namen des Herrn“; „Hosanna in der Höhe“), never back-translated from the English. Where the English summary quotes an English rendering without the Latin, the German quotes the German rendering in the same place.
15. **„Tuba mirum“ gloss** = „Die Posaune, die wundersamen Klang verbreitet“: *tuba* of the Last Judgment is „Posaune“ in German tradition (Luther, Brahms Requiem VI); the stop's description says only „Blechbläser“, so it does not clash with the orchestra's trumpets. Alternative: „Die Trompete …“ (as the English).
16. **Salieri's inscription** stays Italian with a German gloss („Ein kleines Requiem, von mir und für mich komponiert, Antonio Salieri, das kleinste der Geschöpfe“; the gloss writes out „Ant.“ as the English does). Hook and Rote Fäden use the German rendering in quotation marks, as the English uses its English one. Hook rephrased as a full sentence (no participle fragment).
17. **Mozart's letter of 14 October 1791** (a German speaker) quoted in Mozart's words from a source (§4): „Von der Sinfonie bis zum letzten Chor war kein Stück, welches ihm nicht ein Bravo oder Bello entlockte.“ The quotation includes „oder Bello“, which the English shortens to „Bravo!“. „drove Salieri to *The Magic Flute*“ = „holte Mozart Salieri mit dem Wagen zur *Zauberflöte* ab“ (the letter's own account). Modern spelling (the Gutenberg text), as for Bible quotations. No Beethoven or Schubert wording is quoted anywhere in the group.

### C. Terminology and phrasing

18. **„soloists“ (Salieri)** = „die (vier) Solostimmen“, „Quartett“; never „Solisten“ (review rule on neutral nouns). „the choir's basses“ = „die Chorbässe“; „altos“ = „Altstimmen“.
19. **„string band“ / „the whole band“ (Vivaldi)** = „die Streicher“ / „das ganze Ensemble“, as in *Frühling*; „soloist“ = „Solovioline“.
20. **„explodes in“** (Summer III) = „entlädt sich in“ (calque list); „falls apart“ = „löst sich wieder auf“ (not „zerfällt“).
21. **„In this recording“, track ranges** = „umfasst die Titel 4–6 des Spotify-Albums“ (calque list).
22. **„Reviewers“** = „Die Kritik“; „well-matched team“ = „gut aufeinander abgestimmtes Quartett“.
23. **„glory“** = „Herrlichkeit“ (calque list), also in the Sanctus and Offertory glosses.
24. **Cor anglais glossary definition:** the English parenthesis „(also English horn)“ is dropped, because the German name already is „Englischhorn“; „neither English nor a horn“ kept.
25. **„a final rise in volume“** (Salieri VI) = „eine letzte Steigerung“ (sample-1: build-up = Steigerung).

## 4. Sources

- **Italian sonnets (Summer, Autumn), 1725 edition text:** English Wikipedia, „The Four Seasons (Vivaldi)“, section „Sonnet text“ (wikitext read via `action=raw`): https://en.wikipedia.org/wiki/The_Four_Seasons_(Vivaldi) ; cross-checked against Italian Wikipedia „Le quattro stagioni“: https://it.wikipedia.org/wiki/Le_quattro_stagioni . German renderings are mine, made from the Italian.
- **German titles, keys, „Der Wettstreit von Harmonie und Erfindung“:** German Wikipedia „Die vier Jahreszeiten“ (*L’estate* – Der Sommer, Op. 8 Nr. 2, RV 315; *L’autunno* – Der Herbst, Op. 8 Nr. 3, RV 293): https://de.wikipedia.org/wiki/Die_vier_Jahreszeiten
- **Score captions:** „Ubriachi dormienti“: track title on the Hogwood album (Spotify embed, verified in `content/research/vivaldi-four-seasons-autumn.md`) and Italian Wikipedia („I dormienti ubriachi“). „Languidezza per il caldo“: track titles in streaming catalogues (e.g. Apple Music listings of RV 315/I) and the English Wikipedia's English rendering „Languor caused by the heat“; **not checked against a scan of the 1725 Le Cène parts.** Please confirm on IMSLP, or fall back to the German rendering only (decision 10). „Tempo impetuoso d’estate“: Hogwood track title (`content/research/vivaldi-four-seasons-summer.md`).
- **Mozart, letter to Constanze, Vienna, 14 October 1791:** Projekt Gutenberg, *Mozarts Briefe*, chapter 161 (modernised spelling), https://projekt-gutenberg.org/authors/wolfgang-amadeus-mozart/books/mozarts-briefe/chapter/161 . The original spelling (Mozarteum digital edition, https://dme.mozarteum.at) has „bravo oder bello“ in lower case; I used the modernised text and did not check the DME transcription directly.
- **Giorgione title:** German Wikipedia „Das Gewitter (Gemälde)“: https://de.wikipedia.org/wiki/Das_Gewitter_(Gem%C3%A4lde)
- **Friedrich title:** „Friedhofseingang“ (traditional German title; Art Renewal Center record „Friedhofseingang“, c. 1825, 143 × 110 cm: https://www.artrenewal.org/artworks/caspar-david-friedrich/friedhofseingang/2010); the Deutsche Digitale Bibliothek record of the Dresden painting (Inv. 2197 B) gives „Der Friedhof“.
- **Requiem Latin texts:** as in the English file (standard Roman Missal texts); the German glosses follow the traditional German liturgical wording from memory and were not checked against a printed Messbuch. They are glosses, not quotations of a German source.
- Salieri's Italian inscription is copied from the English file (source in `content/research/salieri-requiem.md`); not re-checked against the autograph.
