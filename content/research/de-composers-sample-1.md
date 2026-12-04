# German composer sheets – sample set 1 (Beethoven, Brahms, Rachmaninow)

Values to insert as `de:` next to the existing `en`/`tr` in `content/composers.yaml`. Keys are paths inside each entry; only keys that are `{en, tr}` today are listed. Translated from the English (Turkish only as a cross-check), per §6.7a.

Conventions fixed by this sample (to reuse for the other composers) are listed after the snippets.

## beethoven

```yaml
- id: beethoven
  names.de: { name: Ludwig van Beethoven, short: Beethoven, short_genitive: Beethovens }
  nationality.de: deutsch
  facts.born.de: "Dezember 1770, Bonn"
  facts.died.de: "26. März 1827, Wien"
  facts.symphonies.de: "Neun"
  facts.best_known_for.de: "Sinfonien, Klaviersonaten, Streichquartette"
  bio.de: |-
    Beethoven wuchs in Bonn in einer Familie von Hofmusikern auf. Sein Vater, ein Sänger, trieb ihn als Wunderkind unerbittlich an, und schon als Jugendlicher spielte Ludwig im Hoforchester und trug zum Unterhalt der Familie bei. 1792 ging er nach Wien, um bei Haydn zu studieren, und machte sich dort bald einen Namen als ungestümer Pianist, berühmt vor allem für sein Improvisieren.

    Mit Ende zwanzig begann er, sein Gehör zu verlieren. 1802 gestand er in einem Brief an seine Brüder, der heute als Heiligenstädter Testament bekannt ist, dass er daran gedacht habe, sich das Leben zu nehmen, und dass ihn nur seine Kunst davon abgehalten habe. Darauf folgte ein Schub kühner, groß angelegter Werke, darunter die *Eroica* und die 5. Sinfonie. In seinen letzten Jahren war er fast völlig taub, und doch komponierte er weiter: Er schrieb die 9. Sinfonie und seine späten Streichquartette.

    Beethoven starb 1827 in Wien, und eine riesige Menschenmenge folgte seinem Trauerzug. Er veränderte, was man von Musik erwartete: Eine Sinfonie konnte nun eine persönliche Aussage sein, ein Kampf, der im Triumph endet, oder eine tiefe Meditation. Alte Formen wie die [[sonata form|Sonatensatzform]] dehnte er, bis sie weit mehr Dramatik fassen konnten als zuvor. Fast jeder Komponist nach ihm, von Brahms bis Mahler, stand in seinem Schatten.
  birthday_note.de: "Belegt ist nur die Taufe am 17. Dezember 1770 in Bonn, darum ist heute Beethovens Tag. Die Plakate zu seinem ersten öffentlichen Konzert 1778 gaben das Alter des jungen Musikers mit sechs Jahren an. Tatsächlich war er sieben."
  birthday_line.de: "An diesem Tag im Jahr 1770 in Bonn getauft."
  portrait.title.de: "Beethoven mit dem Manuskript der Missa solemnis"
  portrait.collection.de: "Beethoven-Haus, Bonn"
  # portrait.artist is a plain string (Joseph Karl Stieler): no de key.
```

## brahms

```yaml
- id: brahms
  names.de: { name: Johannes Brahms, short: Brahms, short_genitive: Brahms’ }
  nationality.de: deutsch
  facts.born.de: "7. Mai 1833, Hamburg"
  facts.died.de: "3. April 1897, Wien"
  facts.symphonies.de: "Vier"
  facts.best_known_for.de: "*Ein deutsches Requiem*, Ungarische Tänze"
  bio.de: |-
    Brahms wurde 1833 in Hamburg geboren, als Sohn eines Kontrabassisten, der sich in den Tanzlokalen und Theatern der Stadt mühsam durchschlug. Schon als Jugendlicher verdiente Johannes am Klavier Geld. 1853 lernte er Robert und Clara Schumann kennen, und Robert, damals einer der angesehensten Komponisten Deutschlands, veröffentlichte einen Artikel, der den Zwanzigjährigen als die Zukunft der Musik feierte.

    Schumanns Lob war Geschenk und Last zugleich. Rund zwanzig Jahre arbeitete Brahms an seiner 1. Sinfonie, stets im Bewusstsein, dass Beethoven ihm über die Schulter sah; uraufgeführt wurde sie schließlich 1876, als er 43 war. Nach Robert Schumanns Tod blieb er Clara bis an ihr Lebensende als Freund und Vertrauter verbunden; wie eng ihre Beziehung genau war, ist bis heute umstritten.

    In den 1860er-Jahren ließ er sich in Wien nieder und wurde zu einer der meistbewunderten Gestalten der europäischen Musik. Er schrieb vier Sinfonien, *Ein deutsches Requiem*, Konzerte und eine Fülle von Kammermusik und Liedern. Brahms liebte alte Formen wie die [[variation|Variation]] und die [[passacaglia|Passacaglia]] und füllte sie mit warmem, herbstlichem Gefühl. Er starb 1897 in Wien, nicht einmal ein Jahr nach Clara.
  birthday_note.de: "Brahms’ berühmtes Wiegenlied war ein Geschenk, 1868 für das neugeborene Kind einer Freundin geschrieben. Heute teilt Brahms seinen Geburtstag mit Tschaikowsky, der sieben Jahre später zur Welt kam."
  birthday_line.de: "An diesem Tag im Jahr 1833 in Hamburg geboren."
  portrait.title.de: "Johannes Brahms"
  # portrait.collection is null; portrait.artist is a plain string (C. Brasch): no de keys.
```

## rachmaninoff

```yaml
- id: rachmaninoff
  names.de: { name: Sergei Rachmaninow, short: Rachmaninow, short_genitive: Rachmaninows }
  nationality.de: russisch
  facts.born.de: "1. April 1873, Gouvernement Nowgorod"
  facts.died.de: "28. März 1943, Beverly Hills"
  facts.symphonies.de: "Drei"
  facts.best_known_for.de: "Klavierkonzerte Nr. 2 und 3, *Rhapsodie über ein Thema von Paganini*"
  bio.de: |-
    Rachmaninow kam 1873 in einer Gutsbesitzerfamilie im Gebiet Nowgorod im Nordwesten Russlands zur Welt. Die Schulden des Vaters kosteten die Familie ihre Güter, und 1882 zog sie in eine kleine Wohnung in Sankt Petersburg. Nach zwei unsteten Jahren am dortigen Konservatorium wurde er mit zwölf nach Moskau zu Nikolai Swerew geschickt, einem strengen Klavierlehrer, der einige wenige Schüler bei sich wohnen ließ. 1892 schloss er das Moskauer Konservatorium mit der Großen Goldmedaille ab. Seine Studentenoper *Aleko* fand Tschaikowskys Lob, und sein Prélude cis-Moll machte ihn bald weit über Russland hinaus bekannt.

    1897 wurde die Uraufführung seiner 1. Sinfonie zum Desaster, und drei Jahre lang schrieb er fast nichts. Eine Behandlung beim Arzt Nikolai Dahl brachte ihn zurück an die Arbeit, und das 2. Klavierkonzert (1901), Dahl gewidmet, wurde sein beliebtestes Werk. Die folgenden Jahre waren ausgefüllt: 1902 heiratete er seine Cousine Natalja Satina, er dirigierte am Bolschoi-Theater, verbrachte drei Winter in Dresden, wo er seine 2. Sinfonie schrieb, und unternahm 1909 eine Amerika-Tournee, für die er sein 3. Klavierkonzert geschrieben hatte.

    Die Russische Revolution beendete dieses Leben. Im Dezember 1917 verließ er mit seiner Familie Russland und kehrte nie zurück. Um sie zu ernähren, wurde er reisender Konzertpianist, einer der größten seiner Zeit, und ließ sich in den Vereinigten Staaten nieder. Er komponierte viel weniger, zum Teil in einer Villa, die er sich am Vierwaldstättersee bauen ließ; dort schrieb er die *Rhapsodie über ein Thema von Paganini* (1934). Sein letztes Werk waren die *Sinfonischen Tänze* (1940). Er starb am 28. März 1943 in Beverly Hills, vier Tage vor seinem siebzigsten Geburtstag.
  birthday_note.de: "Strawinsky soll Rachmaninow „zwei Meter finstere Miene“ genannt haben. Die Musik erzählt etwas Wärmeres: Hören Sie einmal in den langsamen Satz des 2. Klavierkonzerts hinein."
  birthday_line.de: "An diesem Tag im Jahr 1873 im Gouvernement Nowgorod geboren."
  portrait.artist.de: "Bain News Service"
  portrait.title.de: "Sergei Rachmaninow"
  portrait.collection.de: "Library of Congress, Washington, D.C."
```

## Conventions fixed by this sample

- **Nationality** (`nationality.de`): the lower-case adjective, `deutsch`, `russisch`, `österreichisch`, `französisch`. It mirrors `en`/`tr` (a bare adjective), is gender-neutral, stays short in the meta line (`1833 – 1897 · deutsch · Romantik`; Browse row `1833 – 1897 · deutsch · 12 Werke`), and is never sentence-initial there (the years come first), so lower case is correct Duden usage. Rejected: `Deutscher` (a noun: gendered, and reads as "a German man"); `Deutsch` (capitalised it means the language); `deutscher Komponist` (long, repeats what the sheet already says, gendered). Compound values follow the same form: `deutsch-britisch` (Händel), `österreichisch, später amerikanisch` (Schönberg).
- **Genitive** (`names.de.short_genitive`): `-s` without apostrophe (`Beethovens`, `Rachmaninows`, `Mozarts`); apostrophe only when the name ends in s, ß, x or z (`Brahms’`, `Strauss’`); otherwise regular (`Liszts`, `Ravels`). Typographic apostrophe `’`, as elsewhere in the file.
- **Symphonies and concertos in prose**: ordinal digit + generic noun, not italic (mirrors the English, which does not italicise "Fifth Symphony"): `die 5. Sinfonie`, `das 2. Klavierkonzert`, `Klavierkonzerte Nr. 2 und 3` in the facts. Titles the English italicises keep italics with their German title (`*Ein deutsches Requiem*`, `*Rhapsodie über ein Thema von Paganini*`, `*Sinfonische Tänze*`, `*Eroica*`, `*Aleko*`); a title with its own article is not inflected (`schrieb … *Ein deutsches Requiem*`).
- **Counts** in `facts.symphonies`: number word with capital, as the English (`Neun`, `Vier`, `Drei`).
- **birthday_line**: participle sentence without subject, mirroring the English fragment: `An diesem Tag im Jahr 1833 in Hamburg geboren.` / `… getauft.` It follows the notification title (the composer's name), so no `Er` is needed; no "Heute vor … Jahren" (the English does not count years, and the overline already does).
- **Places**: German exonyms (`Wien`, `Sankt Petersburg`, `Gouvernement Nowgorod`, `Vierwaldstättersee`); US places as they are (`Beverly Hills`). Institutions: `Library of Congress` (the usual form in German), not `Kongressbibliothek`.
- **Russian names in German transliteration**: `Nikolai Swerew`, `Nikolai Dahl`, `Natalja Satina`, `Bolschoi-Theater`, `Strawinsky`, `Tschaikowsky`.
- **Glossary**: `[[sonata form|Sonatensatzform]]`, `[[variation|Variation]]`, `[[passacaglia|Passacaglia]]` (EN keys lower case, as in the English bios).
