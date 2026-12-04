# German batch g10: shared

Pieces: mahler-symphony-1, elgar-cello-concerto, bach-brandenburg-concerto-5. Composer sheets: elgar (bach: g07, mahler: g04, not written here).

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Attacca | Attacca | Ohne Pause direkt weiter in den nächsten Satz | Italienisch für „greif an“: Der nächste Satz beginnt sofort, ohne Unterbrechung, sodass beide Sätze wie ein zusammenhängendes Stück erklingen. |
| Offstage | Hinter der Bühne | Musiker außer Sicht, wie aus der Ferne zu hören | Instrumente, die hinter der Bühne oder außerhalb des Saals aufgestellt sind, sodass sie wie aus weiter Ferne klingen. |

## 2. Composers (DE)

```yaml
- id: elgar
  names.de: { name: Edward Elgar, short: Elgar, short_genitive: Elgars }
  nationality.de: englisch
  facts.born.de: "2. Juni 1857, Lower Broadheath"
  facts.died.de: "23. Februar 1934, Worcester"
  facts.symphonies.de: "Zwei (eine dritte vollendete Anthony Payne aus seinen Skizzen)"
  facts.best_known_for.de: "*Enigma-Variationen*, Cellokonzert, *Pomp and Circumstance*-Märsche"
  bio.de: |-
    Elgar wurde 1857 in Lower Broadheath geboren, einem Dorf bei Worcester, als Sohn eines Klavierstimmers, der in der Stadt ein Musikaliengeschäft führte. Abgesehen von Klavier- und Geigenstunden brachte er sich fast alles selbst bei. Jahrelang verdiente er seinen Lebensunterhalt in der Gegend: Er unterrichtete, spielte Geige in Festivalorchestern, dirigierte und schrieb Musik für jedes Ensemble, das gerade zur Verfügung stand, vom Bläserquintett bis zur Kapelle einer nahen Heilanstalt. 1889 heiratete er Caroline Alice Roberts, eine acht Jahre ältere Generalstochter, deren Familie die Verbindung missbilligte. Alice wurde seine Managerin und eine scharfsinnige Kritikerin seiner Musik.

    Der Erfolg kam spät. 1899, mit 42 Jahren, machten ihn die *Enigma-Variationen*, eine Reihe musikalischer Porträts seiner Freunde, berühmt, und 1900 folgte *The Dream of Gerontius*. 1904 wurde er zum Ritter geschlagen. Seine 1. Sinfonie (1908) wurde in gut einem Jahr rund hundertmal gespielt, und 1910 folgte das Violinkonzert. Im Ersten Weltkrieg wurde „Land of Hope and Glory“, gesungen auf eine Melodie aus seinem ersten *Pomp and Circumstance*-Marsch, beliebter denn je, obwohl sich Elgar vergeblich einen weniger nationalistischen Text wünschte.

    Nach dem Krieg geriet seine Musik aus der Mode. In einem Häuschen in den Wäldern von Sussex schrieb er drei Kammermusikwerke und dann das Cellokonzert (1919), sein letztes großes Werk. Alice starb 1920, und er vollendete keine groß angelegten Werke mehr. Dafür nahm er als einer der ersten Komponisten das Grammophon ernst und spielte einen Großteil seiner eigenen Musik ein; 1924 wurde er Master of the King’s Music. Er starb 1934 in Worcester und hinterließ Skizzen zu einer 3. Sinfonie, die der Komponist Anthony Payne später vollendete.
  birthday_note.de: "1932 nahm Elgar mit 75 Jahren sein Violinkonzert mit dem 16-jährigen Yehudi Menuhin auf. Der alte Komponist und der junge Geiger wurden Freunde."
  birthday_line.de: "An diesem Tag im Jahr 1857 in Lower Broadheath geboren."
  portrait.artist.de: "Bain News Service"
  portrait.title.de: "Sir Edward Elgar"
  portrait.collection.de: "Library of Congress, Washington, D.C."
```

## 3. Decisions

1. **`composer_display`** placed after `form`, as the brief now says (wave 1 g04 put it after `composer`).
2. **Mahler movement headings** kept exactly as in the English file (they are already German): I = „Langsam, schleppend – Immer sehr gemächlich“, although Mahler's full marking reads „Langsam. Schleppend. Wie ein Naturlaut – Im Anfang sehr gemächlich“. Alternative: the full score marking in table and heading.
3. **„Frère Jacques“** = „Bruder Jakob“ throughout (the round German readers know); the Überblick keeps the English's Austrian name in brackets: „Bruder Jakob“ (in Österreich „Bruder Martin“). The English III Summary says „Bruder Martin“; the German says „Bruder Jakob“ there too, for consistency. Alternative: „Bruder Martin“ in the Summary, as the English.
4. **Song titles:** „Ging heut’ morgen übers Feld“ (spelling from the group brief; Mahler prints „über’s“, German Wikipedia „Ging heut morgen übers Feld“), „Die zwei blauen Augen“ (short form of „Die zwei blauen Augen von meinem Schatz“, as the English). English glosses dropped. Cycle = *Lieder eines fahrenden Gesellen*, inflected („aus den *Liedern eines fahrenden Gesellen*“).
5. **No song lyrics quoted.** The linden-tree text (III Hörtipps, Rote Fäden) is paraphrased without quotation marks, as in the English („unter einem Lindenbaum zu liegen, wo alles wieder gut war“). Alternative: quote the last line of Mahler's text once checked against a score.
6. **Budapest premiere:** „als sinfonische Dichtung in zwei Teilen vorgestellt“, without quotation marks: the sources give the wording only in modern paraphrase (de.wikipedia „Sinfonische Dichtung in zwei Teilen“, Harmonia Mundi „symphonische Dichtung in zwei Teilen“), not the 1889 programme text. Alternative: „Symphonische Dichtung“ in quotation marks.
7. **Mahler's programme wording quoted in the original:** „Frühling und kein Ende“ (pairing note), Totenmarsch „in Callots Manier“, finale „Dall’Inferno al Paradiso“ (Italian, as Mahler wrote it), followed by the German gloss without quotation marks („aus der Hölle ins Paradies“). The English „From Hell to Paradise“ is a translation of the Italian.
8. **Callot** = „französischer Grafiker“ (English „printmaker“); alternative „Radierer“ (more exact for Callot, less familiar).
9. **„mock funeral“** = „ein Begräbnis als Parodie“ (In one line), „ein parodistisches Begräbnis“ (Rote Fäden). Alternative: „Scheinbegräbnis“ (reads as a fake burial).
10. **Horn players standing (Mahler IV):** neutral nouns: „steht die Horngruppe dabei auf“, „erhebt sich die ganze Horngruppe, alle sieben“, avoiding „die Hornisten“.
11. **Orchestra in prose:** „Symphonieorchester des Bayerischen Rundfunks“ (the orchestra's own German name) in the Mahler „In dieser Aufnahme“; the recording field keeps „Bavarian Radio Symphony Orchestra“. „complete Mahler cycle“ = „Gesamtaufnahme der Mahler-Sinfonien“.
12. **Mahler „second conductor at the opera“** = „zweiter Kapellmeister an der Oper“ (the German title of the post).
13. **Ernest Newman's „lovely stuff, very simple“** = „herrlich, ganz schlicht“ (translated English quotation, in quotation marks as in the English). Alternative: „schöne Musik, ganz schlicht“ (adds a noun), or paraphrase without quotation marks.
14. **Brinkwells „cottage“** = „Häuschen“ (piece and bio); alternative „Landhaus“ (suggests a larger house) or „Cottage“.
15. **„local musicians and critics“** (du Pré anecdote) = „ein Publikum aus der Londoner Musikwelt und der Presse“ (no generic masculine). „the soloist“ = „das Soloinstrument“.
16. **Elgar `hook`** keeps the colon (`… Weltkrieg: leise, herbstlich …`), so the value is quoted in YAML.
17. **Paul Nash, *We Are Making a New World*** = „Wir schaffen eine neue Welt“ (no established German title found; faithful translation). Alternative: keep the English title.
18. **Elgar *Sea Pictures*, *The Dream of Gerontius*, „Land of Hope and Glory“, Master of the King’s Music** kept in English (no established German titles in concert use; the office name has no German equivalent). *Enigma-Variationen* in the German form.
19. **Elgar „knighted“** = „zum Ritter geschlagen“; nationality „englisch“ (English „English“, not „britisch“).
20. **Bach's title** quoted in the French of the dedication score, in italics, with a German gloss in quotation marks: *Six Concerts Avec plusieurs Instruments*, „Sechs Konzerte mit mehreren Instrumenten“ (pattern of Vivaldi's *Il cimento …*). The dedication itself is only mentioned („mit einer französischen Widmung vom 24. März“), not quoted.
21. **Bach „music director to Prince Leopold“** = „Kapellmeister des Fürsten Leopold“ (his actual title). „Margrave“ = „Markgraf“.
22. **„the beginning of the keyboard concerto“** = „den Anfang des Klavierkonzerts“ (Klavier in the old sense of any keyboard). Alternative: „des Konzerts für Tasteninstrument“.
23. **„decoration“** (harpsichord runs) = „Beiwerk“, not „Verzierung“ (= ornament, sample-1 rule).
24. **Glossary „Attacca“:** „Italian for ‚attack‘“ = „Italienisch für ‚greif an‘“ (the imperative, which is what the marking is). **„Offstage“** headword „Hinter der Bühne“, surface „[[offstage|hinter der Bühne]]“; alternative „Fernorchester“ (Mahler's own term is a description, „in sehr weiter Entfernung aufgestellt“, so no single noun fits).
25. **Labels without a time beyond §6.7a:** „Last 15/20/40 seconds“ = „Letzte 15/20/40 Sekunden“, „Last 2 minutes“ = „Letzte 2 Minuten“.
26. **yaml comments** in `also_recommended` kept in English, as in the sample sets.

## 4. Sources

- **Mahler, Hamburg programme titles** („Erster Theil … I. Frühling und kein Ende“, „IV. Gestrandet!“, „V. Dall’Inferno“): Harmonia Mundi German product sheet for Roth / Les Siècles, *Titan* (Hamburg/Weimar 1893–1894), https://www.harmoniamundi.com/wp-content/uploads/pdf/mahler-symphonie-nr-1-titan-de.pdf (also „symphonische Dichtung in zwei Teilen“).
- **„Ein Totenmarsch in Callots Manier“, „Sinfonische Dichtung in zwei Teilen“ (Budapest), *Titan* after Jean Paul, song titles „Ging heut morgen übers Feld“ and „Die zwei blauen Augen von meinem Schatz“, first-movement marking:** German Wikipedia, „1. Sinfonie (Mahler)“, https://de.wikipedia.org/wiki/1._Sinfonie_(Mahler)
- **Finale title „Dall’inferno al Paradiso“:** English Wikipedia, „Symphony No. 1 (Mahler)“, https://en.wikipedia.org/wiki/Symphony_No._1_(Mahler) (programme section).
- **Bach's title „Six Concerts Avec plusieurs Instruments“, dedication of 24 March 1721, „Christian Ludwig von Brandenburg-Schwedt“, Fürst Leopold von Anhalt-Köthen:** German Wikipedia, „Brandenburgische Konzerte“, https://de.wikipedia.org/wiki/Brandenburgische_Konzerte
- **Paintings:** *Frühling im Prater* (Belvedere, Wien) from the research note `content/research/mahler-symphony-1.md` (Commons, Wikidata Q28008216); *Das Flötenkonzert Friedrichs des Großen in Sanssouci* (Alte Nationalgalerie) is the standard German title; Nash's title translated.
- **Not verified:** Ernest Newman's words are an English quotation, translated; no German speaker is quoted in these pieces apart from Mahler's titles and markings above. No sung text is quoted.
