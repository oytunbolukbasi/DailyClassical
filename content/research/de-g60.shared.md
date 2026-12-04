# German batch, group g60: shared file

Pieces: `wagner-siegfried-idyll`, `wagner-tristan-prelude-and-liebestod`, `schumann-cello-concerto`. Drafts in `content/drafts/de/`.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Tristan chord | Tristan-Akkord | Unaufgelöster erster Akkord von *Tristan und Isolde* | Der erste Akkord von Wagners *Tristan und Isolde*. Er bleibt in der Schwebe, statt sich so aufzulösen, wie das Ohr es erwartet, und wurde zum Sinnbild musikalischer Sehnsucht und moderner Harmonik. |

All other keys used (coda, crescendo, cadenza, tutti, development, recapitulation, recitative, double stop; leitmotif in the Wagner sheet) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: wagner
  names.de: { name: Richard Wagner, short: Wagner, short_genitive: Wagners }
  nationality.de: deutsch
  facts.born.de: "22. Mai 1813, Leipzig"
  facts.died.de: "13. Februar 1883, Venedig"
  facts.symphonies.de: "Eine, mit 19 Jahren geschrieben"
  facts.best_known_for.de: "*Der Ring des Nibelungen*, *Tristan und Isolde*, *Parsifal*"
  bio.de: |-
    Wagner wurde 1813 in Leipzig geboren und wuchs in einem Haushalt auf, der das Theater liebte. Als Jugendlicher hörte er Beethovens 7. und 9. Sinfonie, und dieses Erlebnis entschied über seine Zukunft. Anders als fast alle anderen Opernkomponisten schrieb er die Texte seiner Opern selbst. Seine frühen Jahre verbrachte er auf kleinen Theaterposten, in Riga und in Paris, und Schulden plagten ihn. 1842 zog er nach Dresden; dort wurde er Kapellmeister am sächsischen Hof, und dort wurden *Der fliegende Holländer* und *Tannhäuser* uraufgeführt.

    1849 beteiligte er sich in Dresden an einem gescheiterten Aufstand und floh in die Schweiz, während ein Haftbefehl gegen ihn vorlag. Zwölf Jahre lebte er im Exil. Er schrieb Aufsätze über ein „Gesamtkunstwerk“, das Musik, Dichtung und Theater vereinen sollte, und begann *Der Ring des Nibelungen*, einen Zyklus aus vier Opern. Für *Tristan und Isolde* (1857–1859) unterbrach er diese Arbeit. 1864 wendete sich das Blatt: Der junge König Ludwig II. von Bayern bezahlte seine Schulden und holte ihn nach München, wo *Tristan* 1865 uraufgeführt wurde. 1870 heiratete er Cosima, die Tochter Liszts.

    In Bayreuth ließ Wagner sich ein eigenes Theater bauen, das 1876 mit dem ersten vollständigen *Ring* eröffnet wurde; dort folgte 1882 auch seine letzte Oper, *Parsifal*. Er starb 1883 in Venedig. Sein Einsatz des [[leitmotif|Leitmotivs]] und seine unruhige, chromatische Harmonik veränderten die Musik des folgenden Jahrhunderts. Er schrieb auch antisemitische Aufsätze, als ersten „Das Judenthum in der Musik“ (1850), und Hitler machte sich seine Musik später zu eigen; über dieses Erbe wird bis heute gestritten.
  birthday_note.de: "Das *Siegfried-Idyll* war eine Geburtstagsüberraschung: Am Weihnachtsmorgen 1870 spielte ein kleines Orchester auf der Treppe in Tribschen das Werk, um Cosima, Wagners Frau, zu wecken. Ein passendes Stück für einen Geburtstag."
  birthday_line.de: "An diesem Tag im Jahr 1813 in Leipzig geboren."
  portrait.title.de: "Richard Wagner"
  portrait.collection.de: "Musée d’Orsay, Paris"
  # portrait.artist is a plain string (Pierre-Auguste Renoir): no de key.
```

```yaml
- id: schumann
  names.de: { name: Robert Schumann, short: Schumann, short_genitive: Schumanns }
  nationality.de: deutsch
  facts.born.de: "8. Juni 1810, Zwickau"
  facts.died.de: "29. Juli 1856, Endenich bei Bonn"
  facts.symphonies.de: "Vier"
  facts.best_known_for.de: "Klaviermusik, Lieder, Klavierkonzert"
  bio.de: |-
    Schumann wurde 1810 im sächsischen Zwickau als Sohn eines Buchhändlers und Verlegers geboren und wuchs mit einer Liebe zur Literatur auf, die seiner Liebe zur Musik nicht nachstand. In Leipzig und Heidelberg studierte er Jura, gab das Studium aber bald auf, um sich dem Klavier zu widmen und bei Friedrich Wieck, einem berühmten Leipziger Lehrer, Unterricht zu nehmen. Eine Schwäche in den Fingern seiner rechten Hand, deren Ursache bis heute ungeklärt ist, machte seine Hoffnung auf eine Laufbahn als Pianist zunichte, und 1832 hatte er sich dem Komponieren zugewandt.

    1834 gründete er die Musikzeitschrift *Neue Zeitschrift für Musik* mit, und zehn Jahre lang schrieb er einen großen Teil davon selbst, oft unter den Namen zweier erfundener Figuren: des feurigen Florestan und des träumerischen Eusebius. In den 1830er-Jahren schrieb er vor allem Klaviermusik, etwa *Carnaval* und die *Kinderszenen*. Er verliebte sich in Wiecks Tochter Clara, schon damals eine gefeierte Pianistin; ihr Vater bekämpfte die Verbindung vor Gericht, und erst im September 1840 konnten die beiden heiraten. In diesem Jahr schrieb er Lied um Lied, darunter den Zyklus *Dichterliebe*, und 1841 wandte er sich der Sinfonie zu.

    1844 zog die Familie nach Dresden und 1850 nach Düsseldorf, wo er Musikdirektor der Stadt wurde. 1853 besuchte der zwanzigjährige Brahms die Schumanns, und Robert feierte ihn in einem Artikel als Genie. Bald darauf brach Schumann psychisch zusammen. Im Februar 1854 stürzte er sich in den Rhein, wurde gerettet und verbrachte seine letzten zwei Jahre in einer Heilanstalt in Endenich bei Bonn, wo er 1856 mit 46 Jahren starb. Clara überlebte ihn um vierzig Jahre und spielte seine Musik während ihrer ganzen langen Laufbahn.
  birthday_note.de: "Schumann skizzierte die *Frühlingssinfonie* im Januar 1841 in vier Tagen, im ersten Winter nach der Hochzeit mit Clara. Draußen war noch Winter; in der Musik ist der Frühling schon da."
  birthday_line.de: "An diesem Tag im Jahr 1810 in Zwickau geboren."
  portrait.title.de: "Robert Schumann"
  # portrait.collection is null; portrait.artist is a plain string (Josef Kriehuber): no de keys.
```

## 3. Decisions

1. **Siegfried-Idyll, Wagner’s title** quoted as „Tribschener Idyll mit Fidi-Vogelgesang und Orange-Sonnenaufgang, als Symphonischer Geburtstagsgruss“ (de.wikipedia and the Naxos booklet 8.573414 agree; spelling „Symphonischer“, „Geburtstagsgruss“ kept as printed there). IMSLP prints „Fidi-Vogelsang“; the majority reading was used. The dedication line („Seiner Cosima dargebracht von Ihrem Richard“) is not in the English and was not added. The stop „Fidi’s birdsong“ = der „Fidi-Vogelgesang“, the title’s own word. Alternative: paraphrase the title without quotation marks.
2. **Cosima’s diary and Wagner’s dedication poem:** the English quotes neither, so nothing is quoted; „Schlaf, Kindlein, schlaf“ is the folk song’s title as usually printed.
3. **„The original band had 13 players“** = „Die ursprüngliche Besetzung umfasste 13 Instrumente“; „by the original 13“ = „Ensembles in der ursprünglichen Besetzung mit 13 Instrumenten“ (no generic masculine). The 1870 musicians stay „Musiker“ (all men). Alternative: „13 Mitwirkende“.
4. **Siegfried heading/title:** `Siegfried-Idyll` (hyphen, as on the score, IMSLP and de.wikipedia); in prose „das Idyll“. *Der Ring des Nibelungen* is never inflected: „der dritten Oper aus *Der Ring des Nibelungen*“, „begann *Der Ring des Nibelungen*, einen Zyklus aus vier Opern“. Alternative: „des *Ring des Nibelungen*“.
5. **Tristan title:** `Tristan und Isolde: Vorspiel und Liebestod` (German concert usage; Wagner’s „Vorspiel“). Table titles „Vorspiel (1. Aufzug)“, „Liebestod: „Mild und leise“ (3. Aufzug)“, Wagner’s „Aufzug“ for act. Tempo `Sehr mäßig beginnend` with ß (the English „mässig“ is an ASCII spelling of Wagner’s marking). Alternative: „Akt“.
6. **Wagner’s own names** follow the English: he called the Prelude „Liebestod“ and the close „Verklärung“; „Liebestod“ for the close after Liszt’s 1867 piano version. The English is correct here. English glosses („love-death“, „How softly and gently he smiles“, „unconscious, highest bliss“, „slow and languishing“) dropped.
7. **Sung text:** „Mild und leise wie er lächelt“ and „unbewusst – höchste Lust!“ in Wagner’s wording, modern spelling `unbewusst` for `unbewußt` (rule of g03/Brahms: modern spelling, original word forms). The summary’s „as the opera’s last words have it“ = „die letzten Worte der Oper lauten: …“; stop ≈ 6:00 = „Isoldes Schlussworte: …“. Alternative: `unbewußt` as printed.
8. **„the glance“** = „Blickmotiv“ in the stop (the German term in Wagner literature), „Der Blick“ in Hauptgedanken. Alternative: „Blick“ in both.
9. **Tristan, „hushed strings“** = „verhaltene Streicher“ (not „gedämpft“, which is the glossary’s *muted*); „The soprano“ = „Der Sopran“ (voice, not person); „release“ (Threads) = „Erlösung“. Alternative: „Sehnsucht und Lösung“.
10. **Clara’s diary (Schumann):** quoted in her German, „so recht im Cellocharakter geschrieben“, from Litzmann’s edition (entry of 16 November 1850, see §4), in indirect speech („das Werk scheine ihr …“). Alternative: paraphrase without quotation marks if the merge prefers a check against the critical diary edition.
11. **„Konzertstück“:** only the word the English gives, italic, gloss „a concert piece“ dropped; the full autograph title was not added. Schumann’s „cannot write a concerto for the virtuoso“ stays indirect speech as in the English (his letter wording not quoted).
12. **„Rhenish“** = „Rheinische“ Sinfonie in quotation marks, as the English; **„Spring Symphony“** in the birthday note = *Frühlingssinfonie* (Schumann’s own name for it). Alternative: „*Frühlings*-Sinfonie“ parallel to „*Italienische* Sinfonie“.
13. **„the orchestra’s principal cellist“** = „das erste Cello des Orchesters“ (instrument, no masculine). „this most inward of concertos“ = „dieses innigste aller Konzerte“.
14. **Wagner sheet:** „embraced by Hitler“ = „Hitler machte sich seine Musik später zu eigen“ (neither softened to „vereinnahmt“ nor sharpened); „Judaism in Music“ = „Das Judenthum in der Musik“, the original 1850 title (de.wikipedia article title). „with a warrant out for his arrest“ = „während ein Haftbefehl gegen ihn vorlag“. „conductor at the Saxon court“ = „Kapellmeister am sächsischen Hof“. Alternative for Hitler: „Hitler verehrte später seine Musik“.
15. **Schumann sheet:** „his mental health collapsed“ = „brach Schumann psychisch zusammen“; „asylum“ = „Heilanstalt“ (the period term for Endenich, sober). Alternative: „Nervenheilanstalt“.
16. **Paintings:** Zünd = „Abend am Vierwaldstättersee“ (German original title, Commons file); „Private collection“ = „Privatsammlung“; Egusquiza = „Tristan und Isolde (Der Tod)“ (from *Tristán e Isolda (La muerte)*); Gude = „Am Mühlteich“; collection „Nasjonalmuseet, Oslo“ as in published pieces.

## 4. Sources

- **Isolde’s final scene:** Richard Wagner, *Tristan und Isolde*, Dritter Aufzug, Projekt Gutenberg, https://projekt-gutenberg.org/authors/wilhelm-richard-wagner/books/tristan-und-isolde/chapter/4 („Mild und leise / wie er lächelt, …“ and „ertrinken, / versinken –, / unbewußt –, / höchste Lust!“).
- **Siegfried-Idyll title:** https://de.wikipedia.org/wiki/Siegfried-Idyll (raw wikitext: „Tribschener Idyll mit Fidi-Vogelgesang und Orange-Sonnenaufgang, als Symphonischer Geburtstagsgruss. Seiner Cosima dargebracht von Ihrem Richard“); Naxos booklet 8.573414 (Katy Hamilton), https://cdn.naxosmusiclibrary.com/sharedfiles/booklets/NAC/booklet-8.573414.pdf (same wording); IMSLP https://imslp.org/wiki/Siegfried-Idyll,_WWV_103_(Wagner,_Richard) (variant „Fidi-Vogelsang“).
- **Clara Schumann’s diary, 16 November 1850:** Berthold Litzmann, *Clara Schumann. Ein Künstlerleben nach Tagebüchern und Briefen*, Bd. 2, S. 258 (archive.org full text, https://archive.org/stream/claraschumannein02litz/claraschumannein02litz_djvu.txt; Fraktur OCR, read as: „Im vorigen Monat hat er ein Violoncellkonzert komponiert, das mir sehr gefällt und mir besonders so recht im Cellocharakter geschrieben erscheint“). The OCR is poor, but the quoted words are legible.
- **„Das Judenthum in der Musik“:** https://de.wikipedia.org/wiki/Das_Judenthum_in_der_Musik.
- **Zünd title:** https://commons.wikimedia.org/wiki/File:Robert_Z%C3%BCnd_Abend_am_Vierwaldst%C3%A4ttersee_1851.jpg.
- Facts otherwise from the research notes `content/research/wagner-siegfried-idyll.md`, `wagner-tristan-prelude-and-liebestod.md`, `schumann-cello-concerto.md`.

## Source errors

None confirmed. Points to note:
- **Siegfried-Idyll, Main ideas:** „Wagner later gave it to Brünnhilde“ follows en.wikipedia, but Act III of *Siegfried* was composed in 1869, before the Idyll (full score finished 1871). Translated as written („später“). Possible fix: „the melody Brünnhilde sings in the love duet that ends *Siegfried*“.
- **Siegfried-Idyll, Überblick:** „which was also Cosima’s birthday“: en.wikipedia notes that she was born on 24 December but always celebrated on the 25th. Translated as written.
- **Siegfried-Idyll, research note:** it still describes Turner’s *The Red Rigi*, while the file has Zünd (switched at merge). Commons gives the Zünd as oil on paper on card, 27.5 × 42.5 cm, while `paintings.yaml` says „Oil on canvas“.
