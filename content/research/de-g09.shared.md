# German batch, group g09: shared additions

Pieces: `beethoven-piano-sonata-23`, `mendelssohn-violin-concerto`, `allegri-miserere`. Drafts in `content/drafts/de/`. Translated from the English files following §6.7a of `project-knowledge/project_information.md`.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Attacca | Attacca | Ohne Pause direkt weiter in den nächsten Satz | Italienisch für „greif an“: Der nächste Satz beginnt sofort, ohne Unterbrechung, sodass beide wie ein einziges, zusammenhängendes Stück klingen. |
| Plainchant | Gregorianischer Gesang | Alter, unbegleiteter Kirchengesang in freiem Rhythmus | Die alte Melodik der westlichen Kirche, ohne Begleitung in einem freien, sprachnahen Rhythmus gesungen, von einer Stimme oder von vielen im Unisono. Auch Gregorianischer Choral oder Gregorianik genannt. |

Surface forms used: `[[attacca|attacca]]` (lower case, as an Italian performance word in the sentence), `[[plainchant|gregorianischem Gesang]]` (adjective lower case in running text, Duden usage).

## 2. Composers (DE)

```yaml
- id: mendelssohn
  names.de: { name: Felix Mendelssohn Bartholdy, short: Mendelssohn, short_genitive: Mendelssohns }
  nationality.de: deutsch
  facts.born.de: "3. Februar 1809, Hamburg"
  facts.died.de: "4. November 1847, Leipzig"
  facts.symphonies.de: "Fünf nummerierte, dazu 13 frühe Streichersinfonien"
  facts.best_known_for.de: "Violinkonzert, *Ein Sommernachtstraum*, *Lieder ohne Worte*"
  bio.de: |-
    Mendelssohn wurde 1809 in Hamburg in eine wohlhabende, gebildete Familie geboren; sein Großvater war der jüdische Philosoph Moses Mendelssohn. Als er zwei Jahre alt war, zog die Familie nach Berlin, die Kinder wurden protestantisch getauft, und die Eltern fügten später den Namen Bartholdy hinzu. Felix und seine ältere Schwester Fanny, selbst eine begabte Komponistin, wuchsen umgeben von Musik auf. Mit 16 schrieb er sein Streichoktett, mit 17 die Ouvertüre zu *Ein Sommernachtstraum*.

    1829, mit 20 Jahren, dirigierte er in Berlin Bachs *Matthäus-Passion*; die Aufführung trug dazu bei, Bachs Musik ins Konzertleben zurückzuholen. Er reiste viel, nach Italien und immer wieder nach Großbritannien, und die Reisen schenkten ihm die *Italienische* Sinfonie, die *Schottische* Sinfonie und die Ouvertüre *Die Hebriden*, angeregt von der Fingalshöhle. 1835 wurde er Leiter des Gewandhausorchesters in Leipzig, und 1843 gründete er das Leipziger Konservatorium.

    Als Komponist, Dirigent, Pianist und Organisator arbeitete er in rasendem Tempo. Sein Oratorium *Elias* wurde 1846 in Birmingham uraufgeführt. Im Mai 1847 starb plötzlich seine Schwester Fanny, und keine sechs Monate später, am 4. November, starb er selbst in Leipzig nach mehreren Schlaganfällen, mit 38 Jahren. Später im Jahrhundert geriet seine geschliffene, lichtdurchflutete Musik aus der Mode, zum Teil wegen des Antisemitismus; doch Werke wie das Violinkonzert verschwanden nie aus den Konzertsälen.
  birthday_note.de: "Auf einer Reise zu den schottischen Inseln schickte Mendelssohn 1829 einen Brief nach Hause, in dem ein paar Takte Musik standen: der Anfang der späteren Ouvertüre *Die Hebriden*. Diese Takte hören Sie in den ersten Sekunden des Werks."
  birthday_line.de: "An diesem Tag im Jahr 1809 in Hamburg geboren."
  portrait.title.de: "Felix Mendelssohn Bartholdy"
  portrait.collection.de: "Staatsbibliothek zu Berlin"
  # portrait.artist is a plain string (Theodor Hildebrandt): no de key.
```

```yaml
- id: allegri
  names.de: { name: Gregorio Allegri, short: Allegri, short_genitive: Allegris }
  nationality.de: italienisch
  facts.born.de: "um 1582, Rom"
  facts.died.de: "17. Februar 1652, Rom"
  facts.symphonies.de: "Keine"
  facts.best_known_for.de: "*Miserere*, geistliche Chormusik"
  bio.de: |-
    Allegri wurde um 1582 in Rom geboren und wuchs dort als Chorknabe an San Luigi dei Francesi auf, der Kirche der französischen Gemeinde, wo er bei dem Komponisten Giovanni Bernardino Nanino lernte. Er war für den geistlichen Stand bestimmt und hatte einige Jahre lang ein Amt am Dom von Fermo in Mittelitalien inne; dort schrieb er zahlreiche Motetten und andere geistliche Werke.

    Seine Musik fiel Papst Urban VIII. auf, und am 6. Dezember 1629 trat Allegri als Sänger in den Chor der Sixtinischen Kapelle ein, dem er bis an sein Lebensende angehörte. Er veröffentlichte Sammlungen geistlicher Konzerte und Motetten und schrieb Messen, Vertonungen der Klagelieder des Jeremia und ein wenig Musik für Streicher; eines dieser Stücke druckte der Gelehrte Athanasius Kircher in seinem großen Buch über die Musik, *Musurgia universalis* (1650). In Erinnerung blieb er als gütiger Mann, der Armen und Gefangenen großzügig half.

    Er starb im Februar 1652 in Rom. Sein Ruhm beruht fast ganz auf einem einzigen Werk, dem *Miserere*, das er in den 1630er-Jahren für die Gottesdienste der Karwoche in der Sixtinischen Kapelle schrieb. Generationen lang sangen die päpstlichen Sänger das Werk mit eigenen Verzierungen, die nur mündlich weitergegeben wurden, und die Musik umgab bald eine Aura des Geheimnisses. Die Geschichte, der vierzehnjährige Mozart habe das *Miserere* 1770 aus dem Gedächtnis niedergeschrieben, machte es in ganz Europa berühmt, und Aufnahmen des 20. Jahrhunderts machten seine schwebende Sopranlinie zu einem der bekanntesten Klänge der Chormusik.
  portrait.artist.de: "Anonym, nach Francesco Faraone Aquila"
  portrait.title.de: "Bildnis Gregorio Allegris"
  portrait.collection.de: "Bibliothèque nationale de France, Paris"
  # birthday is null: no birthday_note / birthday_line. portrait.year is null.
```

## 3. Decisions

- Mendelssohn `names.de.name` = „Felix Mendelssohn Bartholdy“ (German concert-programme and Henle usage; also the portrait title), `short` „Mendelssohn“, genitive „Mendelssohns“; so `composer_display` in the concerto is „Felix Mendelssohn Bartholdy“. Alternative: „Felix Mendelssohn“, mirroring the English.
- Mendelssohn’s letter to David (30 July 1838) quoted in his own German, „eins in E-moll steckt mir im Kopfe, dessen Anfang mir keine Ruhe läßt“, with the source’s spelling („E-moll“, „läßt“) kept inside the quotation; introduced by „schrieb Mendelssohn ihm von einem Violinkonzert:“. Alternative: paraphrase without quotation marks, as the English does.
- „Mutter was 17“ = „Anne-Sophie Mutter war 17“: the bare surname reads as the noun „Mutter“ (mother) at the start of a German sentence. Alternative: „Die Geigerin war 17“.
- "The soloist is suddenly the accompanist" = „Plötzlich begleitet das Solo“ (neutral noun, §6.7a People); "Heifetz, in the alternative recording" = „in der alternativen Aufnahme“.
- "bounced across the strings" (ricochet / spiccato arpeggios) = „mit springendem Bogen“; "bouncing arpeggios" = „springende Arpeggien“ (unlinked, as in the English).
- Mendelssohn’s works: *Lieder ohne Worte*, *Ein Sommernachtstraum* (the finale’s „Elfenmusik zum *Sommernachtstraum*“), *Die Hebriden*, *Elias*, *Matthäus-Passion*, *Italienische* / *Schottische* Sinfonie (italic adjective + plain noun, as the English). „Streichersinfonien“ for "string symphonies".
- Appassionata gloss: „die Leidenschaftliche“ (the Italian is a feminine adjective, „die leidenschaftliche [Sonate]“) for the English "impassioned"; the point that the title is a publisher’s (four-hand arrangement, 1838) and not Beethoven’s is kept. Title `Klaviersonate Nr. 23 f-Moll „Appassionata“`, on the pattern of „Mondscheinsonate“ but with the Italian nickname, which is the German usage too.
- Appassionata Überblick: "dedicated to his friend Count Franz von Brunsvik" = „mit einer Widmung an seinen Freund, den Grafen Franz von Brunsvik“; the sentence order avoids a sentence-initial „Sie“ (the sonata). "No pause." (bold extra label in II) = „**Ohne Pause.**“; "in the score" = „im Notentext“ (piano music).
- "hymn"/"hymn-like" = „Hymnus“ / „hymnisch“ / „hymnische Weise“, never „Choral“, which is the glossary headword for *chorale* and would suggest a link.
- Psalm 51 in the Miserere Überblick: Latin incipit plus Luther’s wording as the gloss, „Miserere mei, Deus“ („Gott, sei mir gnädig“), for the English "Have mercy on me, O God". Luther numbering does not change the psalm number (51 in Luther and KJV; 50 only in the Vulgate). Alternative: Luther’s words alone.
- Plainchant: Begriff „Gregorianischer Gesang“, in prose „gregorianischer Gesang“, „gregorianisch gesungen“, „Gregorianik“ (in the stop "choir, chant, quartet, chant"); "the chanted verses" = „die gregorianischen Verse“. Not „Gregorianischer Choral“ as the headword, to keep it apart from *Chorale* = „Choral“. Alternative: „Gregorianischer Choral“ (the most common German term).
- Attacca etymology kept from the English ("Italian for 'attack'") as „greif an“; strictly *attaccare* also means „anschließen“. Alternative: „Italienisch für ‚schließ an‘“.
- Mozart and the Miserere: the English does not quote Leopold Mozart’s letter (14 April 1770), so the German paraphrases it without quotation marks; no German wording was added. "Historians doubt" = „Die Forschung bezweifelt“.
- "top C" = „hohes C“; "the Pope’s choir" = „Chor des Papstes“; "Holy Week" = „Karwoche“; "papal singers" kept as „päpstlichen Sänger“ (the papal choir was all male, so no generic masculine for a mixed group); "the decoration that singers added over generations" = „die über Generationen von Sängern hinzugefügt wurden“.
- Paintings: Dahl „Ausbruch des Vesuvs“ (no established German title found; faithful translation of the Met’s "An Eruption of Vesuvius"); Menzel „Das Balkonzimmer“ (original title); Ingres „Papst Pius VII. in der Sixtinischen Kapelle“. Michelangelo’s *Last Judgment* in the yaml pairing note = „Michelangelos Jüngstes Gericht“ (no italics, as the English yaml).
- Allegri portrait: "Anonymous, after Francesco Faraone Aquila" = „Anonym, nach Francesco Faraone Aquila“; "Portrait of Gregorio Allegri" = „Bildnis Gregorio Allegris“. „Lamentations of Jeremiah“ = „Klagelieder des Jeremia“ (Luther’s book name); alternative „Lamentationen“.

## 4. Sources

- Mendelssohn to Ferdinand David, Berlin, 30 July 1838: „Ich möchte Dir wohl auch ein Violin-Conzert machen für nächsten Winter; eins in E-moll steckt mir im Kopfe, dessen Anfang mir keine Ruhe läßt.“ Quoted in Ullrich Scheideler’s Vorwort to G. Henle Verlag’s Urtext edition of the concerto (HN 720, Berlin 2003), https://www.henle.de/media/6d/a9/de/1690886062/0720-1690886062-sync.pdf (opened and read). The same Vorwort confirms the autograph date 16 September 1844, the premiere on 13 March 1845 and David’s work on the solo part. Not checked against the letter edition (*Sämtliche Briefe*) itself.
- Psalm 51,3, Lutherbibel 2017: „Gott, sei mir gnädig nach deiner Güte …“, https://www.bibleserver.com/LUT/Psalm51. The Latin incipit „Miserere mei, Deus“ as in the English file and the work’s title.
- Leopold Mozart’s letter of 14 April 1770 (the Miserere story) is not quoted; source as in `content/research/allegri-miserere.md`.
- No other German or Latin text is quoted in the three drafts.
