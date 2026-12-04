# German batch – group g07 (bach-cello-suite-1, tchaikovsky-violin-concerto, brahms-symphony-1)

Drafts: `content/drafts/de/bach-cello-suite-1.md`, `content/drafts/de/tchaikovsky-violin-concerto.md`, `content/drafts/de/brahms-symphony-1.md`. `check-de.py`: ✓ for all three.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Allemande | Allemande | Gemäßigter Tanz im Vierertakt, meist der erste einer Suite | Ein Tanz deutscher Herkunft in gemäßigtem Vierertakt, meist der erste Tanz einer barocken Suite, mit einer fließenden Linie rascher Töne. |
| Attacca | Attacca | Ohne Pause direkt weiter in den nächsten Satz | Italienisch für „greif an“: Der nächste Satz beginnt sofort, ohne Unterbrechung, sodass beide Sätze wie ein einziges, zusammenhängendes Stück klingen. |
| Courante | Courante | Lebhafter, „laufender“ Tanz im Dreiertakt | Ein „laufender“ Tanz im Dreiertakt. Die italienische Corrente ist schnell und leicht, die französische Courante gemessener. |
| Gigue | Gigue | Schneller Tanz in hüpfenden Dreiergruppen | Ein schneller Tanz, hervorgegangen aus dem britischen Volkstanz Jig, in einem hüpfenden Rhythmus aus Gruppen zu drei Tönen. Meist beschließt die Gigue eine barocke Suite. |
| Sarabande | Sarabande | Langsamer, feierlicher Tanz mit Gewicht auf Schlag zwei | Ein langsamer, würdevoller Tanz im Dreiertakt, oft mit dem Gewicht auf dem zweiten Schlag. In vielen barocken Suiten bildet die Sarabande das ausdrucksvolle Zentrum. |
| Suite | Suite | Eine Folge von Tänzen in einer Tonart, als ein Werk gespielt | Eine Folge kontrastierender Sätze, meist Tänze, in derselben Tonart, die als ein Werk gespielt werden. Bach verwendete dafür auch das italienische Wort Partita. |
| Trill | Triller | Rascher Wechsel zwischen zwei benachbarten Tönen | Ein rascher Wechsel zwischen einem Ton und dem Ton direkt darüber; der Klang beginnt zu flirren oder, tief auf dem Klavier, zu grollen. |

## 2. Composers (DE)

```yaml
- id: bach
  names.de: { name: Johann Sebastian Bach, short: Bach, short_genitive: Bachs }
  nationality.de: deutsch
  facts.born.de: "21. März 1685 (julianischer Kalender), Eisenach"
  facts.died.de: "28. Juli 1750, Leipzig"
  facts.symphonies.de: "Keine (die Gattung entstand erst nach ihm)"
  facts.best_known_for.de: "*Brandenburgische Konzerte*, *Matthäus-Passion*, *Das Wohltemperierte Klavier*"
  bio.de: |-
    Bach wurde 1685 in Eisenach geboren, als jüngstes Kind eines Stadtmusikers, in eine Familie, die seit Generationen Musiker hervorgebracht hatte. Mit zehn Jahren verlor er beide Eltern und lebte danach fünf Jahre bei seinem ältesten Bruder, einem Organisten. Später wirkte er selbst als Organist in Arnstadt und Mühlhausen und dann am Weimarer Hof, wo er vor allem durch sein glänzendes Spiel bekannt wurde.

    1717 wurde er Kapellmeister des Fürsten Leopold von Anhalt-Köthen, eines begeisterten Musikers, der ihn gut bezahlte. Der calvinistische Hof brauchte wenig Kirchenmusik, und so schrieb Bach dort Instrumentalwerke, darunter die *Brandenburgischen Konzerte*. 1723 ging er als Thomaskantor nach Leipzig. Er war dort für die Musik der Hauptkirchen der Stadt und der Thomasschule verantwortlich und hatte das Amt 27 Jahre lang inne. In Leipzig schrieb er ganze Jahrgänge von Kirchenkantaten, die *Matthäus-Passion* und später die *h-Moll-Messe*.

    Er hatte zwanzig Kinder, von denen vier Komponisten wurden. Nach seinem Tod 1750 erinnerte man sich an ihn vor allem als Organisten, und seine Musik galt als altmodisch. Mendelssohns Aufführung der *Matthäus-Passion* 1829 löste eine Wiederentdeckung aus, die bis heute anhält. Seine Meisterschaft in der [[fugue|Fuge]] und im Verweben mehrerer Melodien gilt heute als eines der Fundamente der westlichen Musik.
  birthday_note.de: "1705 reiste Bach rund 450 Kilometer von Arnstadt nach Lübeck, angeblich zu Fuß, um den Organisten Dieterich Buxtehude zu hören, und blieb etwa drei Monate länger, als sein Urlaub erlaubte."
  birthday_line.de: "An diesem Tag im Jahr 1685 (nach julianischem Kalender) in Eisenach geboren."
  portrait.title.de: "Johann Sebastian Bach"
  portrait.collection.de: "Stadtgeschichtliches Museum, Leipzig"
  # portrait.artist is a plain string (Elias Gottlob Haussmann): no de key.
```

## 3. Decisions

1. **Old Style** = „julianischer Kalender“ (`facts.born`: „(julianischer Kalender)“; `birthday_line`: „(nach julianischem Kalender)“). Alternative: „(alten Stils)“ / „a. St.“, the traditional German abbreviation, less clear to general readers. Händel and Pachelbel (also Old Style) should follow whichever form is chosen.
2. **Bach title** `Cellosuite Nr. 1 G-Dur`; alternative `Suite für Violoncello solo Nr. 1 G-Dur` (Bärenreiter/Henle style, long for the card). Movement headings keep Bach's French dance names (`Prélude`, `Menuet I – Menuet II`), as in the English; in prose „Präludium“ and „Menuett“.
3. **„music director“ at Köthen** = „Kapellmeister“ (Bach's actual title), in the piece and in the bio. Alternative: „Musikdirektor“.
4. **Courante „Running.“** = „Laufend“ in quotation marks; "a quick run (III)" = „ein flinker Tanz im Laufschritt“ and "The run" = „Der Laufschritt“, to avoid „Lauf“ (scale run, §6.7a). "The jig" = „Der Hüpfrhythmus“; "the lilt of a jig" = „mit dem wiegenden Schwung einer Gigue“ (German uses Gigue, not Jig).
5. **Painting titles:** Ceruti „Bildnis eines Cellospielers“ (German title used for the KHM picture in print catalogues; rule „Bildnis“ + genitive); Courbet „Panorama der Alpen, Les Dents du Midi“ (translation; the place name kept); Calame „Der Thunersee“ (French original „Le Lac de Thoune“). Collections: „The Cleveland Museum of Art“ kept as in the English (museum's own name, no city in the English); „National Gallery, London“ without „The“, per the §6.7a example.
6. **Brahms's „any ass can see that“** quoted in the original German as reported (Kalbeck, via Heinze): „Jawohl, und noch merkwürdiger ist, dass das jeder Esel gleich hört.“ The German sentence is longer than the English; modern spelling `dass` for `daß` (as for Brahms elsewhere). Alternative: quote only „jeder Esel“ inside indirect speech.
7. **Bülow's „Beethoven's Tenth“** given without quotation marks („nannte das Werk Beethovens Zehnte“): no primary source with Bülow's own wording was found (German Wikipedia has „10. Sinfonie“, uncited). Alternative: „Beethovens Zehnte“ in quotation marks as the usual German form.
8. **Clara card „Thus blew the shepherd's horn today!“** = the original heading „Also blus das Alphorn heut“ (Alphorn, not „Hirtenhorn“; no exclamation mark, as the sources print it). Alternative: add the sung words „Hoch auf’m Berg, tief im Tal, grüß ich dich viel tausendmal!“ (the English does not quote them, so they are left out).
9. **Hanslick** quoted from his own review instead of the English paraphrase: „langes und anspruchsvolles Violin-Concert“ (his spelling kept, the quotation is exact), the finale as „die brutale, traurige Lustigkeit eines russischen Kirchweihfestes“, and the smell line „die man stinken hört“ in indirect speech. The English "odorously Russian" is a paraphrase with no single German equivalent; the two quotations together carry "Russian" and "odorous". Alternative: only the first quotation plus „die man stinken hört“, dropping the Kirchweih line, to stay closer to the English length.
10. **Kotek** = „Iossif Kotek“ (German transliteration, as German Wikipedia); **Vasily Petrenko** kept in prose in the album spelling (a living conductor whose name German media print this way), unlike Rostropowitsch in g05. Alternative: „Wassili Petrenko“.
11. **„Cuts.“** (bold title in III) = „Kürzungen.“; the Hahn note uses „ohne die traditionellen Kürzungen“. Alternative: „Striche“ (the theatre and orchestra term, less clear to listeners). "many violinists … made small cuts" in the passive („wurde … oft leicht gekürzt“) to avoid the generic masculine.
12. **„Last two minutes“** = „Letzte zwei Minuten“ (word, as the English spells it out); §6.7a's „Letzte 2 Minuten“ covers the digit form. Alternative: digits.
13. **Brahms IV key column** "C minor to C major" = „c-Moll – C-Dur“ (dash as Dvořák's „h-Moll – H-Dur“). Alternative: „c-Moll nach C-Dur“.
14. **„Ode to Joy“** = „Ode an die Freude“ (usual German name for the finale of Beethoven's Ninth; Schiller's poem is „An die Freude“).
15. **Brahms I, ≈ 7:30** "rising arpeggios" = „aufsteigende gebrochene Akkorde“ (not linked in the English, so the plain description instead of „Arpeggien“).
16. **Bach works in the bio:** *Das Wohltemperierte Klavier* (capital W, as Bärenreiter and Henle print it; Duden has lower case), *h-Moll-Messe*, *Brandenburgische Konzerte*, *Matthäus-Passion*. "Western music" = „der westlichen Musik“ (alternative „der abendländischen Musik“, dated).
17. **Hook (Tchaikovsky)** rebuilt as a main clause („Tschaikowsky schrieb es …; der Geiger, für den es gedacht war, lehnte es ab, und seither wird es geliebt.“) instead of a chain of participles.

## 4. Sources

- **Hanslick**, review of the Vienna premiere (Neue Freie Presse, December 1881), reprinted in Eduard Hanslick, *Concerte, Componisten und Virtuosen der letzten fünfzehn Jahre. 1870–1885*, Berlin 1886, pp. 295–296: „So auch sein neuestes, langes und anspruchsvolles Violin-Concert.“ … „einem Finale Platz zu machen, das uns in die brutale, traurige Lustigkeit eines russischen Kirchweihfestes versetzt.“ … „ob es nicht auch Musikstücke geben könne, die man stinken hört.“ Read in the Internet Archive OCR text (Fraktur, garbled, wording reconstructed and cross-checked against German Wikipedia's quotation of the last two phrases): https://archive.org/details/concertecomponi00hansgoog ; https://de.wikipedia.org/wiki/Violinkonzert_(Tschaikowski) (citing Thomas Kohlhase, Tschaikowsky-Gesellschaft).
- **Brahms, „Esel“**: „Jawohl, und noch merkwürdiger ist, daß das jeder Esel gleich hört.“ German Wikipedia, https://de.wikipedia.org/wiki/1._Sinfonie_(Brahms), citing Rüdiger Heinze in Renate Ulm (ed.), *Johannes Brahms. Das symphonische Werk*, Bärenreiter 1996, pp. 206–216 (the anecdote goes back to Kalbeck; not checked in Kalbeck directly).
- **Alphorn card**, 12 September 1868: heading „Also blus das Alphorn heut“, then „Hoch auf’m Berg, tief im Tal, grüß’ ich dich viel tausendmal!“. Columbia *Current Musicology* article (via search): https://journals.library.columbia.edu/index.php/currentmusicology/article/download/5093/2351/8839 ; autograph „Albumblatt für Clara Schumann“, Staatsbibliothek zu Berlin, listed at https://www.deutsche-digitale-bibliothek.de/item/OBGVOH2TAGVY2ENTGFQA65HBFDTRFUSC ; text also in German Wikipedia (above, citing Giselher Schubert, Schott 1998).
- **Bülow**: no primary wording found; German Wikipedia (above) has „10. Sinfonie“ without a source. Hence no quotation marks.
- **Ceruti German title**: „Bildnis eines Cellospielers“ in German print-catalogue listings of the KHM picture (search results, e.g. meisterdrucke.com, item 1555475); KHM's English page: https://www.khm.at/en/artworks/portrait-of-a-cellist-471 (not opened).
- **Bach heading** *Suites à Violoncello Solo senza Basso* copied from the English file (Anna Magdalena's copy); not rechecked.
- No sung texts in these pieces.
