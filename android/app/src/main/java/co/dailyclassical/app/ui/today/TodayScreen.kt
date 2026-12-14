package co.dailyclassical.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ApiError
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.Piece
import co.dailyclassical.app.data.ScheduledDay
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.ComposerLink
import co.dailyclassical.app.ui.components.PaintingCaption
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.PrimaryCapsule
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Today (iOS Features/Today/TodayScreen.swift, Android board E1-Today): the painting runs under
 * the status bar, the date sits in a chrome chip, the primary capsule floats on the painting's
 * lower edge. Swiping right pages back through earlier published days; today is the last page.
 */
@Composable
fun TodayScreen(content: ContentRepository, onOpenPiece: (String) -> Unit, onOpenComposer: (String, String) -> Unit) {
    val today by content.today.collectAsState()
    val scope = rememberCoroutineScope()
    // The first load runs from RootScreen, so a link that opens on another tab still loads the catalog.
    when (val t = today) {
        is Load.Loading -> TodaySkeleton()
        is Load.Failed -> TodayOffline(t.error) { scope.launch { content.reload() } }
        is Load.Loaded -> {
            val scheduled by content.days.collectAsState()
            val days = scheduled.ifEmpty { listOf(ScheduledDay(content.todayDay, t.value.id)) }
            TodayPager(days, t.value, content, onOpenPiece, onOpenComposer)
        }
    }
}

@Composable
private fun TodayPager(
    days: List<ScheduledDay>, todayPiece: Piece, content: ContentRepository,
    onOpenPiece: (String) -> Unit, onOpenComposer: (String, String) -> Unit,
) {
    val pager = rememberPagerState(initialPage = days.lastIndex) { days.size }
    // Opens on today when the schedule arrives or grows; coming back from a piece keeps the page.
    var seenDays by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(days.size) {
        if (days.size != seenDays) { if (seenDays != 0) pager.scrollToPage(days.lastIndex); seenDays = days.size }
    }
    HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1, key = { days[it].day }) { i ->
        val day = days[i]
        var piece by remember(day.pieceId) { mutableStateOf(content.cached(day.pieceId) ?: todayPiece.takeIf { it.id == day.pieceId }) }
        var failed by remember(day.pieceId) { mutableStateOf<ApiError?>(null) }
        var attempt by remember { mutableIntStateOf(0) }
        LaunchedEffect(day.pieceId, attempt) {
            if (piece == null) try { piece = content.piece(day.pieceId); failed = null } catch (e: ApiError) { failed = e }
        }
        val date = LocalDate.parse(day.day)
        when {
            piece != null -> TodayContent(piece!!, date, isToday = i == days.lastIndex, onOpenPiece, onOpenComposer)
            failed != null -> TodayOffline(failed!!, date) { attempt++ }
            else -> TodaySkeleton()
        }
    }
}

/**
 * The text block sits on the bottom, the painting fills everything above it (44 dp above the
 * caption, min 300 dp); on short phones the page scrolls instead.
 */
@Composable
private fun TodayContent(
    piece: Piece, date: LocalDate, isToday: Boolean,
    onOpenPiece: (String) -> Unit, onOpenComposer: (String, String) -> Unit,
) {
    val p = DC.palette
    val density = LocalDensity.current
    var textHeight by remember(piece.id) { mutableIntStateOf(0) }
    // Past days are Premium (iOS `content.isLocked`): the capsule says so and opens the paywall.
    val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
    val locked = access.isLocked(piece.id)
    BoxWithConstraints(Modifier.fillMaxSize().background(p.background)) {
        val screen = maxHeight
        val textDp = with(density) { textHeight.toDp() }
        val paintingHeight = if (textHeight == 0) 420.dp else maxOf(300.dp, screen - textDp - 74.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(paintingHeight)) {
                PaintingImage(
                    piece.painting?.imageUrl, piece.painting?.placeholderColor, Modifier.fillMaxSize(),
                    contentDescription = piece.painting?.let { stringResource(R.string.today_painting_a11y, it.title, it.artist) },
                )
                // Light status-bar icons over the painting need a little shade (TOKENS imageScrim).
                Box(
                    Modifier.fillMaxWidth().height(96.dp)
                        .background(Brush.verticalGradient(listOf(Color(0x5C111010), Color.Transparent)))
                )
                Column(Modifier.align(Alignment.TopCenter)) {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    Spacer(Modifier.height(12.dp))
                    DateChip(date)
                }
                PrimaryCapsule(
                    text = stringResource(if (locked) R.string.today_listen_with_premium else R.string.today_start_listening),
                    locked = locked, onClick = { if (locked) access.openPaywall() else onOpenPiece(piece.id) },
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 28.dp),
                )
            }
            Column(
                Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 44.dp, bottom = 30.dp)
                    .onSizeChanged { textHeight = it.height },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                piece.painting?.let { Box(Modifier.padding(bottom = 6.dp)) { PaintingCaption(it, withDash = true) } }
                ComposerLink(piece.composer.name, Typography.composerLink.copy(fontSize = Typography.body15.fontSize)) { onOpenComposer(piece.composer.id, piece.composer.name) }
                Text(piece.headerTitle, style = Typography.titleXL, color = p.ink, modifier = Modifier.semantics { heading() })
                Text(piece.hook, style = Typography.hookM, color = p.ink2)
                Text(
                    stringResource(
                        R.string.today_meta, piece.year.toString(),
                        pluralStringResource(R.plurals.minutes, piece.durationMin, piece.durationMin),
                        pluralStringResource(R.plurals.movements, piece.movementCount, piece.movementCount),
                    ),
                    style = Typography.meta13, color = p.ink2, modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

/** "8 | PERŞEMBE / EKİM 2026" in a chrome capsule, 44 dp. */
@Composable
private fun DateChip(date: LocalDate) {
    val locale = Locale.getDefault()
    ChromeSurface(Modifier.height(44.dp)) {
        Row(Modifier.padding(start = 16.dp, end = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(date.dayOfMonth.toString(), style = Typography.dateNumeral)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(date.dayOfWeek.getDisplayName(TextStyle.FULL, locale).uppercase(locale), style = Typography.micro.copy(letterSpacing = Typography.micro.letterSpacing))
                Text(
                    date.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)).uppercase(locale),
                    style = Typography.micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium), color = DC.palette.ink.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun TodaySkeleton() {
    val p = DC.palette
    Column(Modifier.fillMaxSize().background(p.background)) {
        Box(Modifier.fillMaxWidth().height(420.dp).background(p.skeleton))
        Column(Modifier.padding(Spacing.pageGutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.width(140.dp).height(14.dp).background(p.skeleton))
            Box(Modifier.fillMaxWidth(0.8f).height(30.dp).background(p.skeleton))
            Box(Modifier.fillMaxWidth(0.6f).height(18.dp).background(p.skeleton))
        }
    }
}

/** Offline with nothing cached, or another error (iOS TodayOffline / TodayDayOffline). */
@Composable
private fun TodayOffline(error: ApiError, date: LocalDate? = null, retry: () -> Unit) {
    val p = DC.palette
    val offline = error is ApiError.Offline
    Column(Modifier.fillMaxSize().background(p.background).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(300.dp).background(p.stripeA), contentAlignment = Alignment.Center) {
            if (offline) Icon(painterResource(R.drawable.ic_offline), null, Modifier.size(32.dp), tint = p.ink3)
        }
        Column(Modifier.padding(horizontal = 24.dp, vertical = 30.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(if (offline) R.string.state_offline_title else R.string.state_error_generic),
                style = Typography.titleM, color = p.ink,
            )
            Text(
                stringResource(if (offline) R.string.state_offline_body else R.string.state_error_body),
                style = Typography.body15, color = p.ink2,
            )
            TextButton(onClick = retry) { Text(stringResource(R.string.state_retry), style = Typography.buttonS, color = p.accent) }
        }
    }
}
