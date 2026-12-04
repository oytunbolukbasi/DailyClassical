# German batch, group g17: shared additions and decisions

Pieces: `dvorak-symphony-7`, `dvorak-symphony-8`, `khachaturian-masquerade-suite`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files; recording blocks are byte-identical to the English.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Furiant | Furiant | Schneller, feuriger tschechischer Volkstanz im Dreiertakt | Ein schneller böhmischer Paartanz, meist im Dreiertakt, dessen Akzente den Rhythmus immer wieder in Zweiergruppen stolpern lassen. |
| Galop | Galopp | Schneller, lebhafter Tanz im Zweiertakt | Ein rascher Rundtanz im 2/4-Takt, beliebt in den Ballsälen des 19. Jahrhunderts, mit galoppierendem, hüpfendem Schritt. Komponisten nutzten seinen Rhythmus oft für mitreißende Finalsätze. |
| Mazurka | Mazurka | Polnischer Tanz im Dreiertakt, Akzente abseits der Eins | Ein polnischer Volkstanz im Dreiertakt, lebhaft und stolz, dessen starke Akzente oft auf den zweiten oder dritten Schlag fallen. Im 19. Jahrhundert wurde er in ganz Europa zum Gesellschaftstanz, und Chopin schrieb Dutzende Mazurken für Klavier. |
| Romance | Romanze | Zartes, liedhaftes Stück oder langsamer Satz | Ein zartes, liedhaftes Stück; im späten 18. Jahrhundert oft der Titel eines langsamen Satzes in schlichtem, lyrischem Ton. |
| Waltz | Walzer | Tanz im Dreiertakt mit betontem ersten Schlag | Ein Tanz im Dreivierteltakt, der sich um einen kräftigen ersten Schlag und zwei leichtere dreht. Er war der große Gesellschaftstanz des 19. Jahrhunderts. |

Surface forms used: `[[furiant|Furiants]]` (Dvořák 7, III, genitive), `[[waltz|Walzer]]`, `[[mazurka|Mazurka]]`, `[[romance|Romanze]]`, `[[galop|Galopp]]` (Khachaturian). All other keys of the group (pedal note, exposition, development, recapitulation, coda, chorale, canon, hemiola, trio, sonata form, scherzo, variation, tutti, nocturne) are already in `content/de/glossary.md`.

## 2. Composers (DE)

```yaml
- id: khachaturian
  names.de: { name: Aram Chatschaturjan, short: Chatschaturjan, short_genitive: Chatschaturjans }
  nationality.de: sowjetisch-armenisch
  facts.born.de: "6. Juni 1903, Tiflis (heute Tbilissi, Georgien)"
  facts.died.de: "1. Mai 1978, Moskau"
  facts.symphonies.de: "3"
  facts.best_known_for.de: "*Gajaneh* (der „Säbeltanz“), *Spartakus*, *Maskerade*, das Violinkonzert"
  bio.de: |-
    Chatschaturjan wurde 1903 in Tiflis, dem heutigen Tbilissi in Georgien, als jüngstes Kind eines armenischen Buchbinders geboren. Tiflis war eine Stadt vieler Völker, und als Junge sog er die armenische, georgische und aserbaidschanische Volksmusik um sich herum auf, ganz ohne Unterricht. 1921 folgte er seinem älteren Bruder Suren, einem Theaterregisseur, nach Moskau, wo er an der Universität Biologie und an der Gnessin-Musikschule Cello studierte. 1929 trat er in das Moskauer Konservatorium ein und studierte Komposition bei Nikolai Mjaskowski; dort lernte er die Komponistin Nina Makarowa kennen, die er 1933 heiratete.

    Seine 1. Sinfonie war seine Abschlussarbeit, das Klavierkonzert von 1936 machte ihn bekannt, und das Violinkonzert von 1940, das David Oistrach uraufführte, brachte ihm einen Stalinpreis ein. In den Kriegsjahren entstanden die Musik zu Lermontows Drama *Maskerade* (1941), das Ballett *Gajaneh* (1942) mit seinem „Säbeltanz“, die 2. Sinfonie (1943) und die Hymne Sowjetarmeniens (1944). Sein Stil verbindet die Rhythmen und Tonleitern der Volksmusik des Kaukasus mit einem üppigen, leuchtend farbigen Orchesterklang.

    1948 nannte ihn ein Beschluss der Kommunistischen Partei gegen den „Formalismus“ in einem Atemzug mit Schostakowitsch und Prokofjew; er entschuldigte sich und war bald wieder gelitten. Sein Ballett *Spartakus*, das 1956 in Leningrad uraufgeführt wurde, erhielt 1959 den Leninpreis. Er unterrichtete in Moskau, dirigierte seine eigene Musik in aller Welt und hatte hohe Ämter im Komponistenverband inne. Er starb am 1. Mai 1978 in Moskau und wurde im Komitas-Pantheon in Jerewan beigesetzt. In Armenien hatte er nie gelebt, und doch erschien sein Porträt später auf einem armenischen Geldschein.
  birthday_note.de: "Chatschaturjan kam spät zur Musik. Anfang der 1920er-Jahre studierte er in Moskau zugleich Biologie an der Universität und Cello an der Gnessin-Schule, und mit dem Komponieren begann er erst nach seinem zwanzigsten Lebensjahr."
  birthday_line.de: "An diesem Tag im Jahr 1903 in Tiflis (Tbilissi) geboren."
  portrait.artist.de: "Rob Mieremet / Anefo"
  portrait.title.de: "Aram Chatschaturjan auf dem Flughafen Schiphol"
  portrait.collection.de: "Nationaal Archief, Den Haag"
  portrait.credit_line.de: "Foto: Rob Mieremet / Anefo, Nationaal Archief, CC0"
```

## 3. Decisions

1. **Work title** = „Maskerade-Suite“ (heading `## Chatschaturjan – Maskerade-Suite`), the play as *Maskerade* per the group note. Alternative: „Suite aus *Maskerade*“ (clumsier as a title, needs nested formatting).
2. **Ballet and work names in prose:** *Gajaneh*, *Spartakus*, „Säbeltanz“ (German usage), also in the composer sheet; recording fields unchanged. Alternative: *Gayaneh* / *Gayane* (album / English spelling).
3. **Russian quotations** (no German original exists, none invented): Lermontov's line stays a paraphrase as in the English (Überblick), the hook quotes „zwischen Trauer und Freude“ as a translation of the English quote; Khachaturian's remark = „wie ein magisches Glied, mit dem ich die ganze Kette herausziehen konnte“, and „das „magische Glied““ for "the magic link". The Russian wordings were not checked (see §4). Alternative: „Zauberglied“.
4. **Czech quotations of Dvořák** (Dvořák 8) translated faithfully, not from a German edition: „zum Dank für meine Wahl“ (Czech „na poděkování za zvolení“), „anders als die übrigen Sinfonien“, „auf neue Weise ausgearbeitet“, „fast unerträglich“. Unquoted English paraphrases (Dvořák 7: "capable of stirring the world", "not a single unnecessary note"; Kubelík's remark) stay indirect speech. „Note“ (not „Ton“) in „keine einzige überflüssige Note“: about the written score.
5. **Simrock numbering** (Dvořák 7): Überblick „druckte sie als „Sinfonie Nr. 2““ (German publisher, described); In dieser Aufnahme the US LP's English title is kept: „hieß sie noch „Symphony No. 2““. Alternative: „Sinfonie Nr. 2“ in both places.
6. **Bohemian Academy** (Dvořák 8) = „Böhmische Akademie für Wissenschaften, Literatur und Kunst“ (short form of the historical German name „Böhmische Kaiser-Franz-Josef-Akademie …“). Alternative: literal „… und Künste“.
7. ***The Stubborn Lovers*** = *Die Dickschädel* (established German title of *Tvrdé palice*).
8. **Painting titles:** Monet = „Ankunft des Zuges aus der Normandie, Gare Saint-Lazare“ (faithful translation of *Arrivée du train de Normandie*; no established German title found); Chittussi = „Das Tal der Chrudimka“; Gérôme = „Das Duell nach dem Maskenball“ (usual German title). Collections: „Nationalgalerie Prag“ (as in `dvorak-cello-concerto`); US museums in their English form. Gérôme year `1857–1859` (year ranges in full).
9. **Gérôme pairing note:** the English "killed in a duel in 1841, the year Khachaturian's music was written for the centenary of his death" is rendered by sense: „fiel 1841 im Duell; Chatschaturjans Musik entstand zu Lermontows 100. Todestag“.
10. **Hooks as full sentences** (Dvořák 7, Khachaturian) to avoid participle fragments; Dvořák 8 keeps the English noun-phrase form, which reads naturally in German.
11. **"Train" theme** (Dvořák 7, I) = „das „Zugthema““; "a festive train" = „ein Festzug“ (in the railway sense, made clear by „im Bahnhof“). Alternative: „Sonderzug“ (loses "festive").
12. **Neutral wording for people:** „die Tanzenden“ (dancers), „Darstellerin der Nina“ (a woman), „Die Melodie geht an ein einzelnes Instrument über“ ("passed to one player"), figure skaters = „im Eiskunstlauf wurde der Walzer oft gewählt“. Kept: „Hunderte Ungarn und ungarische Tschechen“ (nationality plurals, no neutral alternative); „Spielers Arbenin“ (one man).
13. **Stanley Black, "bandleader"** = „Tanzorchesterleiter“ (avoids the Anglicism). „John Georgiadis, damals Konzertmeister“ for "leader".
14. **"tugging against itself"** (Dvořák 7, III) = „sich gegen sich selbst stemmt“ (calque list: pull against → sich stemmen).
15. **Nationality** `sowjetisch-armenisch` (compound adjective like `deutsch-britisch`). `facts.symphonies.de` = „3“, mirroring the English digit. Alternative: „Drei“.
16. **Tbilisi** = „Tbilissi“ (Duden spelling), with the historical „Tiflis“ as in the English. **Vysoká** keeps its Czech form.
17. **Portrait collection** „Nationaal Archief, Den Haag“: archive name in the original language, city in German (§6.7a museum rule); credit line uses the same form.

## 4. Sources

- No sung texts in this group; no German-language source is quoted.
- Dvořák's Czech remarks: wording and sources as listed in `content/research/dvorak-symphony-8.md` (antonin-dvorak.cz, Wikipedia); the Czech dedication wording „na poděkování za zvolení“ is from memory of the published dedication, not re-checked online; the German follows the English meaning in any case.
- Lermontov's line on the waltz and Khachaturian's "magic link" remark: originals are Russian; a web search for the Russian line in *Маскарад* did not find the passage, so the German translates the English and keeps the paraphrase where the English paraphrases. Sources for the English as in `content/research/khachaturian-masquerade-suite.md` (Edward Lein programme note; Wikipedia).
