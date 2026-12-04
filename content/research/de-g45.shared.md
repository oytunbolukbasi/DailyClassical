# German batch, group g45: shared additions and decisions

Pieces: `haydn-string-quartet-op-33-2`, `haydn-string-quartet-op-76-3`, `haydn-string-quartet-op-76-4`. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py` prints ✓ for all three; glossary keys appear in the same order as in the English files.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |

No new rows: every key the three pieces use (scherzo, sonata form, exposition, development, recapitulation, trio, rondo, pedal note, variation, coda, minuet, drone) is already in `content/de/glossary.md`.

## 2. Composers (DE)

None (Haydn's sheet was written by g12 and is merged).

## 3. Decisions

1. **Titles** follow the Corelli model (opus in the title, Hob. in `catalogue`): „Streichquartett Es-Dur op. 33 Nr. 2 „Der Scherz““, „Streichquartett C-Dur op. 76 Nr. 3 „Kaiserquartett““, „Streichquartett B-Dur op. 76 Nr. 4 „Sonnenaufgang““; `catalogue: Hob. III:38 / III:77 / III:78`. Alternative: `catalogue: op. 33 Nr. 2` and Hob. dropped (but the English stores Hob.).
2. **„The English nickname "The Joke" came later“** = „Der Beiname „Der Scherz“ (englisch „The Joke“) kam erst später auf.“ The English remark is about the English name, so it is kept in parentheses; the German reader gets the German nickname first. Alternative: drop the English name entirely.
3. **Haydn's letter** quoted in his German: „auf eine ganz neue besondere Art“ (letter to Prince Oettingen-Wallerstein, 3 Dec. 1781: „sie sind auf eine gantz neue besondere Art“), modern spelling „ganz“ for „gantz“, as g12 modernised Griesinger's „mußte“. Alternative: Haydn's spelling „gantz“. The letters differ slightly (Lavater: „von einer Neue, gantz besonderer Art“); the Wallerstein wording is the one that matches the English.
4. **„outlived the empire“** = „überlebte die Habsburgermonarchie“: „das Kaiserreich“ would make German readers think of 1871–1918. Alternative: „überdauerte das Kaisertum“.
5. **National anthem** kept exactly as the English: „Mit einem neuen Text aus dem Jahr 1841 wurde sie zur Melodie der deutschen Nationalhymne, die bis heute gesungen wird.“ Hoffmann von Fallersleben, *Das Lied der Deutschen* and the third-stanza detail are not added; Haschka is not named (the English does not name him).
6. **English gloss** („God save Franz the Emperor“) dropped after *Gott erhalte Franz den Kaiser* (rule: English glosses of German words are dropped). *God Save the King* stays English, italic as in the English.
7. **„one scholar“** (Somfai) = „Ein Musikwissenschaftler“ (one named man). **„his servant“** (Elssler) = „sein Diener“.
8. **„Christmas Day 1781“** = „am ersten Weihnachtsfeiertag 1781“; „the visiting Grand Duke“ = „der damals zu Besuch in Wien war“.
9. **Players → Instrumente** throughout („die vier Instrumente“, „von Instrument zu Instrument“) to avoid the generic masculine „Spieler“; the village fiddler stays „Dorfgeiger“ (an image, not a person in the room).
10. **„Haydn's humour is in the timing“** = „Haydns Humor lebt vom richtigen Zeitpunkt“ (avoids the Anglicism „Timing“).
11. **„its setting grows“** (op. 33/2 III) = „was wächst, ist das, was sie umgibt“, avoiding „Satz“ (homonym rule).
12. **„A held pause“** (op. 76/4 I, coda) = „Ein langes Innehalten“, not the technical „Fermate“.
13. **„breaks into quick, rippling figures“** = „geht in schnelle, perlende Figuren über“ (avoids „bricht … aus“ from the calque list).
14. **Op. 76/3 hook** rephrased as a full sentence: „Haydns Hymne für den Kaiser wandert von einem Instrument zum nächsten.“ Alternative: participle fragment („… weitergereicht“).
15. **Op. 76/3 pairing note**: „– die Welt der Habsburger …“ with a dash instead of the English comma apposition (no „: “ in the yaml value).
16. **Paintings**: Chardin „Seifenblasen“ (established German title); Brand „Laxenburg vom Münkendorfer Lusthaus gegen Südwest“ (the Belvedere's own German title), collection „Belvedere, Wien“; Cole „Sonnenaufgang in den Catskills“ (faithful translation, no established German title). Years `um 1733–1734`, `1758`, `1826`.
17. **„Tannhäuser“ quartet** = „Tannhäuser-Quartett“; the opera's title is not added (the English says only „Wagner's opera“).
18. **„mezza voce“** kept in quotation marks as in the English (not italic: italics are for titles and dynamics only).
19. **Ensemble names in prose** as in the English text („Das Doric Quartet“, „Takács Quartet“); „founding leader“ = „Gábor Takács-Nagy, dem Primarius der Gründungsbesetzung“.

## 4. Sources

- Haydn's letters of 3 December 1781 (original German, after Bartha's edition of the letters), as reproduced in „More than a Sales Pitch: Appendix“, Clark University music research: https://wordpress.clarku.edu/musicresearch/more-than-a-sales-pitch-on-haydns-op-33-quartets/more-than-a-sales-pitch-appendix-2/ — Wallerstein: „sie sind auf eine gantz neue besondere Art, denn seit 10 Jahren habe ich Keine geschrieben“.
- *Gott erhalte Franz den Kaiser*: only the title is quoted (no sung lines). Title, first performance (12 February 1797, Burgtheater) and the link to the anthem checked in German Wikipedia, „Gott erhalte Franz den Kaiser“: https://de.wikipedia.org/wiki/Gott_erhalte_Franz_den_Kaiser
- Brand painting title: Belvedere collection, https://sammlung.belvedere.at/objects/8375/laxenburg-vom-munkendorfer-lusthaus-gegen-sudwest (as recorded in `content/research/haydn-string-quartet-op-76-3.md` and `content/paintings.yaml`).
- „Tannhäuser“ nickname: `content/research/haydn-string-quartet-op-76-4.md` (de.wikipedia, citing Renner, *Reclams Kammermusikführer*).

## Source errors

None found in the English files.
