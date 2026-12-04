# German batch g27: shared

Pieces: mendelssohn-symphony-4, liszt-les-preludes, liszt-piano-concerto-1.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Saltarello | Saltarello | Springender italienischer Tanz im raschen Dreiertakt | Ein schneller, springender Volkstanz aus Mittelitalien, besonders aus der Gegend um Rom; der Name kommt vom italienischen *saltare*, „springen“. |
| Chromatic scale | Chromatische Tonleiter | Tonleiter in lauter Halbtönen, den kleinsten Schritten | Eine Tonleiter, die durch alle zwölf Töne der Oktave steigt oder fällt, jeder einen Halbton (den kleinsten Schritt auf dem Klavier) vom nächsten entfernt, sodass sie eher zu gleiten als zu schreiten scheint. |

## 2. Composers (DE)

Mendelssohn already has `names.de` (not written here).

```yaml
- id: liszt
  names.de: { name: Franz Liszt, short: Liszt, short_genitive: Liszts }
  nationality.de: ungarisch
  facts.born.de: "22. Oktober 1811, Raiding (Doborján), Königreich Ungarn"
  facts.died.de: "31. Juli 1886, Bayreuth"
  facts.symphonies.de: "Zwei: *Eine Faust-Symphonie* und die *Dante-Symphonie*"
  facts.best_known_for.de: "Klaviersonate h-Moll, *Ungarische Rhapsodien*, sinfonische Dichtungen"
  bio.de: |-
    Liszt wurde 1811 in Raiding (ungarisch Doborján) geboren, einem Dorf im Königreich Ungarn, wo sein Vater als Verwalter im Dienst des Fürsten Esterházy arbeitete. Er war ein Wunderkind. In Wien nahm er Klavierunterricht bei Carl Czerny und Kompositionsunterricht bei Antonio Salieri, und 1823 ließ sich die Familie in Paris nieder. 1832 hörte er den Geiger Niccolò Paganini und nahm sich vor, für das Klavier zu leisten, was Paganini für die Violine geleistet hatte.

    Er wurde der gefeiertste Pianist Europas. Er reiste durch den ganzen Kontinent, gab dem Klavierabend seine heutige Form und löste eine solche Begeisterung aus, dass der Dichter Heinrich Heine das Wort „Lisztomanie“ prägte. Seine Tochter Cosima, aus der Verbindung mit der Gräfin Marie d’Agoult, heiratete später Richard Wagner. 1848 ließ er sich mit der Fürstin Carolyne zu Sayn-Wittgenstein in Weimar nieder, als Hofkapellmeister. Dort dirigierte er neue Musik von Wagner und Berlioz, darunter 1850 die Uraufführung des *Lohengrin*, und schrieb seine eigenen ehrgeizigsten Werke: die sinfonischen Dichtungen, die *Faust-Symphonie* und die Klaviersonate h-Moll.

    In den 1860er-Jahren zog er nach Rom und empfing 1865 die niederen Weihen der katholischen Kirche; fortan war er der „Abbé Liszt“. Ab 1872 teilte er sein Jahr zwischen Rom, Weimar und Budapest auf, wo er half, die Musikakademie zu gründen, die heute seinen Namen trägt. Er unterrichtete Hunderte von Pianistinnen und Pianisten und nahm für seinen Unterricht nie Geld. Seine späten Klavierstücke sind karg und seltsam und weisen auf die Musik des 20. Jahrhunderts voraus. Er starb 1886 in Bayreuth.
  birthday_note.de: "Auf dem Höhepunkt der „Lisztomanie“ rissen sich die Fans um Liszts Handschuhe und Taschentücher, und jemand ließ sogar einen weggeworfenen Zigarrenstummel in ein Medaillon fassen. Das Popkonzert ist älter, als es aussieht."
  birthday_line.de: "An diesem Tag im Jahr 1811 in Raiding geboren."
  portrait.title.de: "Bildnis Franz Liszts"
  portrait.collection.de: "Musée Carnavalet, Paris"
  # portrait.artist is a plain string (Henri Lehmann): no de key.
```

## 3. Decisions

1. **Title „Les Préludes“** with capital P (German concert and publishing usage, Breitkopf; also the movement heading). Alternative: „Les préludes“ as in the English (French sentence case).
2. **Mendelssohn’s letter** (Rom, 22. Februar 1831, to Fanny) quoted in the original wording from the *Reisebriefe*: „das lustigste Stück, das ich gemacht habe, namentlich das letzte“, with „(gemeint ist der Schlusssatz)“ because „das letzte“ alone is unclear. Original spelling kept; the letter’s own „Die italienische Symphonie macht große Fortschritte“ left out (not in the English). Alternative: paraphrase without quotes.
3. **Hanslick’s „Triangle Concerto“** not given as a German quotation („Triangelkonzert“ could not be found in a Hanslick text): paraphrased without quotation marks as „verspottete das Werk als Konzert für Triangel“ (big picture and III stop); hook „eine Triangel, die einen Kritiker empörte“. Alternative: „Triangelkonzert“ in quotes once verified in Hanslick’s 1857 review.
4. **The Liszt/Bülow joke** given in the German form in which the story is told, „Das versteht ihr alle nicht, haha!“ (English Wikipedia, Houston Symphony and Naxos notes all give this German wording; it remains a legend, and the text says so). Alternative: paraphrase without quotes.
5. **Bartók’s remark** (Hungarian original, 1936) translated into German in quotes: „die erste vollkommene Verwirklichung der zyklischen Sonatenform“; not presented as an original.
6. **Lamartine preface** paraphrased in indirect speech without quotes (the English paraphrases too); no French quoted.
7. **„*Les quatre élémens*“** kept with Autran’s old spelling, gloss in quotes („Die vier Elemente“) as in the published Smetana file.
8. **Paintings.** Robert = „Die Ankunft der Schnitter in den Pontinischen Sümpfen“ (alternative: „Erntearbeiter“); Cole = „Die Reise des Lebens: Das Mannesalter“ (alternative: „Die Lebensreise: Mannesalter“); Danhauser = the museum’s German title „Franz Liszt am Flügel phantasierend“ (old spelling as the SMB/Commons title; alternative: „Liszt am Flügel“).
9. **„court music director“** (Weimar) = „Hofkapellmeister“ in the piece and the sheet.
10. **„drums“** in the Les Préludes march = „Pauken“ per the rule (the score also has a snare drum, which the English does not name).
11. **„boat song“** = „Barkarole“.
12. **Kondrashin in prose** = „Kondraschin“ (German transliteration; recording fields unchanged).
13. **„the key is the same, A“** (Mendelssohn IV) = „Der Grundton ist derselbe, A“, since the key changes from A-Dur to a-Moll.
14. **„Reformation“ Symphony** = „Reformations-Sinfonie“.
15. **„Hungary“** in `facts.born` = „Königreich Ungarn“ (Raiding is in today’s Burgenland, Austria; „Ungarn“ alone would read as an error to German readers). Alternative: „Ungarn“ as the English.
16. **Liszt’s symphonies** keep Liszt’s own German spelling: *Eine Faust-Symphonie*, *Dante-Symphonie* (original titles, the „Symphonie“ exception).
17. **„one admirer“** (birthday note) = „jemand“, to avoid a gendered noun.
18. **„fans“** = „die Fans“; „hundreds of pianists“ = „Hunderte von Pianistinnen und Pianisten“ (no neutral noun fits).

## 4. Sources

- Mendelssohn, letter Rom, 22. Februar 1831, to Fanny: *Reisebriefe von Felix Mendelssohn Bartholdy aus den Jahren 1830 bis 1832*, Projekt Gutenberg-DE, https://projekt-gutenberg.org/authors/felix-mendelssohn-bartholdy/books/reisebriefe/chapter/4 (text checked verbatim: „Die italienische Symphonie macht große Fortschritte; es wird das lustigste Stück, das ich gemacht habe, namentlich das letzte; …“).
- Heine, „Lisztomanie“: Heine, *Sämtliche Werke*, vol. 9 (Lutezia, appendix), archive.org text https://archive.org/stream/smtlichewerkei09heinuoft/smtlichewerkei09heinuoft_djvu.txt („so erklärte ich mir die Lisztomanie“).
- „Das versteht ihr alle nicht, haha!“: English Wikipedia „Piano Concerto No. 1 (Liszt)“ (as a story), Houston Symphony and Naxos booklet notes (search summaries); no primary source.
- Hanslick „Triangle Concerto“: English Wikipedia, BSO note; German original wording not found (Henle HN 941 preface checked, no mention).
- No sung texts in these pieces.
