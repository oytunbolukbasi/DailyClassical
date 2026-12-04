# German batch, group g01: shared additions and decisions

Pieces: `mozart-symphony-40`, `beethoven-piano-sonata-8`, `beethoven-symphony-5`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Canon | Kanon | Eine Melodie, die sich selbst nachjagt | Ein Instrument spielt eine Melodie, und ein anderes folgt einen Moment später mit derselben Melodie, wie bei „Bruder Jakob“. |
| Cantabile | Cantabile | Weich und ausdrucksvoll, wie gesungen | „Singend“: weich und ausdrucksvoll gespielt, wie eine Stimme. |
| Major | Dur | Tongeschlecht mit hellem, gefestigtem Klang | Das Tongeschlecht, das meist hell oder gefestigt klingt. Sein dunkleres Gegenstück ist Moll. |
| Minuet | Menuett | Eleganter Tanz des 18. Jahrhunderts im Dreiertakt | Ein eleganter Tanz des 18. Jahrhunderts im Dreiertakt; in klassischen Sinfonien meist der dritte Satz. |
| Sustain pedal | Haltepedal | Das Klavierpedal, das Töne nach dem Loslassen klingen lässt | Das rechte Pedal des Klaviers. Es hebt die Dämpfer von den Saiten, sodass die Töne weiterklingen, nachdem die Tasten losgelassen wurden, und ineinander verschwimmen. |
| Tremolo | Tremolo | Rasches Flirren zwischen zwei Tönen oder auf einem | Ein rascher Wechsel zwischen zwei Tönen oder die schnelle Wiederholung eines einzigen Tons; das ergibt einen flirrenden oder grollenden Klang. Auf dem Klavier ist das oft eine Oktave in der linken Hand. |

Surface forms used: `[[major|Dur]]` („in Dur“), `[[minuet|Menuett]]`, `[[canon|Kanon]]` („im Kanon“), `[[tremolo|Tremolo]]` („im Tremolo“, fixed frame like Pizzicato), `[[cantabile|cantabile]]` (lower-case adverb, „cantabile gespielt“, like `[[divisi|divisi]]`), `[[sustain pedal|Haltepedal]]`.

## 2. Composers (DE)

None (Mozart and Beethoven already have `names.de`).

## 3. Decisions

1. **Sustain pedal = „Haltepedal“**, the listener-friendly name. Alternatives: „Dämpferpedal“ / „Fortepedal“ (more technical; „Haltepedal“ is sometimes confused with the sostenuto pedal, „Tonhaltepedal“).
2. **Canon simile** „like a round“ = „wie bei „Bruder Jakob““, because in German a round *is* a Kanon. Alternative: drop the simile („… mit derselben Melodie, zeitversetzt“).
3. **„Pathétique … not pitiful“** (sonata, Überblick) = „nicht „pathetisch“ im heutigen, abschätzigen Sinn“, same wording as `tchaikovsky-symphony-6`. Alternative: „nicht kläglich“.
4. **Moscheles’ teacher and „eccentric“**: Moscheles wrote this account in English (his 1841 edition of Schindler), so there is no German original to quote; paraphrased without quotation marks: „Sein Lehrer warnte ihn vor so exzentrischer Musik.“ Alternative: „exzentrisch“ in quotation marks as a translated word.
5. **„One player, three layers“ / „how one player can hold three layers together“** (sonata II, Rote Fäden) = „Zwei Hände, drei Schichten“ / „So können zwei Hände drei Schichten zusammenhalten“, to avoid the generic masculine „ein Spieler“. Alternative: „Ein Instrument, drei Schichten“.
6. **„Some pianists, András Schiff among them“** = „Manche Interpretationen, etwa die von András Schiff“ (neutral noun first). Alternative: „Manche, darunter András Schiff“.
7. **„the tune comes back three times“** (sonata II summary) = „Die Melodie erscheint dreimal“: the stops show three statements in all (0:00, 2:05, 3:40), and „kehrt dreimal wieder“ would mean four.
8. **Grace notes / „a little flick“** (sonata I): „mit kleinen Vorschlägen“ in Hauptgedanken (the English names them), „mit einem blitzschnellen Ton davor“ in the sound column.
9. **„middle C“** = „das mittlere C“ (piano-teaching usage). Alternative: „das eingestrichene c“ (correct but technical).
10. **„The minor key holds.“** (Mozart Rote Fäden) = „Moll behält das letzte Wort.“; „Drama without drums“ = „Dramatik ohne Pauken“ (drums = Pauken rule).
11. **„a race that refuses a happy ending“** = „ein Wettlauf, der kein glückliches Ende zulässt“; „an uneasy calm“ = „eine beklommene Ruhe“ (avoids „unruhige Ruhe“).
12. **Stop labels not in §6.7a:** „Middle“ = „Mitte“, „After the climax“ = „Nach dem Höhepunkt“, „Shortly after“ = „Kurz danach“, „Last 2 minutes“ = „Letzte 2 Minuten“ (digits, as „Letzte 40 Sekunden“).
13. **„A stretch of fugato“** = „Ein [[fugato|Fugato]]“ (no hyphen compound or „Strecke“).
14. **„The Grave introduction“** = „Die Grave-Einleitung“ (Henle’s spelling); the Grave in prose as „das Grave“.
15. **Paintings.** Vernet „Schiffbruch auf stürmischer See“ (faithful translation; no established German title found); David „Der Tod des Sokrates“ (established); Turner „Schneesturm: Hannibal und sein Heer überqueren die Alpen“ (the common German rendering; Tate has no German title), year „ausgestellt 1812“.
16. **pairing_note Turner** „painted within four years of the symphony“ = „Turner malte das Bild höchstens vier Jahre nach der Sinfonie“ (1808 → 1812).
17. **`composer_display`** placed after `form`, as in all published German files (the brief says „after `composer`“). yaml comments kept as in the English file.

## 4. Sources

- No sung texts in this group.
- Pathétique: G. Henle Verlag, Vorwort to HN 1348 (Gertsch/Perahia, 2018), https://www.henle.de/media/fc/b2/b2/1697725861/1348-1697725860-sync.pdf : confirms the title *Grande Sonate pathétique* given by Beethoven, the AmZ review of 19 February 1800 (the Grave „den feurigen Allegrosatz … bisweilen unterbricht“; not quoted in the draft because the English does not quote it).
- Moscheles: his own English account in his edition of Schindler’s *Life of Beethoven* (Project Gutenberg 39093), cited in `content/research/beethoven-piano-sonata-8.md`; no German wording found (searched for *Aus Moscheles’ Leben*), hence the paraphrase (decision 4).
- Turner title: German renderings in Wikimedia metadata and Tate page N00490 (English title only), https://www.tate.org.uk/art/artworks/turner-snow-storm-hannibal-and-his-army-crossing-the-alps-n00490
