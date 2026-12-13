package co.dailyclassical.app.ui.piece

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ApiError
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.ListeningStop
import co.dailyclassical.app.data.Movement
import co.dailyclassical.app.data.Piece
import co.dailyclassical.app.data.clock
import co.dailyclassical.app.ui.components.ComposerLink
import co.dailyclassical.app.ui.components.PaintingCaption
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.PrimaryCapsule
import co.dailyclassical.app.ui.components.RichTextView
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.card
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/** The listening guide (iOS Features/Piece/PieceScreen.swift, Android boards E2 / E3). */
@Composable
fun PieceScreen(
    id: String, content: ContentRepository,
    onBack: () -> Unit, onOpenComposer: (String, String) -> Unit, onOpenArtwork: (Piece) -> Unit,
    onOpenGlossary: (co.dailyclassical.app.data.PieceDocument) -> Unit,
    isFavourite: Boolean = false, onToggleFavourite: () -> Unit = {},
) {
    var piece by remember(id) { mutableStateOf(content.cached(id)) }
    var error by remember(id) { mutableStateOf<ApiError?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(id, attempt) {
        if (piece == null) try { piece = content.piece(id); error = null } catch (e: ApiError) { error = e }
    }
    val p = DC.palette
    Box(Modifier.fillMaxSize().background(p.background)) {
        when {
            piece != null -> PieceContent(piece!!, onBack, onOpenComposer, onOpenArtwork, onOpenGlossary, isFavourite, onToggleFavourite)
            error != null -> PieceFailed(error!!, onBack) { attempt++ }
            else -> PieceSkeleton()
        }
    }
}

/** A block of the page whose position the scroll tracking needs. */
private sealed interface Anchor {
    data class Header(val movement: Int) : Anchor
    data class Stop(val movement: Int, val index: Int) : Anchor
}

private data class Span(val top: Float, val bottom: Float) {
    val center get() = (top + bottom) / 2
}

@Composable
private fun PieceContent(
    piece: Piece, onBack: () -> Unit, onOpenComposer: (String, String) -> Unit, onOpenArtwork: (Piece) -> Unit,
    onOpenGlossary: (co.dailyclassical.app.data.PieceDocument) -> Unit,
    isFavourite: Boolean = false, onToggleFavourite: () -> Unit = {},
) {
    val p = DC.palette
    val density = LocalDensity.current
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val movements = piece.document.movements
    val anchors = remember(piece.id) { mutableStateMapOf<Anchor, Span>() }
    var jumpTarget by remember { mutableStateOf<Int?>(null) }

    // The reader follows the music: the screen must not dim or lock.
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val statusTop = with(density) { WindowInsets.statusBars.getTop(this).toFloat() }
    val barBottom = statusTop + with(density) { 64.dp.toPx() }  // the floating circles' row

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = with(density) { maxHeight.toPx() }
        val heroHeight = minOf(300.dp, maxHeight * 0.37f)

        // Docked once Movement I's header has scrolled under the circles' row.
        val docked by remember { derivedStateOf {
            val h = anchors[Anchor.Header(1)] ?: return@derivedStateOf false
            h.top - scroll.value <= barBottom
        } }
        // Past the painting the page runs under the circles: they get the soft top fade (iOS scroll-edge effect).
        val heroPx = with(density) { heroHeight.toPx() } + statusTop
        val overText by remember { derivedStateOf { scroll.value > heroPx - barBottom } }
        val readingLine by remember { derivedStateOf { scroll.value + (barBottom + viewport) / 2 } }
        val trackedMovement by remember { derivedStateOf {
            movements.lastOrNull { m -> (anchors[Anchor.Header(m.index)]?.top ?: Float.MAX_VALUE) - scroll.value <= barBottom + 1 }?.index ?: 1
        } }
        val currentStop by remember { derivedStateOf {
            if (!docked) return@derivedStateOf null
            val m = trackedMovement
            val stops = anchors.filterKeys { it is Anchor.Stop && it.movement == m }
            if (stops.isEmpty()) return@derivedStateOf null
            val first = stops.values.minOf { it.top }; val last = stops.values.maxOf { it.bottom }
            if (readingLine < first - 80 || readingLine > last + 80) return@derivedStateOf null
            stops.minByOrNull { abs(it.value.center - readingLine) }?.key as? Anchor.Stop
        } }
        LaunchedEffect(scroll.isScrollInProgress) { if (!scroll.isScrollInProgress) jumpTarget = null }

        fun jump(to: Int) {
            val top = anchors[Anchor.Header(to)]?.top ?: return
            jumpTarget = to
            scope.launch { scroll.animateScrollTo((top - barBottom).toInt().coerceAtLeast(0)) }
        }
        val current = jumpTarget ?: trackedMovement
        co.dailyclassical.app.ui.SystemBarIcons(darkIcons = overText)

        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            PieceHeader(piece, heroHeight, onOpenComposer, onOpenArtwork)
            BigPicture(piece)
            if (movements.isNotEmpty()) MovementsTable(piece, ::jump)
            movements.forEach { m ->
                MovementHeader(m, Modifier.onGloballyPositioned {
                    val y = it.positionInParent().y
                    anchors[Anchor.Header(m.index)] = Span(y, y + it.size.height)
                }) {
                    if (m.index == 1 && movements.size > 1) {
                        MovementSwitcher(movements, if (docked) current else 1, Modifier.alpha(if (docked) 0f else 1f), ::jump)
                    }
                }
                m.summary?.let { RichTextView(it, Modifier.gutter().padding(top = 18.dp)) }
                if (m.mainIdeas.isNotEmpty()) MainIdeas(m, piece.contentLocale)
                if (m.stops.isNotEmpty()) {
                    StopsHeader(piece)
                    m.stops.forEachIndexed { i, stop ->
                        val anchor = Anchor.Stop(m.index, i)
                        val cur = currentStop
                        val focus = when {
                            cur == null || cur.movement != m.index -> Focus.None
                            cur.index == i -> Focus.Current
                            i < cur.index -> Focus.Passed
                            else -> Focus.Upcoming
                        }
                        ListeningStopRow(
                            stop, focus, isLast = i == m.stops.lastIndex,
                            modifier = Modifier.gutter().padding(top = if (i == 0) 0.dp else 14.dp)
                                .onGloballyPositioned {
                                    val y = it.positionInParent().y
                                    anchors[anchor] = Span(y, y + it.size.height)
                                },
                        )
                    }
                }
                if (m.notice.isNotEmpty()) Notice(m)
                if (m.notes.isNotEmpty()) Notes(m)
            }
            if (piece.document.threads.isNotEmpty()) Threads(piece)
            RecordingsCard(piece)
            co.dailyclassical.app.ui.seruven.LocalSeruven.current?.let { h ->
                co.dailyclassical.app.ui.seruven.SeruvenPieceBridge(
                    h.content, h.store, piece.id, h.premium, onOpenStory = h.openStory, modifier = Modifier.gutter(),
                )
            }
            Sources(piece)
            Spacer(Modifier.height(44.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }

        // Top: a soft fade once reading (E3), then the circles' row.
        val fade by animateFloatAsState(if (overText) 1f else 0f, tween(200), label = "fade")
        Box(
            Modifier.fillMaxWidth().height(with(density) { (barBottom + 24.dp.toPx()).toDp() }).alpha(fade)
                .background(Brush.verticalGradient(0f to p.background, 0.75f to p.background, 1f to p.background.copy(alpha = 0f)))
        )
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp).padding(top = 8.dp).height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleButton(R.drawable.ic_chevron_back, stringResource(R.string.common_back), onClick = onBack)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                androidx.compose.animation.AnimatedVisibility(docked && movements.size > 1, enter = fadeIn(tween(200)), exit = fadeOut(tween(150))) {
                    MovementSwitcher(movements, current, onSelect = ::jump)
                }
            }
            if (!docked) {
                CircleButton(
                    if (isFavourite) R.drawable.ic_heart_fill else R.drawable.ic_heart,
                    stringResource(if (isFavourite) R.string.favourites_remove else R.string.piece_favourite),
                    tint = if (isFavourite) DC.palette.accent else DC.palette.ink, onClick = onToggleFavourite,
                )
                if (piece.painting != null) {
                    Spacer(Modifier.width(8.dp))
                    CircleButton(R.drawable.ic_expand, stringResource(R.string.piece_view_artwork), iconSize = 20.dp) { onOpenArtwork(piece) }
                }
            } else {
                CircleButton(R.drawable.ic_glossary_book, stringResource(R.string.piece_glossary), iconSize = 20.dp) { onOpenGlossary(piece.document) }
            }
        }

        // Floating "Open in Spotify" over a 150 dp fade, until Movement I docks.
        AnimatedVisibility(!docked, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(p.background.copy(alpha = 0f), p.background.copy(alpha = 0.92f), p.background)))
                    .navigationBarsPadding().padding(top = 70.dp, bottom = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                PrimaryCapsule(stringResource(R.string.piece_open_spotify)) {
                    piece.referenceRecording?.spotifyUrl?.let { url ->
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleButton(icon: Int, label: String, iconSize: Dp = 22.dp, tint: androidx.compose.ui.graphics.Color = DC.palette.ink, onClick: () -> Unit) {
    co.dailyclassical.app.ui.components.ChromeSurface(Modifier.size(44.dp), onClick = onClick) {
        Box(Modifier.fillMaxSize().semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(iconSize), tint = tint)
        }
    }
}

/** I · II · III · IV in a chrome capsule; the current one is a filled ink circle (E3). */
@Composable
private fun MovementSwitcher(movements: List<Movement>, current: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    val p = DC.palette
    val segment = when { movements.size <= 5 -> 44.dp; movements.size == 6 -> 36.dp; else -> 31.dp }
    co.dailyclassical.app.ui.components.ChromeSurface(modifier.height(44.dp)) {
        Row(Modifier.padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            movements.take(7).forEach { m ->
                val selected = m.index == current
                val label = stringResource(R.string.piece_switcher_a11y, m.numeral)
                Box(
                    Modifier.size(segment, 40.dp).clip(CircleShape)
                        .background(if (selected) p.ink else Color.Transparent)
                        .clickable { onSelect(m.index) }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(m.numeral, style = Typography.rowTitleXS, color = if (selected) p.background else p.ink2)
                }
            }
        }
    }
}

@Composable
private fun PieceHeader(piece: Piece, heroHeight: Dp, onOpenComposer: (String, String) -> Unit, onOpenArtwork: (Piece) -> Unit) {
    val p = DC.palette
    Column {
        PaintingImage(
            piece.painting?.imageUrl, piece.painting?.placeholderColor,
            Modifier.fillMaxWidth().height(heroHeight + with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() })
                .clickable(enabled = piece.painting != null) { onOpenArtwork(piece) },
            contentDescription = piece.painting?.let { stringResource(R.string.today_painting_a11y, it.title, it.artist) },
        )
        piece.painting?.let { Box(Modifier.gutter().padding(top = 14.dp)) { PaintingCaption(it) } }
        Column(Modifier.gutter().padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ComposerLink(piece.composer.name) { onOpenComposer(piece.composer.id, piece.composer.name) }
            Text(piece.headerTitle, style = Typography.titleXL, color = p.ink, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(R.string.piece_meta, piece.year.toString(), pluralStringResource(R.plurals.minutes, piece.durationMin, piece.durationMin)),
                style = Typography.meta14, color = p.ink2,
            )
            Text(piece.hook, style = Typography.hookL, color = p.ink, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun BigPicture(piece: Piece) {
    val p = DC.palette
    val bp = piece.document.bigPicture
    if (bp.facts.isEmpty() && bp.inOneLine == null) return
    Column(
        Modifier.gutter().padding(top = 28.dp).hairlineTop().padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionLabel(stringResource(R.string.piece_section_big_picture))
        bp.facts.forEach { RichTextView(it) }
        bp.inOneLine?.let {
            RichTextView(stringResource(R.string.piece_in_one_line) + " " + it, Modifier.padding(top = 4.dp), style = Typography.readingItalic, color = p.ink2)
        }
    }
}

@Composable
private fun MovementsTable(piece: Piece, onJump: (Int) -> Unit) {
    val p = DC.palette
    Column(Modifier.gutter().padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.piece_section_movements))
        Column(Modifier.fillMaxWidth().card()) {
            piece.document.movements.forEach { m ->
                Row(
                    Modifier.fillMaxWidth().hairlineTop(if (m.index > 1) 1.dp else 0.dp)
                        .clickable { onJump(m.index) }.padding(vertical = 13.dp, horizontal = 16.dp),
                ) {
                    Text(m.numeral, style = Typography.rowTitleS, color = p.accent, modifier = Modifier.width(40.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(m.displayHeading, style = Typography.rowTitleXS, color = p.ink)
                        val meta = m.metaLine(includeDuration = false)
                        if (meta.isNotEmpty()) Text(meta, style = Typography.meta13, color = p.ink2)
                    }
                    m.durationSec?.let { Text(clock(it), style = Typography.meta14.copy(fontFeatureSettings = "tnum"), color = p.ink2, modifier = Modifier.padding(start = 12.dp)) }
                }
            }
        }
        piece.referenceRecording?.let {
            Text(stringResource(R.string.piece_movements_footnote, it.citation(fullNames = true)), style = Typography.caption, color = p.ink3)
        }
    }
}

@Composable
private fun MovementHeader(m: Movement, modifier: Modifier, trailing: @Composable () -> Unit) {
    val p = DC.palette
    Column(
        Modifier.gutter().padding(top = if (m.index == 1) 40.dp else 44.dp).then(modifier)
            .hairlineTop(if (m.index == 1) 0.dp else 1.dp).padding(top = if (m.index == 1) 0.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.piece_movement_label, m.numeral), Modifier.weight(1f))
            trailing()
        }
        Text(m.displayHeading, style = Typography.titleM, color = p.ink, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val meta = m.metaLine(includeDuration = true)
        if (meta.isNotEmpty()) Text(meta, style = Typography.meta13, color = p.ink2)
    }
}

@Composable
private fun MainIdeas(m: Movement, locale: String) {
    val p = DC.palette
    Column(Modifier.gutter().padding(top = 30.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.piece_section_main_ideas))
        m.mainIdeas.forEachIndexed { i, idea ->
            Column(
                Modifier.fillMaxWidth().hairlineTop(if (i == 0) 0.dp else 1.dp).padding(top = if (i == 0) 0.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                idea.name?.let { Text(it, style = Typography.readingMedium, color = p.ink) }
                val d = idea.description
                RichTextView(d.take(1).uppercase(Locale.forLanguageTag(locale)) + d.drop(1), style = Typography.body15, color = p.ink2)
            }
        }
    }
}

@Composable
private fun StopsHeader(piece: Piece) {
    val p = DC.palette
    Column(Modifier.gutter().padding(top = 34.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(R.string.piece_section_stops))
        piece.referenceRecording?.let {
            Text(stringResource(R.string.piece_stops_note, it.citation()), style = Typography.meta13, color = p.ink2)
        }
    }
}

enum class Focus { None, Current, Passed, Upcoming }

/** Timeline rail + card: time, what you hear, what is happening (iOS ListeningStopRow). */
@Composable
private fun ListeningStopRow(stop: ListeningStop, focus: Focus, isLast: Boolean, modifier: Modifier = Modifier) {
    val p = DC.palette
    val faded = focus == Focus.Passed || focus == Focus.Upcoming
    val timed = stop.startSec != null
    Row(modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.width(14.dp).fillMaxHeight().padding(top = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(16.dp, 8.dp), contentAlignment = Alignment.Center) {
                if (focus == Focus.Current) Box(Modifier.size(16.dp).clip(CircleShape).background(p.accent.copy(alpha = 0.18f)))
                val hollow = !timed || focus == Focus.Upcoming
                val dotAlpha = if (focus == Focus.Passed) 0.4f else 1f
                if (hollow) {
                    Box(Modifier.size(8.dp).alpha(dotAlpha).border(1.5.dp, if (focus == Focus.Upcoming) p.ink3 else p.accent, CircleShape))
                } else {
                    Box(Modifier.size(8.dp).alpha(dotAlpha).clip(CircleShape).background(p.accent))
                }
            }
            if (!isLast) Box(Modifier.padding(top = 6.dp).width(1.dp).weight(1f).background(p.rule))
        }
        Column(
            Modifier.weight(1f).card().padding(vertical = Spacing.cardPaddingV, horizontal = Spacing.cardPaddingH),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val start = stop.startSec
            if (start != null) {
                val end = stop.endSec
                Text(
                    if (end != null) stringResource(R.string.piece_stop_range, clock(start), clock(end))
                    else stringResource(R.string.piece_stop_single, clock(start)),
                    style = Typography.stopTime, color = if (faded) p.ink3 else p.accent,
                )
                stop.label?.let { Text(it, style = Typography.noTimeLabel, color = p.ink2) }
            } else {
                Text(stop.label ?: "", style = Typography.noTimeLabel, color = if (faded) p.ink3 else p.ink2)
            }
            RichTextView(stop.hear, style = Typography.readingMedium, color = if (faded) p.ink3 else p.ink, termColor = if (faded) p.ink3 else p.accent)
            if (stop.happening.isNotEmpty()) {
                RichTextView(
                    stop.happening, Modifier.alpha(if (faded) 0.75f else 1f), style = Typography.body15,
                    color = if (faded) p.ink3 else p.ink2, termColor = if (faded) p.ink3 else p.accent,
                )
            }
        }
    }
}

@Composable
private fun Notice(m: Movement) {
    val p = DC.palette
    Column(Modifier.gutter().padding(top = 34.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.piece_section_notice))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            m.notice.forEachIndexed { i, tip ->
                Row {
                    Text("${i + 1}", style = Typography.reading, color = p.accent, modifier = Modifier.width(32.dp))
                    RichTextView(tip, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Notes(m: Movement) {
    Column(Modifier.gutter().padding(top = 34.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        m.notes.forEach { note ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionLabel(note.title)
                RichTextView(note.body)
            }
        }
    }
}

@Composable
private fun Threads(piece: Piece) {
    Column(
        Modifier.gutter().padding(top = 44.dp).hairlineTop().padding(top = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionLabel(stringResource(R.string.piece_section_threads))
        piece.document.threads.forEach { t ->
            val title = t.title
            if (title != null) {
                RichTextView(t.body, prefix = buildAnnotatedString {
                    withStyle(Typography.readingMedium.toSpanStyle()) { append("$title. ") }
                })
            } else {
                RichTextView(t.body)
            }
        }
    }
}

@Composable
private fun RecordingsCard(piece: Piece) {
    val p = DC.palette
    val ref = piece.referenceRecording ?: return
    val context = LocalContext.current
    Column(Modifier.gutter().padding(top = 40.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.piece_section_recordings))
        Row(
            Modifier.fillMaxWidth().card()
                .clickable { ref.spotifyUrl?.let { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, it.toUri())) } } }
                .padding(vertical = Spacing.cardPaddingV, horizontal = Spacing.cardPaddingH),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(ref.performers, style = Typography.readingMedium, color = p.ink)
                Text(
                    stringResource(R.string.piece_reference_suffix, listOfNotNull(ref.label, ref.displayYear).joinToString(", ")),
                    style = Typography.meta13, color = p.ink2,
                )
            }
            Icon(painterResource(R.drawable.ic_open_external), null, Modifier.padding(start = 12.dp).size(20.dp), tint = p.ink3)
        }
    }
}

@Composable
private fun Sources(piece: Piece) {
    val p = DC.palette
    Column(
        Modifier.gutter().padding(top = 40.dp).hairlineTop().padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionLabel(stringResource(R.string.piece_section_sources), Modifier.padding(bottom = 4.dp))
        piece.painting?.let { painting ->
            val credit = "${painting.artist}, ${painting.title}, ${painting.yearLabel}. ${painting.collection}."
            Text(
                if (painting.rightsStatus == "public_domain") stringResource(R.string.piece_sources_painting_pd, credit)
                else stringResource(R.string.piece_sources_painting, credit),
                style = Typography.caption, color = p.ink3,
            )
        }
        piece.referenceRecording?.let { ref ->
            Text(
                stringResource(R.string.piece_sources_recording, listOfNotNull(ref.label, ref.displayYear).joinToString(", ")),
                style = Typography.caption, color = p.ink3,
            )
        }
    }
}

@Composable
fun PieceSkeleton() {
    val p = DC.palette
    BoxWithConstraints(Modifier.fillMaxSize().background(p.background)) {
        val hero = minOf(300.dp, maxHeight * 0.37f)
        Column {
            Box(Modifier.fillMaxWidth().height(hero).background(p.skeleton))
            Column(Modifier.padding(horizontal = 24.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(120.dp, 12.dp).background(p.skeleton))
                Box(Modifier.size(200.dp, 14.dp).background(p.skeleton))
                Box(Modifier.fillMaxWidth().height(26.dp).background(p.skeleton))
                Box(Modifier.fillMaxWidth(0.7f).height(26.dp).background(p.skeleton))
            }
        }
    }
}

@Composable
private fun PieceFailed(error: ApiError, onBack: () -> Unit, retry: () -> Unit) {
    val p = DC.palette
    val offline = error is ApiError.Offline
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.align(Alignment.Center).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (offline) Icon(painterResource(R.drawable.ic_offline), null, Modifier.size(32.dp), tint = p.ink3)
            Text(stringResource(if (offline) R.string.state_offline_title else R.string.state_error_generic), style = Typography.titleS, color = p.ink)
            Text(stringResource(if (offline) R.string.state_offline_body else R.string.state_error_body), style = Typography.body15, color = p.ink2)
            TextButton(onClick = retry) { Text(stringResource(R.string.state_retry), style = Typography.buttonS, color = p.accent) }
        }
        Box(Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp)) {
            CircleButton(R.drawable.ic_chevron_back, stringResource(R.string.common_back), onClick = onBack)
        }
    }
}
