# German batch, group g31: shared file

Pieces: `chopin-piano-sonata-3`, `faure-requiem`, `handel-dixit-dominus`. Drafts in `content/drafts/de/`.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Aria | Arie | Sologesang in Oper, Oratorium oder Kantate | Ein Gesang für eine Stimme mit Orchester in einer Oper, einem Oratorium oder einer Kantate, bei dem die Handlung innehält und eine Figur ausführlich ein Gefühl ausdrückt. |
| Cantus firmus | Cantus firmus | Vorhandene Melodie in langen Tönen unter neuer Musik | Lateinisch für „feststehender Gesang“: eine bereits vorhandene Melodie, oft ein gregorianischer Gesang, in langen, gleichmäßigen Tönen gesungen oder gespielt, während die anderen Stimmen neuen Kontrapunkt um sie weben. |

All other keys used (sonata form, nocturne, exposition, development, counterpoint, recapitulation, coda, scherzo, trio, requiem, Dies irae, canon, unison, ostinato, continuo, plainchant, ritornello, tutti, courante, fugue) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: faure
  names.de: { name: Gabriel Fauré, short: Fauré, short_genitive: Faurés }
  nationality.de: französisch
  facts.born.de: "12. Mai 1845, Pamiers"
  facts.died.de: "4. November 1924, Paris"
  facts.symphonies.de: "Keine veröffentlicht"
  facts.best_known_for.de: "*Requiem*, *Pavane*, Lieder"
  bio.de: |-
    Fauré wurde 1845 in Pamiers am Fuß der Pyrenäen geboren, als jüngstes von sechs Kindern eines Lehrers. Als Einziger von ihnen war er musikalisch begabt, und er entdeckte seine Gabe am Harmonium der Kapelle im Lehrerseminar seines Vaters. Mit neun Jahren wurde er nach Paris geschickt, an die École Niedermeyer, ein Internat, das Kirchenorganisten und Chorleiter ausbildete. Dort war ab 1861 Camille Saint-Saëns sein Klavierlehrer; Saint-Saëns machte seine Schüler mit der Musik von Schumann, Liszt und Wagner bekannt und wurde Faurés Freund fürs Leben. Fauré verließ die Schule 1865 mit einem Preis für seinen *Cantique de Jean Racine*.

    Jahrzehntelang verdiente er seinen Lebensunterhalt an der Orgel und mit Unterricht. Seine erste Stelle, in Rennes, endete, als er eines Sonntags noch im Frack von einem Ball zur Messe kam. Nach seinem Dienst im Deutsch-Französischen Krieg gehörte er 1871 zu den Gründern der Société nationale de musique, und 1877 wurde er Chorleiter an der Madeleine in Paris, wo er später erster Organist wurde. Sein Verleger kaufte ihm die Lieder für kleine Pauschalbeträge ab, und das Komponieren musste auf die Sommerferien warten. Dennoch entstanden in diesen Jahren die Lieder, die ihn zum Meister der französischen Mélodie machten, darunter *Après un rêve* und *Clair de lune*, außerdem die *Pavane* und das [[requiem|Requiem]]. 1896 wurde er Professor für Komposition am Pariser Conservatoire; zu seinen Schülern gehörten Ravel und Nadia Boulanger.

    1905 wurde er Direktor des Conservatoire und modernisierte es so entschlossen, dass die alte Garde ihn „Robespierre“ nannte. Etwa von dieser Zeit an verlor er allmählich das Gehör, und hohe und tiefe Töne erreichten ihn schmerzhaft verstimmt. Dennoch schrieb er noch einige seiner schönsten Werke, die Oper *Pénélope* (1913), späte Lieder, Klavierstücke und Kammermusik, vieles davon in Hotels an den Schweizer Seen. 1920 trat er in den Ruhestand, 1922 wurde er mit einer nationalen Ehrung gefeiert, und im September 1924 vollendete er sein einziges Streichquartett. Er starb am 4. November 1924 in Paris, mit 79 Jahren, und erhielt ein Staatsbegräbnis in der Madeleine. Aaron Copland nannte ihn „den Brahms Frankreichs“.
  birthday_note.de: "Als kleiner Junge in Südfrankreich schlich sich Fauré davon, wann immer er konnte, um in einer Schulkapelle Harmonium zu spielen. Eine alte blinde Frau, die zum Zuhören kam, sagte seinem Vater, der Junge habe eine Begabung."
  birthday_line.de: "An diesem Tag im Jahr 1845 in Pamiers geboren."
  portrait.title.de: "Bildnis Gabriel Faurés"
  portrait.collection.de: "Musée de la Musique, Philharmonie de Paris"
  # portrait.artist is a plain string (John Singer Sargent): no de key.
```

```yaml
- id: handel
  names.de: { name: Georg Friedrich Händel, short: Händel, short_genitive: Händels }
  nationality.de: deutsch-britisch
  facts.born.de: "23. Februar 1685 (julianischer Kalender), Halle (Saale)"
  facts.died.de: "14. April 1759, London"
  facts.symphonies.de: "Keine (die Gattung entstand erst nach ihm)"
  facts.best_known_for.de: "*Der Messias*, *Wassermusik*, *Feuerwerksmusik*"
  bio.de: |-
    Händel wurde 1685 in Halle an der Saale geboren, im selben Jahr wie Bach. Sein Vater, ein Barbier und Wundarzt im Dienst des Hofes, wollte ihn Jura studieren lassen, und 1702 schrieb sich Händel an der Universität Halle ein, doch die Musik setzte sich durch. Er ging nach Hamburg, spielte im Orchester der dortigen Oper und erlebte dort 1705 die ersten Aufführungen seiner eigenen Opern. Danach verbrachte er mehrere Jahre in Italien, schrieb Opern und Kirchenmusik und wurde 1710 Kapellmeister des Kurfürsten von Hannover.

    Nach wenigen Monaten war er in London, wo seine italienische Oper *Rinaldo* 1711 großen Erfolg hatte, und 1712 ließ er sich endgültig dort nieder. Als der Kurfürst 1714 als Georg I. König von Großbritannien wurde, war Händel in London bereits zu Hause. Seine *Wassermusik* erklang 1717 für den König auf der Themse. Jahrelang schrieb und produzierte er italienische Opern für den Londoner Adel, und 1727 wurde er britischer Untertan; im selben Jahr schrieb er *Zadok the Priest* für die Krönung Georgs II., ein Anthem, das seither bei jeder britischen Krönung erklungen ist.

    Als die italienische Oper Ende der 1730er-Jahre ihr Publikum verlor, wandte er sich dem Oratorium zu, dramatischen Werken in englischer Sprache für Solostimmen und Chor. *Der Messias*, 1742 in Dublin uraufgeführt, wurde das berühmteste, und jahrelang führte Händel das Werk zugunsten des Foundling Hospital auf, eines Londoner Heims für ausgesetzte Kinder. Ab 1752 war er blind. Er starb im April 1759 in seinem Haus in der Brook Street, reich und hoch angesehen, und wurde mit einem Staatsbegräbnis in der Westminster Abbey geehrt.
  birthday_note.de: "Zur öffentlichen Probe der *Feuerwerksmusik* kamen 1749 angeblich zwölftausend Menschen, und auf der London Bridge staute sich der Verkehr stundenlang. Am Abend des Feuerwerks selbst fing ein Pavillon Feuer."
  birthday_line.de: "An diesem Tag im Jahr 1685 (nach julianischem Kalender) in Halle an der Saale geboren."
  portrait.title.de: "Georg Friedrich Händel"
  portrait.collection.de: "National Portrait Gallery, London"
  # portrait.artist is a plain string (Thomas Hudson): no de key.
```

## 3. Decisions

1. **Fauré movement headings** keep Fauré's French titles (`Introït et Kyrie`, `Offertoire`), as in the score and the English. Alternative: German liturgical names (`Introitus und Kyrie`, `Offertorium`) as in `salieri-requiem`, whose English used Latin-based names.
2. **Fauré's remarks** (French originals not checked) are translated faithfully and not presented as originals: „diese Neuheiten“, „zum Vergnügen, wenn ich so sagen darf“, „Wiegenlied des Todes“ (paraphrase, no quotes), „als glückliche Erlösung“, „engelhaft“. Alternative for *délivrance*: „Befreiung“.
3. **Requiem glosses** follow `salieri-requiem` where the texts overlap („Dir gebührt ein Loblied, Gott, in Zion“, „Lamm Gottes, du nimmst hinweg die Sünden der Welt“, „Befreie mich, Herr, vom ewigen Tod“). *aeternam* = „ewig“, *sempiternam* (English "everlasting") = „immerwährend“, keeping the English distinction. Alternative: „ewig“ for both.
4. **„aus dem tiefen See“** for "from the deep lake" (*de profundo lacu*), literal as the English. Alternative: „aus der tiefen Grube“.
5. **"two texts sung at the graveside"** → „bei der Bestattung gesungen“: the Libera me belongs to the absolution at the coffin and the In paradisum to the procession out of church (as the English itself says in VII). Alternative: „am Grab“.
6. **Psalm 110 glosses:** Luther 1984 (= the traditional 1912 wording) by default, with „Herr“ in normal spelling instead of Luther's HERR. Verse 2 from Luther 2017 („das Zepter deiner Macht ausstrecken aus Zion … Herrsche inmitten deiner Feinde“) because it matches the Latin *virgam virtutis … in medio*, which the English glosses. Verses 3 and 6 read differently in the Vulgate than in Luther, so those glosses translate the Latin/English („Am Tage deiner Macht“, „aus dem Schoß vor dem Morgenstern habe ich dich gezeugt“, „die Stätten mit Toten / mit Trümmern füllen“, „im Land vieler“), keeping Luther's „richten unter den Heiden“ and „zerschmettern“. Alternative: Luther 1912 throughout („Zepter deines Reiches“, „Nach deinem Sieg …“), which would not match the sung Latin. Luther numbering = Psalm 110, as the English; the Vulgate number 109 is kept as in the English.
7. **Gloria Patri** in the Lutheran wording (EG 177: „wie es war im Anfang, jetzt und immerdar und von Ewigkeit zu Ewigkeit“), because the movement turns on „wie es war im Anfang“. Alternative: the Catholic form („wie im Anfang, so auch jetzt und alle Zeit und in Ewigkeit“).
8. **"chant" in the Dixit Dominus** = „Kirchengesang“ / „Psalmton“ (I, IX, threads; hook „Psalmgesang“), the men's intonation in VIII = „Gesang“. Alternative: „Choral“, avoided because in German it suggests a Lutheran hymn.
9. **Händel:** prose „Halle an der Saale“, `facts.born` „Halle (Saale)“; "the young Saxon" kept as „der junge Sachse“ (Händel's Italian nickname, *il caro Sassone*). *Messiah* = *Der Messias*, *Music for the Royal Fireworks* = *Feuerwerksmusik*, *Water Music* = *Wassermusik*; *Zadok the Priest* stays English. Alternative: *Messiah* (also current in German programmes).
10. **"one to a part"** = „eine Stimme / ein Instrument pro Part“; "the bass David van Asch" = „dem Sänger David van Asch (Bass)“, since „Bassist“ reads as a double-bass player.
11. **"in counterpoint"** (Chopin I, development) = „ganz im [[counterpoint|Kontrapunkt]] gearbeitet“; "Rules bent" = „Gebeugte Regeln“. Alternative: „kontrapunktisch“ (would lose the link form).
12. **Painting titles:** „Der Tod und die Mädchen“ (Puvis, *La Mort et les jeunes filles*), „George Sands Garten in Nohant“, „Ansicht der Piazza del Popolo in Rom“; museum names kept, city in German (Neapel).
13. **Requiem voices:** "boy treble" = „Knabensopran“; "boys sang the high parts" = „übernahmen Knaben die hohen Stimmen“.

## 4. Sources

- Psalm 110, Lutherbibel 1984: https://www.blueletterbible.org/lut/psa/110 (verses 1–7 checked; wording identical to the 1912 text for the verses used).
- Psalm 110, Lutherbibel 2017: https://www.bibleserver.com/LUT/Psalm110 (verse 2 „Zepter deiner Macht ausstrecken aus Zion … inmitten deiner Feinde“).
- Lutheran Gloria Patri, Evangelisches Gesangbuch Nr. 177: https://hymnary.org/text/ehr_sei_dem_vater_und_dem_sohn (wording „wie es war im Anfang, jetzt und immerdar und von Ewigkeit zu Ewigkeit“).
- Latin texts of the Requiem and the Dixit Dominus: as in the English files (not changed); German Requiem glosses aligned with the published `content/de/pieces/salieri-requiem.md`.
- Fauré's French remarks were not checked against the French originals; translated from the English and not presented as original wording.
