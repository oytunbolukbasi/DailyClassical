# German batch, group g14: shared additions and decisions

Pieces: `bruckner-symphony-4`, `bruckner-symphony-7`, `bruckner-symphony-9`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files; the recording blocks are byte-identical to the English.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Bruckner rhythm | Bruckner-Rhythmus | Zwei Töne, dann drei in derselben Zeitspanne | Ein für Anton Bruckner typischer Rhythmus: zwei gleich lange Töne, gefolgt von drei Tönen, die in dieselbe Zeitspanne gedrängt sind (eine Triole), oft vom Blech gehämmert. |
| Wagner tuba | Wagnertuba | Hornähnliches Blechblasinstrument mit dunklem, weichem Ton | Ein Blechblasinstrument, das für Wagners Ring-Opern gebaut wurde und von der Horngruppe gespielt wird. Sein Klang ist dunkler und runder als der des Horns. |

Surface forms used: `[[Bruckner rhythm|Bruckner-Rhythmus]]` (Bruckner 4, five times as in the English), `[[Wagner tuba|Wagnertuben]]` (Bruckner 7 and 9, Überblick). All other keys of the group (sonata form, tremolo, exposition, development, chorale, recapitulation, coda, pizzicato, trio, Ländler, scherzo, unison, pedal note) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: bruckner
  names.de: { name: Anton Bruckner, short: Bruckner, short_genitive: Bruckners }
  nationality.de: österreichisch
  facts.born.de: "4. September 1824, Ansfelden"
  facts.died.de: "11. Oktober 1896, Wien"
  facts.symphonies.de: "Neun nummerierte (die Neunte unvollendet), dazu zwei frühe"
  facts.best_known_for.de: "Sinfonien, Messen, *Te Deum*"
  bio.de: |-
    Bruckner wurde 1824 in Ansfelden geboren, einem Dorf bei Linz in Oberösterreich, als ältestes Kind des Dorfschullehrers. Der Vater gab ihm den ersten Musikunterricht und brachte ihm das Orgelspiel bei. Als der Vater 1837 starb, kam der Dreizehnjährige als Sängerknabe in das Augustiner-Chorherrenstift St. Florian, und die große Orgel des Stifts erfüllte ihn mit Ehrfurcht. Er ließ sich zum Lehrer ausbilden und unterrichtete in seinen späten Jugendjahren und mit Mitte zwanzig an Dorfschulen; nebenher spielte er Orgel und komponierte.

    1848 wurde er Organist in St. Florian, und 1855 gewann er die Stelle des Domorganisten in Linz. Im selben Jahr begann er ein jahrelanges Studium, großenteils brieflich, bei dem Wiener Theoretiker Simon Sechter. Ernsthaft zu komponieren begann er erst mit 37, nach Unterricht bei dem jungen Dirigenten Otto Kitzler, der ihn mit der Musik Richard Wagners bekannt machte. 1868 zog er nach Wien, um am Konservatorium zu unterrichten, und als Organist unternahm er Konzertreisen nach Frankreich (1869) und England (1871), wo er in der Royal Albert Hall spielte.

    Seine Sinfonien hatten es in Wien schwer. Bruckner verehrte Wagner und widmete ihm seine 3. Sinfonie, und von da an behandelte ihn der mächtigste Kritiker der Stadt, Eduard Hanslick, ein Fürsprecher von Brahms, als gefährlichen Wagnerianer. Die Uraufführung der Dritten 1877 wurde ein Fiasko. Der wirkliche Erfolg kam erst mit 60, mit der 7. Sinfonie 1884 in Leipzig. Bruckner war unerbittlich selbstkritisch und überarbeitete seine Partituren immer wieder; darum liegen viele in mehreren Fassungen vor. Als er 1896 in Wien starb, war seine 9. Sinfonie unvollendet. Er ruht in der Gruft von St. Florian, unter seiner geliebten Orgel.
  birthday_note.de: "Bruckner soll die 9. Sinfonie „dem lieben Gott“ gewidmet haben. Ihr langsamer dritter Satz, der in Frieden endet, war der letzte Satz, den Bruckner vollendete."
  birthday_line.de: "An diesem Tag im Jahr 1824 in Ansfelden geboren."
  portrait.title.de: "Bildnis Anton Bruckners"
  portrait.collection.de: "Wien Museum, Wien"
  portrait.credit_line.de: "Foto: Birgit und Peter Kainz, Wien Museum, CC BY 4.0"
  # portrait.artist is a plain string (Ferry Bératon): no de key.
```

## 3. Decisions

1. **Title** `Sinfonie Nr. 4 Es-Dur „Romantische“` (the German concert-programme nickname; Bruckner’s own letter has „romantischen 4. Sinfonie“). Alternative: „Die Romantische“ or „Romantische Symphonie“.
2. **„Jagdscherzo“** for the English "hunt" scherzo (the usual German name; Bruckner wrote of the new scherzo „welches die Jagd vorstellt“). Alternative: „ein neues Scherzo, das eine Jagd darstellt“ (no quotation marks).
3. **Bruckner’s programme quoted in his own words where the English quotes him:** „vom Rathause herab den Tag ausruft“ (I, first stop) and „Lied, Gebet, Ständchen“ (II), both from the letter to Paul Heyse (§4). The letter spells „Gebeth“; modern spelling with the original word forms, as for Griesinger/Haydn in g12. Alternative: „Lied, Gebeth, Ständchen“ exactly as printed. Everything the English gives without quotation marks (great tit, hunt, dance during the meal, Helm’s medieval city) is paraphrased; „Kohlmeise“ and „Tanzweise … den Jägern … aufgespielt“ follow the wording of the Heyse and Tappert letters without quotation marks.
4. **"song period" / "songs" = „Gesangsperiode(n)“**, Bruckner’s own term (Heyse letter), in IV and in Rote Fäden, instead of a back-translation („Gesangsabschnitt“, „Lieder“). Alternative: „Gesangsabschnitte“.
5. **Version and edition terms:** version = „Fassung“ („die Fassung von 1878–1880“, „Löwes stark bearbeitete Fassung“), edition = „Ausgabe“ („in der Ausgabe von Leopold Nowak“, „Leopold Nowaks Ausgabe“); "printed editions" (Bruckner 7 cymbal) = „die gedruckten Ausgaben“ (Haas and Nowak not named, as in the English). "Bruckner’s own score" = „Bruckners eigene Partitur“. Alternative: „Edition“, „Originalfassung“.
6. **German tempo markings quoted in the English as glosses** (Bruckner 7 II and IV, Bruckner 9 I and III: "Very solemn and very slow." etc.) are kept as quotations of the marking itself („Sehr feierlich und sehr langsam.“, „Feierlich, misterioso.“). Alternative: drop the sentence, per the rule that English glosses of German words are dropped; kept because the summary would otherwise lose its opening and the bullet/sentence structure.
7. **„dem lieben Gott“** (hook, Überblick, Rote Fäden, pairing_note, composer birthday_note): quoted, as given by Göllerich/Auer (§4). Bruckner’s hope that God would give him time to finish is paraphrased (no verified German wording).
8. **„Abschied vom Leben“** (Bruckner 9): quoted; Decsey reports Bruckner used the phrase for this passage (§4).
9. **Hook Bruckner 9** keeps the English fragment structure with a parenthetical „der Überlieferung nach … gewidmet“ for "said to be dedicated", then a second clause after a semicolon. Alternative: two sentences („Bruckner soll seine letzte Sinfonie … gewidmet haben. …“).
10. **"changing keyboards"** (Bruckner 7) = „als wechsle er die Manuale“ (organ term); "stops" = „Register“.
11. **"sour" chords** (Bruckner 9 II, Rote Fäden) = „herb“. Alternative: „schräg“, „sauer“ (literal, unidiomatic).
12. **"Two farm workers"** (Millet pairing_note) = „Ein Mann und eine Frau auf dem Feld“ (the painting shows a man and a woman; avoids a generic masculine „Landarbeiter“).
13. **Paintings:** Schinkel „Mittelalterliche Stadt an einem Fluss“ (Wikidata German label „… Fluß“, modern spelling); Leibl „Drei Frauen in der Kirche“ (Hamburger Kunsthalle, German Wikipedia article); Millet „Das Angelusläuten“ (German Wikipedia article title; alternative „Der Angelus“, „Das Abendgebet“); `1857–1859` in full; „Musée d’Orsay, Paris“ with typographic apostrophe.
14. **"Many listeners"** = „Für viele im Publikum“; "many hear that as fitting" = „vielen erscheint gerade das stimmig“.
15. **Composer sheet:** "Augustinian monastery of St Florian" = „Augustiner-Chorherrenstift St. Florian“ (its proper name); "choirboy" = „Sängerknabe“; "cathedral organist" = „Domorganist“; "Wagnerite" = „Wagnerianer“; facts.symphonies „Neun nummerierte (die Neunte unvollendet), dazu zwei frühe“ (pattern of Haydn/Mendelssohn). Portrait title „Bildnis Anton Bruckners“ per §6.7a.
16. **yaml comments** kept as in the English file (Bruckner 4 version note, recording comments).

## 4. Sources

- Bruckner to Paul Heyse, Vienna, 22 December 1890 (Anton Bruckner Gesamtausgabe, *Briefe 1887–1896*, Musikwissenschaftlicher Verlag Wien 2009, p. 99): „In der romantischen 4. Sinfonie ist in dem 1. Satz das Horn gemeint, das vom Rathause herab den Tag ausruft! Dann entwickelt sich das Leben; in der Gesangsperiode ist das Thema: der Gesang der Kohlmeise Zizipe. 2. Satz: Lied, Gebeth, Ständchen. 3. Jagd und im Trio, wie während des Mittagsmahles im Wald ein Leierkasten aufspielt.“ Checked as quoted (with the edition reference) in Hartmut Haenchen, „Kraftvolle Musik“, programme-note draft, footnote 12, https://www.haenchen.net/fileadmin/media/pdf/Bruckner_Gedanken.pdf ; the „vom Rathause herab den Tag ausruft“ and Zizipe phrases also in German Wikipedia, „4. Sinfonie (Bruckner)“ (citing Fassone, *Anton Bruckner und seine Zeit*, Laaber 2019, p. 348).
- Bruckner to Wilhelm Tappert, Vienna, 9 October 1878 (ABGA *Briefe 1852–1886*, p. 185): „Nur das neue Scherzo bleibt mir noch übrig, welches die Jagd vorstellt, während das Trio eine Tanzweise bildet, welche den Jägern während der Mahlzeit aufgespielt wird.“ Same Haenchen footnote. Not quoted in the drafts; used for the paraphrase.
- „dem lieben Gott“: August Göllerich / Max Auer, *Anton Bruckner. Ein Lebens- und Schaffensbild*, vol. IV/3, p. 526, as cited in English Wikipedia, „Symphony No. 9 (Bruckner)“ (German phrase given there). Only the three words are quoted.
- „Abschied vom Leben“: Ernst Decsey, *Bruckner. Versuch eines Lebens* (1919), chapter on the Ninth: „»Abschied vom Leben« nannte Bruckner diese Stelle (Buchstabe B der Partitur), als er sie, 1894 eben von Berlin zurückkehrend, den beiden Helms vorspielte.“ Projekt Gutenberg, https://projekt-gutenberg.org/authors/ernst-decsey/books/bruckner/chapter/15
- Not quoted, so not needed: the Seventh’s dream melody and Bruckner’s remarks on Wagner’s death (the English paraphrases them; Decsey reports „das Adagio hab ich wirklich auf den Tod des Großen, Einzigen geschrieben“, same chapter, not used). Helm’s fuller programme for the Fourth is paraphrased, as in the English.
- Painting titles: Wikidata Q50119136 (Schinkel, German label); German Wikipedia articles „Drei Frauen in der Kirche“ and „Das Angelusläuten“ (MediaWiki API, checked).
