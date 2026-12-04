# German batch, group g12: shared additions and decisions

Pieces: `tchaikovsky-piano-concerto-1`, `haydn-cello-concerto-1`, `mozart-clarinet-concerto`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Basset clarinet | Bassettklarinette | Nach unten erweiterte Klarinette mit zusätzlichen tiefen Tönen | Eine Klarinette mit längerem Korpus, die vier Halbtöne tiefer reicht als das gewöhnliche Instrument. Mozart schrieb sein Klarinettenkonzert für sie. |

Surface form used: `[[basset clarinet|Bassettklarinette]]` (Mozart, Überblick). All other keys of the group (sonata form, cadenza, exposition, pedal note, development, recapitulation, coda, scherzo, pizzicato, rondo, tutti, ritornello, double stop, double exposition) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: haydn
  names.de: { name: Joseph Haydn, short: Haydn, short_genitive: Haydns }
  nationality.de: österreichisch
  facts.born.de: "31. März 1732, Rohrau"
  facts.died.de: "31. Mai 1809, Wien"
  facts.symphonies.de: "104 nummerierte (insgesamt etwa 106)"
  facts.best_known_for.de: "Sinfonien, Streichquartette, *Die Schöpfung*"
  bio.de: |-
    Haydn wurde 1732 in Rohrau geboren, einem Dorf in Niederösterreich nahe der ungarischen Grenze, als Sohn eines Wagnermeisters. Mit etwa acht Jahren kam er nach Wien, um im Chor des Stephansdoms zu singen. Als er in den Stimmbruch kam, wurde er entlassen, und jahrelang hielt er sich mit Unterrichten und Musizieren mühsam über Wasser, während er sich das Komponieren selbst beibrachte. Eine Zeit lang arbeitete er als Begleiter und Kammerdiener des italienischen Komponisten Nicola Porpora, bei dem er, wie er selbst sagte, die wahren Grundlagen der Komposition lernte.

    1761 trat er in den Dienst der Fürsten Esterházy, und ab 1766 leitete er fast dreißig Jahre lang ihre Musik, einen großen Teil der Zeit im abgelegenen Schloss Eszterháza in Ungarn. Ihm standen ein Orchester, Sängerinnen und Sänger und ein Opernhaus zur Verfügung, und er konnte nach Belieben experimentieren. Später sagte er, er sei „von der Welt abgesondert“ gewesen, „und so musste ich original werden“. Dort schrieb er die meisten seiner Sinfonien und Streichquartette und machte beide Gattungen zu zentralen Formen der Klassik. Mit Mozart verband ihn eine enge Freundschaft, und 1792 kam der junge Beethoven nach Wien, um bei ihm zu studieren.

    Nach dem Tod des Fürsten Nikolaus 1790 reiste Haydn mit dem Konzertunternehmer Johann Peter Salomon nach London, 1791–1792 und noch einmal 1794–1795. Seine zwölf Londoner Sinfonien wurden ein Triumph, und die Universität Oxford verlieh ihm die Ehrendoktorwürde. Zurück in Wien schrieb er die Oratorien *Die Schöpfung* und *Die Jahreszeiten* sowie die Kaiserhymne, deren Melodie heute die der deutschen Nationalhymne ist. Er starb im Mai 1809 in Wien, während die Stadt von Napoleons Armee besetzt war. Oft wird er der Vater der Sinfonie und des Streichquartetts genannt: Erfunden hat er beide nicht, aber er zeigte, was in ihnen steckt.
  birthday_note.de: "In der *Abschiedssinfonie* hören die Musiker einer nach dem anderen auf zu spielen und gehen hinaus, bis nur noch zwei Violinen übrig sind: Haydns Wink an den Fürsten, dass die Musiker nach Hause wollten. Der Überlieferung nach brach der Hof am nächsten Tag auf."
  birthday_line.de: "An diesem Tag im Jahr 1732 in Rohrau geboren."
  portrait.title.de: "Bildnis Joseph Haydns"
  portrait.collection.de: "Royal College of Music, London"
  # portrait.artist is a plain string (Thomas Hardy): no de key.
```

## 3. Decisions

1. **Savrasov painting title** = „Die Saatkrähen kehren zurück“ (the German Wikipedia caption for the work). Alternatives: „Die Saatkrähen sind zurückgekehrt“ (closer to the English) or „Saatkrähen sind da“ (used in a Heidelberg dissertation); no single established German title found.
2. **Kamianka** (Tchaikovsky, Überblick) = „Kamjanka“, the German transliteration of the Ukrainian name the English uses. Alternative: „Kamenka“ (Russian form, common in older German Tschaikowsky literature).
3. **Rubinstein’s verdict:** the English gives no quotation, so neither does the German: „verriss es und verlangte Änderungen“; Tchaikovsky’s refusal „auch nur eine einzige Note zu ändern“ is paraphrased without quotation marks. „Note“ (not „Ton“) on purpose: it is about the written score.
4. **Hook Tchaikovsky** „tore apart“ = „verriss“; „sein erster Zuhörer“ keeps the masculine because the listener was one man (Rubinstein). Alternative: „sein erstes Publikum“ (would blur that it was one person).
5. **French song gloss:** the French title stays original with a typographic apostrophe („Il faut s’amuser, danser et rire“); the gloss „Man muss sich vergnügen, tanzen und lachen“ translates the French (the rule on dropping English glosses applies to German words only).
6. **Hooks rephrased as full sentences** (Haydn, Mozart) to avoid participle fragments: „Haydn schrieb es für einen Freund in seinem Orchester; dann war es zwei Jahrhunderte verschollen, bis es 1961 in Prag auftauchte.“ / „Mozarts letztes Konzert: Er schrieb es wenige Wochen vor seinem Tod …“ (quoted in yaml because of „: “). Alternative: the English fragment style („Für einen Freund geschrieben, … verschollen, 1961 … wiederentdeckt“).
7. **Generic masculine avoided:** „staple of the cello repertoire“ = „Kernrepertoire für Cello“; „part of every cellist’s repertoire“ = „aus dem Cellorepertoire nicht mehr wegzudenken“; „A single cellist is playing chords“ = „Ein einzelnes Cello spielt Akkorde“; „played by the same cellist“ = „vom selben Cello gespielt“. Kept masculine where the people were men: „Straßenmusikanten“ (blind street singers in 1870s Ukraine), „die Musiker“ of the Esterházy orchestra (Abschiedssinfonie).
8. **„the high G“** (Haydn III) = „hohes G“ (capital, prose usage), not the octave-specific „g²“.
9. **„breathless race“** (Haydn, Kurz gesagt) = „eine atemlose Jagd“ (avoids „Lauf“, per the calque list); „a dash to the finish“ (Tchaikovsky III) = „bevor die Musik dem Ende entgegenstürmt“; „ends in a blaze“ = „der in einem Feuerwerk endet“.
10. **„soft drum roll“** (Tchaikovsky I) = „leiser Paukenwirbel“ (drums = Pauken rule).
11. **„six-beat rhythm“** (Mozart III) = „in einem hüpfenden Rhythmus zu sechs Schlägen“, mirroring the English rather than naming the 6/8 metre. Alternative: „im hüpfenden 6/8-Takt“.
12. **„the first modern performance“** (Haydn) = „Zum ersten Mal in neuerer Zeit spielte es …“. „Czechoslovak Radio Symphony Orchestra“ = „Sinfonieorchester des Tschechoslowakischen Rundfunks“.
13. **Haydn’s catalogue** = „das Verzeichnis, das er selbst über seine Werke führte“ / „Haydns Verzeichnis“, not the scholarly name „Entwurf-Katalog“ (the English does not name it).
14. **Performers in prose** in German transliteration (as in `dvorak-cello-concerto`): „Rostropowitsch“, „Kirill Kondraschin“, „Rachmaninows 3. Klavierkonzert“; yaml recording fields unchanged.
15. **Haydn bio quotation** „forced to become original“ is quoted in Haydn’s own words as reported by Griesinger (§4): „von der Welt abgesondert“ … „und so musste ich original werden“, in modern spelling (Griesinger: „mußte“), following the Bible-quotation rule of modern spelling with original word forms. The Porpora remark is not quoted in the English, so it stays a paraphrase („die wahren Grundlagen der Komposition“; Haydn’s 1776 sketch has „die ächten Fundamente der Setzkunst“).
16. **„the hymn for the emperor“** = „die Kaiserhymne“ (established German name of *Gott erhalte Franz den Kaiser*); the title itself is not added, as the English does not give it.
17. **„son of a wheelwright“** = „Sohn eines Wagnermeisters“ (the term used in Haydn biographies). Alternative: „Stellmacher“.
18. **Basset clarinet** = „Bassettklarinette“ (as instructed); basset horn = „Bassetthorn“ in prose (not a glossary link in these pieces).
19. **Paintings:** Zoffany „Die Familie Gore mit George, dem dritten Earl Cowper“ and Wright of Derby „Italienische Landschaft mit Bergen und einem Fluss“ are faithful translations (no German titles exist); collections kept in their English form (US museums), `um 1775` / `um 1790`.
20. **yaml comments** kept as in the English file (inside the copied recording blocks).

## 4. Sources

- No sung texts in this group. No Mozart letter and no Rubinstein/Tchaikovsky letter is quoted in the English, so none is quoted in the German.
- Haydn, „und so mußte ich original werden“: Georg August Griesinger, *Biographische Notizen über Joseph Haydn* (Leipzig 1810), full sentence „… ich war von der Welt abgesondert, Niemand in meiner Nähe konnte mich an mir selbst irre machen und quälen, und so mußte ich original werden.“; checked in the text as reproduced in Ludwig Nohl, *Joseph Haydn*, Projekt Gutenberg, https://projekt-gutenberg.org/authors/ludwig-nohl/books/haydn/chapter/3
- Haydn and Porpora („die ächten Fundamente der Setzkunst“): Haydn’s autobiographical sketch of 1776 (from memory of the standard wording; not quoted in the draft, only paraphrased).
- Savrasov title: German Wikipedia, article „Alexei Kondratjewitsch Sawrassow“, gallery caption „Die Saatkrähen kehren zurück. 1871“ (raw wikitext checked).
