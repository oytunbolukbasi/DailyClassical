# German batch, group g06: shared additions and open decisions

Pieces: `mozart-symphony-41`, `chopin-piano-concerto-1`, `beethoven-symphony-7`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`. `check-de.py` passes for all three; glossary keys are in the English order.

## 1. Glossary (DE)

Keys used in the three pieces that are not yet in `content/de/glossary.md`. Already present and reused: sonata form, exposition, development, recapitulation, coda, muted, trio, fugato, tutti, rondo, unison, scherzo, pedal note.

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Counterpoint | Kontrapunkt | Mehrere eigenständige Melodien, gleichzeitig verbunden | Die Kunst, zwei oder mehr eigenständige Melodien so zu verbinden, dass sie zusammen ein Ganzes ergeben und doch jede ihre eigene Gestalt behält. |
| Krakowiak | Krakowiak | Lebhafter Tanz aus Krakau, mit Akzenten gegen den Schlag | Ein schneller polnischer Volkstanz aus der Gegend um Krakau, im Zweiertakt, mit synkopierten Akzenten, die gegen den Schlag stoßen. |
| Minuet | Menuett | Eleganter Tanz des 18. Jahrhunderts im Dreiertakt | Ein eleganter Tanz des 18. Jahrhunderts im Dreiertakt, in den Sinfonien der Klassik der dritte Satz. |
| Nocturne | Nocturne | Ein träumerisches „Nachtstück“, meist für Klavier | Ein „Nachtstück“: ein langsames, träumerisches Stück mit einer singenden Melodie über einer fließenden Begleitung, eine Form, die Chopin berühmt machte. |
| Ostinato | Ostinato | Ein kurzes Muster, immer wieder wiederholt | Ein kurzer Rhythmus oder eine kurze Melodie, beharrlich wiederholt, oft unter wechselnder Musik. |
| Passacaglia | Passacaglia | Ein kurzes Thema kehrt wieder, die Musik ringsum wandelt sich | Eine Form, in der ein kurzes Thema immer wieder erklingt, während sich die Musik um es herum ständig verändert. |
| Syncopation | Synkope | Akzente neben dem Schlag, gegen den Grundpuls gesetzt | Akzente, die neben die Hauptschläge gesetzt sind; der Rhythmus scheint dadurch zu schweben oder sich gegen den Puls zu stemmen. |

(Passacaglia is already linked in Brahms’ `bio.de` but has no row in the German glossary yet.)

## 2. Composers (DE)

```yaml
- id: chopin
  names.de: { name: Frédéric Chopin, short: Chopin, short_genitive: Chopins }
  nationality.de: polnisch
  facts.born.de: "1. März 1810, Żelazowa Wola bei Warschau"
  facts.died.de: "17. Oktober 1849, Paris"
  facts.symphonies.de: "Keine"
  facts.best_known_for.de: "Klaviermusik: Nocturnes, Balladen, Etüden, Mazurken, Polonaisen"
  bio.de: |-
    Chopin wurde 1810 in Żelazowa Wola geboren, einem Dorf westlich von Warschau, als Sohn des Franzosen Nicolas Chopin, der sich in Polen niedergelassen hatte, und einer Polin. Die Familie zog nach Warschau, als er noch ein Säugling war, und zu Hause sprach man Polnisch. Schon mit sieben Jahren gab er öffentliche Konzerte, und ab 1826 studierte er Komposition bei Józef Elsner am Warschauer Konservatorium. Im November 1830 reiste er ab, um sich im Ausland einen Namen zu machen. Wenige Wochen später brach in der Heimat der Novemberaufstand aus, und er sah Polen nie wieder.

    1831 kam er nach Paris und blieb dort für den Rest seines Lebens. Große Säle mochte er nicht, und er gab nur etwa dreißig öffentliche Konzerte; seinen Lebensunterhalt verdiente er mit Unterricht, und er spielte vor allem in privaten Salons. 1836 lernte er die Schriftstellerin George Sand kennen. Von 1838 bis 1847 waren die beiden ein Paar; sie verbrachten einen schwierigen Winter auf Mallorca und die meisten Sommer auf Sands Landsitz in Nohant, wo er viele seiner schönsten Werke schrieb.

    Fast alles, was er schrieb, ist für das Klavier: Nocturnes, Etüden, Balladen, Préludes, Scherzi und die polnischen Tänze, Mazurken und Polonaisen, mit denen er seine Heimat in seiner Musik bewahrte. Er war oft krank; im Februar 1848 gab er sein letztes Konzert in Paris, und im selben Jahr unternahm er eine Tournee durch Großbritannien. Er starb am 17. Oktober 1849 in Paris, mit 39 Jahren, und an seinem Grab erklang der Trauermarsch aus seiner 2. Klaviersonate.
  birthday_note.de: "Die Familie Chopin feierte diesen Tag, obwohl das Kirchenbuch den 22. Februar nennt. Mit 20 Jahren spielte Chopin bei einem Abschiedskonzert in Warschau sein e-Moll-Klavierkonzert, wenige Wochen bevor er Polen für immer verließ."
  birthday_line.de: "An diesem Tag im Jahr 1810 in Żelazowa Wola geboren."
  portrait.title.de: "Frédéric Chopin"
  portrait.collection.de: "Musée du Louvre, Paris"
  # portrait.artist is a plain string (Eugène Delacroix): no de key.
```

## 3. Decisions

### A. Quotations

1. **Chopin’s letter on the Romance** (Polish, to Woyciechowski, 15 May 1830) is translated from the Polish text in Karasowski (1882), „jakieś dumanie podczas pięknej wiosennej nocy, oświetlonej księżycem“: „eine Art Träumerei in einer schönen, mondhellen Frühlingsnacht“. „Nacht“ follows the Polish where the English says „evening“. Modern editions reportedly read „dumanie w pięknym czasie wiosennym, ale przy księżycu“ (= „in schöner Frühlingszeit, aber bei Mondschein“), which I could not check. Alternative: that reading, or paraphrase without quotation marks. Karasowski’s own German edition (1877) only paraphrases the sentence, so there is no German wording to quote.
2. **„moonlit reverie“** (hook and Romance summary) = „Träumerei im Mondschein“, without quotation marks, as a paraphrase of the letter.
3. **Wagner** is quoted from *Das Kunstwerk der Zukunft* in his own words: the whole sentence in the Überblick after a colon („Diese Symphonie ist die Apotheose des Tanzes selbst.“, his spelling „Symphonie“ kept); hook and pairing note quote only „Apotheose des Tanzes“. Alternative: „die Apotheose des Tanzes selbst“ everywhere.
4. **„Beethoven called it one of his best works“** stays a paraphrase („zählte die Sinfonie zu seinen besten Werken“). His wording (letter to Salomon, 1815, usually quoted as „eine meiner vorzüglichsten“) was not checked, so it is not quoted.

### B. Terms and phrasing

5. **„false return“** (Mozart I) = „Scheinreprise“, the established German term. Alternative: „eine falsche Reprise“.
6. **„for a comic opera singer“** = „für einen Buffosänger“ (the arietta was written for a bass in an opera buffa). Alternative: „für einen Sänger der komischen Oper“.
7. **Singer similes** without a gendered noun: „so wie man in der Oper eine Arie ausschmückt“; Rote Fäden title „The piano as a singer“ = „Das singende Klavier“. Alternative: „Das Klavier als Sänger“.
8. **„turns“** = „Doppelschläge“; „little rushes of notes“ = „kleine Tonkaskaden“.
9. **„the four-note figure“** = „Viertonfigur“ / „Viertonmotiv“ / „Viertonthema“ (compounds, as in German programme notes).
10. **Stop labels without a time beyond §6.7a:** „Second half of the minuet / trio“ = „Zweite Hälfte des Menuetts / des Trios“; „Last 30 seconds“ = „Letzte 30 Sekunden“.
11. **„an ostinato rhythm“** (Beethoven II) = „ein Rhythmus als [[ostinato|Ostinato]]“, to avoid a hyphen compound with a glossary link; unlinked in Rote Fäden „der ostinate Bass beider Codas“ („Codas“ is Duden’s plural).
12. **„grind / churn“** (basses in the codas) = „mahlen“ / „wälzen“; „growl“ = „Knurren“, „knurrendes Zweitonmuster“.
13. **„our guide to that symphony“** = „unserem Hörführer zu jener Sinfonie“ (the app’s word for a guide).
14. **„a local paper counted about 700 listeners“** = „eine Warschauer Zeitung zählte rund 700 Menschen im Publikum“ (neutral noun; the paper was the *Kurier Warszawski*).
15. **Ensemble names in prose** stay as on the album („Polish Festival Orchestra“), like the recording fields.
16. **„Teplitz“** kept (the historical German name, as in the English; today Teplice). „Battle of Hanau“ = „Schlacht bei Hanau“; „Napoleon’s defeat at Leipzig“ = „Napoleons Niederlage bei Leipzig“ (not „Völkerschlacht“, which the English does not say).

### C. Titles, names, paintings

17. **Mozart title** = `Sinfonie Nr. 41 C-Dur „Jupiter“`, on the pattern of `„Eroica“`; catalogue `KV 551`.
18. **Chopin movement headings** keep Chopin’s French „Romance. Larghetto“ and „Rondo. Vivace“ (as the English); in prose the German „Romanze“.
19. ***Wellington’s Victory*** = *Wellingtons Sieg* (usual German title; alternative *Die Schlacht bei Vittoria*).
20. **Kraków** = „Krakau“ in prose and glossary; the dance stays „Krakowiak“ (genitive „des Krakowiaks“).
21. **Paintings:** Robert = „Der Obelisk“ (faithful; no established German title found), „Art Institute of Chicago“ unchanged. Kasprzycki = „Ansicht von Morysinek“ (faithful translation of *Widok Morysinka*; alternative: the Polish title), collection „Nationalmuseum Warschau“ (German Wikipedia lemma; alternative „Muzeum Narodowe, Warschau“). Bruegel = „Der Bauerntanz“ (German Wikipedia lemma; the KHM catalogues it as „Bauerntanz“ without article), „um 1568“, „Kunsthistorisches Museum, Wien“.
22. **Chopin sheet:** `nationality.de` „polnisch“ (mirrors en); „to a French father, Nicolas, … and a Polish mother“ = „als Sohn des Franzosen Nicolas Chopin … und einer Polin“; „parish register“ = „Kirchenbuch“; „Second Piano Sonata“ = „2. Klaviersonate“ (ordinal digit rule); works in the bio unlinked, as in the English.
23. **yaml comments** (English) kept as in the English files, as in the sample sets.

## 4. Sources

- **Wagner, *Das Kunstwerk der Zukunft*:** Richard Wagner, *Gesammelte Schriften und Dichtungen*, Bd. 3, 2. Aufl., Leipzig: E. W. Fritzsch 1887, S. 94: „Diese Symphonie ist die Apotheose des Tanzes selbst: sie ist der Tanz nach seinem höchsten Wesen …“ (scan, Bayerische Staatsbibliothek, via Internet Archive: https://archive.org/details/11673942bsb ; same wording in the copy https://archive.org/details/11818754bsb).
- **Chopin, letter to Tytus Woyciechowski, 15 May 1830 (Polish):** Maurycy Karasowski, *Fryderyk Chopin. Życie – Listy – Dzieła*, Bd. I, Warschau 1882, S. 161–162 („Adagio jest w tonie E-dur; charakter jego romansowy, spokojny, melancholiczny … Jest to jakieś dumanie podczas pięknej wiosennej nocy, oświetlonej księżycem. Dla tego też akompanijament skrzypcowy jest z surdinkami.“): https://archive.org/details/ChopinZycieListyDziela1 . German paraphrase in Karasowski, *Friedrich Chopin. Sein Leben und seine Briefe*, Dresden 1877, S. 120 („in einer schönen, vom Mondlicht durchleuchteten Frühlingsnacht“): https://archive.org/details/friedrichchopins00kara . The modern critical edition (Sydow) was not checked.
- **Beethoven 7 facts for German wording** (dedication „Moritz Reichsgraf von Fries“, premiere 8 December 1813, movement headings, „Apotheose des Tanzes“): German Wikipedia, „7. Sinfonie (Beethoven)“, https://de.wikipedia.org/wiki/7._Sinfonie_(Beethoven).
- **Not verified:** a German source for the Mozart painting title („Der Obelisk“) and the Kasprzycki title; both are faithful translations.
