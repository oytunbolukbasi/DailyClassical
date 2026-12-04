# German batch, group g63: shared file

Pieces: `barber-violin-concerto`, `prokofiev-piano-concerto-3`, `prokofiev-symphony-1`. Drafts in `content/drafts/de/`.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |

No new rows: every key used (sonata form, development, recapitulation, coda, drone, gavotte, neoclassicism, variation, trill, syncopation, pizzicato, unison, exposition, perpetuum mobile) is already in `content/de/glossary.md`. The Prokofiev sheet uses no glossary link.

## 2. Composers (DE)

```yaml
- id: prokofiev
  names.de: { name: Sergei Prokofjew, short: Prokofjew, short_genitive: Prokofjews }
  nationality.de: russisch
  facts.born.de: "27. April 1891, Sonzowka (heute Ukraine)"
  facts.died.de: "5. März 1953, Moskau"
  facts.symphonies.de: "Sieben"
  facts.best_known_for.de: "*Peter und der Wolf*, *Romeo und Julia*, die *Symphonie classique*"
  bio.de: |-
    Prokofjew wurde 1891 auf einem Landgut in Sonzowka geboren, im heutigen Osten der Ukraine, wo sein Vater die Ländereien verwaltete. Seine Mutter war eine begeisterte Pianistin, und mit fünf Jahren schrieb er sein erstes Klavierstück, mit neun seine erste Oper. Mit dreizehn trat er in das Sankt Petersburger Konservatorium ein, wo er jünger war als die meisten seiner Mitstudierenden und bald als Rebell galt. Seine kantige, perkussive Klaviermusik und seine ersten beiden Klavierkonzerte lösten Skandale aus; 1914 schloss er sein Studium ab, indem er mit seinem eigenen 1. Klavierkonzert den Klavierpreis des Konservatoriums gewann.

    1917, im Jahr der Revolutionen, schrieb er die *Symphonie classique* und sein 1. Violinkonzert. 1918 verließ er Russland mit offizieller Erlaubnis und verbrachte die folgenden Jahre im Ausland: zuerst in den Vereinigten Staaten, wo seine Oper *Die Liebe zu den drei Orangen* 1921 in Chicago auf die Bühne kam, dann in Paris, wo er für Djagilews Ballets Russes arbeitete und als Pianist auf Tournee ging. 1923 heiratete er die spanische Sängerin Lina Codina; das Paar bekam zwei Söhne.

    1936 ließ er sich mit seiner Familie in Moskau nieder. Im selben Jahr schrieb er *Peter und der Wolf*; zu seinen sowjetischen Erfolgen gehörten außerdem das Ballett *Romeo und Julia* und seine Musik zu Eisensteins Film *Alexander Newski* (1938). Während des Krieges arbeitete er an der Oper *Krieg und Frieden*. 1948 verurteilten die sowjetischen Behörden seine Musik als „formalistisch“, und im selben Jahr wurde seine frühere Frau Lina verhaftet und der Spionage angeklagt. Er starb am 5. März 1953 in Moskau, am selben Tag wie Stalin; wegen der Menschenmengen, die um den Diktator trauerten, ließ sich selbst sein Sarg kaum durch die Straßen tragen.
  birthday_note.de: "Prokofjew feierte sein Leben lang am 23. April Geburtstag. Die Geburtsurkunde, die erst nach dem Tod des Komponisten gefunden wurde, nennt den 27. April: vier Tage später, und an diesen Tag halten wir uns."
  birthday_line.de: "An diesem Tag im Jahr 1891 in Sonzowka geboren."
  portrait.artist.de: "Bain News Service"
  portrait.title.de: "Sergei Prokofjew"
  portrait.collection.de: "Library of Congress, Washington, D.C."
```

Barber’s sheet is written by g62 (not here).

## 3. Decisions

1. **Symphony title** `Sinfonie Nr. 1 D-Dur „Symphonie classique“` (group note; Prokofiev’s published title). The English explains the nickname once („The nickname "Classical" is his own“), so the gloss appears there once: „Der Beiname „Symphonie classique“, auf Deutsch „Klassische Sinfonie“, stammt von ihm selbst.“ In the Prokofiev sheet the English *Classical* Symphony = die *Symphonie classique*. Alternative: „Klassische Sinfonie“ as the title.
2. **Symphony hook** contains „: “ and is quoted in the yaml: „Haydn, wie er 1917 hätte schreiben können: eine Sinfonie aus einem Sommer der Revolution.“ (avoids the trailing participle „…, komponiert in …“). Same for the PC3 hook.
3. **Paintings:** Somov „Dame in Blau“ (faithful translation; alternative „Die Dame in Blau“); Gauguin „Bretonische Mädchen beim Tanz, Pont-Aven“ (alternative „Tanzende bretonische Mädchen, Pont-Aven“); Hodler „Genfersee von Chexbres aus“, Hodler’s own German title (alternative „Der Genfersee von Chexbres aus“). None checked against a museum’s German catalogue entry.
4. **Somov pairing note:** „sitter“ = „sein Modell“, „strollers in period dress“ = „Gestalten in der Kleidung einer früheren Zeit“ (avoids the gendered „Spaziergänger“). Alternative: „Spaziergänger in historischen Kostümen“.
5. **Barber, „ward“** = „Mündel“. Alternative: „Schützling“ (softer, but loses the legal sense the English has).
6. **Barber, „unidiomatic and slight“** = „wenig geigengerecht … zu leichtgewichtig“; „slight“ in Threads again „zu leichtgewichtig“, so the two accounts read in parallel. The English hedging is kept: „wird unterschiedlich überliefert“, „Nach Barbers Darstellung“, „Nach eigener Darstellung“. Alternative for „slight“: „unbedeutend“.
7. **Soloist without the generic masculine:** Barber „the soloist“ = „die Solovioline“; PC3 III „an argument between soloist and orchestra“ = „einen Streit zwischen Solopart und Orchester“. Briselli, Baumel and Spalding are named individual men and stay „der Geiger“ / „Student“.
8. **Barber III summary:** the English opens with the gloss "Perpetual motion"; German: „*Moto perpetuo* heißt „ständige Bewegung“: …“ instead of a sentence beginning with a quotation mark. Alternative: „„Ständige Bewegung“: Nach ein paar Takten …“.
9. **„a four-minute dash“** = „eine vierminütige Jagd“ (not „Lauf“, per §6.7a; „Sprint“ is an Anglicism).
10. **PC3 „double notes“** (piano) = „Doppelgriffe“; „hushed woodwinds“ = „verhaltene Holzbläser“ (not „gedämpft“, which would suggest mutes). „for everyone“ in the last Thread = „von Klavier und ganzem Orchester“ (the piano plays the chord too). „Concerto in G“ (Ravel) = „Klavierkonzert G-Dur“, as the published de title.
11. **Sontsovka** = „Sonzowka“ (German transliteration); alternative: the Ukrainian form „Sonzivka“. „St Petersburg Conservatory“ = „Sankt Petersburger Konservatorium“, as in the Rimski-Korsakow sheet; „Petrograd“ kept as in the English. Diaghilev = „Djagilew“ (as published), *Alexander Nevsky* = *Alexander Newski*, *The Love for Three Oranges* = *Die Liebe zu den drei Orangen*, *War and Peace* = *Krieg und Frieden*. Koussevitzky as in published de files.
12. **1948 and 1953 in the sheet:** translated exactly as the English says („verurteilten die sowjetischen Behörden seine Musik als „formalistisch““); no Zhdanov, no decree name added, nothing softened. „formalistisch“ is a translation of the Russian/English term, not a quoted German original.
13. English yaml comments in `reference_recording` / `also_recommended` kept unchanged (they are read from the English file anyway).

## 4. Sources

- No sung texts in these pieces. Quoted phrases are translations of the English file, none presented as a German original: Prokofiev’s remark about writing as Haydn would have done (paraphrased in the English and in German, no quotation marks), his diary note on the finale (no quotation marks), Barber’s and Briselli’s accounts (indirect speech), „formalistisch“ (sheet).
- Facts cross-checked against `content/research/prokofiev-symphony-1.md`, `content/research/prokofiev-piano-concerto-3.md`, `content/research/barber-violin-concerto.md` and the Prokofiev entry in `content/composers.yaml`. Names and German titles of other works checked against published de files (`stravinsky-firebird-suite`, `ravel-piano-concerto-g`, Rimski-Korsakow and Chatschaturjan sheets).
