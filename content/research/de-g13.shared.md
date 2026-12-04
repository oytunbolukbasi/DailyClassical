# German batch, group g13: shared additions and decisions

Pieces: `rimsky-korsakov-scheherazade`, `borodin-polovtsian-dances`, `borodin-string-quartet-2`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files; recording blocks are byte-identical to the English.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Leitmotif | Leitmotiv | Wiederkehrendes Thema für eine Figur oder Idee | Ein kurzes Thema, das mit einer Figur, einem Gegenstand oder einer Idee verbunden ist und wiederkehrt, wann immer diese erscheinen oder gemeint sind. Wagner machte das Verfahren berühmt. |

Surface form used: `[[leitmotif|Leitmotiv]]` (Scheherazade I). All other keys of the group (unison, pizzicato, muted, cadenza, ostinato, sonata form, counterpoint, exposition, development, pedal note, recapitulation, canon, coda) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: rimsky-korsakov
  names.de: { name: Nikolai Rimski-Korsakow, short: Rimski-Korsakow, short_genitive: Rimski-Korsakows }
  nationality.de: russisch
  facts.born.de: "18. März 1844, Tichwin"
  facts.died.de: "21. Juni 1908, Ljubensk bei Luga"
  facts.symphonies.de: "Drei"
  facts.best_known_for.de: "*Scheherazade*, *Capriccio espagnol*, Opern"
  bio.de: |-
    Rimski-Korsakow wurde 1844 in Tichwin östlich von Sankt Petersburg geboren, in einer adligen Familie. Schon als Junge liebte er das Meer, lange bevor er es gesehen hatte; er kannte es aus Büchern und aus den Marinegeschichten seines älteren Bruders, und er ließ sich selbst zum Marineoffizier ausbilden. Mit achtzehn ging er an Bord des Klippers *Almas*, auf eine Reise, die zwei Jahre und acht Monate dauerte, und den langsamen Satz seiner 1. Sinfonie schrieb er während eines Aufenthalts in England. Nach seiner Rückkehr schloss er sich dem Kreis von Komponisten um Mili Balakirew an, der später als „Gruppe der Fünf“ bekannt wurde und eine Musik wollte, die russisch klang und nicht deutsch.

    1871, mit 27 Jahren und noch immer Marineoffizier, wurde er Professor für Komposition und Instrumentation am Sankt Petersburger Konservatorium. Er gab zu, dass er wenig von Theorie verstand und sich das Nötige beim Unterrichten selbst beibringen musste; so wurde er, wie er sagte, der beste Schüler des Konservatoriums. Er lehrte dort 35 Jahre lang. Zu seinen Schülern gehörten Glasunow, Prokofjew und Respighi, und Strawinsky unterrichtete er privat. Außerdem bereitete er unvollendete oder unausgefeilte Werke seiner Freunde für die Aufführung vor, darunter Mussorgskis Opern und Borodins *Fürst Igor*.

    Seine eigene Musik ist berühmt für ihre glänzenden Orchesterfarben: *Capriccio espagnol*, die Ouvertüre *Russische Ostern* und *Scheherazade* (die beiden letzten schrieb er im Sommer 1888) sowie fünfzehn Opern nach russischen Märchen und Sagen. 1905 stellte er sich hinter Studierende, die während der Revolution protestierten, und wurde vom Konservatorium entlassen; eine Zeit lang verbot die Polizei seine Musik, was in Russland und im Ausland einen Sturm der Entrüstung auslöste. Er starb 1908 auf seinem Landgut bei Luga, südlich von Sankt Petersburg.
  birthday_note.de: "In *Scheherazade* ist die Solovioline die Erzählerin, die zwischen den Geschichten wiederkehrt. Später strich Rimski-Korsakow die Satztitel, damit sich das Publikum die Geschichten selbst ausmalen konnte."
  birthday_line.de: "An diesem Tag im Jahr 1844 in Tichwin geboren."
  portrait.artist.de: "Valentin Serow"
  portrait.title.de: "Bildnis Nikolai Rimski-Korsakows"
  portrait.collection.de: "Staatliche Tretjakow-Galerie, Moskau"
```

```yaml
- id: borodin
  names.de: { name: Alexander Borodin, short: Borodin, short_genitive: Borodins }
  nationality.de: russisch
  facts.born.de: "12. November 1833, Sankt Petersburg"
  facts.died.de: "27. Februar 1887, Sankt Petersburg"
  facts.symphonies.de: "Zwei, dazu eine unvollendete Dritte"
  facts.best_known_for.de: "*Fürst Igor*, *Eine Steppenskizze aus Mittelasien*, Streichquartett Nr. 2"
  bio.de: |-
    Borodin wurde 1833 in Sankt Petersburg geboren, als unehelicher Sohn eines betagten georgischen Adligen, Luka Gedewanischwili. Der Adlige ließ den Jungen als Sohn eines seiner Leibeigenen, Porfiri Borodin, eintragen, daher der Name, und gab ihn frei, als er sieben war. Borodin wurde zu Hause von Privatlehrern unterrichtet, trat 1850 in die Medizinisch-Chirurgische Akademie in Sankt Petersburg ein und wurde Chemiker. Ab 1859 arbeitete er drei Jahre in Heidelberg; dort spielte er Kammermusik auf dem Cello und lernte die Pianistin Jekaterina Protopopowa kennen, die er 1863 heiratete.

    1862 wurde er Professor für Chemie an der Medizinisch-Chirurgischen Akademie, und diesen Beruf übte er sein Leben lang aus. Gemeinsam mit dem Franzosen Charles-Adolphe Wurtz gilt er als Entdecker der Aldolreaktion, und er half, medizinische Kurse für Frauen zu gründen. Im selben Jahr begann er Unterricht bei Mili Balakirew zu nehmen und schloss sich dem Kreis an, der später als „Gruppe der Fünf“ bekannt wurde und eine Musik wollte, die russisch klang. Er komponierte in der Zeit, die ihm seine Arbeit ließ, oft wenn er krank war: Die 1. Sinfonie erklang erstmals 1869, die 2. Sinfonie 1877, und 1880 folgte das Orchesterbild *Eine Steppenskizze aus Mittelasien*. Im selben Jahr sorgte Liszt für eine Aufführung der 1. Sinfonie in Deutschland.

    Sein großes Vorhaben war die Oper *Fürst Igor*, die ihn von den späten 1860er-Jahren bis zu seinem Tod beschäftigte; Rimski-Korsakow und Glasunow vollendeten sie. Die Polowetzer Tänze aus dieser Oper sind seine bekannteste Musik. Im Februar 1887 starb er plötzlich auf einem Ball in Sankt Petersburg, mit 53 Jahren. Seine langen, lyrischen Melodien und seine reichen Harmonien faszinierten später Debussy und Ravel, und 1953 machte der Broadway daraus das Musical *Kismet*.
  birthday_note.de: "Borodin, sein Leben lang Professor für Chemie, nannte sich selbst einen „Sonntagskomponisten“; er schrieb Musik, wenn das Labor es zuließ. Das 2. Streichquartett zeigt, was diese Sonntage fassen konnten."
  birthday_line.de: "An diesem Tag im Jahr 1833 in Sankt Petersburg geboren."
  portrait.artist.de: "Nach einem Gemälde von A. Levinstein"
  portrait.title.de: "Bildnis Alexander Borodins"
  portrait.collection.de: "Bibliothèque nationale de France, Paris"
  # portrait.year ("Print, 1910") is a plain string: no de key.
```

## 3. Decisions

1. **Polowetzer** for the people as well as in the title („die Polowetzer“, „Lager der Polowetzer“, painting „… mit den Polowetzern“), so the prose matches the established title *Polowetzer Tänze*. Alternative: „Polowzer“ (closer to Russian *polowzy*, used in some histories).
2. **„Igorlied“** for *The Lay of Igor's Campaign* (short established German name). Alternative: *Das Lied von der Heerfahrt Igors*.
3. **Scheherazade movement titles**: „Das Meer und Sindbads Schiff“, „Die Geschichte vom Prinzen Kalender“, „Der junge Prinz und die junge Prinzessin“, „Fest in Bagdad – Das Meer – Das Schiff zerschellt an einem Felsen mit einem ehernen Reiter“ (heading IV shortened like the English). Alternatives: „Die Erzählung des Prinzen Kalender“; „Feste in Bagdad“; „Klippe“ for „Felsen“.
4. **Polovtsian Dances movement titles**: „Gleitender Tanz der Mädchen“, „Wilder Tanz der Männer“, „Allgemeiner Tanz“, „Tanz der Knaben“ (the German forms of the Belaieff score headings as I know them; not checked against a score). Alternative: „Tanz der Jünglinge“ for the boys.
5. **„Gruppe der Fünf“** for The Five (both sheets). Alternative: „das Mächtige Häuflein“ (the other established German name, a calque of *Mogutschaja kutschka*, which the English does not use).
6. **Russian Easter Festival Overture** = „die Ouvertüre *Russische Ostern*“. Alternative: *Russische Osterfest-Ouvertüre* (literal).
7. **In the Steppes of Central Asia** = *Eine Steppenskizze aus Mittelasien* (established German title).
8. **Names**: Sultan Schahriar, Sindbad, Bagdad, *Tausendundeine Nacht*, Khan Kontschak, Wladimir Stassow, Alexander Glasunow, Anatoli Ljadow, Nikolai Lodyschenski, Jekaterina (Protopopowa), Mili Balakirew, Luka Gedewanischwili, Porfiri Borodin, Tichwin, Ljubensk, Valentin Serow (portrait artist, as `Leonid Dorenski` precedent), Wasnezow in prose (painting.artist unchanged). Ship *Almaz* = *Almas*.
9. **Serge Dianin** (the English form from his English-language book) = „Sergei Dianin“ (German transliteration, per the group note). Alternative: keep „Serge Dianin“ as published in English.
10. **„nobleman“** = „Adliger“, not „Fürst“ (the English does not give his rank). „serfs“ = „Leibeigene“.
11. **Snare drum**: Scheherazade III summary „drum“ = „Kleine Trommel“ (the stops name the snare drum), not „Pauken“.
12. **Pronoun Sie avoided at sentence start**: „Die drei schrieben mit Bleistift“ (Polovtsian Überblick), „Diese Verzierungen geben ihr …“, „Die Melodie scheint nie Atem zu holen“, Scheherazade hook joined with „und ihre Stimme …“.
13. **„slaves“** = „Sklavinnen und Sklaven“ (mixed group); „slave girls“ = „Sklavinnen“; „maidens / boys“ = „Mädchen / Knaben“ (opera context). „Krieger“ kept masculine (the Polovtsian warriors are men).
14. **Sung lines in the Polovtsian Dances** are given as German glosses in quotation marks („Flieg davon auf den Flügeln des Windes“, „Preist den Khan“), translated from the English, which glosses the Russian libretto; there is no German original text to quote. „glory to Konchak“ = „ein Loblied auf Kontschak“ (avoids „Ruhm“).
15. **„Germany“ dropped** in the Takács note („in der evangelischen Kirche in Honrath“): redundant for German readers. Alternative: „in Honrath im Bergischen Land“ (adds a fact).
16. **Smetana's First Quartet „From My Life“** = „Smetanas 1. Quartett „Aus meinem Leben““ (established German title). Song titles from *Kismet* stay in English.
17. **„race“** (Borodin quartet, Kurz gesagt) = „Jagd“ (avoids „Lauf“); „ends in a rush“ (Scheherazade II) = „endet stürmisch“; „a blaze of sound“ = „ein Rausch aus Klang“.
18. **„Sunday composer“** = „Sonntagskomponist“ (the usual German rendering of Borodin's self-description), in quotation marks as in the English.
19. **Scheherazade date range** (4 June – 7 August 1888) kept as in the English without a calendar note: the English does not mark it as Old Style, so „nach julianischem Kalender“ is not added.
20. **Painting titles**: Aivazovsky „Die neunte Woge“ (established German title); Kramskoi „Mondnacht“ (usual German title); Vasnetsov „Nach der Schlacht Fürst Igors mit den Polowetzern“ (faithful translation; no established German title found). Collections „Staatliches Russisches Museum, Sankt Petersburg“, „Staatliche Tretjakow-Galerie, Moskau“.

## 4. Sources

- No sung or quoted original-language text is quoted in the drafts. The two Polovtsian chorus lines are German glosses of the English (Russian libretto incipits „Улетай на крыльях ветра“ and „Пойте песни славы хану“ from memory, not re-checked against a printed libretto in this run).
- Rimsky-Korsakov's and Borodin's own remarks („the conservatory's best pupil“, „Sunday composer“) appear in the English as paraphrase or nickname; translated faithfully, no German „original“ invented.
- German titles (*Eine Steppenskizze aus Mittelasien*, *Polowetzer Tänze*, *Igorlied*, *Russische Ostern*, *Die neunte Woge*, „Aus meinem Leben“) from standard German concert-programme and reference usage; no web lookup was made in this run.
