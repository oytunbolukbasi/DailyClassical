package co.dailyclassical.app.ui.seruven

import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ApiError
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.data.SeruvenCard
import co.dailyclassical.app.data.SeruvenMoment
import co.dailyclassical.app.data.SeruvenStore
import co.dailyclassical.app.data.SeruvenSummary
import co.dailyclassical.app.ui.SystemBarIcons
import co.dailyclassical.app.ui.account.SolidButton
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.discover.FocusImage
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Palette
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val CARD_DURATION_S = 6f

/**
 * The Serüven story viewer (V1–V7), iOS Features/Seruven/StoryViewer.swift: one card at a time,
 * tapped through like stories (right two thirds forward, left third back), thin segments at the
 * top and the close button. A Premium moment shows its hook, then the lock sheet (V7). Reaching
 * the last card marks the moment as read. Each card advances on its own after 6 s (the current
 * segment fills); touching and holding pauses, and so do [paused] (e.g. the host's paywall), the
 * app leaving the foreground and TalkBack. The last card stays until closed. Closes with the X,
 * system back, tapping past the last card, or swiping down (the viewer follows the finger, scaled,
 * over a dimmed app). Draw it as a full-screen overlay above the app (not a pushed route), so the
 * swipe-down shows the app behind it.
 *
 * [onOpenPiece] does not close the viewer: the host closes it and opens the piece. [onLocked]
 * opens the paywall ("See Premium").
 */
@Composable
fun StoryViewer(
    content: ContentRepository,
    store: SeruvenStore,
    momentId: String,
    premium: Boolean,
    onClose: () -> Unit,
    onLocked: () -> Unit,
    onOpenPiece: (String) -> Unit,
    paused: Boolean = false,
) {
    val p = DC.palette
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val language = content.language
    val libraryLoad by content.library.collectAsState()
    val library = (libraryLoad as? Load.Loaded)?.value
    SystemBarIcons(darkIcons = true)
    val close by rememberUpdatedState(onClose)
    BackHandler { close() }

    var currentId by rememberSaveable(momentId) { mutableStateOf(momentId) }
    var shownId by rememberSaveable { mutableStateOf<String?>(null) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var moment by remember { mutableStateOf<SeruvenMoment?>(null) }
    var failed by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    /** 0…1 fill of the current card's segment. */
    var progress by remember { mutableFloatStateOf(0f) }
    var holding by remember { mutableStateOf(false) }
    /** Downward drag of the whole viewer, px. */
    var dragY by remember { mutableFloatStateOf(0f) }
    val isPaused by rememberUpdatedState(paused)
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val touchExploration = remember {
        context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true
    }

    val m = moment
    val locked = m != null && store.isLocked(m, premium)

    fun finish(mm: SeruvenMoment) {
        if (!store.isRead(mm.id)) store.markRead(mm.id)
    }

    fun go(i: Int) {
        val mm = moment ?: return
        if (i < 0) return
        if (i >= mm.cards.size) { close(); return }
        index = i
        if (i == mm.cards.size - 1) finish(mm)
    }

    // The index gives the "Next moment" row (the viewer can open from a link before Serüven has loaded).
    LaunchedEffect(language) { store.ensureLoaded(language) }

    LaunchedEffect(currentId, language, reloadKey) {
        failed = false
        try {
            val loaded = store.moment(currentId, language)
            if (shownId != loaded.id) { index = 0; shownId = loaded.id }
            index = index.coerceIn(0, max(0, loaded.cards.size - 1))
            moment = loaded
            if (loaded.cards.size == 1) finish(loaded)
        } catch (e: ApiError) {
            failed = true
        }
    }

    // Fills the current segment over 6 s, then moves to the next card.
    LaunchedEffect(m?.id, index, locked, touchExploration) {
        progress = 0f
        val mm = m ?: return@LaunchedEffect
        if (locked || touchExploration) return@LaunchedEffect
        val tick = 1f / 30f
        while (isActive) {
            delay(33)
            if (holding || isPaused || !lifecycle.isAtLeast(Lifecycle.State.RESUMED)) continue
            progress = min(1f, progress + tick / CARD_DURATION_S)
            if (progress >= 1f) {
                if (index < mm.cards.size - 1) go(index + 1)
                return@LaunchedEffect
            }
        }
    }

    val safeTop = max(WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value, 20f).dp
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val px = { dp: Float -> with(density) { dp.dp.toPx() } }
    val nextLabel = stringResource(R.string.seruven_next)
    val previousLabel = stringResource(R.string.seruven_previous)

    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f * max(0f, 1f - dragY / px(500f))))) {
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationY = dragY
                    val s = 1f - min(dragY, px(500f)) / px(2500f)
                    scaleX = s; scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    if (dragY > 0f) { clip = true; shape = RoundedCornerShape(28.dp) }
                }
                .background(p.background)
                .pointerInput(locked, m?.id) {
                    val slop = viewConfiguration.touchSlop
                    val longPress = viewConfiguration.longPressTimeoutMillis
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        holding = true
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, down.position)
                        var dragging = false
                        var moved = false
                        var up: PointerInputChange? = null
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            tracker.addPosition(change.uptimeMillis, change.position)
                            val d: Offset = change.position - down.position
                            if (abs(d.x) > slop || abs(d.y) > slop) moved = true
                            if (!dragging && d.y > slop && d.y > abs(d.x)) dragging = true
                            if (dragging) { dragY = max(0f, d.y); change.consume() }
                            if (!change.pressed) { up = change; break }
                        }
                        holding = false
                        if (dragging) {
                            val predicted = dragY + tracker.calculateVelocity().y * 0.5f
                            if (dragY > px(140f) || predicted > px(420f)) {
                                close()
                            } else {
                                val from = dragY
                                scope.launch {
                                    animate(from, 0f, animationSpec = if (reduceMotion) snap() else spring(0.85f, Spring.StiffnessMediumLow)) { v, _ -> dragY = v }
                                }
                            }
                        } else if (up != null && !moved && !up.isConsumed && !locked &&
                            up.uptimeMillis - down.uptimeMillis < longPress
                        ) {
                            if (down.position.x < size.width / 3f) go(index - 1) else go(index + 1)
                        }
                    }
                }
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(nextLabel) { go(index + 1); true },
                        CustomAccessibilityAction(previousLabel) { go(index - 1); true },
                    )
                },
        ) {
            if (m != null) {
                Crossfade(
                    targetState = m to index,
                    animationSpec = if (reduceMotion) snap() else tween(180),
                    label = "card",
                ) { (mm, i) ->
                    mm.cards.getOrNull(i)?.let { card ->
                        CardView(
                            card, mm, safeTop, navBottom, locked, store, premium, library,
                            openPiece = onOpenPiece, openNext = { currentId = it },
                        )
                    }
                }
                Segments(m.cards.size, index, progress, Modifier.padding(top = safeTop, start = 16.dp, end = 16.dp))
            } else if (failed) {
                ErrorBlock(Modifier.align(Alignment.Center)) { reloadKey++ }
            }
            CloseButton(close, Modifier.align(Alignment.TopEnd).padding(top = safeTop + 12.dp, end = 12.dp))
            AnimatedVisibility(
                locked, Modifier.align(Alignment.BottomCenter),
                enter = if (reduceMotion) EnterTransition.None else slideInVertically(tween(300)) { it },
                exit = if (reduceMotion) ExitTransition.None else slideOutVertically(tween(200)) { it },
            ) {
                LockSheet(navBottom, onSeePremium = onLocked, onBack = close)
            }
        }
    }
}

// MARK: - Chrome

@Composable
private fun Segments(count: Int, index: Int, progress: Float, modifier: Modifier) {
    val p = DC.palette
    val label = stringResource(R.string.seruven_progress, index + 1, count)
    Row(modifier.fillMaxWidth().semantics { contentDescription = label }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(count) { i ->
            val fill = when {
                i < index -> 1f
                i == index -> progress
                else -> 0f
            }
            Box(Modifier.weight(1f).height(2.5.dp).clip(CircleShape).background(p.ink.copy(alpha = 0.22f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(p.ink))
            }
        }
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit, modifier: Modifier) {
    ChromeSurface(modifier.size(44.dp), onClick = onClose) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(18.dp), tint = DC.palette.ink)
        }
    }
}

// MARK: - V7 lock sheet

@Composable
private fun LockSheet(navBottom: Dp, onSeePremium: () -> Unit, onBack: () -> Unit) {
    val p = DC.palette
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Column(
        Modifier.fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.14f), spotColor = Color.Black.copy(alpha = 0.14f))
            .background(p.background, shape)
            .padding(horizontal = Spacing.pageGutter)
            .padding(top = 30.dp, bottom = 24.dp + navBottom),
    ) {
        Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(24.dp), tint = p.ink2)
        Text(
            stringResource(R.string.seruven_lock_title), Modifier.padding(top = 14.dp).semantics { heading() },
            style = Typography.titleM, color = p.ink,
        )
        Text(stringResource(R.string.seruven_lock_message), Modifier.padding(top = 8.dp), style = SeruvenType.lockMessage, color = p.ink2)
        Spacer(Modifier.height(22.dp))
        SolidButton(stringResource(R.string.seruven_lock_seePremium), onClick = onSeePremium)
        Box(
            Modifier.padding(top = 6.dp).fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.seruven_lock_back), style = Typography.body15, color = p.accent)
        }
    }
}

// MARK: - Cards

@Composable
private fun CardView(
    card: SeruvenCard,
    moment: SeruvenMoment,
    safeTop: Dp,
    navBottom: Dp,
    locked: Boolean,
    store: SeruvenStore,
    premium: Boolean,
    library: List<PieceSummary>?,
    openPiece: (String) -> Unit,
    openNext: (String) -> Unit,
) {
    when (card.kind) {
        SeruvenCard.Kind.Hook -> HookCard(card, moment, safeTop, locked)
        SeruvenCard.Kind.Claim -> StoryBody(safeTop, navBottom) { ClaimCard(card, moment) }
        SeruvenCard.Kind.Verdict -> StoryBody(safeTop, navBottom, centered = true) { VerdictCard(card) }
        SeruvenCard.Kind.Quote -> StoryBody(safeTop, navBottom, centered = true) { QuoteCard(card) }
        SeruvenCard.Kind.Listen -> ListenCard(card, safeTop, navBottom, library, openPiece)
        SeruvenCard.Kind.Sources -> StoryBody(safeTop, navBottom) { SourcesCard(card, moment, store, premium, openNext) }
        SeruvenCard.Kind.Text, SeruvenCard.Kind.Archive -> StoryBody(safeTop, navBottom) { NarrativeCard(card) }
    }
}

/** The card body frame: 24 dp sides (readable width), from 70 dp below the status bar to 26 dp above the bottom. */
@Composable
private fun StoryBody(
    safeTop: Dp,
    navBottom: Dp,
    centered: Boolean = false,
    bottomExtra: Dp = 0.dp,
    fill: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(if (fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = Spacing.readableWidth + Spacing.pageGutter * 2).fillMaxWidth()
                .then(if (fill) Modifier.fillMaxHeight() else Modifier)
                .padding(horizontal = Spacing.pageGutter)
                .padding(top = safeTop + 70.dp, bottom = 26.dp + navBottom + bottomExtra),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top,
        ) { content() }
    }
}

/** Place, "Myth or fact?", "Listen now": Inter 12/600 uppercase, +0.1 em. */
@Composable
private fun StoryLabel(text: String, accent: Boolean = false, keepsCase: Boolean = false, color: Color? = null) {
    val p = DC.palette
    Text(
        if (keepsCase) text else text.uppercase(Locale.getDefault()),
        style = SeruvenType.storyLabel, color = color ?: if (accent) p.accent else p.ink2,
    )
}

/** The narrative type: Literata 19/1.55. */
@Composable
private fun Narrative(s: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(md(s), modifier, style = SeruvenType.narrative, color = DC.palette.ink, textAlign = align)
}

/** "— Joseph Karl Stieler, *Beethoven…*, 1820. Beethoven-Haus, Bonn." */
@Composable
private fun CaptionLine(s: String, modifier: Modifier = Modifier) {
    val p = DC.palette
    Row(modifier, verticalAlignment = Alignment.Top) {
        Box(Modifier.offset(y = 8.dp).width(14.dp).height(1.dp).background(p.ink3))
        Spacer(Modifier.width(10.dp))
        Text(md(s), style = SeruvenType.caption, color = p.ink3)
    }
}

/** V1: the hook over its full-bleed illustration, under a paper (or ink) scrim. */
@Composable
private fun HookCard(card: SeruvenCard, moment: SeruvenMoment, safeTop: Dp, locked: Boolean) {
    val p = DC.palette
    val ground = if (p == Palette.Dark) PaperInk.ink else PaperInk.paper
    Box(Modifier.fillMaxSize().background(ground)) {
        moment.hook?.let { hook ->
            // V7: the lock panel covers the lower ~360 dp; lift the scene so the figure stays in view.
            AsyncImage(
                model = hook.url, contentDescription = null, contentScale = ContentScale.Crop, alignment = Alignment.BottomCenter,
                modifier = Modifier.fillMaxSize().offset(y = if (locked) (-180).dp else 0.dp),
            )
        }
        Box(
            Modifier.fillMaxWidth().height((if (locked) 340.dp else 380.dp) - 62.dp + safeTop).background(
                Brush.verticalGradient(
                    0f to ground, 0.58f to ground, 0.72f to ground.copy(alpha = 0.82f), 1f to ground.copy(alpha = 0f),
                ),
            ),
        )
        Column(Modifier.fillMaxWidth().padding(start = Spacing.pageGutter, end = 64.dp, top = safeTop + 22.dp)) {
            // placeCaps is already capitalised (foreign names keep a plain I in Turkish).
            val place = moment.placeCaps ?: moment.place
            if (place != null) StoryLabel(place, keepsCase = moment.placeCaps != null)
            Text(
                md(card.text ?: moment.title), Modifier.padding(top = 8.dp).semantics { heading() },
                style = Typography.titleM, color = p.ink,
            )
        }
    }
}

/** V2 / V2b: an archive picture (372 dp, or a 300 dp scan shown whole) with its caption, then text. */
@Composable
private fun NarrativeCard(card: SeruvenCard) {
    val p = DC.palette
    val image = card.image
    val shape = RoundedCornerShape(16.dp)
    if (image != null) {
        if (card.kind == SeruvenCard.Kind.Archive) {
            Box(Modifier.fillMaxWidth().height(300.dp).clip(shape).background(p.surface)) {
                AsyncImage(image.url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
        } else {
            FocusImage(image.url, image.placeholderColor, Modifier.fillMaxWidth().height(372.dp).clip(shape), focalY = 0.3f)
        }
        image.credit?.let { CaptionLine(it, Modifier.padding(top = 10.dp)) }
    }
    val legend = card.status == "L"
    if (legend) {
        Row(Modifier.padding(top = if (image == null) 0.dp else 22.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_seruven_myth), null, Modifier.size(14.dp), tint = p.accent)
            Spacer(Modifier.width(5.dp))
            Text(stringResource(R.string.seruven_legend), style = Typography.stopTime.copy(letterSpacing = 0.02.em), color = p.accent)
        }
    }
    card.text?.let {
        val top = when {
            legend -> 10.dp
            image == null -> 0.dp
            else -> 22.dp
        }
        Narrative(it, Modifier.padding(top = top))
    }
}

/** V3: the quote, who said it, and the original language under a hairline. */
@Composable
private fun QuoteCard(card: SeruvenCard) {
    val p = DC.palette
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        card.text?.let { Text(md(it), style = SeruvenType.quote, color = p.ink, textAlign = TextAlign.Center) }
        card.attribution?.let {
            Text(md(it), Modifier.padding(top = 18.dp), style = Typography.meta14, color = p.ink2, textAlign = TextAlign.Center)
        }
        card.original?.takeIf { it.isNotEmpty() }?.let { original ->
            Column(
                Modifier.padding(top = 28.dp).fillMaxWidth().hairlineTop().padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StoryLabel(stringResource(R.string.seruven_quote_original), color = p.ink3)
                Text(md(original), style = SeruvenType.original, color = p.ink2, textAlign = TextAlign.Center)
            }
        }
    }
}

/** V4: "Myth or fact?", the claim, the illustration, "Tap to continue". */
@Composable
private fun ColumnScope.ClaimCard(card: SeruvenCard, moment: SeruvenMoment) {
    val p = DC.palette
    StoryLabel(stringResource(R.string.seruven_myths_title), accent = true)
    Text(md(card.text ?: moment.title), Modifier.padding(top = 10.dp), style = Typography.titleM, color = p.ink)
    val hook = moment.hook
    if (hook != null) {
        FocusImage(
            hook.url, hook.placeholderColor,
            Modifier.padding(top = 24.dp).fillMaxWidth().weight(1f).clip(RoundedCornerShape(16.dp)), focalY = 0.56f,
        )
    } else {
        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.weight(1f))
    }
    Text(
        stringResource(R.string.seruven_tapToContinue), Modifier.fillMaxWidth().padding(top = 14.dp),
        style = Typography.meta13, color = p.ink2, textAlign = TextAlign.Center,
    )
}

/** V4b: the verdict stamp and its explanation. */
@Composable
private fun VerdictCard(card: SeruvenCard) {
    val p = DC.palette
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.height(30.dp).border(1.25.dp, p.accent, CircleShape).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(if (card.verdict == "fact") R.drawable.ic_seruven_doc else R.drawable.ic_seruven_myth), null,
                Modifier.size(16.dp), tint = p.accent,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                (card.label ?: "").uppercase(Locale.getDefault()),
                style = Typography.stopTime.copy(letterSpacing = 0.05.em), color = p.accent,
            )
        }
        card.text?.let { Narrative(it, Modifier.padding(top = 20.dp), align = TextAlign.Center) }
        card.image?.let { image ->
            FocusImage(
                image.url, image.placeholderColor,
                Modifier.padding(top = 22.dp).fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)),
            )
        }
    }
}

/**
 * V5: "Listen now", the sentence, the piece's painting and title, and "Open piece" pinned at the
 * bottom (hidden while the piece is not in the library). A long text plus the painting can be
 * taller than the screen: try the painting at 266 dp, then 170, then without it.
 */
@Composable
private fun ListenCard(card: SeruvenCard, safeTop: Dp, navBottom: Dp, library: List<PieceSummary>?, open: (String) -> Unit) {
    val piece = card.piece?.let { id -> library?.firstOrNull { it.id == id } }
    Box(Modifier.fillMaxSize()) {
        FirstThatFits(
            Modifier.fillMaxSize(),
            listOf(266.dp, 170.dp, null).map { h -> @Composable { ListenPage(card, piece, safeTop, navBottom, h) } },
        )
        if (piece != null) {
            Box(
                Modifier.align(Alignment.BottomCenter).widthIn(max = Spacing.readableWidth + Spacing.pageGutter * 2)
                    .padding(horizontal = Spacing.pageGutter).padding(bottom = 6.dp + navBottom),
            ) {
                SolidButton(stringResource(R.string.seruven_listen_open)) { open(piece.id) }
            }
        }
    }
}

@Composable
private fun ListenPage(card: SeruvenCard, piece: PieceSummary?, safeTop: Dp, navBottom: Dp, paintingHeight: Dp?) {
    val p = DC.palette
    StoryBody(safeTop, navBottom, bottomExtra = if (piece == null) 0.dp else 76.dp, fill = false) {
        StoryLabel(stringResource(R.string.seruven_listen_label), accent = true)
        card.text?.let { Narrative(it, Modifier.padding(top = 10.dp)) }
        if (piece != null) {
            val painting = piece.painting
            if (painting != null && paintingHeight != null) {
                PaintingImage(
                    painting.imageUrl, painting.placeholderColor,
                    Modifier.padding(top = 24.dp).fillMaxWidth().height(paintingHeight).clip(RoundedCornerShape(16.dp)),
                )
                CaptionLine("${painting.artist}, *${painting.title}*, ${painting.yearLabel}.", Modifier.padding(top = 10.dp))
            }
            Text(piece.composer.name, Modifier.padding(top = 20.dp), style = SeruvenType.listenComposer, color = p.accent)
            Text(piece.title, Modifier.padding(top = 2.dp), style = Typography.titleM, color = p.ink)
            Text(
                stringResource(R.string.seruven_listen_meta, piece.year.toString(), piece.durationMin),
                Modifier.padding(top = 2.dp), style = Typography.meta14, color = p.ink2,
            )
        }
    }
}

/** SwiftUI's ViewThatFits (vertical): places the first variant whose natural height fits. */
@Composable
private fun FirstThatFits(modifier: Modifier, variants: List<@Composable () -> Unit>) {
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
        var chosen: Placeable? = null
        for ((i, variant) in variants.withIndex()) {
            val placeable = subcompose(i, variant).firstOrNull()?.measure(loose) ?: continue
            chosen = placeable
            if (placeable.height <= constraints.maxHeight) break
        }
        layout(constraints.maxWidth, constraints.maxHeight) { chosen?.place(0, 0) }
    }
}

/** V6: sources and picture credits, then the next moment. */
@Composable
private fun ColumnScope.SourcesCard(
    card: SeruvenCard,
    moment: SeruvenMoment,
    store: SeruvenStore,
    premium: Boolean,
    openNext: (String) -> Unit,
) {
    val p = DC.palette
    val items = card.items.orEmpty()
    SectionLabel(stringResource(R.string.seruven_sources))
    Text(
        md(items.joinToString("; ") + if (items.isNotEmpty()) "." else ""),
        Modifier.padding(top = 10.dp), style = SeruvenType.sourcesBody, color = p.ink2,
    )
    SectionLabel(stringResource(R.string.seruven_images), Modifier.padding(top = 26.dp))
    val credits = (listOf(stringResource(R.string.seruven_images_hook)) + moment.cards.mapNotNull { it.image?.credit?.let(::sentence) })
        .joinToString(" ")
    Text(md(credits), Modifier.padding(top = 10.dp), style = SeruvenType.sourcesBody, color = p.ink2)
    Spacer(Modifier.height(24.dp))
    Spacer(Modifier.weight(1f))
    store.loaded?.next(moment.id)?.let { next -> NextRow(next, store, premium) { openNext(next.id) } }
}

@Composable
private fun NextRow(next: SeruvenSummary, store: SeruvenStore, premium: Boolean, onClick: () -> Unit) {
    val p = DC.palette
    val locked = store.isLocked(next, premium)
    val meta = listOfNotNull(
        next.shortPlace,
        next.cardCount?.let { pluralStringResource(R.plurals.seruven_cards, it, it) },
    ).joinToString(" · ")
    Column(Modifier.fillMaxWidth().hairlineTop().padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(if (next.isMyth) R.string.seruven_nextMyth else R.string.seruven_next_title))
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SeruvenThumb(next, Modifier.size(60.dp, 80.dp), radius = 8.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(md(next.title), style = SeruvenType.literata18, color = p.ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (locked) {
                        Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(14.dp), tint = p.ink2)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(meta, style = Typography.meta13, color = p.ink2)
                }
            }
            Spacer(Modifier.width(14.dp))
            Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(8.dp, 14.dp), tint = p.ink3)
        }
    }
}

/** A credit as a sentence: a full stop unless it already ends in one (iOS ShareText.sentence). */
private fun sentence(s: String): String {
    val trimmed = s.trim()
    val core = trimmed.trimEnd('”', '’', '"', ')')
    val last = core.lastOrNull() ?: return trimmed
    return if (last in ".!?…") trimmed else "$trimmed."
}
