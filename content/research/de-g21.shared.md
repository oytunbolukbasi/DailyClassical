# German batch – group g21 (shared)

Pieces: debussy-prelude-faune, debussy-string-quartet, franck-violin-sonata. Composer sheet: franck (debussy done).

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Whole-tone scale | Ganztonleiter | Sechs Töne in gleichen Schritten, ohne Grundton | Eine Tonleiter nur aus Ganztonschritten, sechs Töne pro Oktave. Weil jeder Schritt gleich groß ist, wirkt kein Ton wie ein Zuhause; das gibt der Musik etwas Schwebendes, Traumhaftes. Debussy verwendete sie oft. |

(All other keys used in the three pieces and the Franck sheet are already in `content/de/glossary.md`: Glissando, Tremolo, Cyclic form, Sonata form, Development, Recapitulation, Ostinato, Pizzicato, Muted, Canon, Recitative, Rondo.)

## 2. Composers (DE)

```yaml
- id: franck
  names.de: { name: César Franck, short: Franck, short_genitive: Francks }
  nationality.de: französisch
  facts.born.de: "10. Dezember 1822, Lüttich"
  facts.died.de: "8. November 1890, Paris"
  facts.symphonies.de: "Eine, d-Moll"
  facts.best_known_for.de: "Violinsonate, Sinfonie d-Moll, Orgelwerke"
  bio.de: |-
    Franck wurde 1822 in Lüttich im heutigen Belgien geboren. Sein Vater, ein Bankangestellter, wollte aus ihm ein reisendes Wunderkind am Klavier machen, wie Liszt eines gewesen war; er veranstaltete die ersten Konzerte des Elfjährigen und brachte ihn 1835 zum Studium nach Paris. Die Virtuosenlaufbahn kam nie zustande. Franck brach mit seinem Vater, um im Februar 1848 eine seiner Klavierschülerinnen, Félicité Saillot, zu heiraten, mitten in einer Revolution: Die Hochzeitsgesellschaft musste über die Barrikaden klettern, um zur Kirche zu gelangen.

    Für den Rest seines Lebens verdiente er sein Geld als Kirchenorganist und Lehrer. Ab 1859 war er Organist an Sainte-Clotilde in Paris und wurde für seine Improvisationen berühmt; ab 1872 war er Professor für Orgel am Pariser Konservatorium und nahm für diese Stelle die französische Staatsangehörigkeit an. Ein treuer Schülerkreis, darunter Vincent d’Indy, Ernest Chausson und Henri Duparc, scharte sich um den Mann, den man dort „Père Franck“ nannte.

    Fast alle Musik, für die man ihn heute kennt, entstand in seinen letzten zwölf Jahren: das Klavierquintett, die Violinsonate, die Sinfonie d-Moll und die *Trois Chorals* für Orgel, die er wenige Wochen vor seinem Tod vollendete. Viele dieser Werke folgen der [[cyclic form|zyklischen Form]]: Themen kehren von einem Satz zum nächsten wieder. Der Erfolg kam spät. Sein Streichquartett, das im April 1890 zum ersten Mal erklang, wurde sein erster uneingeschränkter Erfolg beim Publikum. Im November desselben Jahres starb er in Paris.
  birthday_note.de: "Die Violinsonate war ein Hochzeitsgeschenk für Eugène Ysaÿe. Bei der ersten öffentlichen Aufführung, in einer Brüsseler Galerie, in der keine Lampen erlaubt waren, wurden die letzten Sätze im schwindenden Licht auswendig gespielt."
  birthday_line.de: "An diesem Tag im Jahr 1822 in Lüttich geboren."
  portrait.title.de: "Bildnis César Francks"
  portrait.collection.de: "Musée Carnavalet, Paris"
  # portrait.artist is a plain string (Fernand Desmoulin): no de key.
```

## 3. Decisions

1. **Prélude title** stays French, with typographic apostrophes: `Prélude à l’après-midi d’un faune` (title, heading and prose); the poem title *L’après-midi d’un faune* likewise, without a German gloss (the English gives none). Alternative: add „(Der Nachmittag eines Fauns)“ at first mention.
2. **Debussy's „a very free illustration“** quoted in the French original, „une illustration très libre“, followed by the German gloss „eine sehr freie Illustration des Gedichts“. French Wikipedia prints the word order „une très libre illustration“; I followed the wording quoted from Desgraupes (see §4). Alternative: the other word order.
3. **Mallarmé's letter and Boulez's remark** are paraphrased in the English (no quotation marks), so the German paraphrases them too: „in die Wehmut und ins Licht“ (Mallarmé: „dans la nostalgie et dans la lumière“), „mit der Flöte des Fauns sei ein neuer Atem in die Musik gekommen“. Alternative: quote Mallarmé's French with a gloss (the French wording was not found in a primary source here).
4. **Faun vocabulary:** „der Faun“ (des Fauns), „halb Mensch, halb Bock“ (goat), „plays his pipes“ = „spielt auf seiner Hirtenflöte“, „chased“ = „nachgejagt“, „desires“ = „Sehnsüchte“ / „das Verlangen“; antique cymbals = „antike Zimbeln“. Alternatives: „Panflöte“, „Begierden“, „Crotales“.
5. **Catalogue** `L 86` without full stop, as `L 109` in the published *La Mer*. Prélude Sätze table keeps the English's three columns: `| | Tempo | Tonart | Dauer |`.
6. **Painting titles:** Corot `Ein Morgen. Der Tanz der Nymphen` (faithful translation of *Une matinée. La Danse des nymphes*), year `um 1850`; Monet `Die Kathedrale von Rouen, Westfassade, Sonnenlicht` (NGA title translated); Khnopff `Beim Hören von Schumann` (no established German title found; faithful to *En écoutant du Schumann*), collection `Königliche Museen der Schönen Künste von Belgien, Brüssel` (the museums' official German name). Alternatives: `Schumann hören`; `Musées royaux des Beaux-Arts de Belgique, Brüssel`.
7. **Quartet „quick turn“** = „rasche Drehfigur“ (listener-friendly; a turn in the ornament sense is „Doppelschlag“, as used in Dvořák 12, but here it is a figure inside the theme). Alternative: „Doppelschlag“.
8. **Quartet hook:** „das erste Kammermusikwerk eines neuen Jahrhunderts des Klangs“, close to the English. Alternative: „der Aufbruch der Kammermusik in ein neues Jahrhundert“.
9. **„The Ysaÿe Quartet, led by …“** = „Das Ysaÿe-Quartett mit dem belgischen Geiger Eugène Ysaÿe an der ersten Violine“; „The reaction was mixed“ = „Die Reaktionen waren gemischt“ (not „Aufnahme“, which would clash with *recording*). Kufferath's and Falla's remarks were made in French and are paraphrased in the English, so paraphrased without quotation marks (Kufferath's original, „une hallucination plutôt qu’un rêve“, was not checked in a primary source). „Critics in 1893“ = „Die Kritik“ (neutral).
10. **Section names in the stop tables** („Très mouvementé: …“, „Très animé: …“) kept plain, not italic, as in the English; „The coda“ (unlinked in the English) = „Die Coda“, unlinked.
11. **Franck title** `Violinsonate A-Dur` (German concert usage; „Sonate für Violine und Klavier A-Dur“ is the formal alternative). Sätze table III key: „Frei; endet in fis-Moll“.
12. **„as in a round“** (Franck IV) = „wie in einem Rundgesang“, since „Kanon“ is the linked term in the next sentence. Alternative: „wie bei ‚Bruder Jakob‘“ (as in the glossary definition).
13. **Pronoun at sentence start** (Franck IV Hörtipps): „It is always one step behind“ = „Die Violine bleibt …“ (not „Sie ist …“, which would read as the formal address).
14. **Franck sheet:** birthplace `Lüttich` (German Wikipedia: „* 10. Dezember 1822 in Lüttich“), Liège nowhere in the German; `nationality.de: französisch`, mirroring the English „French“ (German Wikipedia: „französischer Komponist … deutsch-belgischer Abstammung“). Alternative: `belgisch-französisch`. „Père Franck“ kept in French without gloss, as the English. Organ *Chorals* = „die *Trois Chorals* für Orgel“ (the title used in German Wikipedia). „His pupils“ = „Ein treuer Schülerkreis“ (neutral). „first unqualified public triumph“ = „erster uneingeschränkter Erfolg beim Publikum“. Portrait title „Bildnis César Francks“ (rule: Bildnis + genitive).
15. **Ashkenazy** in prose as on the album (Vladimir Ashkenazy), not the German transliteration „Wladimir Aschkenasi“. **Nijinsky** as „Vaslav Nijinsky“ (German Wikipedia lemma).

## 4. Sources

- **Debussy's programme note** („La musique de ce prélude est une illustration très libre du beau poème de Mallarmé; elle ne prétend pas en être une synthèse.“): English Wikipedia, „Prélude à l'après-midi d'un faune“, footnote 4, quoting Hélène Desgraupes, *Les poètes symbolistes et la musique: de Verlaine à Blok*, https://en.wikipedia.org/wiki/Pr%C3%A9lude_%C3%A0_l%27apr%C3%A8s-midi_d%27un_faune (fetched 4 Dec 2026). French Wikipedia gives „une très libre illustration du beau poème de Mallarmé“, https://fr.wikipedia.org/wiki/Pr%C3%A9lude_%C3%A0_l%27apr%C3%A8s-midi_d%27un_faune. The printed 1894 programme itself was not consulted.
- **Mallarmé's letter** (only paraphrased): English Wikipedia (same article, footnotes 6–7: Dumesnil 1979; Lloyd 2005), English translation only; the French „dans la nostalgie et dans la lumière“ from memory of the commonly cited text, not checked, hence no quotation in the German.
- **Boulez** (only paraphrased): English Wikipedia, footnote 3 (*Stocktakings from an Apprenticeship*, 1991).
- **Franck biography (German forms):** German Wikipedia, „César Franck“, https://de.wikipedia.org/wiki/C%C3%A9sar_Franck (Lüttich, Sainte-Clotilde, Pariser Konservatorium, *Trois Chorals*, „französischer Komponist“).
- **Khnopff title:** no German title found (German Wikipedia „Fernand Khnopff“ does not list the work; search results give only French and English titles).
- No sung texts in these pieces.
