# German batch, group 2a: shared additions and open decisions

Pieces: `mozart-piano-concerto-21`, `schubert-piano-quintet-trout`, `tchaikovsky-symphony-6`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`, including the "Rules from the independent review of set 1" (label `Hörtipps`, calques, pronouns, Ton/Note, ordinals as digits).

## 1. Glossary (DE)

Keys used in the three pieces that are not yet in `content/de/glossary.md`. Already present and reused: sonata form, exposition, development, recapitulation, coda, cadenza, unison, tutti, muted, pizzicato, pedal note, scherzo, trio, variation.

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Chorale | Choral | Langsame, hymnische Musik in feierlichen Akkorden | Langsame, hymnische Musik, die in feierlichen Akkorden voranschreitet. |
| Crescendo | Crescendo | Allmählich lauter werden | Allmähliches Lauterwerden. |
| Double exposition | Doppelte Exposition | Die Themen zweimal: erst Orchester, dann Solostimme | Im ersten Satz eines klassischen Konzerts werden die Hauptthemen zweimal vorgestellt: zuerst vom Orchester allein, dann von der Solostimme mit dem Orchester, und diesmal führt der Weg in eine neue Tonart. |
| Motif | Motiv | Kurzer musikalischer Gedanke, der immer wiederkehrt | Der kleinste musikalische Gedanke, nur wenige Töne, aus dem ein Thema gebaut wird. |
| Rondo | Rondo | Ein Hauptthema im Wechsel mit kontrastierenden Episoden | Eine Form, in der ein Hauptthema zwischen kontrastierenden Episoden immer wiederkehrt. |

Surface forms used: `[[double exposition|doppelter Exposition]]` (dative, „mit doppelter Exposition“), `[[rondo|Rondo]]`, `[[motif|Motiv]]`, `[[chorale|Choral]]`, `[[crescendo|Crescendo]]`; reused `[[scherzo|Scherzos]]` (genitive, „Die Schicht des Scherzos“), `[[pedal note|Orgelpunkt]]`, `[[muted|mit Dämpfer]]`, `[[pizzicato|Pizzicato]]` („im Pizzicato“), `[[unison|Unisono]]` („im Unisono“), `[[tutti|Tutti]]`, `[[variation|Variation]]`.

## 2. Composers (DE)

None of the three has `names.de` yet.

```yaml
- id: mozart
  names.de: { name: Wolfgang Amadeus Mozart, short: Mozart, short_genitive: Mozarts }
  nationality.de: österreichisch
  facts.born.de: "27. Januar 1756, Salzburg"
  facts.died.de: "5. Dezember 1791, Wien"
  facts.symphonies.de: "41 nummerierte (insgesamt mehr als 50)"
  facts.best_known_for.de: "Opern, Klavierkonzerte, *Requiem*"
  bio.de: |-
    Mozart wurde 1756 in Salzburg geboren, als Sohn Leopolds, eines Geigers und Komponisten, der zugleich ein begabter Lehrer war. Mit fünf Jahren schrieb Wolfgang schon kleine Stücke, und als Kind reiste er mit dem Vater und seiner älteren Schwester Nannerl, selbst eine glänzende Klavierspielerin, an die Höfe und in die Konzertsäle Europas. In diesen Jahren auf Reisen nahm er alle musikalischen Stile seiner Zeit in sich auf, von der italienischen Oper bis zum deutschen Kontrapunkt.

    1781 brach er mit seinem Dienstherrn, dem Salzburger Erzbischof, und ließ sich als freischaffender Musiker in Wien nieder, ein seltener und riskanter Schritt in jener Zeit. Mozart lebte vom Unterrichten, von Subskriptionskonzerten, in denen er seine eigenen Klavierkonzerte spielte, und vom Verkauf seiner Werke. Die Wiener Jahre brachten *Die Hochzeit des Figaro*, *Don Giovanni* und *Die Zauberflöte* hervor, dazu seine letzten drei Sinfonien, die er im Sommer 1788 innerhalb weniger Wochen schrieb.

    Mozart starb im Dezember 1791 in Wien, mit 35 Jahren; sein *Requiem* blieb unvollendet, und sein Schüler Franz Xaver Süßmayr stellte es fertig. Was bleibt, ist das Gefühl, dass in seiner Musik nichts erzwungen ist. Melodien, die mühelos klingen, erweisen sich als sorgfältig gebaut, und selbst die hellsten Seiten können sich innerhalb von ein, zwei Takten eintrüben. Darum wirkt seine Musik schon beim ersten Hören und lohnt sich noch beim hundertsten.
  birthday_note.de: "1784 kaufte Mozart einen Star, der eine Melodie aus einem neuen Klavierkonzert pfeifen konnte, und vermerkte den Kauf in seinem Haushaltsbuch. Als der Vogel drei Jahre später starb, begrub Mozart ihn im Garten und schrieb ein Gedicht dazu."
  birthday_line.de: "An diesem Tag im Jahr 1756 in Salzburg geboren."
  portrait.title.de: "Bildnis Wolfgang Amadeus Mozarts"
  portrait.collection.de: "Gesellschaft der Musikfreunde, Wien"
  # portrait.artist is a plain string (Barbara Krafft): no de key.
```

```yaml
- id: schubert
  names.de: { name: Franz Schubert, short: Schubert, short_genitive: Schuberts }
  nationality.de: österreichisch
  facts.born.de: "31. Januar 1797, Wien"
  facts.died.de: "19. November 1828, Wien"
  facts.symphonies.de: "Sieben vollendete, dazu die *Unvollendete*"
  facts.best_known_for.de: "Lieder, Kammermusik, Klaviermusik"
  bio.de: |-
    Schubert wurde 1797 in Wien als Sohn eines Schullehrers geboren. Als Knabe sang er im Chor der kaiserlichen Hofkapelle; damit verbunden war ein Platz in einem Internat, wo er im Schülerorchester spielte und Unterricht bei Antonio Salieri erhielt. Einige Jahre unterrichtete er an der Schule seines Vaters, doch eigentlich schrieb er Musik, und das in erstaunlichem Tempo.

    Eine bedeutende Stellung hatte er nie inne, und so berühmt wie Beethoven, der in derselben Stadt lebte, wurde er nie. Dafür besaß Schubert einen treuen Freundeskreis, der sich zu Abenden mit seiner Musik traf; man nannte sie bald Schubertiaden. Aus seiner Feder stammen mehr als 600 Lieder, darunter der *Erlkönig*, den er mit 18 komponierte, und der Liederzyklus *Winterreise*.

    Mitte zwanzig erkrankte Schubert schwer, und 1828 starb er mit nur 31 Jahren. Viele seiner bedeutendsten Werke, darunter die *Unvollendete* und die *Große* C-Dur-Sinfonie, wurden erst Jahre nach seinem Tod öffentlich aufgeführt. Seine Gabe war die Melodie, aber auch die Stimmung: Bei Schubert kann ein plötzlicher Tonartwechsel wirken wie eine Wolke, die vor die Sonne zieht.
  birthday_note.de: "Schuberts Freunde nannten ihn „Schwammerl“, wienerisch für Pilzchen, und trafen sich zu Abenden mit seiner Musik, den Schubertiaden. Heute ist ein guter Tag für eine Schubertiade."
  birthday_line.de: "An diesem Tag im Jahr 1797 in Wien geboren."
  portrait.title.de: "Bildnis Franz Schuberts"
  portrait.collection.de: "Wien Museum, Wien"
  # portrait.artist is a plain string (Wilhelm August Rieder): no de key.
```

```yaml
- id: tchaikovsky
  names.de: { name: Pjotr Iljitsch Tschaikowsky, short: Tschaikowsky, short_genitive: Tschaikowskys }
  nationality.de: russisch
  facts.born.de: "7. Mai 1840, Wotkinsk"
  facts.died.de: "6. November 1893, Sankt Petersburg"
  facts.symphonies.de: "Sechs, dazu *Manfred*"
  facts.best_known_for.de: "Ballette, Klavierkonzert Nr. 1"
  bio.de: |-
    Tschaikowsky wurde 1840 in Wotkinsk geboren, einer Fabrikstadt im Ural, wo sein Vater das Eisenwerk leitete. Die Familie drängte den Sohn zu einer sicheren Laufbahn: Er studierte Rechtswissenschaft und arbeitete als Beamter im Justizministerium in Sankt Petersburg. Anfang zwanzig begann er, ernsthaft Musik zu studieren, und gehörte zum ersten Jahrgang des neuen Sankt Petersburger Konservatoriums.

    1866 zog er nach Moskau, um am dortigen Konservatorium Harmonielehre zu unterrichten. Der Erfolg kam allmählich, mit dem 1. Klavierkonzert, dem Ballett *Schwanensee* und der Oper *Eugen Onegin*. Eine wohlhabende Witwe, Nadeschda von Meck, zahlte ihm dreizehn Jahre lang eine jährliche Zuwendung, die es ihm erlaubte, ganz für das Komponieren zu leben, unter der Bedingung, dass die beiden einander nie begegneten. Seine kurze Ehe 1877 war eine Katastrophe: Tschaikowsky war homosexuell, in einer Zeit, in der er das verbergen musste.

    In den 1880er-Jahren war er der erste russische Komponist, dessen Musik international gefeiert wurde; er dirigierte seine Werke in Leipzig, London und New York, wo er 1891 an der Eröffnung der Carnegie Hall mitwirkte. Tschaikowsky starb 1893 in Sankt Petersburg, neun Tage nachdem er die Uraufführung seiner 6. Sinfonie, der *Pathétique*, dirigiert hatte. Die offizielle Todesursache war Cholera, und diese Angabe ist bis heute umstritten.
  birthday_note.de: "Tschaikowsky rechnete damit, dass die *Ouvertüre 1812* sehr laut und lärmend werden würde, und zweifelte an ihrem künstlerischen Wert. Das Publikum sieht das seither anders. Seinen Geburtstag teilt Tschaikowsky mit dem sieben Jahre älteren Brahms."
  birthday_line.de: "An diesem Tag im Jahr 1840 in Wotkinsk geboren."
  portrait.title.de: "Bildnis Tschaikowskys"
  portrait.collection.de: "Staatliche Tretjakow-Galerie, Moskau"
  # portrait.artist is a plain string (Nikolai Kuznetsov): no de key.
```

## 3. Decisions

### A. Rules from the review of set 1 (applied; one conflict)

1. **Ordinals.** The new rule (digits in prose) conflicts with the older line in §6.7a "Ordinals in names capitalised (`Rachmaninows Erste Sinfonie`)". I followed the new rule: „das 1. Klavierkonzert“, „seiner 6. Sinfonie“ (Tschaikowsky bio). The English pieces in this group have no ordinal work names in prose. Please delete the old line.
2. **Pronouns.** Wherever two nouns of the same gender came before a pronoun, I repeated the noun or rephrased, e.g. Mozart: „spielte er das neue Werk“ (not „es“, which could be KV 466); „diese Musik verwendete“ (not „ihn“, Satz/Film); Schubert: „Paumgartner wünschte sich …“ (not „Er“, Fischer/Paumgartner), „Der Lauf erscheint immer wieder“ (Lauf/Anfangsakkord), „Achten Sie auf den Moment, in dem die Musik …“ (Musik/Tonart); Tschaikowsky: „Hier wird der Puls langsamer“ (Puls/Herzschlagton). A sentence starting with a pronoun „Sie“ (third person plural or feminine) was also rephrased, because it reads as the formal address („Diese Reibungen gehören …“, „Trompeten und Pauken geben …“).

### B. Wording

1. **„Elvira Madigan“.** The film kept its Swedish title in German release (no German title found); nickname as the German compound „Elvira-Madigan-Konzert“. Movement III bold title „Ein Wort, viele Namen.“ is literal; alternative „Ein Satz, viele Namen.“ (wordplay on Satz = movement).
2. **„a concert of his own“** (Mozart, 10 March) = „bei einem Konzert, das er selbst veranstaltete“. Alternative: the period term „Akademie“, which listeners may not know.
3. **„every pianist has to supply them“** = „müssen alle, die es spielen, eigene beisteuern“ (avoids the generic masculine „jeder Pianist“).
4. **„grand first movement“** = „groß angelegter erster Satz“; „flourish“ = „Geste“ (sample-1 rule), and in Schubert IV „trills and flourishes“ = „Triller und kleine Läufe“ (ornamental context; „Verzierungen“ avoided as in set 1).
5. **Unlinked „muted strings“** = „Streicher mit Dämpfer“ throughout (sample-1 A8), incl. Mozart Rote Fäden, rephrased „im langsamen Satz spielen die Streicher mit Dämpfer“ to avoid „mit Streichern mit Dämpfer“.
6. **„Who has the tune?“** (Mozart Rote Fäden title) = „Wo liegt die Melodie?“, following the calque rule (has the tune → die Melodie liegt in …).
7. **„the middle strings“** (Mozart II) = „die mittleren Streicher“; „in groups of three“ = „in Dreiergruppen“, „pulse in threes“ = „Puls in Dreiern“ (not „Triolen“: the English avoids the term).
8. **Schubert hook:** „A summer holiday“ = „Eine Sommerfrische“ (the period Austrian word for a summer stay in the country). Alternative: „Sommerferien in fünf Sätzen“.
9. **Schubert II „Song 1/2/3“** = „Lied 1/2/3“ (parallel to „Thema 1/2“). Alternative „Gesang 1/2/3“, if „Lied“ suggests a song with words.
10. **Schubert movement IV heading** „Andantino (theme and variations)“ = „Andantino (Thema mit Variationen)“, the usual German form (not „Thema und Variationen“).
11. **„the Vienna players“** = „die Wiener Streicher“ (the four string players are members of the Vienna Octet; avoids „Musiker“). „many players leave it out“ = „viele Ensembles lassen sie weg“.
12. **„not the usual string quartet“** = „nicht Klavier und Streichquartett wie sonst üblich“: the usual piano quintet is piano plus quartet, which the English implies.
13. **Tschaikowsky, „The Russian title means "passionate" … not "pathetic"“.** The English point (English „pathetic“ = pitiful) does not exist in German, where „pathetisch“ means full of pathos, but is often heard as pompous. Rendered: „nicht „pathetisch“ im heutigen, abschätzigen Sinn“. Alternative: „nicht „bemitleidenswert“, wie das englische „pathetic“ nahelegen könnte“ (keeps the English point but explains an English word to German readers).
14. **„a secret story“** = „ein geheimes Programm“ (the established German phrasing for the Sixth). Alternative, more literal: „eine geheime Geschichte“.
15. **„snapped rhythm“** (III, march) = „zackiger Rhythmus“; alternative „scharf punktierter Rhythmus“ (more technical, and a claim about the notation).
16. **„The scherzo layer / The march layer“** = „Die Schicht des Scherzos / Die Schicht des Marschs“, to avoid a hyphen compound with a glossary link („[[scherzo|Scherzo]]-Schicht“).
17. **„A funeral chorale“** = „Ein [[chorale|Choral]] wie bei einem Begräbnis“; „Russian Orthodox funeral service“ = „Totenliturgie der russisch-orthodoxen Kirche“ (the English does not name the chant, so neither does the German).
18. **„gong“ / „tam-tam“:** kept as the English has them: „Schlag auf einen Gong“ (what you hear), „Das Tamtam“ (what is happening).
19. **„pppppp“, „fff“** stay roman, as in the English (§6.4 would allow italics for dynamics; the English does not use them here).
20. **„Immediately after“** stop label = „Unmittelbar danach“ (not yet in the §6.7a label list; the parser treats it as no time, like „Gegen Ende“).
21. **„How to hear the rhythm.“, „A hidden trick.“** (custom bold titles) = „So hören Sie den Rhythmus.“, „Ein verborgener Kunstgriff.“ Count: „Zählen Sie: „eins-zwei, eins-zwei-drei““ (colon before the quotation, per the new rule).
22. **pairing_note (Levitan)** avoids the fronted participle („Ein Jahr nach der Sinfonie entstanden, …“): „Das Gemälde entstand ein Jahr nach der Sinfonie; …“.

### C. Titles and names

1. **Schubert title** = `Klavierquintett A-Dur „Forellenquintett“`, on the pattern of `Sinfonie Nr. 3 Es-Dur „Eroica“`; catalogue `D 667`. Alternative: `Klavierquintett A-Dur „Die Forelle“`. In prose: „das Forellenlied“ (as the English „the trout song“) and *Die Forelle* for the song title. The English gloss („"The Trout"“) is dropped.
2. **The poem.** The English paraphrases Schubart's poem („a trout darting in a clear brook until an angler muddies the water“). The German quotes two of Schubart's lines as Schubert set them: „Eine Forelle schießt durch ein „Bächlein helle“, bis ein Fischer „das Bächlein tückisch trübe“ macht und sie fängt.“ The poem says „Fischer“, so „Fischer“ there; the painting stays *Der Angler*. Alternative: paraphrase only, without quotation marks.
3. **Tschaikowsky's name:** `Pjotr Iljitsch Tschaikowsky` (Tschaikowsky as fixed in §6.7a; first names in the German transliteration). Alternative: `Peter Tschaikowsky` / `Peter Iljitsch Tschaikowsky`, older German concert usage still common in programmes. German Wikipedia writes `Tschaikowski` (Duden transliteration); §6.7a fixes `-sky`.
4. **Russian names and places:** Wladimir Dawydow (dedicatee), Nadeschda von Meck, Wotkinsk, Ural, Sankt Petersburg. Works: *Schwanensee*, *Eugen Onegin* (established German title), *Ouvertüre 1812*.
5. **Mozart bio:** *Die Hochzeit des Figaro*, *Die Zauberflöte* (German titles), *Don Giovanni*; „Süßmayr“ with ß, the usual German spelling (English and Turkish have „Süssmayr“). „Archbishop of Salzburg“ = „dem Salzburger Erzbischof“ (Colloredo was strictly Fürsterzbischof; the English does not say so). „keyboard player“ (Nannerl) = „Klavierspielerin“.
6. **Mozart, Symphony No. 40** = „Mozarts Sinfonie Nr. 40“ (by number, as the English; no ordinal).
7. **Schubert bio:** the English gloss „("Winter Journey")“ dropped; „the *Unfinished* Symphony and the *Great* C major Symphony“ = „die *Unvollendete* und die *Große* C-Dur-Sinfonie“; `facts.symphonies.de` „Sieben vollendete, dazu die *Unvollendete*“. „boarding school“ = „Internat“ (it was the Stadtkonvikt; the English does not name it).
8. **„Schwammerl“** (Schubert birthday note): the rule drops English glosses of German words, but „Schwammerl“ is Viennese dialect that many German readers do not know, so a short German gloss stays: „„Schwammerl“, wienerisch für Pilzchen“. Alternative: no gloss.
9. **Tschaikowsky birthday note, „very loud and noisy“.** Tchaikovsky wrote in Russian to Nadezhda von Meck; I found no published German wording to quote, so the German paraphrases without quotation marks („rechnete damit, dass die *Ouvertüre 1812* sehr laut und lärmend werden würde“), following the new rule on unsourced quotations.
10. **„gay“** = „homosexuell“ (neutral register). Alternative „schwul“ (now neutral too in German, but more colloquial).
11. **Portrait titles:** „Porträt Wolfgang Amadeus Mozarts“, „Porträt Franz Schuberts“, „Porträt Tschaikowskys“ (faithful to „Portrait of …“; genitive). Alternative: „Bildnis …“, or the bare name as for Brahms and Rachmaninow in set 1.
12. **Paintings:** Fragonard *Die Schaukel* (German Wikipedia title), „1767–1768“, „The Wallace Collection, London“ (unchanged; no German form). Spitzweg *Der Angler*, „um 1875“, „Galerie Neue Meister, Dresden“ (the museum's own title, SKD). Levitan *Über der ewigen Ruhe*: the usual German rendering of *Над вечным покоем*, but I could not confirm it on a German museum or Wikipedia page; a faithful translation either way. „Staatliche Tretjakow-Galerie, Moskau“.
13. **„Wie das d-Moll-Konzert KV 466“**: K. becomes KV in prose too.
14. **yaml comments** (English) kept as in the English file, as in set 1.

## 4. Sources

- **Schubart, *Die Forelle*** (the two quoted phrases, „In einem Bächlein helle“ → „Bächlein helle“, and „Er macht / Das Bächlein tückisch trübe“ → „das Bächlein tückisch trübe“ macht), checked against: Oxford Song, „Die Forelle“, https://oxfordsong.org/song/die-forelle (German text as Schubert set it; spelling „schoß“); classical-music.com, „Die Forelle lyrics“, https://www.classical-music.com/articles/die-forelle-lyrics (same phrases, attributed to Christian Friedrich Daniel Schubart). The existing research note `content/research/schubert-piano-quintet-trout.md` §4 already cites the line („macht … das Bächlein tückisch trübe“) as the source of the English „muddies the water“. German Wikipedia, https://de.wikipedia.org/wiki/Die_Forelle: song D 550, op. 32, 1816–1817; poem written by Schubart at Hohenasperg.
- **Fragonard, *Die Schaukel*:** German title, 1767–1768, Wallace Collection, https://de.wikipedia.org/wiki/Die_Schaukel_(Fragonard).
- **Spitzweg, *Der Angler*:** title and date from the SKD online collection, as cited in `content/research/schubert-piano-quintet-trout.md` §3 (https://skd-online-collection.skd.museum/Details/Index/324364).
- **Levitan, *Над вечным покоем*:** English Wikipedia „Over Eternal Peace“ (Tretyakov Gallery, 1894); German title not confirmed by a German source (see C12).
- ***Elvira Madigan*:** Swedish film, 1967, Bo Widerberg; German release 1968 under the original title (cineuropa listing, https://cineuropa.org/film/401139; no German title found).
- **Tchaikovsky on the *1812 Overture*:** English Wikipedia, „1812 Overture“, quotes the letter to von Meck in English; no German published wording found, hence paraphrase (C9).
- No other sung or quoted texts in this group.
