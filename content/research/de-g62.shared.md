# German batch, group g62: shared file

Pieces: `schumann-symphony-3`, `schumann-symphony-4`, `barber-adagio-for-strings`. Drafts in `content/drafts/de/`.

## 1. Glossary (DE)

No new rows. Every key used (sonata form, hemiola, development, recapitulation, coda, ländler, pedal note, pizzicato, counterpoint, canon, exposition, scherzo, trio, cyclic form, plainchant) is already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: barber
  names.de: { name: Samuel Barber, short: Barber, short_genitive: Barbers }
  nationality.de: amerikanisch
  facts.born.de: "9. März 1910, West Chester, Pennsylvania"
  facts.died.de: "23. Januar 1981, New York"
  facts.symphonies.de: "Zwei (die Zweite zog er später zurück)"
  facts.best_known_for.de: "*Adagio for Strings*, *Knoxville: Summer of 1915*, die Oper *Vanessa*"
  bio.de: |-
    Barber wurde 1910 in West Chester, Pennsylvania, als Sohn eines Arztes geboren. Die Musik lag in der Familie: Seine Tante Louise Homer war eine der führenden Altistinnen der Metropolitan Opera, und ihr Mann, der Liederkomponist Sidney Homer, begleitete ihn mehr als fünfundzwanzig Jahre lang als Mentor. Sein erstes Stück schrieb er mit sieben, und mit neun hinterließ er seiner Mutter einen Zettel: Er sei nicht zum Sportler bestimmt, sondern zum Komponisten. Mit vierzehn trat er in das neu gegründete Curtis Institute of Music in Philadelphia ein. Dort studierte er Komposition, Klavier und Gesang, und dort lernte er 1928 den italienischen Komponisten Gian Carlo Menotti kennen, der für mehr als vierzig Jahre sein Lebenspartner wurde.

    Der Erfolg kam früh. Eine Zeit lang sang er auch beruflich als Bariton im Rundfunk der NBC. Ein Rompreis führte ihn nach Italien, wo er seine Sinfonie in einem Satz schrieb, und 1938 dirigierte Arturo Toscanini im Radio sein *Adagio for Strings* und machte ihn damit berühmt. Seine Musik blieb lyrisch und weitgehend tonal, während sich ein großer Teil der modernen Musik von der Melodie abwandte. Im Zweiten Weltkrieg diente er im Army Air Corps, und ab 1943 lebten er und Menotti in Capricorn, einem Haus nördlich von New York. Dort schrieb er viel von seiner besten Musik, darunter *Knoxville: Summer of 1915* für Sopran und Orchester.

    Zweimal erhielt er den Pulitzerpreis: für seine Oper *Vanessa* (1958) und für sein Klavierkonzert, das er zur Eröffnung des Lincoln Center in New York geschrieben hatte. Seine Oper *Antony and Cleopatra*, mit der 1966 das neue Haus der Metropolitan Opera eröffnet wurde, stieß auf wenig Gegenliebe, und in seinen letzten Jahren kämpfte er mit Depressionen und mit dem Alkohol und schrieb weniger. Er starb am 23. Januar 1981 mit 70 Jahren in New York an Krebs und wurde in seiner Heimatstadt West Chester beigesetzt.
  birthday_note.de: "Das *Adagio for Strings* entstand als langsamer Satz eines Streichquartetts, das Barber 1936 mit 26 Jahren schrieb. Zwei Jahre später dirigierte Toscanini das Adagio im Radio, und seitdem ist es kaum je verstummt."
  birthday_line.de: "An diesem Tag im Jahr 1910 in West Chester geboren."
  # portrait is null: no de keys.
```

## 3. Decisions

1. **Barber title:** `Adagio for Strings` kept in English (title, heading, movement heading, composer sheet), as German concert programmes and de.wikipedia use it; no established German title. Alternative: „Adagio für Streicher“.
2. **Barber’s English quotes** translated, never presented as originals: „it is a knockout!“ = „Er ist umwerfend!“ (Er = der langsame Satz); 1978: „Immer spielen sie dieses Stück“ / „Ich wünschte, sie würden auch einige meiner anderen Stücke spielen.“ (word order „Immer spielen sie“ avoids a sentence-initial „Sie“ read as formal address). Toscanini’s „semplice e bella“ stays Italian, gloss „einfach und schön“ kept, as the English gives it. Alternative for knockout: „ein Volltreffer“.
3. **Barber, Kennedy:** „played after the funeral“ = „erklang es nach der Trauerfeier“ (no detail added; the research note says a National Symphony Orchestra broadcast). „players“ (Hörtipp 2) = „das Ensemble“ (neutral). „chant-like“ = „wie ein liturgischer Gesang“ (plainchant is linked separately in Rote Fäden as „Gregorianischer Gesang“). „The beat is irregular“ = „Das Metrum ist unregelmäßig“. Alternative: „Der Takt wechselt ständig“.
4. **Schumann 3, deleted heading of IV:** quoted as „Im Charakter der Begleitung einer feierlichen Ceremonie“ (de.wikipedia spelling; the autograph’s „Character“ spelling occurs in some literature). Alternative: „Character“.
5. **Schumann 3, „Sehr mäßig“** with ß (German original, as the English heading); the summary’s gloss „very moderate“ becomes the marking itself in quotation marks („mit „Sehr mäßig“ überschrieben“). „Rhenish“ = „Rheinische“ in quotation marks, title `Sinfonie Nr. 3 Es-Dur „Rheinische“` like `„Eroica“`.
6. **Schumann 3, cardinal ceremony:** „the ceremony that made the Archbishop of Cologne a cardinal on 12 November 1850“ = „der Feier zur Kardinalserhebung des Kölner Erzbischofs am 12. November 1850“ (see Source errors: Geissel was created cardinal in Rome on 30 September 1850; 12 November was the celebration in Cologne). Alternative: „bei der der Erzbischof zum Kardinal erhoben wurde“.
7. **Schumann 3, Threads „the eye … the ear“:** paraphrased without quotation marks (no verified German wording of Schumann’s remark; de.wikipedia quotes a different 1842 sentence). „the Manfred Overture“ = „die Ouvertüre zu *Manfred*“ (avoids a hyphen compound with italics).
8. **Schumann 4, „symphonic fantasy“:** paraphrased without quotation marks („das Werk eine sinfonische Fantasie zu nennen“): the German wording Schumann used could not be verified (de.wikipedia has „Sinfonische Fantasie für großes Orchester“ for the original one-movement plan; „Symphonistische Phantasie“ is cited elsewhere but not checked). The English glosses „rather slow“ / „lively“ in the I summary were dropped per §6.7a (the markings stand in the heading).
9. **Schumann 4, „orchestra’s leader“** = „Konzertmeister des Orchesters“ (Ferdinand David, a man). „made the orchestra fuller“ = „machte den Orchesterklang voller“. „Spring Symphony“ = *Frühlingssinfonie*, as in g60. *Schneller* and *Presto* kept as italic markings.
10. **Paintings:** Hasenpflug = „Idealansicht des Kölner Doms von Südwesten“ (German title used by image agencies and the Deutsche Digitale Bibliothek for *Idealansicht des Kölner Doms*), collection „Kölnisches Stadtmuseum, Köln“, year `1834–1836`; Gude/Tidemand = „Fischfang bei Fackelschein auf dem Krøderen“ (from the English; Norwegian title *Lystring på Krøderen*, which means fishing by torchlight); Inness = „Die Heimat des Reihers“; „Art Institute of Chicago“ unchanged.
11. **Barber sheet:** „contralto“ = „Altistin“ (female); „Rome Prize“ = „Rompreis“; „Army Air Corps“ kept; „Symphony in One Movement“ = „Sinfonie in einem Satz“ (not italic, as the English); *Antony and Cleopatra*, *Knoxville: Summer of 1915* keep their English titles; „poorly received“ = „stieß auf wenig Gegenliebe“ (avoids „Aufnahme“, which would read as „recording“). `short_genitive: Barbers` added (the English has none).

## 4. Sources

- **Schumann 3, tempo markings and deleted heading:** https://de.wikipedia.org/wiki/3._Sinfonie_(Schumann) (movements „Lebhaft“, „Scherzo: Sehr mäßig“, „Nicht schnell“, „Feierlich“, „Lebhaft“; heading „Im Charakter der Begleitung einer feierlichen Ceremonie“, later struck out; nickname from Wasielewski). Same wording of the heading in a search result citing the autograph score.
- **Schumann 4, markings (1851):** https://de.wikipedia.org/wiki/4._Sinfonie_(Schumann) („Ziemlich langsam – Lebhaft“, „Romanze. Ziemlich langsam“, „Scherzo. Lebhaft – Trio“, „Langsam – Lebhaft – Presto“; the English’s colon format kept as in the English headings). *Schneller* taken from the English (not in de.wikipedia’s list).
- **Hasenpflug title:** search results (Heritage Images, Deutsche Digitale Bibliothek item; Meisterdrucke „Ideal View of Cologne Cathedral from the Southwest“).
- **Gude/Tidemand:** https://nasjonalmuseet.no/en/collection/object/NG.M.04309 (*Lystring på Krøderen*, 1851).
- **Barber quotes:** from the English file and its research note `content/research/barber-adagio-for-strings.md` (en.wikipedia); translated, not quoted as originals.
- Facts otherwise from `content/research/schumann-symphony-3.md`, `schumann-symphony-4.md`, `barber-adagio-for-strings.md`.

## Source errors

None confirmed. Point to note:
- **Schumann 3, Überblick:** „the ceremony that made the Archbishop of Cologne a cardinal on 12 November 1850“: Johannes von Geissel was created cardinal at the consistory in Rome on 30 September 1850; 12 November was the celebration in Cologne Cathedral. The German says „Feier zur Kardinalserhebung“, which is correct either way. Possible English fix: „the ceremony in Cologne Cathedral celebrating the archbishop’s elevation to cardinal, on 12 November 1850“.
