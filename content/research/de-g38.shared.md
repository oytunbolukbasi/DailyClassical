# German batch, group g38: shared file

Pieces: `sibelius-violin-concerto`, `rodrigo-concierto-de-aranjuez`, `pachelbel-canon`. Drafts in `content/drafts/de/`.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Rasgueado | Rasgueado | Akkorde, mit den Fingern über die Saiten geschlagen | Eine spanische Gitarrentechnik, bei der die Finger der rechten Hand in raschen, rollenden Schlägen über die Saiten fahren; sie ergibt die hellen, rhythmischen Akkorde des Flamenco. |

Every other key used (cadenza, development, recapitulation, coda, double stop, trill, arpeggio, harmonics, hemiola, continuo, ground bass, canon, variation, syncopation, fugue, gigue) is already in `content/de/glossary.md`.

## 2. Composers (DE)

Sibelius is written by g36.

```yaml
- id: rodrigo
  names.de: { name: Joaquín Rodrigo, short: Rodrigo, short_genitive: Rodrigos }
  nationality.de: spanisch
  facts.born.de: "22. November 1901, Sagunto, Valencia"
  facts.died.de: "6. Juli 1999, Madrid"
  facts.symphonies.de: "Keine"
  facts.best_known_for.de: "*Concierto de Aranjuez*, *Fantasía para un gentilhombre*"
  bio.de: |-
    Rodrigo wurde 1901 in Sagunto bei Valencia geboren. Mit drei Jahren erkrankte er an Diphtherie und verlor fast vollständig das Augenlicht. Mit acht begann er Musik zu lernen, zuerst Klavier und Violine, dann Harmonielehre und Komposition in Valencia; sein Leben lang schrieb er seine Musik in Brailleschrift, und für den Druck wurde sie in Notenschrift übertragen. 1927 ging er nach Paris, um an der École Normale de Musique bei Paul Dukas Komposition zu studieren. Dort lernte er die in Istanbul geborene Pianistin Victoria Kamhi kennen, und 1933 heirateten die beiden. Victoria gab ihre eigene Laufbahn auf, um für den Rest ihres Lebens an seiner Seite zu arbeiten.

    Während des Spanischen Bürgerkriegs lebte das Paar im Ausland, in Frankreich und in Deutschland. Anfang 1939 schrieb Rodrigo in Paris das *Concierto de Aranjuez* für den Gitarristen Regino Sainz de la Maza, obwohl er Pianist war und selbst nie Gitarre spielte. Noch im selben Jahr kehrte er nach Spanien zurück, und die Uraufführung des Konzerts im November 1940 in Barcelona machte ihn fast über Nacht berühmt. Ab 1947 lehrte er Musikgeschichte an der Universität Madrid, auf einem Lehrstuhl, der den Namen Manuel de Fallas trug; bei ihm studierte unter anderen die türkische Komponistin und Pianistin Yüksel Koptagel.

    Der Erfolg des Konzerts brachte Aufträge berühmter Solisten: die *Fantasía para un gentilhombre* (1954) für Andrés Segovia sowie Konzerte für den Harfenisten Nicanor Zabaleta, den Flötisten James Galway, den Cellisten Julian Lloyd Webber und die Gitarristenfamilie Romero. Seine Musik, melodiös und voller Tänze und Farben des alten Spanien, blieb der Tradition nahe, und der Ruhm des *Concierto de Aranjuez* überstrahlte fast alles andere, was er schrieb. 1991 verlieh ihm König Juan Carlos I. den Adelstitel Marqués de los Jardines de Aranjuez, „Marquis der Gärten von Aranjuez“. Victoria starb 1997; Rodrigo starb am 6. Juli 1999 mit 97 Jahren in seinem Haus in Madrid, und beide sind gemeinsam in Aranjuez begraben.
  birthday_note.de: "Rodrigo wurde am Cäcilientag geboren, dem Fest der Schutzpatronin der Musik. Ein passender Anfang für einen Komponisten, der nie Gitarre spielte und doch das *Concierto de Aranjuez* schrieb."
  birthday_line.de: "An diesem Tag im Jahr 1901 in Sagunto geboren."
  # portrait is null: no de keys.
```

```yaml
- id: pachelbel
  names.de: { name: Johann Pachelbel, short: Pachelbel, short_genitive: Pachelbels }
  nationality.de: deutsch
  facts.born.de: "Getauft am 1. September 1653 (julianischer Kalender), Nürnberg"
  facts.died.de: "Anfang März 1706, Nürnberg (beigesetzt am 9. März)"
  facts.symphonies.de: "Keine (die Gattung entstand erst nach ihm)"
  facts.best_known_for.de: "*Kanon D-Dur*, Orgelchoräle und Fugen, *Hexachordum Apollinis*"
  bio.de: |-
    Pachelbel wurde 1653 in Nürnberg als Sohn eines Weinhändlers geboren. Nach kurzen Studien an der Universität Altdorf und an einem Gymnasium in Regensburg arbeitete er spätestens 1673 als stellvertretender Organist am Wiener Stephansdom. Fünf Jahre blieb er dort, und obwohl er Lutheraner war, prägte die italienische und süddeutsche Musik des katholischen Südens seinen Stil auf Dauer.

    1677 wurde er Hoforganist in Eisenach, wo er der Familie Bach nahekam, und 1678 ging er als Organist der Predigerkirche nach Erfurt. In den zwölf Jahren dort wurde er einer der führenden Orgelkomponisten Deutschlands. Er unterrichtete Johann Christoph Bach, den ältesten Bruder Johann Sebastians, und war Pate einer der Bach-Töchter. Seine erste Frau und ihr gemeinsamer Sohn starben 1683 an der Pest. Nach kurzen Anstellungen in Stuttgart und Gotha holte ihn Nürnberg 1695 als Organist an St. Sebald in die Heimat zurück, ohne das übliche Probespiel.

    Er starb im März 1706 in Nürnberg, im Alter von 52 Jahren. Zu Lebzeiten war er vor allem für seine Orgelmusik berühmt, mehr als zweihundert Stücke, viele davon Choralvorspiele und Fugen, und für *Hexachordum Apollinis* (1699), eine Sammlung von Variationen für Tasteninstrumente, die er Buxtehude widmete. Außerdem schrieb er rund hundert Vokalwerke; von seiner Kammermusik ist nur wenig erhalten. Heute kennt man ihn vor allem durch seinen [[canon|Kanon]] D-Dur, ein Stück, das erst im 20. Jahrhundert wiederentdeckt wurde.
  # birthday is null (no birthday_note / birthday_line); portrait is null: no de keys.
```

## 3. Decisions

1. **Pachelbel catalogue `P 37`** (no full stop, as the group note gives it; German literature writes both `P 37` and `P. 37`). Alternative: `P. 37` as in the English.
2. **Pachelbel movement headings and table:** `### I. Kanon` (translated, as a descriptive title) and `### II. Gigue`; table header `Titel`. Alternative: keep `Canon`.
3. **„Frère Jacques“ → „Bruder Jakob“**: the German version of the same round, as in the glossary’s *Canon* definition and the Mahler 1 guide. Alternative: the French title.
4. **Handel’s *Arrival of the Queen of Sheba*** → *Die Ankunft der Königin von Saba* (established German title). Alternative: the English title as on the album.
5. **Tovey’s phrase** (English original) given in German translation: „eine Polonaise für Eisbären“, without the English wording. Alternative: quote the English with a gloss (the rules drop English glosses, so no).
6. **Rodrigo’s remarks** („den Duft der Magnolien …“, „unerbittlichem Tempo“, „erinnert er an einen höfischen Tanz“) translated from the English wording into German, in quotation marks as translated speech; the Spanish original is not quoted (not checked in a source). Alternative: paraphrase without quotation marks.
7. **Rodrigo, theme 2 “slips up a step, from D major into E-flat”** → „rückt plötzlich einen Halbton höher, von D-Dur nach Es“: D to E-flat is a semitone, and German „einen Schritt höher“ would be vague; “E-flat” without mode stays „Es“. Alternative: „eine Stufe höher … nach Es-Dur“.
8. **Strummed** = „geschlagen“ (geschlagene Akkorde), plucked = „gezupft“, to keep the guitar’s two techniques apart in the *Adagio* tip. Alternative: „angeschlagen“.
9. **Sibelius, “in his own words, … at any price”**: kept as a paraphrase without quotation marks, as in the English (the Swedish wording was not checked).
10. **Kamhi, “lost their first pregnancy”** → „als sie ihr erstes Kind durch eine Fehlgeburt verlor“. Alternative: „als sie ihre erste Schwangerschaft verlor“ (unidiomatic).
11. **Paintings:** *Lake Keitele* → *Keitele-See*; *The Old Faun* (*Faune vell*) → *Der alte Faun*; ter Borch *The Concert* → *Das Konzert* (the Gemäldegalerie’s German title). “The National Gallery, London” → `National Gallery, London`, as in the published German files.
12. **Rodrigo’s noble title** in Spanish with a German gloss in quotation marks: Marqués de los Jardines de Aranjuez, „Marquis der Gärten von Aranjuez“. Alternative: German only.
13. **Pachelbel, facts.born** follows the Bach/Händel format `(julianischer Kalender)`; `facts.symphonies` reuses Bach’s „Keine (die Gattung entstand erst nach ihm)“.

## 4. Sources

- No sung texts in these pieces.
- Rodrigo’s descriptions of the concerto: English wording from https://en.wikipedia.org/wiki/Concierto_de_Aranjuez (as recorded in `content/research/rodrigo-concierto-de-aranjuez.md`); translated into German, the Spanish original not quoted.
- Tovey’s “a polonaise for polar bears” (English, *Essays in Musical Analysis*): translated, not quoted in English.
- Sibelius’s wish to become a violinist: paraphrase, no quotation marks (as the English).
- Rodrigo and Pachelbel sheets: translated from `content/composers.yaml` (`en`), Turkish as a cross-check; no new facts.
