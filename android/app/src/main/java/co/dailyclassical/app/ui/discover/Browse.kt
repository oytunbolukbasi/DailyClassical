package co.dailyclassical.app.ui.discover

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.ui.components.lockedSemantics
import co.dailyclassical.app.data.Composer
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.sheets.eraName
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Typography
import kotlin.math.floor

/** The pictures: each a piece's own painting (iOS `BrowseArt`, Features/Search/Browse.swift). */
internal object BrowseArt {
    val eras = listOf("renaissance", "baroque", "classical", "romantic", "late_romantic", "modern")

    /** Four paintings per era, in date order; the Renaissance borrows Giorgione's *Tempest* from Vivaldi's Summer. */
    val eraCollage = mapOf(
        "renaissance" to listOf("vivaldi-four-seasons-summer", "palestrina-missa-papae-marcelli", "tallis-spem-in-alium"),
        "baroque" to listOf("vivaldi-four-seasons-winter", "vivaldi-four-seasons-autumn", "bach-keyboard-concerto-5", "bach-orchestral-suite-3"),
        "classical" to listOf("haydn-symphony-104", "mozart-piano-concerto-21", "mozart-symphony-40", "beethoven-piano-sonata-8"),
        "romantic" to listOf("schubert-symphony-8", "berlioz-symphonie-fantastique", "mendelssohn-hebrides-overture", "chopin-piano-sonata-3"),
        "late_romantic" to listOf("dvorak-symphony-7", "tchaikovsky-symphony-6", "rachmaninoff-piano-concerto-2", "mahler-symphony-5"),
        "modern" to listOf("bartok-concerto-for-orchestra", "ravel-daphnis-et-chloe-suite-2", "prokofiev-symphony-5", "erkin-violin-concerto"),
    )

    /** The Eras plate: one painting per era, oldest first (Raphael, Vermeer, Fragonard, Friedrich, Monet, Bakst). */
    val erasPlate = listOf(
        "palestrina-missa-papae-marcelli", "bach-keyboard-concerto-5", "mozart-piano-concerto-21",
        "schubert-symphony-8", "dvorak-symphony-7", "ravel-daphnis-et-chloe-suite-2",
    )

    /** Music in paintings: people making music, one painting per form. */
    val formImage = mapOf(
        "symphony" to "bach-brandenburg-concerto-5",
        "orchestral" to "tchaikovsky-swan-lake",
        "piano-concerto" to "liszt-piano-concerto-1",
        "violin-concerto" to "mahler-symphony-4",
        "cello-concerto" to "haydn-cello-concerto-1",
        "wind-concerto" to "mozart-oboe-concerto",
        "concerto" to "haydn-trumpet-concerto",
        "string-quartet" to "bach-brandenburg-concerto-3",
        "chamber" to "bach-double-violin-concerto",
        "piano-sonata" to "shostakovich-piano-concerto-2",
        "sonata" to "saint-saens-introduction-and-rondo-capriccioso",
        "choral" to "saint-saens-symphony-3",
    )

    /** The Forms plate: orchestra, piano, chamber, voices. */
    val formsPlate = listOf("bach-brandenburg-concerto-5", "liszt-piano-concerto-1", "bach-double-violin-concerto", "saint-saens-symphony-3")

    /** The Composers plate. */
    val composersPlate = listOf("bach", "mozart", "beethoven", "tchaikovsky")

    /** iOS `PieceForm.allCases`, the Library's form filter order. */
    val forms = listOf(
        "symphony", "piano-concerto", "violin-concerto", "cello-concerto", "wind-concerto", "concerto",
        "piano-sonata", "sonata", "string-quartet", "chamber", "orchestral", "choral", "other",
    )
}

/** iOS `PieceSummary.kind`: the form, symphony for older responses, other for forms this app does not know. */
internal val PieceSummary.kind: String get() = form?.takeIf { it in BrowseArt.forms } ?: if (form == null) "symphony" else "other"

@Composable
internal fun formTitle(form: String): String = stringResource(
    when (form) {
        "symphony" -> R.string.form_symphony
        "piano-concerto" -> R.string.form_piano_concerto
        "violin-concerto" -> R.string.form_violin_concerto
        "cello-concerto" -> R.string.form_cello_concerto
        "wind-concerto" -> R.string.form_wind_concerto
        "concerto" -> R.string.form_concerto
        "piano-sonata" -> R.string.form_piano_sonata
        "sonata" -> R.string.form_sonata
        "string-quartet" -> R.string.form_string_quartet
        "chamber" -> R.string.form_chamber
        "orchestral" -> R.string.form_orchestral
        "choral" -> R.string.form_choral
        else -> R.string.form_other
    }
)

@Composable
private fun eraDates(era: String): String = when (era) {
    "renaissance" -> stringResource(R.string.discover_era_dates_renaissance)
    "baroque" -> stringResource(R.string.discover_era_dates_baroque)
    "classical" -> stringResource(R.string.discover_era_dates_classical)
    "romantic" -> stringResource(R.string.discover_era_dates_romantic)
    "late_romantic" -> stringResource(R.string.discover_era_dates_late_romantic)
    "modern" -> stringResource(R.string.discover_era_dates_modern)
    else -> ""
}

@Composable
private fun eraLine(era: String): String = when (era) {
    "renaissance" -> stringResource(R.string.discover_era_line_renaissance)
    "baroque" -> stringResource(R.string.discover_era_line_baroque)
    "classical" -> stringResource(R.string.discover_era_line_classical)
    "romantic" -> stringResource(R.string.discover_era_line_romantic)
    "late_romantic" -> stringResource(R.string.discover_era_line_late_romantic)
    "modern" -> stringResource(R.string.discover_era_line_modern)
    else -> ""
}

/** "a · b · c", skipping empty parts. */
private fun joined(parts: List<String>) = parts.filter { it.isNotEmpty() }.joinToString(" · ")

// MARK: - Plates

/** Between Keşfet's plates: iOS's 34 pt (Browse.swift, 13 Dec), less the dp our 18 sp meta line adds under its text. */
internal val BrowsePlateGap = 33.dp

/**
 * A strip of paintings over a label: name (Literata 20), meta (13), chevron (board E4). The label
 * hugs its own plate, so a title never reads as the caption of the plate below it: 2 dp here looks
 * like 12, since Literata's line box is tall above the capitals (iOS BrowsePlate).
 */
@Composable
internal fun BrowsePlate(images: List<Art>, height: Dp, title: String, meta: String, onClick: () -> Unit) {
    val p = DC.palette
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        BrowseStrip(images, height)
        Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, style = Typography.titleS, color = p.ink)
                Text(meta, style = Typography.meta13, color = p.ink2)
            }
            Spacer(Modifier.width(12.dp))
            Chevron()
        }
    }
}

/** Paintings side by side, 2 dp apart, in a 16 dp rounded frame with a 0.5 dp rule ring. */
@Composable
internal fun BrowseStrip(images: List<Art>, height: Dp) {
    val p = DC.palette
    val shape = RoundedCornerShape(Radius.card)
    Row(
        Modifier.fillMaxWidth().height(height).clip(shape).background(p.background).border(0.5.dp, p.rule, shape),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        images.forEach { art ->
            FocusImage(art.url, art.placeholder, Modifier.weight(1f).fillMaxSize(), focalY = art.focalY)
        }
    }
}

// MARK: - Page frame

/**
 * Scroll page under a [PageTopBar]: the Literata title is part of the content, and the bar's
 * title fades in once it has scrolled away (iOS: inline title in the navigation bar).
 */
@Composable
private fun BrowsePage(navTitle: String, env: DiscoverEnv, scroll: ScrollState = rememberScrollState(), content: @Composable ColumnScope.() -> Unit) {
    val p = DC.palette
    val threshold = with(LocalDensity.current) { 48.dp.toPx() }
    Box(Modifier.fillMaxSize().background(p.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(64.dp + 8.dp))
            content()
            Spacer(Modifier.height(40.dp))
        }
        val away = scrolledAway(scroll.value > threshold)
        PageTopBar(navTitle, onBack = env.back, titleAlpha = away, backgroundAlpha = away)
    }
}

@Composable
private fun PageTitle(text: String) {
    Text(text, Modifier.gutter().semantics { heading() }, style = Typography.display, color = DC.palette.ink)
}

/** Published pieces, today's first, then by the year written (iOS `browsePieces`). */
@Composable
private fun browsePieces(env: DiscoverEnv, keep: (PieceSummary) -> Boolean): Pair<List<PieceSummary>, String?> {
    val libraryLoad by env.content.library.collectAsState()
    val today by env.content.today.collectAsState()
    val todayId = (today as? Load.Loaded)?.value?.id
    val pieces = remember(libraryLoad, todayId, keep) {
        (libraryLoad as? Load.Loaded)?.value.orEmpty().filter(keep).sortedWith(
            compareBy<PieceSummary> { if (it.id == todayId) 0 else 1 }.thenBy { it.year }.thenBy { it.title }
        )
    }
    return pieces to todayId
}

/**
 * The Library's row (board E5): 60 dp thumb, meta, Literata title, chevron. Locked pieces behave as
 * in the Library: a lock on the row, the paywall on tap (iOS BrowsePieceList).
 */
@Composable
private fun BrowsePieceList(pieces: List<PieceSummary>, todayId: String?, onOpen: (String) -> Unit) {
    val p = DC.palette
    val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
    pieces.forEach { piece ->
        val locked = access.isLocked(piece.id)
        Row(
            Modifier.gutter().hairlineTop()
                .clickable(onClickLabel = co.dailyclassical.app.ui.components.lockedClickLabel(locked)) {
                    if (locked) access.openPaywall() else onOpen(piece.id)
                }
                .then(Modifier.lockedSemantics(locked)).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FocusImage(
                piece.painting?.thumbUrl ?: piece.painting?.imageUrl, piece.painting?.placeholderColor,
                Modifier.size(60.dp).clip(RoundedCornerShape(Radius.thumbM)),
            )
            Column(Modifier.padding(start = 14.dp, end = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                co.dailyclassical.app.ui.components.PieceMetaLine(piece, isToday = piece.id == todayId, gift = access.isBirthdayGift(piece.id))
                Text(piece.title, style = Typography.rowTitleS, color = p.ink)
            }
            co.dailyclassical.app.ui.components.RowTrailing(locked)
        }
    }
}

/** "Kitaplık'ta göster": the Library with this filter set. */
@Composable
private fun ShowInLibrary(env: DiscoverEnv, filter: LibraryFilter) {
    val p = DC.palette
    Row(
        Modifier.gutter().hairlineTop().clickable(role = Role.Button) { env.filterLibrary(filter) }.padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.discover_show_in_library), Modifier.weight(1f),
            style = Typography.body15.copy(fontWeight = FontWeight.SemiBold), color = p.accent,
        )
        Chevron()
    }
}

// MARK: - Composers

@Composable
internal fun BrowseComposersPage(env: DiscoverEnv) {
    val p = DC.palette
    val composers by env.content.composers.collectAsState()
    val libraryLoad by env.content.library.collectAsState()
    val library = (libraryLoad as? Load.Loaded)?.value.orEmpty()
    val counts = remember(library) { library.groupingBy { it.composer.id }.eachCount() }
    var sort by rememberSaveable { mutableIntStateOf(0) }
    val language = env.content.language
    val az = remember(composers, language) {
        val c = collator(language)
        composers.values.sortedWith { a, b -> c.compare(a.shortName, b.shortName) }
    }
    val row = @Composable { c: Composer -> BrowseComposerRow(c, counts[c.id] ?: 0) { env.openComposer(c.id, c.name) } }

    BrowsePage(stringResource(R.string.discover_composers), env) {
        PageTitle(stringResource(R.string.discover_composers))
        Box(Modifier.gutter().padding(top = 18.dp, bottom = 8.dp)) {
            Segmented(listOf(stringResource(R.string.discover_sort_az), stringResource(R.string.discover_sort_era)), sort) { sort = it }
        }
        if (sort == 0) {
            az.forEach { row(it) }
        } else {
            BrowseArt.eras.forEach { era ->
                val list = composers.values.filter { it.era == era }.sortedBy { it.birthYear ?: 0 }
                if (list.isNotEmpty()) {
                    SectionLabel(joined(listOf(eraName(era), eraDates(era))), Modifier.gutter().padding(top = 26.dp, bottom = 10.dp))
                    list.forEach { row(it) }
                }
            }
        }
    }
}

@Composable
private fun BrowseComposerRow(composer: Composer, pieceCount: Int, onClick: () -> Unit) {
    val p = DC.palette
    val parts = buildList {
        if (composer.birthYear != null && composer.deathYear != null) {
            add(stringResource(R.string.discover_lifespan, composer.birthYear.toString(), composer.deathYear.toString()))
        }
        composer.nationality?.takeIf { it.isNotEmpty() }?.let { add(it) }
        if (pieceCount > 0) add(pluralStringResource(R.plurals.discover_count_pieces, pieceCount, pieceCount))
    }
    Row(
        Modifier.gutter().hairlineTop().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ComposerThumb(composer, 56.dp)
        Column(Modifier.padding(start = 14.dp, end = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(joined(parts), style = Typography.meta13, color = p.ink2)
            Text(composer.name, style = Typography.rowTitleS, color = p.ink)
        }
        Chevron()
    }
}

/** Two-segment control: chrome track, ink pill on the selected segment (TOKENS.md §4, board E5). */
@Composable
private fun Segmented(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val p = DC.palette
    ChromeSurface(Modifier.height(40.dp)) {
        Row(Modifier.padding(4.dp)) {
            labels.forEachIndexed { i, label ->
                val on = i == selected
                Box(
                    Modifier.height(32.dp).clip(CircleShape).background(if (on) p.ink else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(i) }.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label, style = if (on) Typography.chip.copy(fontWeight = FontWeight.SemiBold) else Typography.chip,
                        color = if (on) p.background else p.ink2,
                    )
                }
            }
        }
    }
}

// MARK: - Eras

@Composable
internal fun BrowseErasPage(env: DiscoverEnv) {
    val libraryLoad by env.content.library.collectAsState()
    val all = (libraryLoad as? Load.Loaded)?.value.orEmpty()
    val library = remember(all) { all.associateBy { it.id } }
    BrowsePage(stringResource(R.string.discover_eras), env) {
        PageTitle(stringResource(R.string.discover_eras))
        Column(Modifier.gutter().padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(BrowsePlateGap)) {
            BrowseArt.eras.forEach { era ->
                // Published pieces only: composers are listed before their pieces are published.
                val count = all.count { it.era == era }
                val meta = joined(listOf(eraDates(era), if (count > 0) pluralStringResource(R.plurals.discover_count_pieces, count, count) else ""))
                BrowsePlate(
                    images = BrowseArt.eraCollage[era].orEmpty().map { paintingArt(it, library, thumb = true) },
                    height = 110.dp, title = eraName(era), meta = meta,
                ) { env.push(BrowseRoute.Era(era)) }
            }
        }
    }
}

@Composable
internal fun BrowseEraPage(env: DiscoverEnv, era: String) {
    val p = DC.palette
    val libraryLoad by env.content.library.collectAsState()
    val composerMap by env.content.composers.collectAsState()
    val library = remember(libraryLoad) { (libraryLoad as? Load.Loaded)?.value.orEmpty().associateBy { it.id } }
    val keep = remember(era) { { piece: PieceSummary -> piece.era == era } }
    val (pieces, todayId) = browsePieces(env, keep)
    val composers = remember(composerMap, era) { composerMap.values.filter { it.era == era }.sortedBy { it.birthYear ?: 0 } }

    BrowsePage(eraName(era), env) {
        Box(Modifier.gutter()) {
            BrowseStrip(BrowseArt.eraCollage[era].orEmpty().map { paintingArt(it, library, thumb = true) }, 124.dp)
        }
        Text(eraName(era), Modifier.gutter().padding(top = 22.dp).semantics { heading() }, style = Typography.titleXL, color = p.ink)
        Text(eraDates(era), Modifier.gutter().padding(top = 6.dp), style = Typography.meta14, color = p.ink2)
        Text(eraLine(era), Modifier.gutter().padding(top = 14.dp), style = Typography.reading, color = p.ink)

        SectionLabel(stringResource(R.string.discover_composers), Modifier.gutter().padding(top = 30.dp, bottom = 14.dp))
        EraComposerRow(composers, env)

        Row(Modifier.gutter().padding(top = 30.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.discover_group_pieces), Modifier.weight(1f))
            if (pieces.isNotEmpty()) {
                Text(pluralStringResource(R.plurals.discover_count_pieces, pieces.size, pieces.size), style = Typography.meta13, color = p.ink2)
            }
        }
        if (pieces.isEmpty()) {
            Text(
                stringResource(R.string.discover_era_empty), Modifier.gutter().hairlineTop().padding(vertical = 12.dp),
                style = Typography.body15, color = p.ink2,
            )
        } else {
            BrowsePieceList(pieces, todayId, env.openPiece)
            ShowInLibrary(env, LibraryFilter(era = era))
        }
    }
}

/**
 * The era's composers, edge to edge. The gap between portraits follows the row's width so that a row that scrolls
 * never looks complete: at its start the last portrait is cut in half by the screen's edge, at its end the first one is.
 */
@Composable
private fun EraComposerRow(composers: List<Composer>, env: DiscoverEnv) {
    val portrait = 72.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val pitch = composerPitch(maxWidth, portrait)
        LazyRow(
            Modifier.fillMaxWidth(),
            // The first portrait, not its wider column, starts on the page's gutter.
            contentPadding = PaddingValues(horizontal = 24.dp - (pitch - portrait) / 2),
        ) {
            items(composers, key = { it.id }) { c ->
                // One line, never broken inside a name ("Mendelssohn"); the column is a little wider than the portrait.
                Column(
                    Modifier.width(pitch).clickable { env.openComposer(c.id, c.name) },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ComposerThumb(c, portrait)
                    Text(
                        c.shortName, Modifier.padding(horizontal = 3.dp), style = Typography.meta13, color = DC.palette.ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Distance from one portrait to the next: the value nearest the design's 106 dp that puts the edge through the middle
 * of a portrait. The margins are equal, so both ends match. Same rule as iOS (Browse.swift, EraComposerRow).
 */
internal fun composerPitch(width: Dp, portrait: Dp): Dp {
    val design = 106.dp
    val toMiddle = width - 24.dp - portrait / 2
    if (toMiddle <= design) return design
    val whole = floor(toMiddle / design)
    val wide = toMiddle / whole
    val tight = toMiddle / (whole + 1)
    return if (wide - design < design - tight) wide else tight
}

// MARK: - Forms

@Composable
internal fun BrowseFormsPage(env: DiscoverEnv) {
    val p = DC.palette
    val libraryLoad by env.content.library.collectAsState()
    val all = (libraryLoad as? Load.Loaded)?.value.orEmpty()
    val library = remember(all) { all.associateBy { it.id } }
    val forms = remember(all) { BrowseArt.forms.filter { f -> f != "other" && all.any { it.kind == f } } }

    BrowsePage(stringResource(R.string.discover_forms), env) {
        PageTitle(stringResource(R.string.discover_forms))
        Column(Modifier.padding(top = 20.dp)) {
            forms.forEach { form ->
                val count = all.count { it.kind == form }
                Row(
                    Modifier.gutter().hairlineTop().clickable { env.push(BrowseRoute.Form(form)) }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val art = BrowseArt.formImage[form]?.let { paintingArt(it, library, thumb = true) }
                    FocusImage(art?.url, art?.placeholder, Modifier.size(56.dp).clip(RoundedCornerShape(Radius.thumbM)))
                    Column(Modifier.padding(start = 14.dp, end = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(formTitle(form), style = Typography.rowTitleS, color = p.ink)
                        Text(pluralStringResource(R.plurals.discover_count_pieces, count, count), style = Typography.meta13, color = p.ink2)
                    }
                    Chevron()
                }
            }
        }
        Text(
            stringResource(R.string.discover_forms_footer), Modifier.gutter().hairlineTop().padding(top = 16.dp),
            style = Typography.meta13, color = p.ink3,
        )
    }
}

@Composable
internal fun BrowseFormPage(env: DiscoverEnv, form: String) {
    val p = DC.palette
    val keep = remember(form) { { piece: PieceSummary -> piece.kind == form } }
    val (pieces, todayId) = browsePieces(env, keep)
    BrowsePage(formTitle(form), env) {
        PageTitle(formTitle(form))
        Text(
            pluralStringResource(R.plurals.discover_form_meta, pieces.size, pieces.size),
            Modifier.gutter().padding(top = 10.dp, bottom = 16.dp), style = Typography.meta14, color = p.ink2,
        )
        BrowsePieceList(pieces, todayId, env.openPiece)
        if (pieces.isNotEmpty()) ShowInLibrary(env, LibraryFilter(form = form))
    }
}
