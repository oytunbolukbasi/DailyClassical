# Independent review of German sample set 1 (5 Dec 2026)

Applied: see de-sample-1 fixes. Overrides by Claude: lifetime plan = „Einmalkauf“ (not „Dauerhaft“/„Lebenslang“); widget birthday pattern kept; portrait year, painter transliteration, non-breaking spaces and recording months handled in code.

German review: Beethoven 3, Rachmaninov 2, Brahms Requiem, glossary, three composer entries and the UI strings

No files were edited. Key names, works titles, catalogue forms and the Luther texts are almost entirely correct. I checked every key, all the B/H cases, each Brahms quotation against the Brahms text, and the Luther psalm and Sirach numbering. The real problems are a few meaning drifts caused by ambiguous pronouns, a handful of calques that will repeat across the batch, and some rules in the guide that need changing.

---

## 1. beethoven-symphony-3.md

1. **Überblick ¶4** → „Das Finale beruht auf einer Melodie, die … *Die Geschöpfe des Prometheus* (1801) verwendet hatte. Es handelt von dem Helden …“ → „… schon in seinem Ballett *Die Geschöpfe des Prometheus* (1801) verwendet hatte, einem Werk über den Helden, der den Menschen das Feuer brachte.“ → **Meaning risk.** „Es“ can refer back to the subject, *Finale*, which is also neuter. Readers will think the finale is about Prometheus.
2. **Rote Fäden 2 / Überblick ¶3** → „Manche Musikwissenschaftler hören …“, „Die ersten Hörer waren geteilter Meinung“ → „In der Forschung hört man …“ / „Das Publikum der ersten Aufführungen war geteilter Meinung“ → Both break the guide's own rule against the generic masculine. Neutral nouns also read shorter.
3. **II, 4:35** → „ein Schimmer von Ruhm“ → „ein Abglanz von Herrlichkeit“ (or „ein Aufleuchten von Glanz“) → Here *glory* means splendour, not fame. „Ruhm“ is the wrong sense.
4. **III, Worauf 1** → „die in enger Harmonie zusammen spielen“ → „die dicht beieinanderliegend zusammenklingen“ → „in enger Harmonie“ is a calque of *close harmony*. In German it reads as "getting along well". The technical term would be „in enger Lage“.
5. **III Hauptgedanken + 0:00** → „kurze Noten“ (×2) → „kurze Töne“ → A *Note* is the written sign; a sound you hear is a *Ton*. This mistake will recur (see systematic issues).
6. **I 4:35–5:25, IV 2:20** → „geschäftige Figur“, „geschäftiges Thema“ → „bewegte Figur“, „lebhaftes Thema“ → „geschäftig“ is a calque of *busy*; no German programme note uses it for music.
7. **In dieser Aufnahme** → „steht die Sinfonie auf den Titeln 1–4“ → „umfasst die Sinfonie die Titel 1–4“ → „auf Titeln stehen“ is unidiomatic. The same fix is needed in Rachmaninov.
8. **II, 4:35** → „Beethoven überschreibt ihn *Maggiore*“ → „überschreibt ihn mit *Maggiore*“ → „überschreiben“ in this sense needs „mit“.
9. **I, Worauf 2** → „Ries hielt es bei der ersten Probe dafür, sagte das auch und schrieb später, er habe dafür beinahe eine Ohrfeige bekommen.“ → „Ries hielt es bei der ersten Probe für einen Fehler, sagte das laut und schrieb später, er habe dafür beinahe eine Ohrfeige bekommen.“ → „dafür“ twice; the first one is vague.
10. **III Zusammenfassung** → „Zuerst leise, schnell und nervös, sammelt das Scherzo Kraft, …“ → „Das Scherzo beginnt leise, schnell und nervös und sammelt Kraft, bis …“ → The fronted adjective group is English syntax.
11. **I Zusammenfassung** → „Rhythmen, die gegen den Takt ziehen“ → „Rhythmen, die sich gegen den Takt stemmen“ → Calque of *pull against*. Also „in Ausmaßen, die vor Beethoven niemand versucht hatte“ → „in Ausmaßen, an die sich vor ihm niemand gewagt hatte“, because you cannot "try" dimensions.
12. **I 0:05** → „mit zwei Schlägen gesetzt“ → „in zwei Schlägen festgeklopft“ → „gesetzt“ says nothing here.
13. **II 11:30** → „Die Marschmelodie kehrt … zurück | Der Anfang kehrt wieder“ → right column: „Wiederkehr des Anfangs“ → The same verb twice in one row.
14. **II Zusammenfassung** → „eine schaudernde Figur … wie gedämpfte Trommeln“ → „eine bebende Figur …, die an gedämpfte Trommeln erinnert“ → People shudder; figures don't. The „wie“-comparison is also loose.
15. **I Hauptgedanken** → „den Grundakkord nachzeichnet“ → „den Dreiklang der Grundtonart nachzeichnet“ → „Grundakkord“ is not a standard term.
16. **I Worauf 1** → „bis zur Coda, wo sie …“ → „bis zur Coda, in der sie …“ → An editor would not use „wo“ after a non-place noun.
17. **hook** → „… und aus der er dessen Namen dann wieder tilgte.“ → „… – und aus der er dessen Namen wieder herausriss.“ → „tilgte“ loses the violence of *tore*, and „dann wieder“ is padding.
18. **Überblick ¶1** → „seines Gönners Fürst Lobkowitz“ → „seines Gönners, des Fürsten Lobkowitz“.

**Verdict:** publishable after minor fixes (1–9 required).

## 2. rachmaninoff-piano-concerto-2.md

1. **Überblick ¶4** → „… der erste Satz hat keine Kadenz. Seine Melodien wurden später vom Film *Begegnung* …“ → „Die Melodien des Konzerts wurden später in dem Film *Begegnung* (1945) und in Popsongs aufgegriffen.“ → **Meaning error.** „Seine“ now points to *der erste Satz*. The English means the whole concerto, and the big tune is from III.
2. **Überblick ¶1** → „… fiel … bei der Uraufführung durch, von der Kritik verrissen.“ → „… fiel … bei der Uraufführung durch; die Kritik verriss sie.“ → The trailing participle is English syntax.
3. **Überblick ¶3** → „… mit Rachmaninow am Klavier; es dirigierte sein Cousin Alexander Siloti. Es war ein Erfolg …“ → „… mit Rachmaninow am Klavier und unter der Leitung seines Cousins Alexander Siloti. Das Konzert wurde ein Erfolg …“ → Two vague „es“.
4. **III, Letzte 40 Sekunden** → „Ein schneller Lauf zum Schluss“ → „Ein rasender Schlussspurt“ → *Lauf* is a musical term (a scale run) and misleads here.
5. **I 4:30** → „Schneller und ängstlicher; kurze Stücke von Thema 1“ → „Schneller und unruhiger; Bruchstücke von Thema 1“ → „ängstlich“ means timid. „Stücke“ clashes with *Musikstück*.
6. **I 3:00–4:30** → „Klavier und Orchester reichen die Melodie hin und her“ → „reichen sich die Melodie hin und her“ → The reflexive is missing.
7. **I 0:40** → „darunter rollt das Klavier Wellen schneller Töne“ → „darunter wogen im Klavier Wellen schneller Töne“ → Transitive „rollen“ with *Wellen* is unidiomatic.
8. **I 6:45** → „langsamer und größer“ → „breiter und gewichtiger“ → „größer“ is too weak for *grander*.
9. **III Worauf 1** → „dann in C-Dur für alle“ → „dann in C-Dur im ganzen Orchester“ → Calque of *for everyone*.
10. **In dieser Aufnahme** → „steht das Konzert auf den Titeln 1–3“ → „umfasst das Konzert die Titel 1–3“.
11. **painting.pairing_note** → „Rotes Abendlicht bricht … hervor, gemalt wenige Jahre nach dem Konzert; …“ → „Rotes Abendlicht über einem dunklen Fluss, wenige Jahre nach dem Konzert gemalt; dieselbe Wendung vom Düsteren zum Leuchten, die auch die Musik vollzieht.“ → As written, „gemalt“ attaches to the light, not the painting. „vom Dunkel zum Glühen“ is also clumsy.
12. **I 0:40** → „Das Orchester hat die Melodie“ → „Die Melodie liegt im Orchester“ → This is the established German phrasing; the same applies in Worauf 2.
13. **III Hauptgedanken** → „Thema 2, die große Melodie: eine lange, warme, traurige Melodie“ → „Thema 2, der große Gesang: eine lange, warme, traurige Melodie“ → Avoids „Melodie“ twice.

**Verdict:** publishable after minor fixes (1 required; 2–9 strongly advised).

## 3. brahms-ein-deutsches-requiem.md

All quoted text matches Brahms's setting, including „bleibet“, „Erlöseten“, „hie“, „wes“, „Herr Zebaoth“ and „wie des Grases Blumen“. The Luther numbering is correct: Psalm 39,5 / 39,6–7 / 39,8, Psalm 84,2 / 84,5, Sirach 51,35.

1. **Rote Fäden 2** → „der dritte und der fünfte beginnen mit einem Solisten“ → „… beginnen mit einer Solostimme“ → **Factual slip.** The fifth movement starts with the soprano, so the masculine is wrong, not just generic.
2. **Überblick ¶1** → „Er hätte das Werk, wie er sagte, gern auch ein „menschliches“ Requiem genannt.“ → quote his letter to Reinthaler instead: Er hätte, so schrieb er, „recht gern auch das ‚Deutsch‘ fortgelassen und einfach den ‚Menschen‘ gesetzt“. → This is a back-translation of a German original, which the guide forbids for sung texts and should forbid for quotations too. „auch“ also adds an alternative title the English doesn't have; Brahms meant *instead*. Please verify the letter wording against a source before using it.
3. **Überblick ¶3** → „wurden … in Wien erprobt“ → „wurden … in Wien vorab aufgeführt“ → „erprobt“ suggests a rehearsal or test. It was a public performance.
4. **II Zusammenfassung** → „Ein leichterer Abschnitt mahnt zur Geduld, wie der Ackermann, der auf den Regen wartet.“ → „… mahnt zur Geduld des Ackermanns, der auf den Regen wartet.“ → As written, the farmer is the one doing the urging.
5. **VI Zusammenfassung** → „Wir werden aber alle verwandelt werden … zu der Zeit der letzten Posaune.“ → „Wir werden nicht alle entschlafen, wir werden aber alle verwandelt werden … zu der Zeit der letzten Posaune.“ → Without the first clause, „aber“ hangs in the air.
6. **VI Zusammenfassung** → „Die Musik bricht in einen schnellen, stürmischen Abschnitt aus“ → „Die Musik entlädt sich in einem schnellen, stürmischen Abschnitt“ → Calque of *explodes into*.
7. **V Zusammenfassung** → „singt „Ihr habt nun …““ / „singt der Chor langsam und leise „Ich will …““ → add a colon before each quotation → German punctuation needs the colon, and III („ein Gebet: „…““) already does it.
8. **I 2:55** → „Die Tonart wechselt in eine weichere, dunklere Farbe“ → „Ein Tonartwechsel taucht die Musik in eine weichere, dunklere Farbe“ → A key does not change into a colour.
9. **III Worauf** → „auf den tiefsten Grund des Orchesters“ → „auf die tiefste Stimme des Orchesters“.
10. **II 8:45** → „der Chor verkündet laut“ → „der Chor singt mit voller Kraft“ → „verkünden“ needs an object.
11. **VI Worauf** → „Soprane und Alte“ is correct, but „Altstimmen“ avoids the misreading as "old people".
12. **pairing_note** → „unter einem aufbrechenden Gewitter“ → „unter aufreißenden Gewitterwolken“ → The rainbow implies the storm is clearing. „aufbrechend“ is ambiguous.

**Verdict:** publishable after minor fixes (1–5 required).

## 4. glossary.md

1. **Fugato, Definition** → „…, mit Instrumenten, die nacheinander mit derselben Melodie einsetzen, ohne eine vollständige Fuge zu sein.“ → „Eine Passage, die wie eine Fuge beginnt – die Instrumente setzen nacheinander mit derselben Melodie ein –, aber keine vollständige Fuge ist.“ → As written, „ohne … zu sein“ attaches to the instruments.
2. **Tutti** → „im Gegensatz zum Solisten“ → „im Gegensatz zum Solo“.
3. **Cadenza, Definition** → „die Solostimme frei verweilen kann“ → „sich die Solostimme frei entfalten kann“ → „verweilen“ is a calque of *linger*. Note that German *Kadenz* also means a harmonic cadence. If a `cadence` key is ever added, use „Solokadenz“ for this one now.
4. **Muted, Kurz** → „weicher und verhangen“ → „dämpft und verschleiert“ → „verhangen“ is used of skies. It also doesn't match „verschleiert“ in the definition.
5. **Fugue** → „eine Melodie“ → „ein Thema“ → German usage for a fugue, and the guide's own rule (subject = Thema).
6. **Hemiola, Kurz** → „in drei Zweier“ → „in drei Zweiergruppen“.
7. **Pizzicato, Kurz** → „Die Saiten zupfen statt streichen“ → „Zupfen statt Streichen“ → Nominal style, matching the other Kurz entries.
8. **Unison** → „Alle spielen gleichzeitig dieselben Töne“ → „Alle spielen oder singen …“ → The term is linked from the Brahms choir passage. This is also a fix for the English source.

**Verdict:** publishable after minor fixes.

## 5. composers.yaml (de)

1. **rachmaninoff bio ¶1** → „Seine Studentenoper *Aleko*“ → „Seine Examensoper *Aleko*“ → It was his graduation work. „Studentenoper“ reads as an opera performed by students.
2. **brahms bio ¶2** → „wie eng ihre Beziehung genau war, ist bis heute umstritten“ → „welcher Art ihre Beziehung genau war, …“ → The English is *nature*, not *closeness*. As written it hints at an affair.
3. **beethoven bio ¶2** → „Darauf folgte ein Schub kühner … Werke“ → „Darauf folgte eine Reihe kühner …“ → „Schub“ suggests an illness flare.
4. **rachmaninoff bio ¶2** → „brachte ihn zurück an die Arbeit“ → „half ihm, wieder zu arbeiten“ → *helped*, not *caused*.
5. **rachmaninoff portrait.year** → „c. 1920“ shows in English in the German app. Other entries have the same problem, including „c. 1880–1928, after an early 19th-century lithograph“. → Make it per-language or a `de` override: „um 1920“.
6. **Ordinals are inconsistent.** The bio has „seiner 1. Sinfonie“, the piece has „Rachmaninows Erste Sinfonie“. See guide issue 1.

**Verdict:** publishable after minor fixes.

## 6. UI strings

1. **paywall.plan.lifetime.name, settings.premium.status.lifetime** → „Lebenslang“ → „Dauerhaft“ or „Einmalkauf“ → „Lebenslang“ is what a German reads as a life sentence in prison. This is the most visible UI error.
2. **birthday.openToday** → „Heute frei“ → „Heute freigeschaltet“ → On a row it reads as "day off today". Also consider „frei zugänglich“ for „alle Werke von %@ frei“ in the notification and gift strings.
3. **onboarding.follow.stop.happening** → „2. Thema.“ → „Thema 2.“ → This is the fixed term in the guide and the content.
4. **Anglicised order with countdowns.**
   - „Neuen Code senden in %lld s“ → „Neuen Code in %lld s senden“
   - „Erneut senden in %lld s“ → „In %lld s erneut senden“
   - „Ein Link … ist unterwegs an %@“ → „ist an %@ unterwegs“
5. **settings.reminder.footer / onboarding.2.body** → „Eine ruhige Mitteilung am Tag mit dem Werk des Tages“ → „Einmal am Tag eine dezente Mitteilung zum Werk des Tages“ → „ruhig“ is a calque of *quiet* (and could be taken as "silent"). The original also says „Tag … Tages“ twice.
6. **paywall.plan.monthly.trialDetail** is too long for a plan cell → „Nach %lld Tagen gratis monatlich abgerechnet. Jederzeit kündbar“.
7. **„Apple-ID“ and „Apple Account“ are mixed.** account.email.apple.footer uses „Apple Account“; account.delete.footer, paywall.restore.none, the paywall terms and auth.apple.error.otherAppleID use „Apple-ID“. Apple's current German term is „Apple Account“. This needs fixing in English too.
8. **tab.search** → „Suche“ → „Suchen“ → Apple's own tab label, as in Music and the App Store.
9. **Birthday name patterns differ between Today and the widget.** Today shows „Mozarts Geburtstag · 270 Jahre“; the widget shows „Mozart · 270. Geburtstag“. Pick one, e.g. „Mozarts 270. Geburtstag“.

Everything else is clean and matches Apple's German terms (Einstellungen, Mitteilungen, Teilen, sichern, Home-Bildschirm, Datenschutz & Sicherheit, „Mit Apple fortfahren“). „Hörführer“ is used consistently.

**Verdict:** publishable after minor fixes (1–3 required).

---

## Systematic issues that will multiply across 200 pieces (most important)

1. **Pronouns that point to the wrong noun.** „Es“ and „Seine“ after a sentence with two nouns of the same gender (Finale/Ballett, Satz/Konzert) caused both meaning errors above. Brief the agents: after a sentence with two same-gender nouns, repeat the noun.
2. **„Note“ for "note".** It should be *Ton* whenever the note is heard. Add it to the fixed wording list.
3. **Recurring calques to blacklist.**
   - busy → geschäftig (use *bewegt, lebhaft*)
   - close harmony → enge Harmonie
   - for everyone → für alle
   - has the tune → hat die Melodie (use *die Melodie liegt in …*)
   - tracks X–Y → steht auf den Titeln (use *umfasst die Titel*)
   - explodes into → bricht in … aus
   - anxious → ängstlich
   - glory → Ruhm
   - grander → größer
   - shuddering → schaudernd
4. **Trailing participles and fronted adjective groups** in English style („…, von der Kritik verrissen“; „Zuerst leise …, sammelt das Scherzo …“; „…, gemalt wenige Jahre …“).
5. **Monotony from the 1:1 term rule.** Beethoven has „Melodie“ 33 times; the three files together have „kehrt zurück/wieder“ 23 times. English varies *tune/melody/theme*; German collapses them all. Allow *Thema, Weise, Gesang, Linie*, and *erklingt erneut, Wiederkehr, ist wieder da*.
6. **Generic masculine slips through** (Hörer, Musikwissenschaftler, Solisten), and once it became a factual error. Give a substitution table rather than a principle: *Publikum, Fachleute / die Forschung, Solostimme, Solo*.
7. **German-origin quotations are back-translated from the English** (Brahms's letter; Ries and Beethoven anecdotes will follow). Original wording must be sourced.
8. **No colon before direct quotations** after verbs of saying or singing; it is applied inconsistently.
9. **English leaks into German display.** Portrait `year` („c. 1920“, „after an early 19th-century lithograph“) and the `recordedYear` fallback („October 1958“, „March–April 1961“) are only used when `release_year` is null, but they will show.
10. **Typography.** There are no non-breaking spaces anywhere, so „Nr.␣2“, „op.␣18“, „1.␣Korinther“ and „7.␣April“ can break across lines in large titles. Decide whether to add U+00A0 at build time.

## Where the guide itself is wrong or weak

1. **It contradicts itself on ordinals.** One rule says „Rachmaninows Erste Sinfonie“ (capitalised); another says „die 5. Sinfonie“ (digits). Recommendation: digits in prose („die 1. Sinfonie“, „das 1. Klavierkonzert“); capitalised words only when the noun is dropped („Beethovens Neunte“).
2. **„tune = Melodie“ as a fixed equation** causes the monotony in issue 5, and it is wrong when the tune *is* the theme. Make it a default, not a rule.
3. **The Bible and sung-text principle should cover all quotations of German-speaking people** (letters, Ries, Schumann's „Neue Bahnen“), not just sung texts.
4. **Painters stay in English transliteration** (`painting.artist` copied from the English file): „Arkhyp Kuindzhi“ and „Isaac Levitan“ appear in a German app that writes „Rachmaninow“ and „Tschaikowsky“. German usage is „Archip Kuindschi“ and „Isaak Lewitan“. Add a `de` override for Cyrillic names.
5. **Section headers.**
   - „Worauf Sie achten können“ is long and limp; „Hörtipps“ or „Achten Sie auf …“ would do.
   - „Rote Fäden“ is acceptable, but the idiom is singular; consider „Was das Werk zusammenhält“.
   - Not wrong, just worth a deliberate decision: „Sinfonie“ vs „Symphonie“. The Berliner Philharmoniker themselves print „Symphonie“; „Sinfonie“ is fine if used everywhere.
6. **„Hörerinnen und Hörer“ as the model fix bloats text.** Prefer collective nouns (Publikum, Fachleute) as the first choice.
7. **The glossary needs a homonym note:** *Kadenz* means both cadenza and cadence; *Satz* means both movement and phrase or sentence.
8. **„Grundtonart“ is fine, but „home chord“ needs a fixed term too** (suggest „Dreiklang der Grundtonart“), or agents will invent „Grundakkord“ again.
