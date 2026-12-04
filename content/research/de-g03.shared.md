# German batch g03: shared additions and decisions

Pieces: `mozart-piano-concerto-23`, `berlioz-symphonie-fantastique`, `beethoven-symphony-9`. Drafts in `content/drafts/de/`. Composer sheet written here: `berlioz` (Beethoven and Mozart already have `names.de`).

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Col legno | Col legno | Mit dem Holz des Bogens auf die Saiten schlagen | Die Saiten werden mit der hölzernen Rückseite des Bogens angeschlagen; das ergibt einen trockenen, klickenden Klang. |
| Dies irae | Dies irae | Mittelalterlicher Totengesang, ein Sinnbild des Todes | Ein mittelalterlicher Gesang aus der Messe für die Verstorbenen. In der Musik wird er als Sinnbild des Todes zitiert. |
| Idée fixe | Idée fixe | Berlioz’ wiederkehrende Melodie, die für eine Person steht | „Fixe Idee“: Berlioz’ Begriff für eine Melodie, die eine Person darstellt und im ganzen Werk wiederkehrt. |
| Recitative | Rezitativ | Musik, die dem freien Rhythmus der Sprache folgt | Musik, die den Rhythmus der Sprache nachahmt, frei und ohne festen Takt. |
| Siciliano | Siciliano | Langsamer, wiegender Tanz im Rhythmus lang-kurz-lang | Ein langsames, wiegendes Stück im 6/8- oder 12/8-Takt mit einem schaukelnden Rhythmus lang-kurz-lang, oft für sanfte oder schwermütige Musik. |

Surface forms used: `[[col legno|Col legno]]` (key written `Col legno` as in the English), `[[Dies irae|Dies irae]]` (neuter: „das Dies irae“), `[[idée fixe|Idée fixe]]`, `[[recitative|Rezitativ]]`, `[[siciliano|Siciliano]]` („im wiegenden Rhythmus eines Siciliano“).

## 2. Composers (DE)

```yaml
- id: berlioz
  names.de: { name: Hector Berlioz, short: Berlioz, short_genitive: Berlioz’ }
  nationality.de: französisch
  facts.born.de: "11. Dezember 1803, La Côte-Saint-André"
  facts.died.de: "8. März 1869, Paris"
  facts.symphonies.de: "Vier, als erste die *Fantastique*"
  facts.best_known_for.de: "*Symphonie fantastique*, *Les Troyens*"
  bio.de: |-
    Berlioz wurde 1803 in La Côte-Saint-André geboren, einer Kleinstadt bei Grenoble, wo sein Vater Arzt war. Man schickte ihn zum Medizinstudium nach Paris, doch er hasste den Seziersaal und verbrachte seine Abende stattdessen in der Oper. Gegen den Willen seiner Familie gab er die Medizin für die Musik auf und trat in das Pariser Conservatoire ein. Anders als die meisten Komponisten wurde er nie ein richtiger Pianist; seine Instrumente waren die Flöte und die Gitarre.

    1827 sah er die irische Schauspielerin Harriet Smithson als Ophelia und als Julia und verliebte sich besessen in sie. Diese Leidenschaft floss in die *Symphonie fantastique* von 1830, ein Werk der [[programme music|Programmmusik]] über die Liebe eines Künstlers, seine Opiumträume und einen albtraumhaften Hexensabbat; die Geliebte wird darin durch eine wiederkehrende Melodie dargestellt, die [[idée fixe|Idée fixe]]. Berlioz lernte Harriet schließlich tatsächlich kennen und heiratete sie, doch die Ehe war unglücklich.

    Berlioz dachte in Klang und Farbe, und sein Buch über die Instrumentation war über Generationen hinweg eine Schule des Komponierens. In Frankreich wurde er oft missverstanden und verdiente einen großen Teil seines Lebensunterhalts als Musikkritiker, während ihn das Publikum in Deutschland, Russland und England als Dirigenten feierte. Seine epische Oper *Les Troyens* wurde zu seinen Lebzeiten nie vollständig aufgeführt. Er starb 1869 in Paris.
  birthday_note.de: "Berlioz war 26, als die *Symphonie fantastique* entstand: eine Liebesgeschichte, erzählt mit Harfen, Kirchenglocken und einem Hexentanz über den alten Gesang des *Dies irae*. Fast zwei Jahrhunderte später klingt das Werk noch immer wild."
  birthday_line.de: "An diesem Tag im Jahr 1803 in La Côte-Saint-André geboren."
  portrait.title.de: "Bildnis Hector Berlioz’"
  portrait.collection.de: "Musée d’Orsay, Paris"
  # portrait.artist is a plain string (Gustave Courbet): no de key.
```

## 3. Decisions

### Beethoven 9

1. **Title without the nickname:** `Sinfonie Nr. 9 d-Moll` (German programmes and German Wikipedia use no nickname; „Choral“ has no German equivalent). Alternative: `Sinfonie Nr. 9 d-Moll mit Schlusschor` (from Beethoven’s title „Sinfonie mit Schlußchor über Schillers Ode: An die Freude“).
2. **Sung text quoted from Schiller/Beethoven, modern spelling** (Brahms rule: `muss` for `muß`): „O Freunde, nicht diese Töne!“, „vor Gott“, „Seid umschlungen, Millionen!“, „Über Sternen muss er wohnen.“ The English „Above the stars he must dwell“ matches the line „Über Sternen muss er wohnen“ (the hushed high passage), not „Brüder, überm Sternenzelt …“. Alternative: `muß` as in the score.
3. **„Ode to Joy“** = the poem’s title „An die Freude“ („Friedrich Schillers Gedicht „An die Freude““; stop ≈ 7:20 „Die Ode „An die Freude“ beginnt“). Alternative: the colloquial „Ode an die Freude“.
4. **„terror fanfare“** = „Schreckensfanfare“, Wagner’s German term, from which the English derives.
5. **„the joy theme / the joy tune“** = „das Freudenthema“ / „die Freudenmelodie“ (German Wikipedia uses „Freudenthema“).
6. **Movements table, IV:** key „d-Moll, dann D-Dur“ (alternative „d-Moll – D-Dur“), metre „wechselnd“, „(choral finale)“ = „(Chorfinale)“. Heading `### IV. Finale` as in the English.
7. **„A double fugue“** = „Eine [[fugue|Fuge]] über beide Themen“, because „Doppel-[[fugue|Fuge]]“ would be a hyphen compound with a link; alternative: unlinked „Doppelfuge“ would drop a link.
8. **„a solo baritone“, „a tenor sings“** = „der Solobariton“, „der Solotenor“ (the parts, as in set 1).
9. **„As in the Fifth“** = „Wie in der Fünften“ (ordinal rule: capitalised when the noun is dropped).
10. **Runge painting:** „Der Morgen (erste Fassung), auch „Der kleine Morgen“ genannt“ (museum title plus the name German Wikipedia gives, lower-case „kleine“). Alternative: museum title only.

### Berlioz

11. **Movement titles stay French**, German gloss in the table only (La Mer rule): „Ein Ball“, „Szene auf dem Lande“, „Der Gang zum Richtplatz“ (German Wikipedia), „Traum einer Hexensabbatnacht“ (German Wikipedia just says „Hexensabbat“; alternative „Traum einer Sabbatnacht“, closer to the French). Typographic apostrophe in „Songe d’une nuit du sabbat“.
12. **Programme quotations rendered from Berlioz’s French**, not from the English (as Vivaldi’s sonnet in set 2): III „Doch wenn sie ihn betröge!“ (French „Mais si elle le trompait !“, third person; the English has first person „What if she is deceiving me?“); IV „Ein letzter Gedanke an die Liebe“ („une dernière pensée d’amour“). Alternative: first person as in the English („Und wenn sie mich betrügt?“).
13. **„Berlioz marks this "religiously"“** = „Berlioz schreibt hier *Religiosamente* vor“, the score marking (italic like *Maggiore* in Beethoven 3). Alternative: „Berlioz schreibt hier „religiös“ vor“.
14. **„Idée fixe“ capitalised** as a German noun (Duden); German Wikipedia writes lower-case italic *idée fixe*. Glossary headword the same.
15. **„Muffled drums“ (IV)** = „Gedämpfte Paukenschläge“ (orchestral drums = Pauken; Berlioz’s are timpani); „jig“ (V) = „Hüpftanz“, alternative „Gigue“.
16. **„the players tap the strings“** = passive „Die Saiten werden … angeschlagen“ (no generic masculine „Spieler“).
17. **Goya:** „Der Hexensabbat oder Der große Ziegenbock“ (German Wikipedia, „Schwarze Gemälde“: „Der Hexensabbat (Der große Ziegenbock)“); year kept 1820–1823 as in the English (German Wikipedia gives 1819–1823).
18. **Composer sheet:** *Les Troyens* kept French (alternative *Die Trojaner*, the German title sometimes used); `short_genitive` „Berlioz’“; portrait „Bildnis Hector Berlioz’“ (Mozart pattern); „Ophelia und Julia“ (German Shakespeare names); „his book on orchestration was studied by composers for generations“ = „war über Generationen hinweg eine Schule des Komponierens“, to avoid the generic masculine „Komponisten“ (though „Anders als die meisten Komponisten“ stays in ¶1, where it is a comparison). `facts.symphonies` „Vier, als erste die *Fantastique*“.

### Mozart 23

19. **„his Lent subscription concerts“** = „Subskriptionskonzerte der Fastenzeit“; *The Marriage of Figaro* inflected: „mitten in der Arbeit an der *Hochzeit des Figaro*“.
20. **Bold title „Mozart's own word.“** = „Mozarts eigenes Wort.“; „Spotify’s track list“ = „Titelliste bei Spotify“.
21. **„F-sharp minor.“ as a bold title** stays lower case, „**fis-Moll.**“ (a capital F would read as Fis). Alternative: „**Die Tonart fis-Moll.**“
22. **Gainsborough:** „Mr. und Mrs. William Hallett („Der Morgenspaziergang“)“ (the usual German title of *The Morning Walk*); collection „National Gallery, London“ unchanged.
23. **„the opening tutti“** = „Das [[tutti|Tutti]] zu Beginn“ (no „Anfangs-[[tutti|Tutti]]“ compound).

### All three

24. `composer_display` placed after `form`, per the updated brief; yaml comments kept as in the English.

## 4. Sources

- **Schiller/Beethoven text (Beethoven 9):** German Wikipedia, „9. Sinfonie (Beethoven)“, sung text as set by Beethoven (wikitext via `action=raw`): https://de.wikipedia.org/wiki/9._Sinfonie_(Beethoven) — „O Freunde, nicht diese Töne!“, „Und der Cherub steht vor Gott.“, „Seid umschlungen, Millionen!“, „Über Sternen muß er wohnen.“ (modernised to „muss“). The same article names the poem „An die Freude“.
- **„Schreckensfanfare“:** attributed to Wagner in programme notes, e.g. The Cleveland Orchestra, „Symphony No. 9“: https://clevelandorchestra.com/discover/archives/prometheus-project/symphony-no-9 (Wagner’s own text not checked).
- **Berlioz programme (French):** French Wikipedia, „Symphonie fantastique“, section with Berlioz’s programme: https://fr.wikipedia.org/wiki/Symphonie_fantastique — „Mais si elle le trompait !…“ (III), „comme une dernière pensée d’amour interrompue par le coup fatal“ (IV). German renderings are mine.
- **German movement titles (Berlioz):** German Wikipedia, „Symphonie fantastique“: https://de.wikipedia.org/wiki/Symphonie_fantastique
- **„Religiosamente“:** Pearson A-level set-work guide (Religiosamente ending, bar 511): https://qualifications.pearson.com/content/dam/pdf/A%20Level/Music/2016/teaching-and-learning-materials/A_level_Berlioz_Fantastique_set_work_support_guide.pdf (not checked against a score).
- **Paintings:** German Wikipedia „Schwarze Gemälde“ (Goya): https://de.wikipedia.org/wiki/Schwarze_Gem%C3%A4lde ; „Der Morgen (Gemälde)“ (Runge, „Der kleine Morgen“, Hamburger Kunsthalle): https://de.wikipedia.org/wiki/Der_Morgen_(Gem%C3%A4lde). Gainsborough’s German title „Der Morgenspaziergang“ not confirmed by a German source.
- No German speakers are quoted in the Mozart piece (Schiff is paraphrased, as in the English).
