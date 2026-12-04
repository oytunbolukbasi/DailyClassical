# German batch – group g59 (tchaikovsky-symphony-5, vaughan-williams-lark-ascending, vaughan-williams-tallis-fantasia)

Drafts: `content/drafts/de/tchaikovsky-symphony-5.md`, `content/drafts/de/vaughan-williams-lark-ascending.md`, `content/drafts/de/vaughan-williams-tallis-fantasia.md`. `check-de.py`: ✓ for all three.

## 1. Glossary (DE)

| Key | Begriff | Kurz | Definition |
| --- | --- | --- | --- |
| Sul tasto | Sul tasto | Streichen über dem Griffbrett, weich und verschleiert | Italienisch für „auf dem Griffbrett“: Der Bogen streicht über dem Ende des Griffbretts statt nahe am Steg, und der Klang wird weich, flötenartig und verschleiert. Französische Partituren schreiben *sur la touche*. |

## 2. Composers (DE)

```yaml
- id: vaughan-williams
  names.de: { name: Ralph Vaughan Williams, short: Vaughan Williams, short_genitive: Vaughan Williams’ }
  nationality.de: englisch
  facts.born.de: "12. Oktober 1872, Down Ampney, Gloucestershire"
  facts.died.de: "26. August 1958, London"
  facts.symphonies.de: "Neun"
  facts.best_known_for.de: "*The Lark Ascending*, *Fantasie über ein Thema von Thomas Tallis*, neun Sinfonien"
  bio.de: |-
    Vaughan Williams wurde 1872 in Down Ampney in Gloucestershire geboren, wo sein Vater Pfarrer war. Der Vater starb, als der Sohn zwei Jahre alt war, und die Familie zog in das Elternhaus der Mutter in Surrey. Die Mutter war eine Urenkelin des Töpfers Josiah Wedgwood und eine Nichte von Charles Darwin. Mit fünf Jahren bekam Ralph Klavierunterricht, doch die Violine war ihm viel lieber. Er studierte am Royal College of Music bei Hubert Parry und in Cambridge und entwickelte sich spät: Seine eigene Stimme fand er erst mit Ende dreißig.

    Ab 1903 zog er durch das ländliche England und sammelte Volkslieder bei Sängerinnen und Sängern in den Dörfern. Die alten Kirchentonarten dieser Lieder prägten seine Musik für den Rest seines Lebens, zusammen mit seiner Liebe zur Kirchenmusik der Tudorzeit. Im Winter 1907–1908 studierte er drei Monate in Paris bei Maurice Ravel, der über ihn sagte, er sei „mein einziger Schüler, der nicht meine Musik schreibt“. Zwei Uraufführungen im Jahr 1910 machten ihn bekannt: die *Fantasie über ein Thema von Thomas Tallis* in der Kathedrale von Gloucester und *A Sea Symphony* in Leeds.

    Als 1914 der Krieg ausbrach, meldete er sich mit fast 42 Jahren freiwillig und diente als Krankenträger in Frankreich und Griechenland und später als Artillerieoffizier; der Geschützlärm schädigte sein Gehör. Danach unterrichtete er am Royal College of Music und schrieb in fast einem halben Jahrhundert neun Sinfonien; die letzte wurde vier Monate vor seinem Tod uraufgeführt. Nach dem Tod seiner ersten Frau Adeline heiratete er 1953 die Dichterin Ursula Wood. Er starb am 26. August 1958 im Alter von 85 Jahren in London; seine Asche ruht in der Westminster Abbey, nahe bei Henry Purcell.
  birthday_note.de: "1914, im Jahr von *The Lark Ascending*, war Vaughan Williams in Margate. Später erzählte er, wie ihn dort ein Pfadfinder auf eigene Faust festnahm, weil er die Notizen im Heft des Komponisten für Karten für den Feind hielt."
  birthday_line.de: "An diesem Tag im Jahr 1872 in Down Ampney geboren."
  portrait.artist.de: "William G. Whittaker"
  portrait.title.de: "Vaughan Williams (rechts) mit Gustav Holst in den Malvern Hills"
  # portrait.collection is null: no de key.
```

## 3. Decisions

- *The Lark Ascending* keeps its English title in `title`, the `##` heading, the movement heading `### I. The Lark Ascending` and prose; German gloss „Die aufsteigende Lerche“ once, in the first Überblick bullet (Meredith's poem). Alternative: a German title throughout (not used in German concert life).
- Meredith: the English Lark file quotes no lines of the poem, so no verse is translated; "copied twelve of its lines at the head of his score" = „Zwölf Verse daraus stellte Vaughan Williams seiner Partitur voran“.
- English quotations translated in „…“, never presented as German originals: *The Times* 1921 „die reine Landschaft, nicht … den verfeinerten Konzertsaal“; "down to earth" = „auf die Erde zurückholt“; "A Romance" = „Romanze“ (alternative: keep „A Romance“); the Gloucester organist „ein sonderbares, verrücktes Stück von einem komischen Kauz aus Chelsea“; Ravel (French original, via the English) „mein einziger Schüler, der nicht meine Musik schreibt“; "afterglow" = „Nachglühen“.
- Tchaikovsky's Russian notebook line translated faithfully from the English (and checked against the sense of the Russian „преклонение … предначертанием провидения“): „Völlige Ergebung vor dem Schicksal oder, was dasselbe ist, vor dem unergründlichen Ratschluss der Vorsehung“; shortened echo in the first stop. His verdict "too colourful, massive, insincere" = „zu bunt, massiv, unaufrichtig“. Alternative for "submission": „Unterwerfung unter das Schicksal“.
- "Motto" = „das Motto“ (as the English; once „oft Motto genannt“), „Motto-Thema“ in the pairing note. Alternative „Schicksalsmotiv“, avoided as interpretive.
- "told a correspondent" = „versicherte er in einem Brief“ (avoids the generic masculine „Briefpartner“).
- Avé-Lallemant "head of the Hamburg Philharmonic Society" = „dem Vorsitzenden der Philharmonischen Gesellschaft in Hamburg“; alternative „Vorstandsmitglied“ (see report: not verified).
- Frolovskoye = „Frolowskoje“; St Petersburg = „Sankt Petersburg“; 17 November 1888 kept as the English gives it (Gregorian).
- Box set = „Box“ (alternative „Box-Edition“). "hymn" (finale) = „Hymnus“; "cadence" (finale stop) = „Schlusswendung“ (homonym rule).
- Tallis: "hymn tune" = „Choralmelodie“, "psalm tune" = „Psalmweise“, Parker's "book of psalms in English" = „englischer Psalter“; Psalm 2 has the same number in Luther. Gloucester Cathedral = „Kathedrale von Gloucester“; Three Choirs Festival, Queen’s Hall, Temple Church, Kingsway Hall kept in English.
- Tallis movement table: key „Phrygischer Modus, Schluss in G-Dur“, metre „Wechselnd (4/4, 3/4, 6/8)“; Lark key „G, modal“ unchanged. Phrygian mode in prose „phrygischer Modus“ (as „lydischer Modus“ in Beethoven op. 132).
- Titles kept in English (no established German title): *The Dream of Gerontius*, *The English Hymnal*, *A Sea Symphony*, *Introduction and Allegro*, *Fantasia on Greensleeves*, LP *English String Music*. Elgar's *Serenade* = *Serenade für Streichorchester* (§6.7a). In the Lark recording note the English *Tallis Fantasia* = *Tallis-Fantasie*. *The Times* = „die *Times*“.
- Gender-neutral wording: "nine players" = „neun Mitwirkende“; "the four quartet players step out as soloists" = „die vier Stimmen des Quartetts treten solistisch hervor“; Iona Brown "one of the four soloists" = „gehört zum Soloquartett“; "the violinist decides" = „entscheidet allein die Solovioline“; "Critics have heard" = „Die Kritik hat … gehört“; "some listeners" = „Manche“; village singers = „Sängerinnen und Sängern in den Dörfern“. The *Times* critic of 1910 stays „Der Kritiker“ (a single, male writer).
- `[[sul tasto|sul tasto]]` lower case in the stop as a playing instruction; Begriff „Sul tasto“ (as col legno in g34). Triangle = „der Triangel“ (Duden).
- Stretcher-bearer = „Krankenträger“ (piece and bio); alternative „Sanitäter“.
- Paintings: Shishkin/Savitsky „Morgen im Kiefernwald“ (established German title), Constable „Das Kornfeld“ (established), Palmer „Rückkehr vom Abendgottesdienst“ (faithful translation; alternative „Heimkehr vom Abendgottesdienst“). "The National Gallery, London" = „National Gallery, London“, as the §6.7a example.
- Composer sheet: `short_genitive` „Vaughan Williams’“ (ends in s); `nationality.de` „englisch“ (as Holst); "potter Josiah Wedgwood" = „Töpfer“ (faithful; alternative „Keramikfabrikant“); "citizen’s arrest" = „auf eigene Faust festnahm“.

## 4. Sources

- No sung texts in these pieces. All quotations are translations from the English file (Russian, French and English originals); none is presented as a German original, and no foreign-language original is quoted.
- Tchaikovsky's notebook entry: Russian wording known from the standard literature (Tchaikovsky Research, "Symphony No. 5"); not fetched in this session, so only the German translation is given.
- Not checked against a primary source in this session: the exact wording of "too colourful, massive, insincere" (letter to Nadezhda von Meck, December 1888), *The Times* 1921 review, the Gloucester organist's remark, Avé-Lallemant's exact office in the Hamburg Philharmonic Society.
