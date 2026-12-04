# German batch – group g05 (beethoven-piano-sonata-14, dvorak-cello-concerto, ravel-bolero)

Drafts: `content/drafts/de/beethoven-piano-sonata-14.md`, `content/drafts/de/dvorak-cello-concerto.md`, `content/drafts/de/ravel-bolero.md`. `check-de.py`: ✓ for all three.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Double stop | Doppelgriff | Zwei Töne zugleich auf einem Streichinstrument | Der Bogen streicht zwei Saiten zugleich, sodass auf einer Violine oder einem Cello zwei Töne gleichzeitig erklingen. |
| Harmonics | Flageolett | Hohe, gläserne Töne durch leichtes Berühren der Saite | Hohe, gläserne, fast flötenartige Töne auf einem Streichinstrument; sie entstehen, wenn die Saite an bestimmten Stellen nur leicht berührt statt niedergedrückt wird. |
| Minuet | Menuett | Eleganter Tanz des 18. Jahrhunderts im Dreiertakt | Ein eleganter Tanz des 18. Jahrhunderts im Dreiertakt, der in klassischen Sinfonien als dritter Satz dient. |
| Ostinato | Ostinato | Ein kurzes Muster, immer wieder wiederholt | Ein kurzer Rhythmus oder eine kurze Melodie, die beharrlich wiederholt wird, oft unter wechselnder Musik. |
| Sustain pedal | Haltepedal | Rechtes Klavierpedal, lässt die Töne weiterklingen | Das rechte Pedal des Klaviers. Es hebt die Dämpfer von den Saiten, sodass die Töne nach dem Loslassen der Tasten weiterklingen und ineinander übergehen. |
| Syncopation | Synkope | Betonungen neben dem Schlag, gegen den Puls gesetzt | Betonungen abseits der Hauptschläge; der Rhythmus scheint dadurch zu schweben oder sich gegen den Puls zu stemmen. |

## 2. Composers (DE)

```yaml
- id: ravel
  names.de: { name: Maurice Ravel, short: Ravel, short_genitive: Ravels }
  nationality.de: französisch
  facts.born.de: "7. März 1875, Ciboure"
  facts.died.de: "28. Dezember 1937, Paris"
  facts.symphonies.de: "Keine"
  facts.best_known_for.de: "*Boléro*, *Daphnis et Chloé*, Klaviermusik"
  bio.de: |-
    Ravel wurde 1875 in Ciboure geboren, einem baskischen Städtchen im Südwesten Frankreichs, rund 18 Kilometer von der spanischen Grenze entfernt. Seine Mutter war Baskin, sein Vater ein Ingenieur und Erfinder aus der Gegend nahe der Schweizer Grenze. Als Maurice drei Monate alt war, zog die Familie nach Paris; dort wuchs er auf und studierte am Pariser Conservatoire. Das konservative Establishment erwärmte sich nie für ihn: Fünfmal bewarb er sich um den Prix de Rome, und sein Ausscheiden 1905, als er längst ein anerkannter Komponist war, löste einen öffentlichen Skandal aus.

    Er arbeitete langsam und mit großer Sorgfalt, und viele seiner Werke gibt es zweimal, zuerst für Klavier und später für Orchester. Er wurde einer der großen Meister der Orchestrierung: *Daphnis et Chloé* (1912), das er für Djagilews Ballets Russes schrieb, und seine Orchesterfassung von Mussorgskis *Bilder einer Ausstellung* (1922) sind Paradestücke für jedes Orchester. Als 1914 der Krieg kam, bestand er darauf, Dienst zu tun, und 1915 wurde er mit vierzig Jahren Lastwagenfahrer beim Heer; nachts fuhr er unter Beschuss Munition. Seine Klaviersuite *Le Tombeau de Couperin* ehrt Freunde, die im Krieg gefallen waren, jeden mit einem eigenen Satz.

    In den 1920er-Jahren galt er als der bedeutendste lebende Komponist Frankreichs. 1928 reiste er vier Monate lang durch Nordamerika, und im selben Jahr schrieb er den *Boléro*, der ihn berühmter machte als je zuvor, zu seiner eigenen Überraschung. Sinfonien schrieb er keine, wohl aber zwei Klavierkonzerte, zwei Opern, Ballette, Kammermusik und Lieder. Ab Anfang der 1930er-Jahre nahm ihm eine neurologische Erkrankung nach und nach die Fähigkeit zu schreiben. Er starb am 28. Dezember 1937 in Paris nach einer Hirnoperation, im Alter von 62 Jahren.
  birthday_note.de: "Ravel nannte den *Boléro* ein Experiment, ein „Orchestergewebe ohne Musik“: eine Melodie, ein Rhythmus, ein einziges langes Crescendo. Zur Überraschung des Komponisten selbst wurde der *Boléro* Ravels berühmtestes Werk."
  birthday_line.de: "An diesem Tag im Jahr 1875 in Ciboure geboren."
  portrait.artist.de: "Unbekannter Fotograf"
  portrait.title.de: "Maurice Ravel"
  portrait.collection.de: "Bibliothèque nationale de France, Paris"
```

## 3. Decisions

- Moonlight title: `Klaviersonate Nr. 14 cis-Moll „Mondscheinsonate“` (the German nickname, on the pattern of „Eroica“); alternative `„Mondschein“`, the literal mirror of the English.
- Rellstab: the guide now quotes his own words, a lake in „dämmerndem Mondenschimmer“ (*Theodor*, 1824; see §4), instead of a paraphrase of "moonlight on water". The decade stays "in den 1820er-Jahren" as in the English; alternative: paraphrase without quotation marks („mit Mondlicht auf dem Wasser“).
- Sustain pedal = „Haltepedal“, the function word for listeners; alternative „Fortepedal“ (traditional name, but it suggests loudness). Not „Tonhaltepedal“ (that is the sostenuto pedal).
- Harmonics: Begriff „Flageolett“, surface „in [[harmonics|Flageoletttönen]]“; alternative surface „im Flageolett“.
- Syncopation: Begriff „Synkope“, surface plural „Synkopen“. Snare drum = „kleine Trommel“ (not „Snare“), gong kept as „Gong“ as in *La Mer* (Ravel’s score says tam-tam).
- Dvořák’s song: original title „Lasst mich allein“ (op. 82 Nr. 1, set to German words by Ottilie Malybrok-Stieler) instead of the English „Leave Me Alone“, per the song-title rule; alternative: the Czech version „Kéž duch můj sám“.
- Dvořák’s letter quoted in his own German, „wie ein Hauch“ (letter to Simrock, 3 October 1895); the rest of the sentence is paraphrased in indirect speech.
- Czerny anecdote kept in indirect speech as in the English, not Czerny’s reported German wording (not checked against a primary source).
- Liszt’s „eine Blume zwischen zwei Abgründen“ kept in quotation marks: it is the usual German form of a remark handed down in French (Lenz); alternative: paraphrase without quotation marks.
- Performer names in prose in German transliteration („Mstislaw Rostropowitsch“), as for Russian names in the composer sheets; the recording fields keep „Mstislav Rostropovich“. Alternative: the album spelling in prose too, so the card and the text match.
- Generic masculine avoided: "One player, three layers" = „Ein Instrument, drei Schichten“; "many pianists keep it moving" = „in vielen Interpretationen bleibt er in Bewegung“; "pianists change the pedal" = passive („wird das Pedal … gewechselt“).
- "Tune A / Tune B" = „Melodie A / Melodie B“ (mirrors „Thema 1 / Thema 2“).
- Boléro in prose without italics and with the article („der Boléro“), as the English does not italicise it in the body; italic `*Boléro*` in the composer sheet, where the English italicises it.
- Painting titles: Friedrich „Zwei Männer in Betrachtung des Mondes“ (established German title of the composition); Slavíček „Birkenstimmung“ (German title used on Wikimedia Commons; Czech „Břízová nálada“); Sargent „El Jaleo“ unchanged. Collection „Nationalgalerie Prag“ for National Gallery Prague.
- `portrait.artist.de` „Unbekannter Fotograf“ (usual caption form); alternative „Fotograf unbekannt“.
- Ravel bio: Diaghilev = „Djagilew“ (Duden transliteration; music literature also writes „Diaghilew“); "eleven miles" = „rund 18 Kilometer“.
- `composer_display` placed after `form`, as in the published German and Turkish files (the brief says "after `composer`"; the parser does not care).

## 4. Sources

- Rellstab, *Theodor. Eine musikalische Skizze*, Berliner Allgemeine musikalische Zeitung 1824, p. 274 (Nr. 32 per Henle): „Der See ruht in dämmerndem Mondenschimmer; dumpf stößt die Welle an das dunkle Ufer …“. Checked via Alan Crumey, https://crumey.co.uk/beethoven_5_why_moonlight_sonata.html (quotes the German, BAM p. 274); issue number from the Henle preface found in search, https://www.henle.de/media/ca/21/5b/1697725842/1062-1697725842-sync.pdf (not opened in full).
- Dvořák to Simrock, 3 October 1895 (Korrespondenz Bd. 3, S. 422): „Das Finale schließt allmählich dimin[uendo] wie ein Hauch – mit Reminiszenzen an den I. und II. Satz – das Solo klingt aus bis zum pp …“. Quoted in the Breitkopf preface, https://www.breitkopf.com/assets/pdf/2172_VORWORT_PB%205290Vw.pdf, as returned by web search (PDF not opened).
- „Lasst mich allein“, op. 82 Nr. 1, B 157, words by Ottilie Malybrok-Stieler, Simrock 1888: https://www.antonin-dvorak.cz/en/work/four-songs-op82-b157/ ; https://imslp.org/wiki/4_Lieder,_Op.82_(Dvořák,_Antonín) ; https://www.britannica.com/topic/Lasst-mich-allein (search results).
- Ravel’s „Orchestergewebe ohne Musik“ (birthday note) is a German rendering of his French phrase „tissu orchestral sans musique“, not a German-speaker quotation; not rechecked here.
- Slavíček German title: Wikimedia Commons file name „1897_Slavíček_Birkenstimmung_Nationalgalerie_Prag_anagoria.jpg“ (from `content/research/dvorak-cello-concerto.md`).
