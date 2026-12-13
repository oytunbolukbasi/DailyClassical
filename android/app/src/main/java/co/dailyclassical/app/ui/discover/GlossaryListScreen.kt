package co.dailyclassical.app.ui.discover

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.GlossaryTerm
import co.dailyclassical.app.ui.components.RichText
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Literata
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private class LetterSection(val letter: String, val terms: List<GlossaryTerm>)

/**
 * Glossary (iOS Features/Glossary/GlossaryListScreen.swift, Android board N3): every term A–Z
 * under letter headings, a search field, and a fast scroller with a letter bubble for the letters
 * that have terms. Tapping a term opens the glossary sheet.
 */
@Composable
fun GlossaryListScreen(content: ContentRepository, onBack: () -> Unit, onOpenTerm: (String) -> Unit) {
    val p = DC.palette
    val glossary by content.glossary.collectAsState()
    val language = content.language
    val locale = remember(language) { contentLocale(language) }
    var query by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val q = TextMatch.normalized(query)

    val sorted = remember(glossary, language) { sortedGlossary(glossary.values, language) }
    val sections = remember(sorted, q, locale) {
        val terms = sorted.filter { t ->
            q.isEmpty() || TextMatch.matches(t.term, q, locale) || TextMatch.matches(t.summary, q, locale) ||
                TextMatch.matches(RichText.plain(t.definition), q, locale)
        }
        val result = LinkedHashMap<String, MutableList<GlossaryTerm>>()
        // Collation can put a term out of its letter run (rare); letters stay unique.
        terms.forEach { t -> result.getOrPut(GlossaryIndex.letter(t.term, locale)) { mutableListOf() }.add(t) }
        result.map { (letter, list) -> LetterSection(letter, list) }
    }
    // Lazy-list index of each letter's heading: 0 is the top space, 1 the search field.
    val headerIndex = remember(sections) {
        var i = 2
        sections.associate { s -> (s.letter to i).also { i += 1 + s.terms.size } }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) { keyboard?.hide(); focus.clearFocus() }
    }

    Box(Modifier.fillMaxSize().background(p.background)) {
        LazyColumn(Modifier.fillMaxSize(), state = listState) {
            item(key = "top") {
                Column {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    Spacer(Modifier.height(64.dp + 8.dp))
                }
            }
            item(key = "field") {
                SearchField(
                    query, { query = it }, stringResource(R.string.glossary_list_search_placeholder),
                    Modifier.barGutter(), iconSize = 18.dp, onSubmit = { keyboard?.hide() },
                )
            }
            when {
                glossary.isEmpty() -> item(key = "loading") { GlossarySkeleton() }
                sections.isEmpty() -> item(key = "empty") {
                    SearchEmptyState(
                        stringResource(R.string.discover_search_empty_title, q), stringResource(R.string.glossary_list_empty_body),
                        Modifier.padding(top = 48.dp),
                    )
                }
                else -> sections.forEach { section ->
                    item(key = "letter-${section.letter}") {
                        SectionLabel(section.letter, Modifier.gutter().padding(top = 22.dp, bottom = 6.dp))
                    }
                    section.terms.forEach { term ->
                        item(key = term.id) {
                            GlossaryListRow(term) { focus.clearFocus(); keyboard?.hide(); onOpenTerm(term.id) }
                        }
                    }
                }
            }
            item(key = "bottom") {
                Column {
                    Spacer(Modifier.height(40.dp))
                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }

        if (sections.size > 1 && glossary.isNotEmpty()) {
            FastScroller(
                letters = sections.map { it.letter },
                listState = listState,
                onJump = { letter -> headerIndex[letter]?.let { listState.scrollToItem(it) } },
            )
        }

        PageTopBar(stringResource(R.string.glossary_list_title), onBack)
    }
}

/** Board N3 row: Literata 17 term, the one-line summary (Inter 14), ≥ 60 dp; the right edge is kept for the scroller. */
@Composable
private fun GlossaryListRow(term: GlossaryTerm, onClick: () -> Unit) {
    val p = DC.palette
    val hint = stringResource(R.string.discover_term_hint)
    Column(
        Modifier.gutter().hairlineTop().heightIn(min = 60.dp).clickable(onClick = onClick)
            .semantics { onClick(label = hint) { onClick(); true } }
            .padding(top = 10.dp, bottom = 10.dp, end = 14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(term.term, style = Typography.rowTitle, color = p.ink)
        Text(term.summary, style = Typography.meta14, color = p.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun GlossarySkeleton() {
    val p = DC.palette
    val label = stringResource(R.string.glossary_list_loading)
    Column(Modifier.padding(top = 28.dp).semantics { contentDescription = label }) {
        repeat(8) {
            Column(Modifier.gutter().hairlineTop().padding(vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(140.dp, 16.dp).background(p.skeleton))
                Box(Modifier.fillMaxWidth().height(12.dp).background(p.skeleton))
            }
        }
    }
}

/**
 * Board N3 fast scroller: a 4 dp ink3 thumb on the right edge while the list moves; press or drag
 * along the edge to jump between letters, with the letter in a chrome bubble beside the finger
 * (iOS: the A–Z index rail).
 */
@Composable
private fun FastScroller(letters: List<String>, listState: androidx.compose.foundation.lazy.LazyListState, onJump: suspend (String) -> Unit) {
    val p = DC.palette
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var current by remember { mutableStateOf<String?>(null) }
    val progress by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItemsInfo
            if (total == 0 || visible.isEmpty()) 0f else {
                val first = visible.first()
                val within = if (first.size > 0) (-first.offset).toFloat() / first.size else 0f
                ((listState.firstVisibleItemIndex + within) / (total - visible.size).coerceAtLeast(1)).coerceIn(0f, 1f)
            }
        }
    }
    val shown by animateFloatAsState(if (dragging || listState.isScrollInProgress) 1f else 0f, tween(200), label = "thumb")
    val label = stringResource(R.string.glossary_list_index_a11y)

    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Spacer(Modifier.height(64.dp + 8.dp + 48.dp + 12.dp))
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(bottom = 16.dp)) {
            val trackPx = with(density) { maxHeight.toPx() }
            val thumbPx = with(density) { 56.dp.toPx() }
            val fraction = if (dragging) dragFraction else progress
            val thumbY = ((trackPx - thumbPx) * fraction).roundToInt()

            // Touch strip along the right edge.
            Box(
                Modifier.align(Alignment.TopEnd).width(28.dp).fillMaxHeight()
                    .semantics { contentDescription = label }
                    .pointerInput(letters, trackPx) {
                        fun jump(y: Float) {
                            dragFraction = (y / trackPx).coerceIn(0f, 1f)
                            val i = (dragFraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                            val letter = letters[i]
                            if (letter != current) {
                                current = letter
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { onJump(letter) }
                            }
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            dragging = true
                            jump(down.position.y)
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                jump(change.position.y)
                                change.consume()
                            }
                            dragging = false
                            current = null
                        }
                    }
            )
            // Thumb.
            Box(
                Modifier.align(Alignment.TopEnd).offset { IntOffset(0, thumbY) }.padding(end = 4.dp)
                    .size(4.dp, 56.dp).alpha(shown).clip(RoundedCornerShape(2.dp)).background(p.ink3)
            )
            // Letter bubble beside the thumb.
            if (dragging && current != null) {
                Surface(
                    Modifier.align(Alignment.TopEnd).offset { IntOffset(0, thumbY + with(density) { 4.dp.roundToPx() }) }
                        .padding(end = 20.dp).size(48.dp),
                    shape = RoundedCornerShape(24.dp, 24.dp, 4.dp, 24.dp), color = p.chrome, contentColor = p.ink,
                    shadowElevation = 2.dp, border = androidx.compose.foundation.BorderStroke(1.dp, p.chromeLine),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(current!!, style = TextStyle(fontFamily = Literata, fontWeight = FontWeight.Medium, fontSize = 22.sp), color = p.ink)
                    }
                }
            }
        }
    }
}
