package co.dailyclassical.app.ui.discover

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ComposerRef
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.GlossaryTerm
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.components.RichText
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import java.util.Locale

/** Keşfet's "Show in Library": the Library with these filters set (iOS `AppRouter.LibraryFilter`; raw API values). */
data class LibraryFilter(val form: String? = null, val era: String? = null, val composer: String? = null)

/** Keşfet's own pages (iOS `BrowseRoute`). */
internal sealed interface BrowseRoute {
    data object Composers : BrowseRoute
    data object Eras : BrowseRoute
    data class Era(val era: String) : BrowseRoute
    data object Forms : BrowseRoute
    data class Form(val form: String) : BrowseRoute
    data object Seruven : BrowseRoute
    data class SeruvenComposer(val id: String) : BrowseRoute
    data object SeruvenMyths : BrowseRoute
    data object QuizDone : BrowseRoute
    data object QuizStats : BrowseRoute

    val key: String
        get() = when (this) {
            Composers -> "composers"
            Eras -> "eras"
            is Era -> "era:$era"
            Forms -> "forms"
            is Form -> "form:$form"
            Seruven -> "seruven"
            is SeruvenComposer -> "seruven:$id"
            SeruvenMyths -> "seruven-myths"
            QuizDone -> "quiz-done"
            QuizStats -> "quiz-stats"
        }

    companion object {
        fun from(key: String): BrowseRoute? = when {
            key == "composers" -> Composers
            key == "eras" -> Eras
            key == "forms" -> Forms
            key.startsWith("era:") -> Era(key.removePrefix("era:"))
            key.startsWith("form:") -> Form(key.removePrefix("form:"))
            key == "seruven" -> Seruven
            key == "seruven-myths" -> SeruvenMyths
            key.startsWith("seruven:") -> SeruvenComposer(key.removePrefix("seruven:"))
            key == "quiz-done" -> QuizDone
            key == "quiz-stats" -> QuizStats
            else -> null
        }
    }
}

private val RouteStackSaver = listSaver<SnapshotStateList<BrowseRoute>, String>(
    save = { stack -> stack.map { it.key } },
    restore = { keys -> keys.mapNotNull { BrowseRoute.from(it) }.toMutableStateList() },
)

/** Lets the host set Keşfet's own stack (composer sheet → Serüven, deep links, the quiz tile). */
@androidx.compose.runtime.Stable
class DiscoverNav {
    internal var request by mutableStateOf<List<String>?>(null)
    fun showSeruven(composerId: String? = null) { request = listOfNotNull("seruven", composerId?.let { "seruven:$it" }) }
    fun showQuizDone() { request = listOf("quiz-done") }
    fun showRoot() { request = emptyList() }
}

/**
 * Keşfet / Discover (iOS Features/Search/SearchScreen.swift + Browse.swift, Android boards E4 / N2).
 * Before the field is used: the title, the search field and the Composers / Eras / Forms plates,
 * which open Keşfet's own pages. Tapping the field turns the screen into search (N2): a back circle
 * beside the focused field, recent searches, then the grouped results (Pieces / Composers / Glossary)
 * with the match in accent.
 */
@Composable
fun DiscoverScreen(
    content: ContentRepository,
    onOpenPiece: (String) -> Unit,
    onOpenComposer: (String, String) -> Unit,
    onOpenTerm: (String) -> Unit,
    onFilterLibrary: (LibraryFilter) -> Unit,
    quizStore: co.dailyclassical.app.data.QuizStore,
    seruvenStore: co.dailyclassical.app.data.SeruvenStore,
    premium: Boolean,
    nav: DiscoverNav,
    onOpenQuiz: (co.dailyclassical.app.data.QuizLaunch) -> Unit,
    onOpenStory: (String) -> Unit,
) {
    val p = DC.palette
    val stack = rememberSaveable(saver = RouteStackSaver) { mutableListOf<BrowseRoute>().toMutableStateList() }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val saveable = rememberSaveableStateHolder()

    val push = { r: BrowseRoute -> stack.add(r); Unit }
    val pop = {
        if (stack.isNotEmpty()) {
            saveable.removeState("${stack.size}/${stack.last().key}")
            stack.removeAt(stack.lastIndex)
        }
        Unit
    }
    val endSearch = { query = ""; searching = false; focus.clearFocus(); keyboard?.hide(); Unit }
    BackHandler(enabled = stack.isNotEmpty() || searching) { if (stack.isNotEmpty()) pop() else endSearch() }

    val env = DiscoverEnv(content, onOpenPiece, onOpenComposer, onOpenTerm, onFilterLibrary, push, pop)
    androidx.compose.runtime.LaunchedEffect(nav.request) {
        val keys = nav.request ?: return@LaunchedEffect
        stack.clear(); stack.addAll(keys.mapNotNull { BrowseRoute.from(it) })
        searching = false; query = ""
        nav.request = null
    }
    val tiles: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            co.dailyclassical.app.ui.quiz.QuizTile(content, quizStore, onOpenQuiz = { onOpenQuiz(co.dailyclassical.app.data.QuizLaunch.Daily) },
                onOpenDone = { push(BrowseRoute.QuizDone) }, modifier = Modifier.weight(1f))
            co.dailyclassical.app.ui.seruven.SeruvenTile(content, seruvenStore, onOpen = { push(BrowseRoute.Seruven) }, modifier = Modifier.weight(1f))
        }
    }

    Box(Modifier.fillMaxSize().background(p.background)) {
        AnimatedContent(
            targetState = Triple(stack.lastOrNull(), stack.size, searching),
            transitionSpec = {
                val forward = targetState.second > initialState.second
                val back = targetState.second < initialState.second
                when {
                    forward -> (slideInHorizontally(tween(280)) { it / 3 } + fadeIn(tween(200))) togetherWith fadeOut(tween(150))
                    back -> fadeIn(tween(200)) togetherWith (slideOutHorizontally(tween(250)) { it / 3 } + fadeOut(tween(200)))
                    else -> fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                }
            },
            label = "discover",
        ) { (route, depth, isSearching) ->
            val key = if (route == null) "0/${if (isSearching) "search" else "home"}" else "$depth/${route.key}"
            saveable.SaveableStateProvider(key) {
                when (route) {
                    null -> if (isSearching) {
                        SearchMode(env, query, onQueryChange = { query = it }, onClose = endSearch)
                    } else {
                        DiscoverHome(env, tiles, onStartSearch = { searching = true }, onRecent = { query = it; searching = true })
                    }
                    BrowseRoute.Composers -> BrowseComposersPage(env)
                    BrowseRoute.Eras -> BrowseErasPage(env)
                    is BrowseRoute.Era -> BrowseEraPage(env, route.era)
                    BrowseRoute.Forms -> BrowseFormsPage(env)
                    is BrowseRoute.Form -> BrowseFormPage(env, route.form)
                    BrowseRoute.Seruven -> co.dailyclassical.app.ui.seruven.SeruvenScreen(
                        content, seruvenStore, premium, onBack = pop, onOpenStory = onOpenStory,
                        onOpenComposer = { push(BrowseRoute.SeruvenComposer(it)) }, onOpenMyths = { push(BrowseRoute.SeruvenMyths) },
                    )
                    is BrowseRoute.SeruvenComposer -> co.dailyclassical.app.ui.seruven.SeruvenComposerScreen(content, seruvenStore, route.id, premium, onBack = pop, onOpenStory = onOpenStory)
                    BrowseRoute.SeruvenMyths -> co.dailyclassical.app.ui.seruven.SeruvenMythsScreen(content, seruvenStore, premium, onBack = pop, onOpenStory = onOpenStory)
                    BrowseRoute.QuizDone -> co.dailyclassical.app.ui.quiz.QuizDoneScreen(
                        quizStore, onBack = pop, onOpenQuiz = onOpenQuiz, onOpenStats = { push(BrowseRoute.QuizStats) }, premium = premium,
                        onLocked = co.dailyclassical.app.ui.paywall.LocalAccess.current.openPaywall,
                    )
                    BrowseRoute.QuizStats -> co.dailyclassical.app.ui.quiz.QuizStatsScreen(quizStore, onBack = pop)
                }
            }
        }
    }
}

/** What Keşfet's pages need: the content and the host's callbacks. */
internal class DiscoverEnv(
    val content: ContentRepository,
    val openPiece: (String) -> Unit,
    val openComposer: (String, String) -> Unit,
    val openTerm: (String) -> Unit,
    val filterLibrary: (LibraryFilter) -> Unit,
    val push: (BrowseRoute) -> Unit,
    val back: () -> Unit,
)

// MARK: - Home (E4)

@Composable
private fun DiscoverHome(env: DiscoverEnv, tiles: @Composable () -> Unit, onStartSearch: () -> Unit, onRecent: (String) -> Unit) {
    val p = DC.palette
    val content = env.content
    val composers by content.composers.collectAsState()
    val libraryLoad by content.library.collectAsState()
    val library = remember(libraryLoad) { (libraryLoad as? Load.Loaded)?.value.orEmpty().associateBy { it.id } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.gutter().statusBarsPadding().padding(top = 24.dp)) {
            Text(stringResource(R.string.discover_title), style = Typography.display, color = p.ink, modifier = Modifier.semantics { heading() })
        }
        // The field sits 16 dp from the screen edges (board E4: gutter − 8).
        SearchFieldButton(stringResource(R.string.discover_search_placeholder), Modifier.barGutter().padding(top = 16.dp), onStartSearch)
        // Daily Quiz and Composer's Journey (iOS 1.7 DiscoverTiles), above the plates.
        Box(Modifier.gutter().padding(top = 20.dp)) { tiles() }
        // iOS BrowseHome: the plates sit as far from the tiles as from each other.
        Column(Modifier.gutter().padding(top = BrowsePlateGap), verticalArrangement = Arrangement.spacedBy(BrowsePlateGap)) {
            BrowsePlate(
                images = BrowseArt.composersPlate.map { id ->
                    val portrait = composers[id]?.portrait
                    Art(portrait?.thumbUrl ?: portrait?.imageUrl, portrait?.placeholderColor, (portrait?.focalY ?: 0.25).toFloat())
                },
                height = 124.dp, title = stringResource(R.string.discover_composers),
                meta = stringResource(R.string.discover_composers_meta),
            ) { env.push(BrowseRoute.Composers) }
            BrowsePlate(
                images = BrowseArt.erasPlate.map { paintingArt(it, library, thumb = true) },
                height = 124.dp, title = stringResource(R.string.discover_eras), meta = stringResource(R.string.discover_eras_meta),
            ) { env.push(BrowseRoute.Eras) }
            BrowsePlate(
                images = BrowseArt.formsPlate.map { paintingArt(it, library, thumb = true) },
                height = 124.dp, title = stringResource(R.string.discover_forms), meta = stringResource(R.string.discover_forms_meta),
            ) { env.push(BrowseRoute.Forms) }
        }
        // Recent searches are Premium, as search is (iOS SearchContent).
        if (co.dailyclassical.app.ui.paywall.LocalAccess.current.premium) RecentSearchesBlock(Modifier.gutter().padding(top = 30.dp), onPick = onRecent)
        Spacer(Modifier.height(40.dp))
    }
}

/** 16 dp from the screen edges (board E4: the gutter − 8), capped like [gutter] on wide screens. */
internal fun Modifier.barGutter(): Modifier =
    this.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = Spacing.readableWidth + Spacing.barInset * 2)
        .fillMaxWidth()
        .padding(horizontal = Spacing.barInset)

/** Keşfet's field before it is used: looks like the field, opens search. */
@Composable
private fun SearchFieldButton(placeholder: String, modifier: Modifier, onClick: () -> Unit) {
    val p = DC.palette
    Surface(
        onClick = onClick, modifier = modifier.height(48.dp),
        shape = CircleShape, color = p.chrome, contentColor = p.ink, shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, p.chromeLine),
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(20.dp).alpha(0.7f), tint = p.ink)
            Spacer(Modifier.width(10.dp))
            Text(placeholder, style = Typography.body17, color = p.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Recent searches under the plates: a tap puts the search back in the field (iOS `RecentSearchesSection`). */
@Composable
private fun RecentSearchesBlock(modifier: Modifier, onPick: (String) -> Unit) {
    val context = LocalContext.current
    var recents by remember { mutableStateOf(RecentSearches.load(context)) }
    if (recents.isEmpty()) return
    RecentList(modifier, recents, onClear = { recents = emptyList(); RecentSearches.save(context, emptyList()) }, onPick = onPick)
}

@Composable
private fun RecentList(modifier: Modifier, recents: List<String>, onClear: () -> Unit, onPick: (String) -> Unit) {
    val p = DC.palette
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.discover_recent), Modifier.weight(1f))
            Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClear).padding(start = 12.dp), contentAlignment = Alignment.CenterEnd) {
                Text(stringResource(R.string.discover_recent_clear), style = Typography.meta13, color = p.accent)
            }
        }
        recents.forEach { recent ->
            Row(
                Modifier.fillMaxWidth().hairlineTop().clickable { onPick(recent) }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_search), null, Modifier.size(16.dp), tint = p.ink3)
                Spacer(Modifier.width(12.dp))
                Text(recent, style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

// MARK: - Search (N2)

private class SearchResults(val pieces: List<PieceSummary>, val composers: List<ComposerRef>, val terms: List<GlossaryTerm>) {
    val isEmpty get() = pieces.isEmpty() && composers.isEmpty() && terms.isEmpty()
}

@Composable
private fun SearchMode(env: DiscoverEnv, query: String, onQueryChange: (String) -> Unit, onClose: () -> Unit) {
    val p = DC.palette
    val content = env.content
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val libraryLoad by content.library.collectAsState()
    val composerMap by content.composers.collectAsState()
    val glossary by content.glossary.collectAsState()
    val today by content.today.collectAsState()
    val todayId = (today as? Load.Loaded)?.value?.id
    val language = content.language
    val locale = remember(language) { contentLocale(language) }
    val q = TextMatch.normalized(query)
    // Search is Premium (iOS LockedSearchView): free readers see "Search is part of Premium" once they type.
    val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
    val premium = access.premium
    var recents by remember(premium) { mutableStateOf(if (premium) RecentSearches.load(context) else emptyList()) }

    val results = remember(q, libraryLoad, composerMap, glossary, todayId, language, premium) {
        if (q.isEmpty() || !premium) return@remember SearchResults(emptyList(), emptyList(), emptyList())
        val has = { s: String? -> TextMatch.matches(s, q, locale) }
        val library = (libraryLoad as? Load.Loaded)?.value.orEmpty()
        var pieces = library.filter { has(it.title) || has(it.composer.name) || has(it.composer.shortName) || has(it.keyLabel) || has(it.catalogue) }
        // Today's piece first, as in the Library.
        pieces.firstOrNull { it.id == todayId }?.let { t -> pieces = listOf(t) + pieces.filter { it.id != todayId } }
        val refs = LinkedHashMap<String, ComposerRef>()
        library.forEach { refs[it.composer.id] = it.composer }
        composerMap.values.forEach { c -> if (c.id !in refs) refs[c.id] = ComposerRef(c.id, c.name, c.shortName) }
        val c = collator(language)
        val composers = refs.values.filter { has(it.name) || has(it.shortName) }.sortedWith { a, b -> c.compare(a.shortName, b.shortName) }
        val sorted = sortedGlossary(glossary.values, language)
        val byTerm = sorted.filter { has(it.term) }
        val byDefinition = sorted.filter { !has(it.term) && (has(it.summary) || has(RichText.plain(it.definition))) }
        SearchResults(pieces, composers, byTerm + byDefinition)
    }

    val rememberQuery = { s: String ->
        if (s.isNotEmpty() && premium) { recents = RecentSearches.adding(s, recents, locale); RecentSearches.save(context, recents) }
    }
    val focusRequester = remember { FocusRequester() }
    // Raise the keyboard on entering search; coming back to results (from a piece, or a recent search) leaves it down.
    LaunchedEffect(Unit) { if (query.isEmpty()) { focusRequester.requestFocus(); keyboard?.show() } }
    val listState = rememberLazyListState()
    // A scroll lowers the keyboard (iOS `.scrollDismissesKeyboard`).
    LaunchedEffect(listState.isScrollInProgress) { if (listState.isScrollInProgress) keyboard?.hide() }
    val open = { action: () -> Unit -> rememberQuery(q); keyboard?.hide(); action() }

    Box(Modifier.fillMaxSize().imePadding()) {
        LazyColumn(
            Modifier.fillMaxSize(), state = listState,
            contentPadding = PaddingValues(top = 0.dp, bottom = 40.dp),
        ) {
            item { Spacer(Modifier.statusBarsPadding().height(8.dp + 48.dp + 24.dp)) }
            when {
                q.isEmpty() -> item {
                    if (recents.isEmpty()) {
                        Text(
                            stringResource(R.string.discover_search_idle_hint), Modifier.gutter(),
                            style = Typography.body15, color = p.ink3,
                        )
                    } else {
                        RecentList(
                            Modifier.gutter().padding(top = 0.dp), recents,
                            onClear = { recents = emptyList(); RecentSearches.save(context, emptyList()) },
                            onPick = onQueryChange,
                        )
                    }
                }
                !results.isEmpty -> {
                    var first = true
                    fun LazyListScope.header(label: Int) {
                        val top = if (first) 0.dp else 26.dp
                        first = false
                        item(key = "h$label") {
                            SectionLabel(stringResource(label), Modifier.gutter().padding(top = top, bottom = 8.dp))
                        }
                    }
                    if (results.pieces.isNotEmpty()) {
                        header(R.string.discover_group_pieces)
                        items(results.pieces, key = { "p" + it.id }) { piece ->
                            SearchPieceRow(piece, q, locale) { open { env.openPiece(piece.id) } }
                        }
                    }
                    if (results.composers.isNotEmpty()) {
                        header(R.string.discover_group_composers)
                        items(results.composers, key = { "c" + it.id }) { ref ->
                            val born = composerMap[ref.id]?.birthYear
                            val died = composerMap[ref.id]?.deathYear
                            SearchComposerRow(ref, born, died, q, locale) { open { env.openComposer(ref.id, ref.name) } }
                        }
                    }
                    if (results.terms.isNotEmpty()) {
                        header(R.string.discover_group_glossary)
                        items(results.terms, key = { "t" + it.id }) { term ->
                            SearchGlossaryRow(term, q, locale) { open { env.openTerm(term.id) } }
                        }
                    }
                }
                else -> {}
            }
        }
        if (q.isNotEmpty() && !premium) {
            LockedSearchView(Modifier.align(Alignment.Center)) { keyboard?.hide(); access.openPaywall() }
        } else if (q.isNotEmpty() && results.isEmpty) {
            SearchEmptyState(
                stringResource(R.string.discover_search_empty_title, q), stringResource(R.string.discover_search_empty_body),
                Modifier.align(Alignment.Center),
            )
        }
        // Back circle and the focused field, over a paper band (board N2).
        Row(
            Modifier.fillMaxWidth().background(p.background).statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackCircle(onClose)
            Spacer(Modifier.width(8.dp))
            SearchField(
                query, onQueryChange, stringResource(R.string.discover_search_placeholder),
                Modifier.weight(1f), focusRequester = focusRequester, onSubmit = { rememberQuery(q); keyboard?.hide() },
            )
        }
    }
}

/** SPEC §3.12 search result (piece), board N2: 44 dp thumb, meta over the Literata 15 title, match in accent. */
@Composable
private fun SearchPieceRow(piece: PieceSummary, q: String, locale: Locale, onClick: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.gutter().hairlineTop().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FocusImage(
            piece.painting?.thumbUrl ?: piece.painting?.imageUrl, piece.painting?.placeholderColor,
            Modifier.size(44.dp).clip(RoundedCornerShape(Radius.thumbS)),
        )
        Column(Modifier.padding(horizontal = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val name = TextMatch.highlighted(piece.composer.shortName, q, locale, p.accent)
            Text(name + androidx.compose.ui.text.AnnotatedString(" · ${piece.year}"), style = Typography.meta13, color = p.ink2)
            Text(TextMatch.highlighted(piece.title, q, locale, p.accent), style = Typography.rowTitleXS, color = p.ink)
        }
        Chevron()
    }
}

@Composable
private fun SearchComposerRow(ref: ComposerRef, born: Int?, died: Int?, q: String, locale: Locale, onClick: () -> Unit) {
    val p = DC.palette
    val hint = stringResource(R.string.discover_composer_hint)
    Row(
        Modifier.gutter().hairlineTop().clickable(onClick = onClick).semantics { onClick(label = hint) { onClick(); true } }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.padding(end = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(TextMatch.highlighted(ref.name, q, locale, p.accent), style = Typography.rowTitleXS, color = p.ink)
            if (born != null && died != null) {
                Text(stringResource(R.string.discover_lifespan, born.toString(), died.toString()), style = Typography.meta13, color = p.ink2)
            }
        }
        Chevron()
    }
}

/** SPEC §3.12 search result (glossary): Literata 15 term, the one-line summary. */
@Composable
private fun SearchGlossaryRow(term: GlossaryTerm, q: String, locale: Locale, onClick: () -> Unit) {
    val p = DC.palette
    val hint = stringResource(R.string.discover_term_hint)
    Row(
        Modifier.gutter().hairlineTop().heightIn(min = 56.dp).clickable(onClick = onClick)
            .semantics { onClick(label = hint) { onClick(); true } }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.padding(end = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(TextMatch.highlighted(term.term, q, locale, p.accent), style = Typography.rowTitleXS, color = p.ink)
            Text(
                TextMatch.highlighted(term.summary, q, locale, p.accent), style = Typography.meta13, color = p.ink2,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Chevron()
    }
}

/** Free readers who type (iOS LockedSearchView): lock, "Search is part of Premium", the paywall button. */
@Composable
private fun LockedSearchView(modifier: Modifier, onSeePremium: () -> Unit) {
    val p = DC.palette
    Column(
        modifier.fillMaxWidth().padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(32.dp), tint = p.ink3)
        Text(
            stringResource(R.string.search_locked_title), style = Typography.titleS, color = p.ink,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.search_locked_body), style = Typography.body15, color = p.ink2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Surface(onClick = onSeePremium, shape = CircleShape, color = p.tint, modifier = Modifier.padding(top = 6.dp).heightIn(min = 44.dp)) {
            Box(Modifier.padding(horizontal = 22.dp).heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.search_locked_cta), style = Typography.body15.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = p.onTint)
            }
        }
    }
}
