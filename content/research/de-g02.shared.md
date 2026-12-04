# German batch, group g02: shared additions and open decisions

Pieces: `dvorak-symphony-9`, `schubert-symphony-8`, `brahms-symphony-4`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`. Already in `content/de/glossary.md` and reused: sonata form, exposition, development, recapitulation, coda, muted, pizzicato, scherzo, trio, variation, chorale.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Canon | Kanon | Eine Melodie, die sich selbst nachläuft, wie bei „Bruder Jakob“ | Ein Instrument spielt eine Melodie, und ein anderes setzt einen Moment später mit derselben Melodie ein, wie wenn man „Bruder Jakob“ reihum singt. |
| Passacaglia | Passacaglia | Kurzes Thema, wiederholt, während sich ringsum alles ändert | Eine Form, in der ein kurzes Thema immer wieder erklingt, während sich die Musik darum herum ständig verändert. |
| Syncopation | Synkope | Betonungen zwischen den Schlägen, gegen den Puls gesetzt | Betonungen, die zwischen die Hauptschläge fallen; der Rhythmus scheint dadurch zu schweben oder sich gegen den Puls zu stemmen. |

Surface forms used: `[[canon|Kanon]]` („im Kanon“), `[[passacaglia|Passacaglia]]`, `[[syncopation|Synkopen]]` (plural); reused `[[muted|mit Dämpfer]]`, `[[pizzicato|Pizzicato]]` („im Pizzicato“), `[[chorale|Choral]]`, `[[variation|Variationen]]`.

## 2. Composers (DE)

```yaml
- id: dvorak
  names.de: { name: Antonín Dvořák, short: Dvořák, short_genitive: Dvořáks }
  nationality.de: tschechisch
  facts.born.de: "8. September 1841, Nelahozeves"
  facts.died.de: "1. Mai 1904, Prag"
  facts.symphonies.de: "Neun"
  facts.best_known_for.de: "Sinfonie *Aus der Neuen Welt*, Slawische Tänze"
  bio.de: |-
    Dvořák wurde 1841 in Nelahozeves geboren, einem Dorf an der Moldau nördlich von Prag; sein Vater war Fleischer und Gastwirt. Eigentlich sollte er das Familiengeschäft übernehmen, doch die Musik setzte sich durch. Er besuchte die Orgelschule in Prag und spielte danach jahrelang Bratsche in einem Theaterorchester, das eine Zeit lang Bedřich Smetana leitete.

    Anerkennung fand er erst in seinen Dreißigerjahren. Brahms saß in der Jury, die ihm ein österreichisches Staatsstipendium zusprach, und empfahl Dvořák seinem eigenen Verleger Simrock. Simrock brachte 1878 die *Slawischen Tänze* heraus, mit riesigem Erfolg. Dvořáks Musik voller Tanzrhythmen und Melodien aus Böhmen und Mähren machte ihn in ganz Europa berühmt, besonders in England, das er neunmal besuchte.

    1892 ging er als Direktor des National Conservatory of Music nach New York. Dort schrieb er seine 9. Sinfonie *Aus der Neuen Welt* und verbrachte einen Sommer in der tschechischen Gemeinde von Spillville in Iowa. Das Heimweh trieb ihn 1895 zurück nach Böhmen; später wurde er Direktor des Prager Konservatoriums und schrieb seine Oper *Rusalka*. Er starb 1904 in Prag.
  birthday_note.de: "Dvořák liebte Eisenbahnen sein Leben lang. Er soll gesagt haben, er würde alle seine Sinfonien hergeben, hätte er nur die Lokomotive erfunden. Zum Glück für uns ging niemand auf das Angebot ein."
  birthday_line.de: "An diesem Tag im Jahr 1841 in Nelahozeves geboren."
  portrait.artist.de: "Fotograf unbekannt"
  portrait.title.de: "Antonín Dvořák"
  portrait.collection.de: "Bibliothèque nationale de France, Paris"
```

## 3. Decisions

1. **Schubert numbering:** title „Sinfonie Nr. 8 h-Moll „Unvollendete““, as the English. German programmes and German Wikipedia often count it as Nr. 7 (Neue Schubert-Ausgabe); alternative „Sinfonie Nr. 7 (8) h-Moll“.
2. **Schubert title nickname** „Unvollendete“ in quotes after the key (pattern of „Eroica“); alternative „Die Unvollendete“.
3. **Hiawatha:** Longfellow’s poem as „Das Lied von Hiawatha“ (German Wikipedia’s title in the Dvořák article), short „Hiawatha“, in quotation marks as the English; alternative Freiligrath’s 1857 title „Der Sang von Hiawatha“.
4. **Song titles stay original:** „Goin’ Home“, „Swing Low, Sweet Chariot“ (typographic apostrophe).
5. **Dvořák hook** recast as a main clause („Ein tschechischer Komponist schreibt eine Postkarte aus Amerika, und die Tinte ist voller Heimweh.“) to avoid a trailing participle; alternative „Eine Postkarte aus Amerika, mit Heimweh in der Tinte geschrieben.“
6. **„Two homes“** (Dvořák Rote Fäden) = „Zweierlei Heimat.“; alternative „Zwei Heimaten.“ „A gathered ending“ = „Ein Schluss, der alles versammelt.“
7. **„National Conservatory of Music“** kept in English (bio and Überblick); alternative „Nationalkonservatorium in New York“.
8. **„droning bass“** (Dvořák I) = „brummender Bass“, unlinked as in the English (not „Bordun“, a glossary headword the English does not link here).
9. **„It stops … It tries again“** (Dvořák II, 10:30) = „Dann bricht sie ab. Stille. Ein neuer Versuch“, to avoid a sentence-initial „Sie“ that reads as the formal address; same reason for „Diese Stille ist …“ (Schubert I Hörtipps) and „Der Satz endet in e-Moll“ (Brahms IV coda, English „It ends“).
10. **Labels without a time:** „Letzter Akkord“ (Last chord), „Letzte Takte“ (Last bars), „Letzte 30 Sekunden“, „Letzte 2 Minuten“ (digits, as „Letzte 40 Sekunden“ in §6.7a); not yet in the §6.7a list.
11. **„church scale“** (Brahms II) = „Kirchentonart“, the standard German term; the English does not name the mode (Phrygian), so neither does the German.
12. **„string ripples“** (Brahms I) = „Wellenfiguren der Streicher“; „hushed“ = „leise“, not „gedämpft“, to keep it apart from „mit Dämpfer“.
13. **„the strings are divided into many parts“** (Brahms II) described in plain words („in viele Stimmen geteilt“), unlinked as in the English (not `[[divisi]]`).
14. **„a tune borrowed from Bach“ / „adapted from a Bach cantata“:** „eine Melodie, die Brahms bei Bach entlieh“, „einer Kantate von Bach entnahm und umformte“. The cantata (BWV 150) is not named, as in the English.
15. **„drums“** = „Pauken“ throughout (Dvořák I and III, Brahms IV), per the sample-1 rule.
16. **„Triangel“** masculine („ein Triangel“), as in group 2b.
17. **Canon „Kurz“** uses „Bruder Jakob“ as the German everyday example of a round, for „like a round“; alternative „Eine Melodie, die sich selbst nachläuft, um einen Einsatz versetzt“.
18. **Paintings:** Bierstadt „In der Sierra Nevada, Kalifornien“ (faithful translation; no established German title found); Friedrich „Abtei im Eichwald“ and Böcklin „Die Toteninsel (dritte Fassung)“ (established German titles; „Fassung“ is the art-history word, German Wikipedia says „Version“).
19. **Dvořák birthday note:** the locomotive saying is reported, with no German source wording found, so it is given in indirect speech without quotation marks („Er soll gesagt haben, …“).
20. **Portrait credit** „Fotograf unbekannt“ (usual German credit line); alternatives „Unbekannter Fotograf“ or „Urheber unbekannt“ (neutral). Same value would apply to every „Unknown photographer“ in `composers.yaml`.
21. **`composer_display`** placed directly after `composer`, as the brief says (the published sample files have it after `form`).
22. **Places in the bio:** Vltava = „Moldau“, Bohemia/Moravia = „Böhmen und Mähren“, „Prager Konservatorium“, „Orgelschule in Prag“; Nelahozeves and Spillville unchanged.

## 4. Sources

- German Wikipedia, „9. Sinfonie (Dvořák)“: title „Aus der Neuen Welt“, Largo in Des-Dur, premiere 16. Dezember 1893, Carnegie Hall, Longfellow’s poem as „Das Lied von Hiawatha“: https://de.wikipedia.org/wiki/9._Sinfonie_(Dvořák)
- German Wikipedia, „Die Toteninsel“: third version 1883, Alte Nationalgalerie Berlin: https://de.wikipedia.org/wiki/Die_Toteninsel
- German Wikipedia, „Abtei im Eichwald“: title, 1809–1810, Alte Nationalgalerie: https://de.wikipedia.org/wiki/Abtei_im_Eichwald
- Dvořák’s locomotive saying: web search found it only in English paraphrases (e.g. https://www.mentalfloss.com/article/85744/famous-composer-who-was-obsessed-trains, https://classicfm.com/composers/dvorak/guides/antonin-dvorak-trainspotter); no German wording, hence indirect speech.
- No sung texts and no quotations of German speakers in the three pieces.
