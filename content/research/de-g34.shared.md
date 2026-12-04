# German batch – group g34 (holst-the-planets, mahler-das-lied-von-der-erde, mahler-symphony-2)

Drafts: `content/drafts/de/holst-the-planets.md`, `content/drafts/de/mahler-das-lied-von-der-erde.md`, `content/drafts/de/mahler-symphony-2.md`. `check-de.py`: ✓ for all three.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Bitonality | Bitonalität | Zwei Tonarten, die gleichzeitig erklingen | Musik in zwei verschiedenen Tonarten zugleich, etwa die eine Hand am Klavier in der einen und die andere in einer anderen Tonart. Die Reibung ergibt ein helles, leicht säuerliches Funkeln. |
| Tam-tam | Tamtam | Großer Gong ohne feste Tonhöhe, tief und flirrend | Ein großer Bronzegong ohne bestimmte Tonhöhe. Leise angeschlagen gibt er einen dunklen, summenden Klang; kräftig angeschlagen schwillt er zu einem flirrenden Dröhnen an, das in der Luft stehen bleibt. |

## 2. Composers (DE)

```yaml
- id: holst
  names.de: { name: Gustav Holst, short: Holst, short_genitive: Holsts }
  nationality.de: englisch
  facts.born.de: "21. September 1874, Cheltenham"
  facts.died.de: "25. Mai 1934, London"
  facts.symphonies.de: "Zwei: die *Cotswolds*-Sinfonie und die *Choral Symphony*"
  facts.best_known_for.de: "*Die Planeten*, *St Paul’s Suite*, die Melodie des Weihnachtslieds *In the Bleak Midwinter*"
  bio.de: |-
    Holst wurde 1874 in Cheltenham als Gustavus Theodore von Holst geboren. Die Familie seines Vaters, schwedischer, lettischer und deutscher Herkunft, hatte in jeder der drei vorangegangenen Generationen einen Berufsmusiker hervorgebracht; sein Vater Adolph war Organist, Chorleiter und Lehrer. Holst wollte Pianist werden, doch eine Nervenentzündung im rechten Arm machte das unmöglich, und er wandte sich dem Komponieren zu. Am Royal College of Music studierte er bei Charles Villiers Stanford, und 1895 lernte er Ralph Vaughan Williams kennen, der sein lebenslanger Freund und wichtigster Kritiker wurde. Seinen Lebensunterhalt verdiente er als Posaunist: ab 1898 als erster Posaunist der Carl Rosa Opera Company, außerdem im Scottish Orchestra.

    Den größten Teil seines Lebens füllte das Unterrichten. Von 1905 bis zu seinem Tod leitete er die Musik an der St Paul’s Girls’ School in London, wo ihm ein schalldichtes Musikzimmer einen Ort zum Komponieren bot, und von 1907 bis 1924 die Musik am Morley College, einer Abendschule für Berufstätige. Er lernte Sanskrit, um hinduistische Texte für die Kammeroper *Savitri* und die Hymnen aus dem *Rig Veda* selbst zu übersetzen, und der Schriftsteller Clifford Bax machte ihn mit der Astrologie bekannt, dem Ausgangspunkt von *Die Planeten* (1914–1916). 1918 legte er das „von“ in seinem Namen ab und ging als Musikorganisator des YMCA nach Saloniki, wo er mit Soldaten arbeitete, die auf ihre Heimkehr warteten.

    Nach dem Krieg machten ihn *Die Planeten* international berühmt, ein Ruhm, den er als lästig empfand und gegen den er sich bis an sein Lebensende sträubte. Seine spätere Musik wurde karger und strenger: *The Hymn of Jesus* (1917), die *Choral Symphony* und *Egdon Heath* (1927), ein düsteres Bild von Thomas Hardys Heidelandschaft. Seine Tochter Imogen, 1907 geboren, wurde Musikerin und seine Biografin. Holst starb am 25. Mai 1934 in London nach einer Operation, im Alter von 59 Jahren; seine Asche ruht in der Kathedrale von Chichester.
  birthday_note.de: "Holst nannte die Astrologie sein „Lieblingslaster“ und stellte seinen Freunden Horoskope. *Die Planeten* sind aus diesem Steckenpferd entstanden: Jeder Satz zeigt den Charakter eines Planeten in der Astrologie, nicht in der Astronomie."
  birthday_line.de: "An diesem Tag im Jahr 1874 in Cheltenham geboren."
  portrait.artist.de: "Herbert Lambert"
  portrait.title.de: "Gustav Holst"
  portrait.collection.de: "National Portrait Gallery, London"
```

## 3. Decisions

- Holst work and movement titles as in German usage (German Wikipedia, „Die Planeten“): *Die Planeten*; „Mars, der Kriegsbringer“, „Venus, die Friedensbringerin“, „Merkur, der geflügelte Bote“, „Jupiter, der Bringer der Fröhlichkeit“, „Saturn, der Bringer des Alters“, „Uranus, der Magier“, „Neptun, der Mystiker“. A title with its own article is not inflected („Ausgangspunkt von *Die Planeten*“); alternative „der *Planeten*“.
- Holst’s English words translated in quotation marks, never presented as German originals: "pet vice" = „Lieblingslaster“ (also in the birthday note; alternative „sein kleines Laster“); "a series of mood pictures" = „eine Reihe von Stimmungsbildern“ (the word German Wikipedia uses).
- "Two timpani players" = „doppelt besetzte Pauken“ (avoids the generic masculine „zwei Pauker“); "tenor tuba" = „Tenortuba“.
- *col legno* written lower case in the stop as a playing instruction (`[[col legno|col legno]]`); the glossary Begriff stays „Col legno“.
- Hymn tune „Thaxted“ and hymn „I vow to thee, my country“ kept in English (song-title rule). Dukas = *Der Zauberlehrling* (established German title).
- "Fade-out" = „Ausblendung“ / „das Ausblenden“; alternative the Anglicism „Fade-out“.
- "Final cadence" (Jupiter, Abschied) = „Schlusswendung“ (homonym rule); alternative „Schlusskadenz“.
- Holst `facts.symphonies`: „die *Cotswolds*-Sinfonie und die *Choral Symphony*“ (mirrors the English italics); alternative „die Sinfonie *The Cotswolds*“. *St Paul’s Suite*, *The Hymn of Jesus*, *Egdon Heath*, *In the Bleak Midwinter* stay English (no established German titles). Salonica = Saloniki; YMCA kept (the British organisation, not the German CVJM). `nationality.de` = `englisch`, as the English says English, not British.
- Paintings: Creti „Astronomische Beobachtungen: Jupiter“ (yaml-quoted), „Pinacoteca Vaticana, Vatikanstadt“; Liang Kai „Li Bai beim Spaziergang“ (faithful to the English; alternative „Li Bai, im Gehen dichtend“, closer to the Japanese 李白吟行図), „Nationalmuseum Tokio“, „13. Jahrhundert“; Grünewald „Die Auferstehung (Isenheimer Altar)“, „um 1512–1516“.
- *Das Lied von der Erde*: every English gloss of a German title or line dropped (yaml title, movement table, stops). Movement table keeps the voice after the title in German („Tenor“, „Mezzosopran“), as the English does with its singer roles.
- Bethge/Mahler lines with typographic apostrophes as in the checked sources (gold’nen, komm’, geh’n, trunk’ne, Müh’ und Plag’!?). „O ewigen Liebens – Lebens trunk’ne Welt!“ follows both checked sources (one dash, no comma); the English has "Liebens, Lebens". Quoted lines are given as run-in prose (lower-case continuation after line breaks, „… steht ein Pavillon“).
- Mahler’s subtitle: only the checked words „Eine Symphonie“ are quoted; the rest is paraphrased („für Tenor, Alt (oder Bariton) und Orchester“), because sources disagree on the exact title-page wording („Alt- (oder Bariton-)Stimme“ vs „Alt oder Baryton-Stimme“). „Fluch der Neunten“ in quotation marks as the established German phrase (not a Mahler quotation).
- Poets in modern pinyin as in the English (Li Bai, Qian Qi, Meng Haoran, Wang Wei), not Bethge’s spellings („Li-Tai-Po“, „Mong-Kao-Yen“).
- Britten’s English remark translated in quotation marks: "printed on the atmosphere" = „in die Atmosphäre gedruckt“.
- Tam-tam = „Tamtam“ (Duden; as in the published Tchaikovsky 6); "a muffled gong" in the stop stays „ein gedämpfter Gong“, as in the English.
- Mahler 2 title `Sinfonie Nr. 2 c-Moll „Auferstehung“`, on the pattern of „Eroica“; alternative „Auferstehungssinfonie“. Hook rephrased to avoid a sentence-initial „Sie“ („Die Sinfonie beginnt …“).
- Mahler 2 quotations: "with complete gravity and solemnity" = the score marking „Mit durchaus ernstem und feierlichem Ausdruck“; "never hurried" = „Nie eilen“ (from „Sehr gemächlich. Nie eilen“); "great summons" = „Der große Appell“ (Mahler’s programme). Unchecked German wording paraphrased without quotation marks: "like lightning" (letter to Arthur Seidl, 17 February 1897; „traf ihn nach seinen eigenen Worten wie ein Blitz“) and "cry of despair" („sprach hier von einem Aufschrei der Verzweiflung“).
- Mahler 2 sung lines: „O Röschen rot!“, „Aufersteh’n“, „O glaube, mein Herz“; the English "rises on 'wings'" is given as the full line „Mit Flügeln, die ich mir errungen“. The Urlicht angel episode is paraphrased (Wunderhorn and Mahler punctuation differ between sources), and "the singer" = „die Seele“ to avoid gendering.
- "Two long drum rolls" (Mahler 2 finale) = „Zwei lange Wirbel im Schlagwerk“ instead of „Paukenwirbel“ (the crescendo rolls involve more than the timpani); alternative „Trommelwirbel“. The offstage band = „Kapelle hinter der Bühne“ / „Fernmusik hinter der Bühne“.
- Saint Anthony = „Antonius von Padua“ (the song is „Des Antonius von Padua Fischpredigt“); the song title itself is not quoted because the English does not give it.
- `composer_display` after `form`, as in the published files.

## 4. Sources

- Holst movement titles, *Die Planeten* op. 32, and „Stimmungsbilder“: https://de.wikipedia.org/wiki/Die_Planeten
- *Das Lied von der Erde*, movement titles and the sung lines quoted (Bethge, *Die chinesische Flöte*, 1907, as Mahler set it; Mahler’s changes and the closing lines marked there): https://de.wikipedia.org/wiki/Das_Lied_von_der_Erde_(Texte) and https://de.wikipedia.org/wiki/Das_Lied_von_der_Erde ; „Der Abschied“ cross-checked at https://www.mahlerfoundation.org/?p=251 (Liebens – Lebens, „Heimat,“, „aufs neu!“, closing „ewig“). Lines checked: „Schon winkt der Wein im gold’nen Pokale“, „Dunkel ist das Leben, ist der Tod“, „Nicht hundert Jahre“, „Seht dort hinab!“, „Herbstnebel wallen bläulich überm See“, „Mein Herz ist müde“, „Ich komm’ zu dir, traute Ruhestätte“, „Sonne der Liebe, willst du nie mehr scheinen“, „Mitten in dem kleinen Teiche steht ein Pavillon“, „Junge Mädchen pflücken Blumen“, „Wenn nur ein Traum das Leben ist, warum denn Müh’ und Plag’!?“, „Die Sonne scheidet hinter dem Gebirge“, „O sieh! Wie eine Silberbarke schwebt der Mond“, „Die müden Menschen geh’n heimwärts“, „Ich stehe hier und harre meines Freundes“, „O Schönheit! O ewigen Liebens – Lebens trunk’ne Welt!“, „Er stieg vom Pferd und reichte ihm den Trunk des Abschieds dar“, „Ich wandle nach der Heimat“, „Die liebe Erde allüberall blüht auf im Lenz und grünt aufs neu!“, „Ewig … ewig …“.
- Mahler’s subtitle („Eine Symphonie für eine Tenor- und eine Alt …“): web search results (Universal Edition and others); exact wording varies between sources, so only „Eine Symphonie“ is quoted.
- Mahler 2, score markings („Mit durchaus ernstem und feierlichem Ausdruck“, „Sehr gemächlich. Nie eilen“), *Totenfeier*, Klopstock „Die Auferstehung“, „Des Antonius von Padua Fischpredigt“, pause of „mindestens 5 Minuten“, first complete performance 13 December 1895, Berlin: https://de.wikipedia.org/wiki/2._Sinfonie_(Mahler)
- Mahler 2 sung texts („O Röschen rot!“, „Ich bin von Gott …“, „Aufersteh’n, ja aufersteh’n …“, „O glaube, mein Herz, o glaube“, „Mit Flügeln, die ich mir errungen“; Mahler’s own text begins at „O glaube“): https://en.wikipedia.org/wiki/Symphony_No._2_(Mahler) ; Urlicht also at https://mahlerfoundation.org/?p=515 and https://www.lieder.net/lieder/get_text.html?TextId=20416 (Wunderhorn text with different punctuation).
- „Der große Appell ertönt …“ (Mahler’s programme for the finale): quoted on https://www.deutschegrammophon.com/de/kuenstler-innen/pierre-boulez/pressestimmen/pierre-boulez-mahler-2-die-maechtige-68545
- Not found in a German source, therefore paraphrased: Mahler’s „wie ein Blitz“ (letter to Arthur Seidl, 17 February 1897) and „Aufschrei der Verzweiflung“.
