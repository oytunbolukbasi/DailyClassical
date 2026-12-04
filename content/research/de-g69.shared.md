# German batch g69: shared

Pieces: mozart-requiem, mozart-sinfonia-concertante-k364, mozart-symphony-38. Drafts in `content/drafts/de/`. `python3 content/research/check-de.py mozart-requiem mozart-sinfonia-concertante-k364 mozart-symphony-38` prints ✓ for all three; glossary keys appear in the same order as in the English files.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Basset horn | Bassetthorn | Tiefe Klarinette mit weichem, dunklem, verschleiertem Ton | Ein Instrument der Klarinettenfamilie, tiefer als die gewöhnliche Klarinette, mit geknicktem Korpus und weichem, dunklem Klang. Mozart setzte ein Paar davon im Requiem und in Musik für seine Freimaurerloge ein. |
| Sinfonia concertante | Sinfonia concertante | Sinfonieähnliches Werk mit mehreren Soloinstrumenten | Ein Werk für zwei oder mehr Soloinstrumente und Orchester, zwischen Sinfonie und Konzert; in den 1770er-Jahren in Paris große Mode. |

Surface forms used: `[[basset horn|Bassetthörner]]` (Requiem I), `[[sinfonia concertante|Sinfonia concertante]]` (KV 364, Überblick). All other keys (requiem, syncopation, plainchant, fugue, chromatic scale, tremolo, unison, obbligato, hemiola, canon, homophony, scordatura, sonata form, crescendo, development, recapitulation, cadenza, minuet, pedal note, exposition, counterpoint, coda) are already in `content/de/glossary.md`.

## 2. Composers (DE)

None (Mozart is done).

## 3. Decisions

- Requiem title „Requiem d-Moll“, as `salieri-requiem` („Requiem c-Moll“). Movement headings keep the English file's Latin incipits; only "Lacrimosa and Amen sketch" is translated („Lacrimosa und Amen-Skizze“). Prose uses „Sequenz“ and „Offertorium“. Alternative: headings „Sequenz: Dies irae“, „Offertorium: Domine Jesu“ (would add words the English heading does not have).
- Requiem Latin: spellings as in the English file (j-forms Jesu, judex, majestatis; „tamquam“; „Lacrimosa“), except Sanctus „Pleni sunt coeli“ (English „caeli“), because the score and en.wikipedia's text of Mozart's Requiem print „coeli“. „Hosanna in excelsis“ kept as in the English; the Süßmayr score probably reads „Osanna“, not verified. Alternative: „caeli“ as the English.
- Requiem glosses: summaries that quote an English rendering quote the German rendering in the same place, without the Latin (as `salieri-requiem`); German glosses follow the traditional liturgical wording and `salieri-requiem` where texts overlap („Herr, gib ihnen die ewige Ruhe …“, „Dir gebührt ein Loblied, Gott, in Zion“, „Lamm Gottes, du nimmst hinweg …“, „Gepriesen sei, der da kommt …“, „denn du bist gütig“ for *quia pius es*, though the English says "merciful"). Alternative: „Latein: … (deutsch: …)“ labels, heavier.
- Tuba mirum: the English's remark ("in German the same word, *Posaune*, means both") is adapted for German readers: „Die Posaune des Jüngsten Tages erklingt hier als Soloposaune; das deutsche Wort *Posaune* meint beides, das Signal des Jüngsten Gerichts und das Instrument im Orchester.“ The gloss of *tuba* is „Posaune“ (as `salieri-requiem`). Alternative: literal „Die Trompete des Jüngsten Tages ist eine Soloposaune …“.
- „Gehilfe“ for "assistant" (hook, Überblick „Schüler und Gehilfe“); alternative „Assistent“ (anglicism-adjacent, anachronistic).
- Händel's model: „Händels Trauermusik für Königin Caroline (1737)“; alternative: the English title *Funeral Anthem for Queen Caroline*.
- Pichon's booklet phrase "an experience of the void" = „Erfahrung der Leere“, a translation (the booklet is French/English; original not checked), marked only by „(Booklet)“ as in the English.
- "double fugue" = „eine Doppelfuge, also eine [[fugue|Fuge]] über zwei Themen“, to keep the link on a whole word; alternative: „Doppel[[fugue|fuge]]“ (split compound).
- "soloists" = „Solostimmen“; single voices „Solosopran“, „Solobass“, voice parts „der Tenor“, „die Altstimme“, „der Sopran“ (voice, not person). "some musicians, Pichon among them" = „manche Musikerinnen und Musiker, unter ihnen Pichon“.
- "the only sharp key in the work" = „der einzigen Kreuztonart des Werks“.
- Memling: „Das Jüngste Gericht“, „um 1467–1471“, „Nationalmuseum Danzig“ (as „Nationalmuseum Warschau“ elsewhere); alternative „Muzeum Narodowe w Gdańsku“.
- KV 364 title „Sinfonia concertante Es-Dur für Violine, Viola und Orchester“ (German concert usage; the English says only "for violin and viola"). The solo instrument is „Viola“ throughout (title and prose), not „Bratsche“ (which the rules reserve for the orchestral section).
- KV 364: "semitone" = „Halbton“; "written in D major" = „in D-Dur notiert“; "Concertone" kept; "for violin, viola and cello" = „für Violine, Viola und Violoncello“.
- KV 364 painting: „Die Familie Mozart“ (common German title of the della Croce family portrait), „1780–1781“, „Mozart-Wohnhaus (Tanzmeisterhaus), Salzburg“ (the museum's German name); „Bildnis“ for the mother's portrait in the pairing note.
- „Igor Oistrach“, „David“ in prose (German transliteration as in `brahms-double-concerto`); recording fields keep „Oistrakh“.
- Symphony 38 title „Sinfonie Nr. 38 D-Dur „Prager““ (pattern of „Jupiter“); *Figaro* = *Die Hochzeit des Figaro* on first mention, then *Figaro*; in yaml values unitalicised as in the English.
- "a group of musicians and music lovers" = „eine Gruppe von Musikern und Musikliebhabern“ (historical group; no neutral noun fits without losing the pair). Alternative: „Kreise des Prager Musiklebens“.
- Lepié: „Der Altstädter Ring in Prag“ (Belvedere's own title), „Belvedere, Wien“.
- "quicksilver" = „quecksilbrig“; "scurrying" = „huschend“; "staccato figure" = „Staccato-Figur“ (hyphen compound with a foreign term, not a link); "natural horns and trumpets" = „Naturhörner und Naturtrompeten“.

## 4. Sources

- Requiem facts (Walsegg, Anna died aged 20 on 14 February 1791; Eybler gave up; Süßmayr's claim to Sanctus, Benedictus, Agnus Dei; Lacrimosa breaks off after eight bars; Amen-fugue sketch found in the 1960s; forged signature dated 1792; „Quam olim“ da capo as probably among Mozart's last words; Handel's Funeral Anthem for Queen Caroline as model) and the Latin texts (spelling „coeli“, „tamquam“, „Lacrimosa“, „Jesu“, „majestatis“, „ejus“): https://en.wikipedia.org/wiki/Requiem_(Mozart) (section "Liturgical texts"). German spelling „Süßmayr“, Eybler's work from the Dies irae to the Lacrimosa, forged signature „di me W. A. Mozart mppr. 1792“: https://de.wikipedia.org/wiki/Requiem_(Mozart). „Osanna“/„Hosanna“ in Süßmayr's score not verified (no score accessible).
- KV 364 cadenza autograph at the Veste Coburg: Henle and Bärenreiter prefaces (https://www.henle.de/media/c6/93/11/1697725675/0798-1697725674-sync.pdf, https://www.barenreiter.co.uk/prefaces/9790006201549_Innenansicht.pdf), Köchel catalogue https://kv.mozarteum.at/de/work/kadenzen-zum-ersten-und-zweiten-satz-von-kv-364-9980. The Coburg leaves hold a fair copy of the cadenzas of **both** the first and second movements; the English mentions only the slow movement's (incomplete, not wrong; translated as written).
- Lepié title: Belvedere online collection, https://sammlung.belvedere.at/de/people/9081/ferdinand-lepie („Der Altstädter Ring in Prag, 1864“, Inv.-Nr. 10214).
- No German letters or other original-language quotations are quoted in these three pieces (the English quotes none for Prague or *Figaro*). The Prague dates (first performance 19 January 1787, „am Tag nach einer *Figaro*-Vorstellung“) are translated from the English and were not re-checked (web access ran out).
