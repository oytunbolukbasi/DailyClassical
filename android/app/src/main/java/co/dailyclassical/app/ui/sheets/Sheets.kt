package co.dailyclassical.app.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.ui.components.lockedSemantics
import co.dailyclassical.app.data.Composer
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.PieceDocument
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.components.LocalGlossaryTap
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.RichText
import co.dailyclassical.app.ui.components.RichTextView
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.card
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage
import java.util.Locale

/** What the root presents over the current screen. */
sealed interface Sheet {
    data class ComposerPage(val id: String, val name: String) : Sheet
    data class Term(val id: String) : Sheet
    data class PieceGlossary(val document: PieceDocument) : Sheet
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
/**
 * [fullHeight] opens fully expanded at the content's height (capped below the status bar), so a
 * short sheet never opens cut off at the half-way stop; false keeps that stop for long lists.
 */
internal fun DCSheet(onDismiss: () -> Unit, fullHeight: Boolean, showHandle: Boolean = true, content: @Composable () -> Unit) {
    val p = DC.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = fullHeight),
        containerColor = p.background,
        contentColor = p.ink,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = if (showHandle) { { BottomSheetDefaults.DragHandle(color = p.ink3.copy(alpha = 0.55f), width = 36.dp, height = 5.dp) } } else null,
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) },
    ) {
        // Stops 12 dp below the status bar, as an iOS large sheet does.
        val density = androidx.compose.ui.platform.LocalDensity.current
        val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height
        val top = androidx.compose.foundation.layout.WindowInsets.statusBars.getTop(density)
        val max = with(density) { (window - top).toDp() } - 12.dp
        Box(Modifier.heightIn(max = max)) { content() }
    }
}

/** The root's sheet host: one sheet at a time, a term opened from a sheet replaces it. */
@Composable
fun SheetHost(
    sheet: Sheet?, content: ContentRepository, onDismiss: () -> Unit, onPresent: (Sheet) -> Unit,
    onOpenPiece: (String) -> Unit, onOpenGlossaryList: () -> Unit,
) {
    when (sheet) {
        null -> Unit
        is Sheet.ComposerPage -> DCSheet(onDismiss, fullHeight = true, showHandle = false) {
            CompositionLocalProvider(LocalGlossaryTap provides { onPresent(Sheet.Term(it)) }) {
                ComposerSheet(sheet, content, onDismiss) { onDismiss(); onOpenPiece(it) }
            }
        }
        is Sheet.Term -> DCSheet(onDismiss, fullHeight = true) {
            GlossaryTermSheet(sheet.id, content) { onDismiss(); onOpenGlossaryList() }
        }
        is Sheet.PieceGlossary -> DCSheet(onDismiss, fullHeight = false) {
            CompositionLocalProvider(LocalGlossaryTap provides { onPresent(Sheet.Term(it)) }) {
                PieceGlossarySheet(sheet.document, content)
            }
        }
    }
}

// MARK: Composer

@Composable
private fun ComposerSheet(ref: Sheet.ComposerPage, content: ContentRepository, onClose: () -> Unit, onOpenPiece: (String) -> Unit) {
    val p = DC.palette
    val composers by content.composers.collectAsState()
    val library by content.library.collectAsState()
    val details = composers[ref.id]
    val portrait = details?.portrait?.takeIf { it.imageUrl != null }
    val pieces = (library as? Load.Loaded)?.value?.filter { it.composer.id == ref.id }.orEmpty()
    val todayId = (content.today.collectAsState().value as? Load.Loaded)?.value?.id
    val name = details?.name ?: ref.name

    Box {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            if (portrait != null) {
                PortraitImage(portrait, Modifier.fillMaxWidth().height(310.dp), stringResource(R.string.composer_portrait_a11y, name))
                PortraitCaption(portrait, Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 8.dp))
            }
            Column(Modifier.padding(horizontal = Spacing.pageGutter).padding(bottom = 48.dp)) {
                Column(
                    Modifier.padding(top = if (portrait == null) 24.dp else 22.dp, end = if (portrait == null) 44.dp else 0.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(name, style = Typography.titleXL, color = p.ink, modifier = Modifier.semantics { heading() })
                    meta(details, pieces)?.let { Text(it, style = Typography.body15, color = p.ink2) }
                }
                val facts = details?.facts.orEmpty().filter { it.label in FACT_KEYS && it.value.isNotEmpty() }
                if (facts.isNotEmpty()) FactsCard(facts, Modifier.padding(top = 22.dp))
                val paragraphs = details?.bio.orEmpty().split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
                if (paragraphs.isNotEmpty()) {
                    Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        paragraphs.forEach { RichTextView(it) }
                    }
                }
                // The section keeps its own gutter so its strip runs to the sheet's edges.
                co.dailyclassical.app.ui.seruven.LocalSeruven.current?.let { h ->
                    Box(Modifier.bleedGutter()) {
                        co.dailyclassical.app.ui.seruven.SeruvenComposerSection(
                            content, h.store, ref.id, h.premium,
                            onOpenStory = { onClose(); h.openStory(it) },
                            onOpenComposer = { onClose(); h.openComposerJourney(ref.id) },
                        )
                    }
                }
                Column(
                    Modifier.padding(top = 28.dp).fillMaxWidth().hairlineTop().padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionLabel(stringResource(R.string.composer_section_in_app), keepsCase = true)
                    // Locked pieces carry a lock; a tap closes the sheet and opens the paywall (iOS ComposerSheet.open).
                    val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
                    pieces.forEach { piece ->
                        val locked = access.isLocked(piece.id)
                        ComposerPieceRow(piece, isToday = piece.id == todayId, locked = locked) {
                            if (locked) { onClose(); access.openPaywall() } else onOpenPiece(piece.id)
                        }
                    }
                    Text(stringResource(R.string.composer_more_pieces), style = Typography.meta13, color = p.ink3)
                }
            }
        }
        // Close: a dark circle over the portrait, an ink one on the plain page.
        Surface(
            onClick = onClose, shape = CircleShape,
            color = if (portrait != null) Color(0xB8111010) else p.fill,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp).size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(16.dp),
                    tint = if (portrait != null) Color(0xFFF0EBE3) else p.ink,
                )
            }
        }
        if (portrait != null) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).size(36.dp, 5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.7f)))
        }
    }
}

/** Full sheet width inside a column padded by the page gutter. */
private fun Modifier.bleedGutter(): Modifier = layout { measurable, constraints ->
    val gutter = Spacing.pageGutter.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth + gutter * 2))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-gutter, 0) }
}

private val FACT_KEYS = setOf("born", "died", "symphonies", "bestKnownFor")

@Composable
private fun meta(details: Composer?, pieces: List<PieceSummary>): String? {
    val parts = mutableListOf<String>()
    val b = details?.birthYear; val d = details?.deathYear
    if (b != null && d != null) parts += "$b – $d"
    details?.nationality?.takeIf { it.isNotEmpty() }?.let { parts += it }
    (details?.era ?: pieces.firstOrNull()?.era)?.let { parts += eraName(it) }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}

@Composable
fun eraName(era: String): String = stringResource(
    when (era) {
        "renaissance" -> R.string.era_renaissance
        "baroque" -> R.string.era_baroque
        "classical" -> R.string.era_classical
        "romantic" -> R.string.era_romantic
        "late_romantic" -> R.string.era_late_romantic
        "modern" -> R.string.era_modern
        else -> R.string.era_other
    }
)

@Composable
private fun FactsCard(facts: List<Composer.Fact>, modifier: Modifier) {
    val p = DC.palette
    Column(
        modifier.fillMaxWidth().card().padding(vertical = Spacing.cardPaddingV, horizontal = Spacing.cardPaddingH),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        facts.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { fact ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(factLabel(fact.label).uppercase(Locale.getDefault()), style = Typography.micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal), color = p.ink3)
                        RichTextView(fact.value, style = Typography.meta13, color = p.ink)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun factLabel(key: String): String = stringResource(
    when (key) {
        "born" -> R.string.composer_fact_born
        "died" -> R.string.composer_fact_died
        "symphonies" -> R.string.composer_fact_symphonies
        else -> R.string.composer_fact_bestKnownFor
    }
)

@Composable
private fun ComposerPieceRow(piece: PieceSummary, isToday: Boolean, locked: Boolean, onClick: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = co.dailyclassical.app.ui.components.lockedClickLabel(locked), onClick = onClick)
            .lockedSemantics(locked).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PaintingImage(
            piece.painting?.thumbUrl ?: piece.painting?.imageUrl, piece.painting?.placeholderColor,
            Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
        )
        Column(Modifier.padding(start = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(piece.title, style = Typography.rowTitleXS, color = p.ink)
            Text(if (isToday) stringResource(R.string.composer_piece_today) else piece.year.toString(), style = Typography.meta13, color = p.ink2)
        }
        if (locked) Icon(painterResource(R.drawable.ic_lock), null, Modifier.padding(start = 12.dp).size(16.dp), tint = p.ink3)
    }
}

/** Cover crop with the portrait's focal point (CSS object-position 50% focalY). */
@Composable
private fun PortraitImage(portrait: Composer.Portrait, modifier: Modifier, description: String) {
    val bg = portrait.placeholderColor?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() } ?: DC.palette.stripeA
    val y = ((portrait.focalY ?: 0.5).toFloat() * 2f - 1f)
    Box(modifier.background(bg)) {
        AsyncImage(
            model = portrait.imageUrl, contentDescription = description, contentScale = ContentScale.Crop,
            alignment = androidx.compose.ui.BiasAlignment(0f, y), modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun PortraitCaption(portrait: Composer.Portrait, modifier: Modifier) {
    val p = DC.palette
    val german = Locale.getDefault().language == "de"
    Row(modifier) {
        Box(Modifier.offset(y = 8.dp).width(14.dp).height(1.dp).background(p.ink3))
        Spacer(Modifier.width(8.dp))
        Text(
            buildAnnotatedString {
                append("${portrait.artist}, ")
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(portrait.title) }
                portrait.year?.takeIf { it.isNotEmpty() }?.let { append(", " + if (german && it.startsWith("c. ")) "um " + it.drop(3) else it) }
                append(".")
                portrait.collection?.takeIf { it.isNotEmpty() }?.let { append(" $it.") }
                if (!(portrait.license ?: "").startsWith("Public domain")) portrait.creditLine?.let { append(" $it.") }
            },
            style = Typography.caption, color = p.ink3,
        )
    }
}

// MARK: Glossary

@Composable
private fun GlossaryTermSheet(termId: String, content: ContentRepository, onSeeAll: () -> Unit) {
    val p = DC.palette
    val glossary by content.glossary.collectAsState()
    var shown by remember { mutableStateOf(termId) }
    val term = glossary[shown]
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 24.dp).navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(term?.term ?: shown, style = Typography.titleM, color = p.ink, modifier = Modifier.semantics { heading() })
        // A term inside the definition replaces this one in place.
        CompositionLocalProvider(LocalGlossaryTap provides { shown = it }) {
            term?.let { RichTextView(it.definition) }
        }
        // iOS GlossaryTermSheet: "See all terms in Library ›", a 44 dp target that doesn't move the layout.
        Text(
            stringResource(R.string.glossary_sheet_see_all), style = Typography.meta13, color = p.accent,
            modifier = Modifier.clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onSeeAll).padding(vertical = 8.dp),
        )
    }
}

/** Every glossary term used in this piece, in reading order (the docked glossary button). */
@Composable
private fun PieceGlossarySheet(document: PieceDocument, content: ContentRepository) {
    val p = DC.palette
    val glossary by content.glossary.collectAsState()
    val ids = remember(document) {
        val texts = document.bigPicture.facts + document.movements.flatMap { m ->
            listOf(m.summary.orEmpty()) + m.mainIdeas.map { it.description } + m.stops.flatMap { listOf(it.hear, it.happening) } + m.notice + m.notes.map { it.body }
        } + document.threads.map { it.body }
        texts.flatMap { t -> Regex("""\[\[([^|\]]+)""").findAll(t).map { it.groupValues[1] }.toList() }.distinct()
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 32.dp).navigationBarsPadding()) {
        Text(stringResource(R.string.piece_glossary), style = Typography.titleM, color = p.ink, modifier = Modifier.padding(bottom = 16.dp))
        ids.mapNotNull { glossary[it] }.forEach { term ->
            Column(Modifier.fillMaxWidth().hairlineTop().padding(vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(term.term, style = Typography.rowTitle, color = p.ink)
                RichTextView(term.definition, style = Typography.body15, color = p.ink2)
            }
        }
    }
}

@Suppress("unused")
private fun plain(s: String) = RichText.plain(s)
