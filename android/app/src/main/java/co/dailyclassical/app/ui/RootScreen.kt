package co.dailyclassical.app.ui

import androidx.lifecycle.repeatOnLifecycle

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.ui.today.TodayScreen
import co.dailyclassical.app.ui.piece.PieceScreen
import co.dailyclassical.app.ui.piece.ArtworkViewer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import co.dailyclassical.app.ui.components.LocalGlossaryTap
import co.dailyclassical.app.ui.sheets.Sheet
import co.dailyclassical.app.ui.settings.*
import co.dailyclassical.app.ui.account.AuthSheet
import co.dailyclassical.app.ui.account.AuthStart
import co.dailyclassical.app.ui.account.FavouritePrompt
import co.dailyclassical.app.ui.sheets.DCSheet
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import co.dailyclassical.app.ui.discover.DiscoverScreen
import co.dailyclassical.app.ui.discover.GlossaryListScreen
import co.dailyclassical.app.ui.library.LibraryFilters
import co.dailyclassical.app.ui.library.LibraryScreen
import co.dailyclassical.app.ui.sheets.SheetHost
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography

private enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Today(R.string.tab_today, R.drawable.ic_tab_today),
    Library(R.string.tab_library, R.drawable.ic_tab_library),
    Discover(R.string.tab_discover, R.drawable.ic_search),
    Settings(R.string.tab_settings, R.drawable.ic_tab_settings),
}

/** A pushed screen inside a tab. */
sealed interface Route {
    data class Piece(val id: String) : Route
    data class Artwork(val piece: co.dailyclassical.app.data.Piece) : Route
    data class Settings(val page: SettingsPage) : Route
    data object Glossary : Route
}

/** The four-tab frame from the Android design canvas (N1-Nav); each tab keeps its own stack. */
@Composable
fun RootScreen(app: co.dailyclassical.app.DailyClassicalApp) {
    val content = app.content
    val prefs = app.prefs
    val session = app.session
    val premium by app.entitlements.premium.collectAsState()
    // The paywall covers everything, the quiz and the story viewer included (iOS full-screen cover).
    var paywall by rememberSaveable { mutableStateOf(false) }
    val openPaywall = remember { { paywall = true } }
    androidx.compose.runtime.LaunchedEffect(premium) { if (premium) paywall = false }
    val p = DC.palette
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // Who may open what (iOS ContentStore.isLocked), for every screen below.
    val todayLoad by content.today.collectAsState()
    val composerMap by content.composers.collectAsState()
    val libraryLoad by content.library.collectAsState()
    val simulatedBirthday = co.dailyclassical.app.data.Birthdays.simulated
    val access = remember(premium, todayLoad, composerMap, libraryLoad, simulatedBirthday) {
        val todayPiece = (todayLoad as? co.dailyclassical.app.data.Load.Loaded)?.value
        val day = java.time.LocalDate.parse(content.todayDay)
        val celebrated = co.dailyclassical.app.data.Birthdays.celebrated(day, composerMap.values, todayPiece?.composer?.id, today = day)
        val ids = celebrated.map { it.id }.toSet()
        val gifts = if (ids.isEmpty()) emptyMap() else (libraryLoad as? co.dailyclassical.app.data.Load.Loaded)?.value.orEmpty()
            .filter { it.composer.id in ids && it.id != todayPiece?.id }.associate { it.id to it.composer.id }
        co.dailyclassical.app.ui.paywall.Access(premium, todayPiece?.id, gifts, celebrated, openPaywall)
    }
    // In a ViewModel, so the stacks outlive the activity being recreated: a theme switch, or Android
    // re-theming the app after a new wallpaper (Material You) from the wallpaper screen.
    val stacks = androidx.lifecycle.viewmodel.compose.viewModel { RootNav() }.stacks
    val stack = stacks[tab]
    // Screens leave composition when covered; this keeps their saveable state (pager page, scroll).
    val saveable = rememberSaveableStateHolder()
    val push = { r: Route -> if (r is Route.Piece) access.noteOpened(r.id, content.todayDay); stack.add(r); Unit }
    val pop = {
        if (stack.isNotEmpty()) { saveable.removeState("$tab/${stack.size}"); stack.removeAt(stack.lastIndex) }
        Unit
    }
    BackHandler(enabled = stack.isNotEmpty()) { pop() }
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    val libraryFilters = remember { LibraryFilters() }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (content.today.value !is co.dailyclassical.app.data.Load.Loaded) content.reload() else content.ensureLanguage()
    }
    androidx.compose.runtime.LaunchedEffect(Unit) { session.refresh() }
    val user by session.user.collectAsState()
    val favourites by session.favourites.collectAsState()
    val scope = rememberCoroutineScope()
    var accountSheet by remember { mutableStateOf<AccountSheet?>(null) }
    var pendingFavourite by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf<Int?>(null) }
    androidx.compose.runtime.LaunchedEffect(toast) { if (toast != null) { kotlinx.coroutines.delay(2200); toast = null } }
    val toggleFavourite = { id: String ->
        if (user == null) { pendingFavourite = id; accountSheet = AccountSheet.Prompt }
        else {
            val on = id !in favourites
            scope.launch { session.setFavourite(id, on) }
            toast = if (on) R.string.favourites_toast_saved else R.string.favourites_toast_removed
        }
    }
    val openComposer = { id: String, name: String -> sheet = Sheet.ComposerPage(id, name) }

    // Daily Quiz and Serüven (iOS 1.7): the quiz covers the tab bar, the story viewer covers everything.
    val discoverNav = remember { co.dailyclassical.app.ui.discover.DiscoverNav() }
    var quizLaunch by remember { mutableStateOf<co.dailyclassical.app.data.QuizLaunch?>(null) }
    var story by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(content.language) { app.quiz.reload(content.language) }
    androidx.compose.runtime.LaunchedEffect(content.language) { app.seruven.reload(content.language) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.LaunchedEffect(lifecycle) {
        lifecycle.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) { app.quiz.refreshIfNewDay(content.language) }
    }
    /**
     * A piece opened from the quiz or a story: on the current tab's stack; Settings goes to
     * Library (iOS AppRouter.openPiece). A piece already on top isn't stacked again.
     */
    val openPieceFromOverlay = { id: String ->
        if (tab == Tab.Settings.ordinal) tab = Tab.Library.ordinal
        access.noteOpened(id, content.todayDay)
        if (stacks[tab].lastOrNull() != Route.Piece(id)) stacks[tab].add(Route.Piece(id))
        Unit
    }
    val goToDiscover = {
        sheet = null; accountSheet = null
        stacks[Tab.Discover.ordinal].clear(); tab = Tab.Discover.ordinal
    }
    val deepLink by app.deepLink.collectAsState()
    androidx.compose.runtime.LaunchedEffect(deepLink) {
        val uri = deepLink ?: return@LaunchedEffect
        app.deepLink.value = null
        if (uri.scheme != "dailyclassical") return@LaunchedEffect
        when (uri.host) {
            "quiz" -> {
                quizLaunch = null; story = null; goToDiscover()
                if (co.dailyclassical.app.data.QuizStore.isDone(app, java.time.LocalDate.now().toString())) discoverNav.showQuizDone()
                else { discoverNav.showRoot(); quizLaunch = co.dailyclassical.app.data.QuizLaunch.Daily }
            }
            "seruven" -> {
                quizLaunch = null; goToDiscover(); discoverNav.showSeruven()
                story = uri.pathSegments.firstOrNull()
            }
            "piece" -> uri.pathSegments.firstOrNull()?.let {
                quizLaunch = null; story = null; sheet = null; tab = Tab.Today.ordinal; openPieceFromOverlay(it)
            }
            "premium" -> if (!premium) paywall = true
        }
    }
    val seruvenHooks = remember(premium) {
        co.dailyclassical.app.ui.seruven.SeruvenHooks(
            content, app.seruven, premium,
            openStory = { story = it },
            openComposerJourney = { id -> goToDiscover(); discoverNav.showSeruven(id) },
        )
    }
    // Today's painting runs under the status bar: light icons there; screens over images set their own.
    if (!paywall && story == null && quizLaunch != null) SystemBarIcons(darkIcons = true)
    if (!paywall && story == null && quizLaunch == null && (stack.isEmpty() || stack.last() is Route.Settings || stack.last() is Route.Glossary)) SystemBarIcons(darkIcons = tab != 0 || stack.isNotEmpty())

    CompositionLocalProvider(co.dailyclassical.app.ui.paywall.LocalAccess provides access) {
    CompositionLocalProvider(co.dailyclassical.app.ui.seruven.LocalSeruven provides seruvenHooks) {
    Column(Modifier.fillMaxSize().background(p.background)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            // The tab is part of the state, so a jump to another tab (e.g. "See all terms in Library")
            // keys its screen by that tab: two screens at the same depth in different tabs never share a key.
            AnimatedContent(
                targetState = Triple(tab, stack.lastOrNull(), stack.size),
                transitionSpec = {
                    val forward = targetState.third > initialState.third
                    if (targetState.first != initialState.first) androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                    else if (forward) (slideInHorizontally(tween(280)) { it / 3 } + fadeIn(tween(200))) togetherWith fadeOut(tween(150))
                    else fadeIn(tween(200)) togetherWith (slideOutHorizontally(tween(250)) { it / 3 } + fadeOut(tween(200)))
                },
                label = "stack",
            ) { (shownTab, route, depth) ->
                saveable.SaveableStateProvider("$shownTab/$depth") { when (route) {
                    is Route.Piece -> CompositionLocalProvider(LocalGlossaryTap provides { sheet = Sheet.Term(it) }) {
                        PieceScreen(
                            route.id, content, onBack = pop, onOpenComposer = openComposer,
                            onOpenArtwork = { push(Route.Artwork(it)) }, onOpenGlossary = { sheet = Sheet.PieceGlossary(it) },
                            isFavourite = route.id in favourites, onToggleFavourite = { toggleFavourite(route.id) },
                        )
                    }
                    is Route.Artwork -> ArtworkViewer(route.piece, premium, onClose = pop)
                    is Route.Glossary -> GlossaryListScreen(content, onBack = pop, onOpenTerm = { sheet = Sheet.Term(it) })
                    is Route.Settings -> when (route.page) {
                        SettingsPage.Account -> AccountPage(session, content.language, pop)
                        SettingsPage.Reminders -> RemindersPage(prefs, pop)
                        SettingsPage.Theme -> ThemePage(prefs, pop)
                        SettingsPage.Language -> LanguagePage(pop)
                        SettingsPage.About -> AboutPage(pop)
                        SettingsPage.Sources -> SourcesPage(content, pop)
                    }
                    null -> when (Tab.entries[shownTab]) {
                        Tab.Today -> TodayScreen(content, onOpenPiece = { push(Route.Piece(it)) }, onOpenComposer = openComposer)
                        Tab.Library -> LibraryScreen(
                            content, libraryFilters, onOpenPiece = { push(Route.Piece(it)) }, onOpenComposer = openComposer,
                            onOpenGlossary = { push(Route.Glossary) },
                            favourites = if (user == null) null else favourites,
                            onSignIn = { accountSheet = AccountSheet.Auth(AuthStart.SignIn) },
                            onRemoveFavourite = { toggleFavourite(it) },
                        )
                        Tab.Settings -> SettingsScreen(
                            prefs, user?.email, app.entitlements, onSignIn = { accountSheet = AccountSheet.Auth(AuthStart.SignIn) },
                            onOpen = { push(Route.Settings(it)) }, onOpenPaywall = openPaywall,
                        )
                        Tab.Discover -> DiscoverScreen(
                            content, onOpenPiece = { push(Route.Piece(it)) }, onOpenComposer = openComposer,
                            onOpenTerm = { sheet = Sheet.Term(it) },
                            onFilterLibrary = { f ->
                                libraryFilters.apply(f.form, f.era, f.composer)
                                stacks[Tab.Library.ordinal].clear()
                                tab = Tab.Library.ordinal
                            },
                            quizStore = app.quiz, seruvenStore = app.seruven, premium = premium, nav = discoverNav,
                            onOpenQuiz = { quizLaunch = it }, onOpenStory = { story = it },
                        )
                    }
                } }
            }
        }
        // Hidden on pushed screens, as on iOS (the piece is a reading page).
        if (stack.isEmpty()) BottomBar(selected = tab, onSelect = {
            if (it == tab) { stack.clear(); if (it == Tab.Discover.ordinal) discoverNav.showRoot() } else tab = it
        })
    }
    quizLaunch?.let { launch ->
        androidx.activity.compose.BackHandler { quizLaunch = null }
        Box(Modifier.fillMaxSize().background(p.background)) {
            co.dailyclassical.app.ui.quiz.QuizFlowScreen(
                content, app.quiz, onClose = { quizLaunch = null },
                onOpenPiece = { id ->
                    if (access.isLocked(id)) openPaywall()
                    else { quizLaunch = null; scope.launch { kotlinx.coroutines.delay(350); openPieceFromOverlay(id) } }
                },
                launch = launch, premium = premium, onLocked = openPaywall,
                onOpenStory = { id -> quizLaunch = null; scope.launch { kotlinx.coroutines.delay(450); story = id } },
            )
        }
    }
    story?.let { id ->
        co.dailyclassical.app.ui.seruven.StoryViewer(
            content, app.seruven, id, premium, onClose = { story = null }, onLocked = openPaywall,
            onOpenPiece = { pieceId ->
                if (access.isLocked(pieceId)) openPaywall()
                else { story = null; scope.launch { kotlinx.coroutines.delay(350); openPieceFromOverlay(pieceId) } }
            },
            paused = paywall,
        )
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = paywall,
        enter = androidx.compose.animation.slideInVertically(tween(320)) { it },
        exit = androidx.compose.animation.slideOutVertically(tween(260)) { it },
    ) {
        co.dailyclassical.app.ui.paywall.PaywallScreen(
            content.language, onUnlock = { app.entitlements.unlockTestPremium() }, onClose = { paywall = false },
        )
    }
    // Inside LocalSeruven: the composer sheet shows the composer's stories.
    SheetHost(
        sheet, content, onDismiss = { sheet = null }, onPresent = { sheet = it }, onOpenPiece = { push(Route.Piece(it)) },
        // iOS AppRouter.openGlossaryList: on Library push the list (unless it's showing); elsewhere Library restarts at it.
        onOpenGlossaryList = {
            val library = stacks[Tab.Library.ordinal]
            if (tab == Tab.Library.ordinal) { if (library.lastOrNull() !is Route.Glossary) library.add(Route.Glossary) }
            else { library.clear(); library.add(Route.Glossary); tab = Tab.Library.ordinal }
        },
    )
    }
    when (val a = accountSheet) {
        null -> Unit
        AccountSheet.Prompt -> DCSheet({ accountSheet = null; pendingFavourite = null }, fullHeight = true) {
            FavouritePrompt(
                onCreate = { accountSheet = AccountSheet.Auth(AuthStart.CreateAccount) },
                onSignIn = { accountSheet = AccountSheet.Auth(AuthStart.SignIn) },
                onNotNow = { accountSheet = null; pendingFavourite = null },
            )
        }
        is AccountSheet.Auth -> DCSheet({ accountSheet = null; pendingFavourite = null }, fullHeight = true) {
            AuthSheet(a.start, session, content.language, onClose = { accountSheet = null; pendingFavourite = null }) {
                accountSheet = null
                pendingFavourite?.let { id ->
                    pendingFavourite = null
                    scope.launch { session.setFavourite(id, true) }
                    toast = R.string.favourites_toast_saved
                }
            }
        }
    }
    toast?.let { Toast(stringResource(it)) }
    }
}

private class RootNav : androidx.lifecycle.ViewModel() {
    val stacks = Tab.entries.map { mutableStateListOf<Route>() }
}

private sealed interface AccountSheet {
    data object Prompt : AccountSheet
    data class Auth(val start: AuthStart) : AccountSheet
}

/** TOKENS: toast, chrome capsule 40 dp, e2, above the bottom bar. */
@Composable
private fun Toast(text: String) {
    val p = DC.palette
    Box(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = 96.dp), contentAlignment = Alignment.BottomCenter) {
        androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.CircleShape, color = p.chrome, shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, p.chromeLine),
        ) {
            Text(text, style = Typography.chip, color = p.ink, modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp))
        }
    }
}

private class BarIcons(var darkIcons: Boolean)

/** Screens asking for a status-bar icon colour, the one on top last. */
private val barIcons = mutableListOf<BarIcons>()

/**
 * Status-bar icon colour for the screen on top (light icons over paintings). The last screen to
 * appear wins; when it closes, the one under it gets its colour back.
 */
@Composable
fun SystemBarIcons(darkIcons: Boolean) {
    val view = LocalView.current
    val dark = DC.palette === co.dailyclassical.app.ui.theme.Palette.Dark
    val request = remember { BarIcons(darkIcons) }
    fun apply() {
        val window = (view.context as? Activity)?.window ?: return
        val top = barIcons.lastOrNull() ?: return
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = top.darkIcons && !dark
    }
    androidx.compose.runtime.DisposableEffect(request) {
        barIcons.add(request)
        apply()
        onDispose { barIcons.remove(request); apply() }
    }
    SideEffect { request.darkIcons = darkIcons; apply() }
}

@Composable
private fun Placeholder(title: String) {
    val p = DC.palette
    Column(Modifier.statusBarsPadding().padding(horizontal = Spacing.pageGutter, vertical = 24.dp)) {
        Text(title, style = Typography.display, color = p.ink)
        Spacer(Modifier.height(12.dp))
        Text("Faz 1'de geliyor.", style = Typography.body15, color = p.ink2)
    }
}

/** 64 dp + navigation inset, paper background, 0.5 dp top rule, 56 × 32 dp indicator (TOKENS.md §4). */
@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().background(p.background)
            .drawBehind { drawLine(p.rule, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 0.5.dp.toPx()) }
            .navigationBarsPadding().height(64.dp).padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Tab.entries.forEachIndexed { i, t ->
            val on = i == selected
            val indicator by animateColorAsState(if (on) p.selected else p.selected.copy(alpha = 0f), tween(200), label = "indicator")
            Column(
                Modifier.weight(1f).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Tab,
                ) { onSelect(i) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.width(56.dp).height(32.dp).clip(CircleShape).background(indicator), contentAlignment = Alignment.Center) {
                    Icon(painterResource(t.icon), contentDescription = null, tint = if (on) p.ink else p.ink2, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(t.label),
                    style = Typography.tabLabel.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (on) p.ink else p.ink2,
                )
            }
        }
    }
}
