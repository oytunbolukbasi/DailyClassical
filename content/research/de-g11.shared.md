# German batch, group g11: shared additions and open decisions

Pieces: `dvorak-string-quartet-12`, `rachmaninoff-symphony-2`, `tallis-spem-in-alium`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`. `check-de.py` passes for all three; glossary keys are in the English order.

## 1. Glossary (DE)

Keys used in the three pieces that are not yet in `content/de/glossary.md`. Already present and reused: sonata form, exposition, development, fugato, recapitulation, coda, rondo, chorale, scherzo, pizzicato, ostinato, Dies irae, tremolo.

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Motet | Motette | Geistliches Chorwerk auf einen lateinischen Text | Ein geistliches Werk für Chor, meist ohne Begleitung, auf einen lateinischen Text; eine der wichtigsten Gattungen der Kirchenmusik der Renaissance. |
| Motto | Motto | Kurze Figur, die wie eine Signatur im Werk wiederkehrt | Eine kurze, leicht wiedererkennbare Tonfolge, die in einem Werk oder Satz immer wieder erklingt, oft an wichtigen Stellen, und so die Musik zusammenhält. |
| Pentatonic scale | Pentatonik | Fünftonleiter, in der Volksmusik weltweit zu hören | Eine Tonleiter aus fünf statt der üblichen sieben Töne, ohne Halbtonschritte. Sie gibt Melodien einen offenen, volksliedhaften Klang, den man in Musik aus aller Welt findet. |
| Polyphony | Polyphonie | Mehrere selbstständige Stimmen, die zugleich erklingen | Musik aus mehreren eigenständigen Melodielinien, die gleichzeitig gesungen oder gespielt werden, jede mit eigener Gestalt, statt einer Melodie mit Begleitung. |

## 2. Composers (DE)

```yaml
- id: tallis
  names.de: { name: Thomas Tallis, short: Tallis, short_genitive: Tallis’ }
  nationality.de: englisch
  facts.born.de: "um 1505, wahrscheinlich Kent"
  facts.died.de: "November 1585, Greenwich"
  facts.symphonies.de: "Keine (die Gattung gab es noch nicht)"
  facts.best_known_for.de: "*Spem in alium*, *Lamentationes Jeremiae*, englische Anthems"
  bio.de: |-
    Über Tallis’ Jugend ist fast nichts bekannt. Wahrscheinlich wurde er um 1505 in Kent geboren; das erste Zeugnis von ihm, aus dem Jahr 1531, nennt ihn als Organisten des Priorats in Dover. Danach wirkte er an einer Londoner Kirche und an der Waltham Abbey in Essex, bis die Abtei 1540 geschlossen wurde, als Heinrich VIII. die Klöster auflöste, und sang anschließend an der Kathedrale von Canterbury.

    Ab etwa 1543 gehörte er der Chapel Royal an, dem Hofchor der englischen Krone, und diente nacheinander vier Tudor-Herrschern: Heinrich VIII., Eduard VI., Maria I. und Elisabeth I. Während die Staatsreligion zwischen Katholizismus und Protestantismus hin- und herschwankte, schrieb er für die eine Regentschaft lateinische, für die folgende englische Musik, und er scheint sich aus den religiösen Konflikten um ihn herum herausgehalten zu haben. Um 1552 heiratete er; er lebte in Greenwich.

    1575 verlieh Elisabeth Tallis und seinem früheren Schüler William Byrd das alleinige Recht, mehrstimmige Musik zu drucken, und gemeinsam veröffentlichten die beiden eine Sammlung lateinischer Motetten, die *Cantiones sacrae*. Tallis starb im November 1585 in Greenwich, und Byrd schrieb eine Elegie auf ihn. Kein Bildnis aus seiner Lebenszeit ist erhalten. Seine Musik, von kurzen englischen Anthems bis zu den vierzig Stimmen von *Spem in alium*, erklingt bis heute in Kirchen und Konzertsälen.
  portrait.artist.de: "Niccolò Haym, nach Gerard Vandergucht"
  portrait.title.de: "Thomas Tallis, ein Fantasiebildnis"
  portrait.collection.de: "Stich, wiedergegeben in The Musical Times, 1913"
  # No birthday, birthday_note or birthday_line (birthday: null); portrait.year is a plain string: no de keys.
```

## 3. Decisions

### A. Titles and names

1. **Dvořák title** = `Streichquartett Nr. 12 F-Dur „Amerikanisches“` (nickname as on German editions and CDs, no comma, as `„Aus der Neuen Welt“`); in prose `das *Amerikanische Quartett*`. Alternative: `„Amerikanisches Quartett“` in the title. The English framing („nach Amerika benannt“) is kept as in the English, per the group note.
2. **„the *New World* Symphony“** = `die Sinfonie *Aus der Neuen Welt*`. Alternative: `die 9. Sinfonie`.
3. **Taneyev** = `Sergei Tanejew` (German transliteration); **Glinka Award** = `Glinka-Preis`.
4. **Painting titles**: Robinson *Canal Scene* = `Kanalszene`; Borisov-Musatov *The Emerald Necklace* = `Das Smaragdhalsband` (no established German title found; Russian „Изумрудное ожерелье“); Tintoretto *Paradise* (Louvre) = `Das Paradies`.
5. **Book of Judith** = `Buch Judit` (Loccum spelling, as in German Wikipedia). Alternative: `Buch Judith` (Luther).
6. **English monarchs** in German form (Heinrich VIII., Eduard VI., Maria I., Elisabeth I.), but **„Henry, Prince of Wales“** kept English, as German writing usually does for the title. Alternative: `Heinrich, Prinz von Wales`.
7. **Tallis’ *Lamentations of Jeremiah*** (composer facts) = `*Lamentationes Jeremiae*`, the Latin title of the work. Alternative: `*Klagelieder Jeremias*`. **English anthems** = `englische Anthems` (the German term for the genre).
8. **„an imagined likeness“** (portrait title) = `ein Fantasiebildnis` (art-history term). **„Chapel Royal, the monarch’s own choir“** = `dem Hofchor der englischen Krone` (avoids a masculine `des Monarchen`).

### B. Quotations

9. **Dvořák’s two remarks** were in Czech. I could not find the Czech wording in a source I could open, so they are translated faithfully from the English: „Gott sei Dank! Ich bin zufrieden. Es ging schnell.“ and „sehr Melodisches und Schlichtes“ / „lieben Papa Haydn“. Alternative: paraphrase without quotation marks. A reviewer with the Czech (inscription on the score: reportedly „Díky Pánu Bohu! Jsem spokojen. Šlo to rychle.“) may prefer to check.
10. **Spem in alium text**: the English quotes its full English translation; German gives a gloss without quotation marks („Sinngemäß lautet er: …“), per the group note. The two Latin incipits in the stops stay Latin in quotation marks, each with a German gloss in brackets without quotes. In Rote Fäden the English quotes its gloss („look upon our lowliness“); German quotes the Latin instead and adds the gloss: „Respice humilitatem nostram“, sieh an unsere Niedrigkeit. Alternative: gloss only, without the Latin.
11. **Griffiths’ remark** stays an indirect paraphrase (Konjunktiv), as the English paraphrases.
12. **Wateridge’s story** in reported speech (Konjunktiv I), since it is a story told as a story.

### C. Terms and phrasing

13. **„chant-like phrase“** (Rachmaninow II and IV) = `choralartige Phrase` (German „Choral“ covers Gregorian chant). Alternative: `eine Phrase wie ein Kirchengesang`. **„The hymn“** (Dvořák IV, Hauptgedanken) = `Das Kirchenlied`, with `in der Art eines [[chorale|Chorals]]`.
14. **„chugging“** = `ratternd` / `das Rattern`; **„turns“** = `Doppelschläge` (as g06).
15. **„large cuts“** = `große Striche` (the German performance term); **„complete text“** = `der vollständige Notentext`.
16. **„three-to-a-beat accompaniment“** = `drei Töne auf jeden Schlag` (instead of „Triolen“, for listeners).
17. **Birds**: scarlet tanager = `Scharlachtangare`, red-eyed vireo = `Rotaugenvireo`.
18. **„(check by ear)“** in the I. exposition-repeat stop kept, as `(nach Gehör zu prüfen)`, since the English carries it.
19. **„forty singers, one to each part“** = `in solistischer Besetzung, mit vierzig Stimmen, eine für jede Partie` (avoids `Sänger`); **„The singers were … meant to stand“** = `Der Chor sollte … aufgestellt werden`; listeners = `Publikum`.
20. **„2019–20 season“** = `Saison 2019–2020` (year ranges in full). Alternative: `Saison 2019/20`.
21. **Pentatonic scale** = Begriff `Pentatonik`, in prose also `Fünftonleiter`. Alternative: `pentatonische Tonleiter`.

## 4. Sources

- Dvořák’s remarks: English wording in `content/research/dvorak-string-quartet-12.md` (English Wikipedia) and on the Antonín Dvořák Society site, https://www.antonin-dvorak.cz/en/string-quartet12 (English only; no Czech text given). Czech original not checked.
- Spem in alium: Latin text and its attribution to a Sarum responsory after the Book of Judith (Judit 8,20; 6,19) checked on https://de.wikipedia.org/wiki/Spem_in_alium, which also uses `Buch Judit`, `Henry Frederick Stuart, Prince of Wales` and `Arundel House`. Only the incipit „Spem in alium“ and the line „Respice humilitatem nostram“ are quoted; no published German translation is quoted.
- Not verified: the established German titles of the Borisov-Musatov and Robinson paintings (none found; translated).
