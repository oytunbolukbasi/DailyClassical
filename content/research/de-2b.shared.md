# German batch, group 2b: shared additions and decisions

Pieces: `debussy-la-mer`, `vivaldi-four-seasons-spring`. Composers: `debussy`, `vivaldi`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`, including the "Rules from the independent review of set 1" (label `Hörtipps`, Ton not Note, pronoun repetition, calque list).

## 1. Glossary (DE)

Rows for the keys these two pieces use that are not yet in `content/de/glossary.md` (`muted`, `pedal note`, `scherzo` already exist).

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Chorale | Choral | Langsame, hymnenartige Musik in feierlichen Akkorden | Langsame, hymnenartige Musik, die sich in feierlichen Akkorden bewegt. |
| Continuo | Continuo | Basslinie und Akkorde als Fundament der Barockmusik | Die Begleitung, die unter fast aller Barockmusik liegt: eine Basslinie, die ein Cello, ein Fagott oder ein Kontrabass spielt, und dazu ein Cembalo, eine Orgel oder eine Laute, die die Akkorde ergänzt. |
| Divisi | Divisi | Eine Streichergruppe, in getrennte Stimmen geteilt | Eine Streichergruppe teilt sich in zwei oder mehr Gruppen, und jede spielt eine eigene Stimme. |
| Drone | Bordun | Ein lang ausgehaltener tiefer Ton, wie beim Dudelsack | Ein oder mehrere tiefe Töne, die unter einer Melodie lange ausgehalten oder wiederholt werden, wie die Bordunpfeifen eines Dudelsacks. |
| Glissando | Glissando | Ein ununterbrochenes Gleiten von einem Ton zum anderen | Ein ununterbrochenes Gleiten von einem Ton zu einem anderen. |
| Motif | Motiv | Ein kurzer musikalischer Gedanke, der immer wiederkehrt | Der kleinste musikalische Gedanke, nur wenige Töne, aus dem ein Thema gebaut wird. |
| Programme music | Programmmusik | Instrumentalmusik, die erzählt oder eine Szene malt | Instrumentalmusik, die eine Geschichte erzählt oder eine Szene darstellt, wie der Komponist sie beschrieben hat. |
| Ritornello | Ritornell | Der wiederkehrende Refrain eines Barockkonzerts | Im Barockkonzert die Passage, die das ganze Ensemble zu Beginn spielt und zwischen den Soloepisoden wiederholt, oft in kürzerer Form oder in anderen Tonarten. |

Surface forms used: `[[chorale|Choral]]`, `[[continuo|Continuo]]`, `[[divisi|divisi]]` (adverb, lower case: „spielen divisi“), `[[drone|Bordun]]`, `[[glissando|Glissando]]`, `[[motif|Motiv]]`, `[[programme music|Programmmusik]]`, `[[ritornello|Ritornell]]`; existing keys `[[muted|mit Dämpfer]]`, `[[pedal note|Orgelpunkt]]`, `[[scherzo|Scherzo]]`.

## 2. Composers (DE)

```yaml
- id: debussy
  names.de: { name: Claude Debussy, short: Debussy, short_genitive: Debussys }
  nationality.de: französisch
  facts.born.de: "22. August 1862, Saint-Germain-en-Laye"
  facts.died.de: "25. März 1918, Paris"
  facts.symphonies.de: "Keine"
  facts.best_known_for.de: "*Prélude à l’après-midi d’un faune*, *La Mer*, Klaviermusik"
  bio.de: |-
    Debussy wurde 1862 in Saint-Germain-en-Laye vor den Toren von Paris geboren, in einer Familie mit bescheidenen Mitteln und wenig Sinn für die Künste. Sein Talent am Klavier brachte ihm mit zehn Jahren einen Platz am Pariser Conservatoire ein. Dort merkte er, dass ihm das Erfinden neuer Harmonien mehr bedeutete als das Befolgen der Regeln, und das schätzten seine Lehrer nicht. Trotzdem gewann er 1884 den Prix de Rome, den angesehensten Preis Frankreichs für junge Komponisten, und verbrachte zwei unglückliche Jahre in der Villa Medici in Rom.

    Zurück in Paris geriet er in den Bann Wagners. Er reiste 1888 und 1889 nach Bayreuth und arbeitete danach hart daran, sich von diesem Einfluss zu befreien. Auf der Pariser Weltausstellung 1889 hörte er ein javanisches Gamelan-Orchester, dessen schimmernde Klänge und Tonleitern ihn nicht mehr losließen. Sein *Prélude à l’après-midi d’un faune* (1894) schlug ein neues Kapitel der Musik auf; Pierre Boulez sagte später, mit diesem Werk sei die moderne Musik erwacht. Berühmt wurde Debussy 1902, mit fast vierzig Jahren, durch seine einzige vollendete Oper, *Pelléas et Mélisande*.

    Sein Privatleben löste 1904 einen Skandal aus, als er seine Frau für Emma Bardac verließ; die gemeinsame Tochter Claude-Emma, genannt Chouchou, kam 1905 zur Welt, im Jahr von *La Mer*. Danach schrieb er die *Images* für Orchester und zwei Hefte *Préludes* für Klavier; die Bezeichnung „Impressionist“ lehnte er stets ab. Er starb am 25. März 1918 in Paris an Krebs, während die Stadt unter deutschem Beschuss lag.
  birthday_note.de: "Debussy wünschte sich Hokusais *Große Welle* auf dem Umschlag der Erstausgabe von *La Mer*. Begonnen hatte er einen großen Teil der Musik fern jeder Küste, im Landesinneren, in Burgund."
  birthday_line.de: "An diesem Tag im Jahr 1862 in Saint-Germain-en-Laye geboren."
  portrait.title.de: "Bildnis Claude Debussys"
  portrait.collection.de: "Musée d’Orsay, Paris"
  # portrait.artist is a plain string (Marcel Baschet): no de key.
```

```yaml
- id: vivaldi
  names.de: { name: Antonio Vivaldi, short: Vivaldi, short_genitive: Vivaldis }
  nationality.de: italienisch
  facts.born.de: "4. März 1678, Venedig"
  facts.died.de: "28. Juli 1741, Wien"
  facts.symphonies.de: "Keine (nur kurze Streicherstücke namens *Sinfonia*)"
  facts.best_known_for.de: "*Die vier Jahreszeiten*, Violinkonzerte, *Gloria*"
  bio.de: |-
    Vivaldi wurde 1678 in Venedig geboren, als Sohn eines Barbiers, der Berufsgeiger wurde und ihn auf der Violine unterrichtete. Er ließ sich zum Priester ausbilden und wurde 1703 geweiht; sein rotes Haar brachte ihm den Beinamen „der rote Priester“ ein. Wegen einer chronischen „Enge in der Brust“ wurde er bald vom Lesen der Messe befreit, und die Musik wurde sein ganzer Beruf.

    1703 wurde er Violinlehrer am Ospedale della Pietà, einem venezianischen Heim für Findelkinder, dessen Mädchenorchester und Mädchenchor in ganz Europa berühmt wurden. Er schrieb Hunderte von Konzerten, viele davon für die Mädchen, und seine Sammlung *L’estro armonico* (1711) machte ihn im Ausland bekannt; Bach bearbeitete später einige seiner Konzerte. Außerdem schrieb er Dutzende Opern und brachte sie auf die Bühne, und er verbrachte drei Jahre am Hof von Mantua, wo vermutlich ein großer Teil der *Vier Jahreszeiten* entstand.

    Der Geschmack wandelte sich, und in Venedig kam seine Musik aus der Mode. Er zog nach Wien, in der Hoffnung auf die Unterstützung Kaiser Karls VI., der ihn bewundert hatte, doch der Kaiser starb kurz nach Vivaldis Ankunft. Vivaldi selbst starb dort im Juli 1741 in Armut. Fast zwei Jahrhunderte lang war er nahezu vergessen. Im 20. Jahrhundert wurde seine Musik wiederentdeckt, und bis 2011 waren rund tausend Aufnahmen der *Vier Jahreszeiten* entstanden.
  birthday_note.de: "Im langsamen Satz des *Frühlings* spielen die Bratschen immer wieder eine laute, raue Figur. Vivaldi vermerkte in den Noten, was sie darstellt: den bellenden Hund, der über einen schlafenden Ziegenhirten wacht."
  birthday_line.de: "An diesem Tag im Jahr 1678 in Venedig geboren."
  portrait.title.de: "Bildnis Antonio Vivaldis (Effigies Antonii Vivaldi)"
  portrait.collection.de: "Rijksmuseum, Amsterdam"
  # portrait.artist is a plain string (François Morellon de La Cave): no de key.
```

## 3. Decisions

### A. Titles, catalogue, names

1. **La Mer, capital M** (title, prose, composer sheet), as German programmes and German Wikipedia print it (and as French title rules give it: article + first noun capitalised, like *Le Sacre du printemps*). Alternative: keep the English file's „La mer“.
2. **Movement titles of La Mer stay French**, with a German gloss in the Movements table only, because the English glosses only there: „Vom Morgengrauen bis zum Mittag auf dem Meer“, „Spiel der Wellen“, „Zwiegespräch von Wind und Meer“. Headings `### I.` etc. are French without a gloss, as in English. Alternatives for III: „Dialog zwischen Wind und Meer“ (German Wikipedia); for I: „Von der Morgendämmerung bis zum Mittag auf dem Meer“.
3. **French tempo markings stay French** („Très lent – Modéré, sans lenteur“, „Animé et tumultueux“), by analogy with the rule for Italian tempo words. Alternative: add German in brackets, as German Wikipedia does.
4. **French apostrophes typographic** in the German file („De l’aube“, „d’un faune“, „Musée d’Orsay“); the parser turns any straight one into ’ anyway.
5. **Lesure catalogue „L 109“** without the dot, by analogy with `D 929` in §6.7a. Alternative: „L. 109“ as in the English.
6. **Vivaldi title** „Die vier Jahreszeiten: Der Frühling, Konzert E-Dur“: mirrors the English structure; season titles as in German Wikipedia („Der Frühling“), „Konzert“ because the English says „Concerto“. Alternatives: „Violinkonzert E-Dur“ (the form is violin-concerto), or programme style „Violinkonzert E-Dur „La primavera“ (Der Frühling)“.
7. **Catalogue „op. 8 Nr. 1, RV 269“** (lower-case op., comma kept from the English). In prose „seines Opus 8“ (the English „his Op. 8“), the usual German running-text form. Alternative: „seines op. 8“.
8. ***Il cimento dell’armonia e dell’inventione*** keeps the Italian with the German gloss („Der Wettstreit zwischen Harmonie und Erfindung“) because the English quotes the Italian with an English gloss. German Wikipedia has „Der Wettstreit von Harmonie und Erfindung“; I kept „zwischen“, closer to the English and equally common.
9. **Title inflection with the article dropped:** „ein großer Teil der *Vier Jahreszeiten*“, „des *Frühlings*“, „von Hokusais *Großer Welle*“. §6.7a only rules on titles with their own indefinite article; German usage (e.g. German Wikipedia „Der Reiz der *Vier Jahreszeiten*“) inflects these.
10. **Paintings.** Hokusai = the established German title „Die große Welle vor Kanagawa“ (German Wikipedia lemma), not a literal rendering of the English „Under the Wave off Kanagawa (The Great Wave)“; alternative „Unter der Welle im Meer vor Kanagawa (Die große Welle)“. Watteau *Fêtes vénitiennes* = „Venezianische Feste“, a faithful translation (I found no single established German title; German art writing often keeps the French); alternative: keep „Fêtes vénitiennes“. Years „um 1830–1832“, „um 1718–1719“. Collections unchanged (New York and Edinburgh have no other German form).
11. **Portrait titles** „Bildnis Claude Debussys“, „Bildnis Antonio Vivaldis (Effigies Antonii Vivaldi)“ (museum wording; the Latin plate title kept as in the English). Alternative: „Porträt von …“, or just the name as in Brahms/Rachmaninow.
12. **Vivaldi `facts.symphonies`** „Keine (nur kurze Streicherstücke namens *Sinfonia*)“: the Italian plural „sinfonie“ would read as the German singular „Sinfonie“, so the English italic plural cannot be copied. Alternative: „Keine (nur kurze Streicher-*Sinfonien*)“.
13. **Nicknames and sayings in the Vivaldi bio:** „der rote Priester“ (German rendering of „il prete rosso“, as the English renders it in English); „Enge in der Brust“ for his „strettezza di petto“. Both are renderings, not quotations of German speakers.

### B. Sonnet and score captions

14. **Sonnet lines are rendered in German from the Italian** (Wikipedia's text of the 1725 edition), not from the English, and only where the English gives an English rendering; the English never quotes the Italian, so the German does not either. „Giunt’ è la Primavera“ = „Der Frühling ist gekommen“; „E i fonti … con dolce mormorio scorrono“ = „Die Quellen fließen mit sanftem Murmeln“ (*fonti* = Quellen, so „Quellen“ also in the summary lists where the English says „streams“; the English Kurz-gesagt „a stream“ became „Quellen“); „gl’augelletti tornan … al lor canoro incanto“ = „Die Vöglein kehren zu ihrem Gesang zurück“ (diminutive kept, „canoro incanto“ shortened as the English does). Alternative: Italian line with the German in brackets, as for sung Italian texts.
15. **„der bellende Hund“** for the viola caption: a German rendering of the English „the barking dog“. The Italian caption is usually cited as „Il cane che grida“, but I could not confirm the wording from a score scan (see §4), so I did not quote it. In II, Hauptgedanken, the quotation follows a colon after „schrieb“ (new syntax rule).

### C. Terminology and phrasing

16. **„string band“ / „the whole band“** = „alle Streicher“ / „das ganze Ensemble“ / „Streicherensemble“ (not „Orchester“, too large for a Baroque string group; not „Band“).
17. **„soloist“** = „Solovioline“ / „Solostimme“ throughout (review rule on neutral nouns).
18. **„period instruments“** = „historische Instrumente“. Alternative: „Originalinstrumente“.
19. **„drone“** = „Bordun“ (glossary headword); „bagpipe“ = „Dudelsack“, „musette“ = „Musette“.
20. **„refrain“ and „ritornello“** kept as two words as in the English („Refrain“ unlinked, „Ritornell“ linked or as the formal term).
21. **„noon chorale“** = „der [[chorale|Choral]] des Mittags“ at the linked first mention (no hyphen compound with a link), then „Mittagschoral“.
22. **„divisi“** as a linked adverb in lower case („spielen [[divisi|divisi]]“), glossary headword „Divisi“.
23. **„double basses“** = „Bässe“ (sample-1 rule); „bass drum“ = „große Trommel“; „drums“ in III Summary = „Pauken“ (sample-1 rule), although the English stop also names the bass drum.
24. **„triangle“** = „der Triangel“ (Duden's first gender).
25. **„busier“ (La Mer II)** = „lebhafter“ (calque list); „larger waves“ = „größere Wellen“ (literal size, not „grander“).
26. **Pierre Lalo's review** (a French speaker) is paraphrased without quotation marks, as in the English: „er könne das Meer weder hören noch sehen noch riechen“.
27. **Movement references in words** („im ersten Satz“, „des dritten Satzes“), as in the sample-1 references; the new digits rule is read as applying to numbered works („die 1. Sinfonie“). Please confirm.
28. **Pronouns repeated** where two feminine nouns meet (Figur/Trompete in La Mer I; Basslinie/Melodie in Vivaldi III, Hörtipps), per the new rule.
29. **yaml comments** in `reference_recording` kept as in the English file, as in sample set 1.

## 4. Sources

- **Italian sonnet (Spring), 1725 edition text:** English Wikipedia, „The Four Seasons (Vivaldi)“, section „Sonnet text“ (wikitext read via `action=raw`): https://en.wikipedia.org/wiki/The_Four_Seasons_(Vivaldi) ; cross-checked against Italian Wikipedia, „Le quattro stagioni“: https://it.wikipedia.org/wiki/Le_quattro_stagioni (same wording; spelling differs only in capitals and apostrophes). The German renderings are mine, made from the Italian.
- **German titles and glosses:** German Wikipedia „Die vier Jahreszeiten“ (*La primavera* – Der Frühling, Op. 8 Nr. 1, RV 269; „Der Wettstreit von Harmonie und Erfindung“; *Danza pastorale*; keys and metres E-Dur 4/4, cis-Moll 3/4, E-Dur 12/8): https://de.wikipedia.org/wiki/Die_vier_Jahreszeiten ; German Wikipedia „La Mer (Debussy)“ (title, movement glosses): https://de.wikipedia.org/wiki/La_Mer_(Debussy) ; „Die große Welle vor Kanagawa“: https://de.wikipedia.org/wiki/Die_gro%C3%9Fe_Welle_vor_Kanagawa
- **Not verified:** the Italian wording of the viola caption („Il cane che grida“) and the marking for it; neither the Wikipedia pages nor a web search gave a citable score source (a Bärenreiter preface, https://www.barenreiter.co.uk/prefaces/9790006204625_Innenansicht.pdf, notes that captions such as „il cane“ appear in only one source). An IMSLP check of the Le Cène 1725 parts would settle it; the German text does not depend on it.
- No German speakers are quoted in either piece or bio.
