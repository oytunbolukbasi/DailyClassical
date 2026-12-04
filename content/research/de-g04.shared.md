# German batch g04: shared

Pieces: beethoven-piano-concerto-3, mahler-symphony-5, shostakovich-symphony-5. Composer sheets: mahler, shostakovich.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Canon | Kanon | Eine Melodie, die sich zeitversetzt selbst nachläuft | Ein Instrument spielt eine Melodie, und ein anderes setzt einen Moment später mit derselben Melodie ein, wie bei „Bruder Jakob“. |
| Ländler | Ländler | Bäuerlicher Tanz im Dreiertakt, Vorläufer des Walzers | Ein bäuerlicher österreichischer Tanz im Dreiertakt, ein langsamerer, schwererer Vorläufer des Walzers. |
| Obbligato | Obligato | Unverzichtbare, hervortretende Solostimme eines Instruments | Eine instrumentale Solostimme, die einen ganzen Satz hindurch unverzichtbar ist und deutlich hervortritt. |
| Recitative | Rezitativ | Musik, die dem freien Rhythmus der Sprache folgt | Musik, die den Rhythmus der Sprache nachahmt, frei und ohne festen Takt. |

## 2. Composers (DE)

```yaml
- id: mahler
  names.de: { name: Gustav Mahler, short: Mahler, short_genitive: Mahlers }
  nationality.de: österreichisch
  facts.born.de: "7. Juli 1860, Kalischt"
  facts.died.de: "18. Mai 1911, Wien"
  facts.symphonies.de: "Neun, dazu eine unvollendete Zehnte"
  facts.best_known_for.de: "Sinfonien, Liederzyklen"
  bio.de: |-
    Mahler wurde 1860 in Kalischt, einem Dorf in Böhmen, in eine deutschsprachige jüdische Familie geboren und wuchs in der nahen Stadt Iglau auf. Viele der vierzehn Kinder seiner Eltern starben früh, und Tod und Verlust hallen durch seine ganze Musik. Als Junge liebte er Volkslieder und die Militärkapellen der Kaserne am Ort, Klänge, die später in seine Sinfonien eingingen. Mit fünfzehn kam er an das Wiener Konservatorium und studierte dort Klavier und Komposition.

    Er wurde einer der größten Dirigenten seiner Zeit. 1897 übernahm er die Leitung der Wiener Hofoper; kurz zuvor war er vom Judentum zum Katholizismus übergetreten, wie es das Amt faktisch verlangte. Er war ein unerbittlicher Perfektionist, und seine Forderung nach frischen, peinlich genau geprobten Aufführungen trug ihm Bewunderung und Feindschaft in gleichem Maß ein. Zehn aufreibende Jahre lang erneuerte er das Haus von Grund auf, und er komponierte in den Sommern, in kleinen Komponierhäuschen an Seen und in den Bergen.

    Mahler soll zu Sibelius gesagt haben, eine Sinfonie müsse sein wie die Welt, sie müsse alles umfassen. Seine Sinfonien sind gewaltig; sie verbinden Volkslieder, Märsche, Vogelrufe und Augenblicke tiefer Stille. Nachdem er Wien verlassen hatte, dirigierte er in New York, an der Metropolitan Opera und beim New York Philharmonic. Er starb 1911 in Wien, mit 50 Jahren; seine 10. Sinfonie blieb unvollendet.
  birthday_note.de: "Die 4. Sinfonie endet mit einem Sopransolo, das den Himmel mit Kinderaugen ausmalt: ein großes Festmahl, bei dem die Engel das Brot backen. Ein sanfter Einstieg in Mahlers Musik an seinem Geburtstag."
  birthday_line.de: "An diesem Tag im Jahr 1860 in Kalischt geboren."
  portrait.title.de: "Bildnis Gustav Mahlers"
  portrait.collection.de: "Serlachius-Museen, Mänttä"
  # portrait.artist is a plain string (Akseli Gallen-Kallela): no de key.
```

```yaml
- id: shostakovich
  names.de: { name: Dmitri Schostakowitsch, short: Schostakowitsch, short_genitive: Schostakowitschs }
  nationality.de: russisch
  facts.born.de: "25. September 1906, Sankt Petersburg"
  facts.died.de: "9. August 1975, Moskau"
  facts.symphonies.de: "Fünfzehn"
  facts.best_known_for.de: "Sinfonien, Streichquartette"
  bio.de: |-
    Schostakowitsch wurde 1906 in Sankt Petersburg geboren. Nach dem Tod seines Vaters trug er schon als Jugendlicher zum Unterhalt der Familie bei, indem er im Kino Stummfilme am Klavier begleitete. Er studierte am Petrograder Konservatorium, und seine 1. Sinfonie, die er mit 19 als Abschlussarbeit schrieb, machte ihn fast über Nacht berühmt; binnen weniger Jahre wurde sie in Berlin und in den Vereinigten Staaten gespielt.

    Sein Leben war eng mit der sowjetischen Politik verflochten. 1936 griff die *Prawda*, die Zeitung der Kommunistischen Partei, seine Oper *Lady Macbeth von Mzensk* als „Chaos statt Musik“ an, eine gefährliche Anklage auf dem Höhepunkt der stalinschen Säuberungen. 1937 antwortete er mit seiner 5. Sinfonie, die mit langem Beifall aufgenommen wurde. 1948 wurde er erneut angeprangert, und jahrelang hielt er einige seiner persönlichsten Werke in der Schublade zurück.

    Im Zweiten Weltkrieg wurde seine 7. Sinfonie, die *Leningrader*, zum Symbol des Widerstands; 1942 wurde sie sogar in der belagerten Stadt selbst aufgeführt. Er schrieb fünfzehn Sinfonien und fünfzehn Streichquartette, Musik, die im einen Moment beißend ironisch und im nächsten trostlos sein kann. Bis heute wird darüber gestritten, was seine Musik sagen wollte, und vielleicht macht gerade das einen Teil ihrer Kraft aus. Er starb 1975 in Moskau.
  birthday_note.de: "Schostakowitsch liebte den Fußball, legte die Prüfung als Schiedsrichter ab und führte sorgfältig Buch über Spiele und Ergebnisse. Im Ballett *Das goldene Zeitalter* steht sogar eine Fußballmannschaft auf der Bühne."
  birthday_line.de: "An diesem Tag im Jahr 1906 in Sankt Petersburg geboren."
  portrait.artist.de: "Leonid Dorenski"
  portrait.title.de: "Komponist D. D. Schostakowitsch"
  portrait.credit_line.de: "Foto: Leonid Dorenski / Moskauer Hauptarchiv (mos.ru), CC BY 4.0"
  # portrait.collection is null: no de key.
```

## 3. Decisions

1. **check-de, Mahler (two flags, both left as they are):** the English Mahler file has no „Main ideas“ sections, so the draft has no „Hauptgedanken“ (adding them would add content); `key` = „cis-Moll (endet in D-Dur)“ translates the English parenthetical, which the checker's key pattern does not expect. Alternative: `key: cis-Moll` (drops „ends in D major“).
2. **Beethoven's sketch note** quoted in his own spelling, „pauke bej der Cadent“ (Henle preface), followed by „in heutiger Schreibung: Pauke bei der Kadenz“. Alternative: the quotation alone, or the modern form only, without quotation marks.
3. **Beethoven hook** reordered („Im Herzen von Beethovens stürmischstem Konzert wartet ein leiser Paukenschlag, den er schon 1796 plante.“) to avoid a fronted participle. „Paukenschlag“ may evoke Haydn's *Sinfonie mit dem Paukenschlag*; alternative „ein leises Pochen der Pauke“.
4. **„leaning note“** (Beethoven III) = „ein betonter Ton, der sich (schwer) in den nächsten lehnt“, later „der betonte Ton“. Alternative: the technical term „Vorhalt“.
5. **„soloist's exposition“** (Beethoven I, 3:20) = „Die Exposition des Klaviers“; „the soloist storms in“ = „stürmt das Klavier herein“ (neutral noun; avoids „der Solist“).
6. **Mahler „Part I–III“** = „Abteilung I–III“, Mahler's own word in the score. Alternative: „Teil I–III“.
7. **Mahler Movements table, II** = „Stürmisch bewegt. Mit größter Vehemenz“: the English glosses the full marking („Stormy, with greatest vehemence“), so the German gives Mahler's full marking instead of a gloss; I = „Trauermarsch“ (English gloss dropped). Headings `### I./II.` as in the English.
8. **Mahler, film** „Tod in Venedig“ (Visconti, 1971; German release title), in German quotation marks because the English uses quotation marks, not italics.
9. **Mahler I, 0:00** „Its rhythm recalls the motto of Beethoven's Fifth“ = „erinnert an das Anfangsmotiv von Beethovens Fünfter“. Alternative: „Schicksalsmotiv“ (the common German name, but an interpretation the English does not make).
10. **Mahler III, „obbligato“:** headword „Obligato“ (Duden: das Obligato), surface the adjective „eine [[obbligato|obligate]] Stimme“, as German scores write „Horn obligat“. Alternative surface: „ein [[obbligato|Obligato]]“.
11. **Mahler IV, „Some conductors play it in under eight minutes“** = „Manche Aufführungen dauern keine acht Minuten“ (neutral noun). Same pattern in Shostakovich IV („In vielen Aufführungen, auch bei Mrawinski“).
12. **Mahler „bustling“ / „busy“** = „lebhaft“ / „bewegt“ (calque list); „drum roll“, „drum tap“ = „Paukenwirbel“, „Paukenschlag“ (sample-1 rule).
13. **Shostakovich „brass and drums“** (I Summary, Rote Fäden) = „Blech und Schlagzeug“, not „Pauken“: the march in I uses snare drum and timpani (the English names the snare at 10:00). In IV, „Drums and brass“ = „Pauken und Blech“ (the stop names timpani). Alternative: „Pauken“ throughout, as the sample-1 rule says.
14. **Mravinsky in prose** = „Jewgeni Mrawinski“ (German transliteration, as German Wikipedia); the recording field keeps „Evgeny Mravinsky“. Alternative: keep the album spelling in prose too, so the two match.
15. **„Muddle Instead of Music“** = „Chaos statt Musik“, the established German title of the *Pravda* article (piece and bio). Opera = *Lady Macbeth von Mzensk*, the usual German title (full form *Lady Macbeth des Mzensker Kreises*).
16. **Pushkin's poem „Rebirth“** = „Wiedergeburt“ (German rendering of *Возрождение*, op. 46 Nr. 1); I found no single established German title. Alternative: the Russian title transliterated („Wosroschdenije“) with the German gloss.
17. **Shostakovich IV key in the table** „d-Moll – D-Dur“ (English „D minor to D major“), on the pattern of Beethoven III „c-Moll – C-Dur“.
18. **„Last bars“, „Middle“, „After the fugato“, „Last 90 seconds“** = „Letzte Takte“, „Mitte“, „Nach dem Fugato“, „Letzte 90 Sekunden“ (labels without a time, not yet in the §6.7a list).
19. **Shostakovich hook „the sound of being forced to cheer“** = „der Klang erzwungenen Jubels“; „like being beaten“ (IV Hörtipps) = „nach Schlägen, die man erduldet“; „The aftermath“ (III) = „Nach dem Sturm“.
20. **Repin** = *Die Wolgatreidler* (German Wikipedia title); year from the English („1870–1873“; German Wikipedia gives 1872–1873 for the finished work). Klimt = *Tod und Leben*; the English dating „1910/11, reworked 1912/13 and 1915/16“ is translated as is (German Wikipedia names only 1910/1911 and 1915/1916). Molitor = *Landschaft mit Hammerwerk*, the Belvedere's own title.
21. **Mahler's birthplace and hometown in German:** „Kalischt“ and „Iglau“ (German Wikipedia and German Mahler literature), not Kaliště / Jihlava. Alternative: Czech names, or „Kalischt (Kaliště)“ once in the bio.
22. **Mahler to Sibelius** in indirect speech without quotation marks („eine Sinfonie müsse sein wie die Welt, sie müsse alles umfassen“): the English has no quotation marks, and the words come down through Sibelius's report, not from Mahler in writing. The common German form „Die Symphonie muss sein wie die Welt“ is not quoted.
23. **Mahler birthday note** paraphrases the Wunderhorn text (angels baking bread) without quoting it, as the English does; „a soprano singing“ = „ein Sopransolo“ (neutral noun).
24. **Portrait, Mahler:** „Bildnis Gustav Mahlers“ (rule); collection „Serlachius-Museen, Mänttä“ (German form of „Serlachius Museums“; the Finnish is „Serlachius-museot“). **Shostakovich:** artist „Leonid Dorenski“ (German transliteration, as TR transliterates), credit line „Foto: Leonid Dorenski / Moskauer Hauptarchiv (mos.ru), CC BY 4.0“. Alternative: keep „Leonid Dorensky“ in the credit line as the licensor gives it.
25. **Glossary „Canon“ definition:** „like a round“ became „wie bei „Bruder Jakob““, because the German word for a round is „Kanon“ itself. Alternative: „wie ein gesungener Kanon“.
26. **`composer_display`** placed directly after `composer`, as the brief says (the published sample files have it after `form`).
27. **yaml comments** in the Shostakovich `reference_recording` kept in English, as in the sample sets.

## 4. Sources

- **Beethoven's sketch note** „Zum Concert aus C moll pauke bej der Cadent“ (1796, probably after a court concert in Berlin; the German preface text): G. Henle Verlag, HN 9435, Vorwort (H.-W. Küthen), https://www.henle.de/media/8c/ce/b4/1690899703/9435-1690899703-sync.pdf (text extracted from the PDF; also in `content/research/beethoven-piano-concerto-3.md`).
- **Seyfried:** paraphrased, as in the English (no quotation); not checked against Seyfried's German wording.
- **Mahler's marking** „Plötzlich schneller. Leidenschaftlich. Wild.“ (first movement): track title of the Mehta / Los Angeles Philharmonic album, „Trauermarsch (In gemessenem Schritt. Streng. Wie ein Kondukt - Plötzlich schneller. Leidenschaftlich. Wild - Tempo I)“, https://www.universalmusic.it/musica-classica/album/mahler-symphony-no-5_30841049728/ ; not checked against a score scan (IMSLP would settle it).
- **Mahler movement markings** („Stürmisch bewegt. Mit größter Vehemenz“, Abteilungen), premiere 18 October 1904 Cologne, Adagietto as „Liebeserklärung“ to Alma (via Mengelberg), *Tod in Venedig* (Visconti, 1971): German Wikipedia, „5. Sinfonie (Mahler)“, https://de.wikipedia.org/wiki/5._Sinfonie_(Mahler)
- **„Chaos statt Musik“** and *Lady Macbeth von Mzensk*: SRF Kultur, https://www.srf.ch/kultur/musik/oper-von-schostakowitsch-diese-lady-macbeth-trieb-es-fuer-stalin-zu-bunt-1 ; opera title also bachtrack (German), https://bachtrack.com/de_DE/russia-revolution-lady-macbeth-of-mtsensk-district-september-2017
- **Shostakovich 5:** premiere 21 November 1937, „Jewgeni Mrawinski“, Großer Terror, op. 46 Puschkin-Romanzen: German Wikipedia, „5. Sinfonie (Schostakowitsch)“, https://de.wikipedia.org/wiki/5._Sinfonie_(Schostakowitsch)
- **Paintings:** *Tod und Leben*, Leopold Museum Wien: https://de.wikipedia.org/wiki/Tod_und_Leben ; *Die Wolgatreidler*, Russisches Museum Sankt Petersburg: https://de.wikipedia.org/wiki/Die_Wolgatreidler ; *Landschaft mit Hammerwerk*, Belvedere: https://sammlung.belvedere.at/objects/11978/landschaft-mit-hammerwerk (as cited in the research note).
- No sung texts in these pieces; no German speakers quoted apart from Beethoven's sketch note and Mahler's score marking.
