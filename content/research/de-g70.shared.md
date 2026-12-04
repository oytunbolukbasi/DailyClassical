# German batch g70: shared file

Pieces: `mozart-violin-concerto-5`, `lalo-symphonie-espagnole`.

## 1. Glossary (DE)

Two new rows. Every other key used (minuet, cadenza, exposition, development, recapitulation, rondo, col legno, motto, coda, pizzicato) is already in `content/de/glossary.md`.

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Alla turca | Alla turca | Im „türkischen“ Stil, nach Art der Janitscharenkapellen | Italienisch für „auf türkische Art“: Musik, die die osmanischen Janitscharenkapellen (Mehter) nachahmt, oft nur von fern, mit Marschrhythmus, lauten Melodien im Unisono, wiederholten Figuren und dem Klang von Trommeln und Becken. Es war eine europäische Mode des 18. Jahrhunderts, keine echte osmanische Musik. |
| Habanera | Habanera | Wiegender Tanz mit punktiertem Rhythmus, aus Kuba | Ein Tanz im gemäßigten Zweiertakt mit einem charakteristischen wiegenden, punktierten Rhythmus. Er stammt aus Kuba (der Name bedeutet „aus Havanna“) und kam im 19. Jahrhundert in Spanien und Frankreich in Mode; Carmens erste Arie in Bizets Oper ist eine Habanera. |

## 2. Composers (DE)

Mozart already has `names.de`.

```yaml
- id: lalo
  names.de: { name: Édouard Lalo, short: Lalo, short_genitive: Lalos }
  nationality.de: französisch
  facts.born.de: "27. Januar 1823, Lille"
  facts.died.de: "22. April 1892, Paris"
  facts.symphonies.de: "Eine, g-Moll (zwei frühe Sinfonien vernichtet); die *Symphonie espagnole* ist ein Violinkonzert"
  facts.best_known_for.de: "*Symphonie espagnole*, Cellokonzert, die Oper *Le roi d’Ys*"
  bio.de: |-
    Lalo wurde am 27. Januar 1823 in Lille geboren. Sein Familienname ist spanischen Ursprungs, doch seine Familie lebte seit dem 16. Jahrhundert in Flandern und im Norden Frankreichs. Sein Vater, ein mit Orden ausgezeichneter Offizier, der für Napoleon gekämpft hatte, wollte nicht, dass der älteste Sohn Musiker wurde. Édouard studierte am Konservatorium in Lille und ging mit sechzehn nach Paris, wo er am Conservatoire bei François Habeneck Violine studierte, außerdem Komposition.

    Jahrelang verdiente er in Paris unauffällig seinen Lebensunterhalt als Streicher und Lehrer. Er gehörte zu den Gründern des Armingaud-Quartetts, in dem er Bratsche und später die zweite Violine spielte, und seine ersten Werke waren Lieder und Kammermusik, für die sich in Frankreich damals kaum jemand interessierte. Beinahe hätte er das Komponieren aufgegeben; 1866 fiel seine Oper *Fiesque* bei einem Wettbewerb durch und wurde nie aufgeführt. 1865 hatte er Julie Besnier de Maligny geheiratet, eine Altistin aus der Bretagne, die ihn ermutigte, für die Bühne zu schreiben.

    Der Erfolg kam spät, durch den spanischen Geiger Pablo de Sarasate, der 1874 Lalos Violinkonzert und 1875 die *Symphonie espagnole* uraufführte. Weitere Werke mit Soloinstrument folgten, darunter das Cellokonzert, die *Fantaisie norvégienne* und das *Concerto russe*, außerdem eine Sinfonie g-Moll. Seine Oper *Le roi d’Ys* nach einer bretonischen Sage wurde jahrelang abgelehnt; als die Opéra-Comique sie am 7. Mai 1888 endlich herausbrachte, war Lalo 65, und binnen eines Jahres erlebte sie ihre hundertste Aufführung. Er starb am 22. April 1892 in Paris und ist auf dem Friedhof Père Lachaise begraben.
  birthday_note.de: "Lalos Vater, ein mit Orden ausgezeichneter Offizier, der für Napoleon gekämpft hatte, wollte nicht, dass sein ältester Sohn Musiker wurde. Mit sechzehn verließ Édouard sein Elternhaus in Lille und ging nach Paris, um Violine zu studieren."
  birthday_line.de: "An diesem Tag im Jahr 1823 in Lille geboren."
  portrait.title.de: "Édouard Lalo"
  portrait.collection.de: "Bibliothèque nationale de France, Paris"
  # portrait.artist is a plain string (Pierre Petit): no de key.
```

## 3. Decisions

1. **Mozart title:** `Violinkonzert Nr. 5 A-Dur „Türkisches“` (neuter, agreeing with *Violinkonzert*, no comma, as `Sinfonie Nr. 41 C-Dur „Jupiter“`); in prose the adjective „türkisch“ in quotation marks wherever the English quotes "Turkish". Alternative: „Türkisch“.
2. **Leopold Mozart’s „too studied“** = „zu studiert“, his own word, checked in the Digital Mozart Edition (see §4); sentence kept as cautious as the English („der Brunetti angeblich „zu studiert“ war“), without naming the letter, since the English does not.
3. **„concertmaster of the Archbishop’s court orchestra“** = „Konzertmeister der fürsterzbischöflichen Hofkapelle“ (the wording of the Bärenreiter preface cited in the research note); „the Salzburg court’s leading violinist“ = „der erste Geiger der Salzburger Hofkapelle“. Alternative: „des erzbischöflichen Hoforchesters“.
4. **Soloist without the generic masculine:** „die Solovioline“, „das Solo“ (Mozart: Mutter plays); „soloists play their own or someone else’s“ = „man spielt eigene oder die anderer“; „violinists treat it as a concerto“ = „Geigerinnen und Geiger behandeln das Werk als Konzert“ (as in the published Saint-Saëns piece). Male individuals (Mozart, Brunetti, Sarasate, Kotek) = „Geiger“.
5. **Ottoman terms** in italics, capitalised as German nouns: *Mehter*, *Makams* (plural), *Zurna*. Alternative: lower case as in the English. „Ottoman modes“ = „osmanische Modi“.
6. **Spanish dance names** (Seguidilla, Habanera, Malagueña) capitalised, not italic, as the English (plain); the linked one is `[[habanera|Habanera]]`.
7. **„alla turca“** as linked term: `[[alla turca|alla turca]]` (lower case in running text, Italian expression); „the *alla turca* finale of his Piano Sonata in A major“ = „im Finale *alla turca* seiner Klaviersonate A-Dur“ (no hyphen compound with italics). *The Abduction from the Seraglio* = *Die Entführung aus dem Serail*.
8. **Liotard painting:** „Bildnis der Marie-Adélaïde von Frankreich in türkischer Tracht“ (genitive with article, as the published „Bildnis der Juliette Récamier“); collection „Galleria degli Uffizi, Florenz“ (Italian museum name). Alternatives: „…in türkischem Kostüm“; „Uffizien, Florenz“.
9. **Fortuny painting:** „Die spanische Hochzeit (La Vicaría)“; collection with typographic apostrophe „Museu Nacional d’Art de Catalunya“ (published files use both forms).
10. **Lalo hook:** „Eine „spanische Sinfonie““ (a gloss of the title, so *Sinfonie*); the title itself stays *Symphonie espagnole*. Second clause made a main clause („Lalo schrieb sie in Paris …“) to avoid a trailing participle.
11. **Tchaikovsky on the work** („freshness, lightness“, „piquant rhythms“, a letter to Nadeschda von Meck in Russian): translated from the English quotation as „Frische, Leichtigkeit“ and „pikanten Rhythmen“, in quotation marks as a translation, not as an original; Russian original not checked. Sentence starts „An Lalos Werk lobte er …“ so that „seine“ cannot point to Tchaikovsky’s own concerto.
12. **Kotek** = „Iossif Kotek“ (German transliteration; de.wikipedia and the published Tchaikovsky pieces).
13. **Dueñas and Heifetz (Überblick 4):** „which this album pays homage to“ = „ihr Album ist eine Hommage an diese Einspielung“ (names the recording, to keep „sie“ from pointing to Dueñas); „the Korngold follows on tracks 6–8“ = „das Korngold-Konzert umfasst die Titel 6–8“.
14. **Section titles in bold:** „A second slow movement“ = „Ein zweiter langsamer Satz“; „What "Turkish" meant“ = „Was „türkisch“ bedeutete“; Threads „The violin as a singer“ = „Die Violine als Sängerin“ (grammatical gender of *Violine*).
15. **Lalo sheet:** „decorated officer“ = „ein mit Orden ausgezeichneter Offizier“; „string player“ = „Streicher“; „works for soloists“ = „Werke mit Soloinstrument“ (avoids the masculine plural); „Armingaud Quartet“ = „Armingaud-Quartett“; *Le roi d’Ys* with typographic apostrophe.

## 4. Sources

- **Leopold Mozart to Wolfgang, Salzburg, 9 October 1777 (BD 346):** Digital Mozart Edition, transcription PDF https://dme.mozarteum.at/DME/objs/raradocs/transcr/pdf/BD_346.pdf (text extracted locally): „… und die Spart vom adagio für den Brunetti, da ihm das eine zu studiert war.“
- **Iossif Kotek:** https://de.wikipedia.org/wiki/Iossif_Kotek (article „Iossif Iossifowitsch Kotek“).
- No sung texts in either piece. Other facts from `content/research/mozart-violin-concerto-5.md` and `content/research/lalo-symphonie-espagnole.md`.

## Source errors

None found.
