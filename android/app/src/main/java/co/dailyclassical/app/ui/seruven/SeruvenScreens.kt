package co.dailyclassical.app.ui.seruven

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.SeruvenComposer
import co.dailyclassical.app.data.SeruvenStore
import co.dailyclassical.app.data.SeruvenSummary
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.card
import co.dailyclassical.app.ui.components.gutter
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.discover.FocusImage
import co.dailyclassical.app.ui.discover.PageTopBar
import co.dailyclassical.app.ui.discover.SearchEmptyState
import co.dailyclassical.app.ui.discover.scrolledAway
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch

// Bestecinin Serüveni: S1 home, S2 composer, the myth list, the Discover tile (K1), S3 (composer
// sheet section) and S4 (the piece page's bridge). iOS Features/Seruven/SeruvenViews.swift.

@Composable
private fun rememberEnv(content: ContentRepository, store: SeruvenStore, premium: Boolean, onOpenStory: (String) -> Unit): SeruvenEnv {
    val composers by content.composers.collectAsState()
    LaunchedEffect(content.language) { store.ensureLoaded(content.language) }
    return SeruvenEnv(store, composers, premium, onOpenStory)
}

/** Keşfet-style pushed page: our back circle and Inter title (fades in once the Literata title scrolls away). */
@Composable
private fun SeruvenPage(navTitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = DC.palette
    val scroll = rememberScrollState()
    val threshold = with(LocalDensity.current) { 48.dp.toPx() }
    Box(Modifier.fillMaxSize().background(p.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(64.dp + 8.dp))
            content()
            Spacer(Modifier.height(40.dp))
        }
        val away = scrolledAway(scroll.value > threshold)
        PageTopBar(navTitle, onBack = onBack, titleAlpha = away, backgroundAlpha = away)
    }
}

@Composable
private fun PageHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = Typography.display, color = DC.palette.ink)
}

// MARK: - K1 Discover tile

/**
 * Keşfet's Serüven tile (board K1, the right half of the Quiz | Serüven pair): 171 dp, page colour
 * with a 1.5 dp rule ring, a 150 dp disc of the featured moment's scene, a check once that moment
 * is read, the Literata name below. Give it `Modifier.weight(1f)` in the row.
 */
@Composable
fun SeruvenTile(content: ContentRepository, store: SeruvenStore, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val p = DC.palette
    LaunchedEffect(content.language) { store.ensureLoaded(content.language) }
    val featured = store.featured
    val read = featured?.let { store.isRead(it.id) } ?: false
    val done = stringResource(R.string.seruven_tile_done_accessibilityValue)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.clickable(role = Role.Button, onClick = onOpen)
            .semantics(mergeDescendants = true) { if (read) stateDescription = done },
    ) {
        Box(
            Modifier.fillMaxWidth().height(171.dp).clip(shape).background(p.background).border(1.5.dp, p.rule, shape),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(150.dp).clip(CircleShape)) {
                if (featured != null) {
                    SceneImage(featured.hook?.url, Modifier.fillMaxSize(), SceneCrop.tile(featured.id))
                } else {
                    Box(Modifier.fillMaxSize().background(PaperInk.paper))
                }
            }
            if (read) ReadBadge(Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
        Text(stringResource(R.string.seruven_name), Modifier.padding(top = 4.dp), style = SeruvenType.tileName, color = p.ink)
    }
}

// MARK: - S1 home

/**
 * S1: the title and intro, the featured moment, "Myth or fact?" with its strip, then the composers
 * as expandable rows (the first open), the first eight and "All composers (59) ›".
 */
@Composable
fun SeruvenScreen(
    content: ContentRepository,
    store: SeruvenStore,
    premium: Boolean,
    onBack: () -> Unit,
    onOpenStory: (momentId: String) -> Unit,
    onOpenComposer: (composerId: String) -> Unit,
    onOpenMyths: () -> Unit,
) {
    val p = DC.palette
    val env = rememberEnv(content, store, premium, onOpenStory)
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    /** null: the first composer is open; "": all closed. */
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    var showsAll by rememberSaveable { mutableStateOf(false) }
    val composerLimit = 8

    SeruvenPage(stringResource(R.string.seruven_name), onBack) {
        Column(Modifier.gutter()) {
            PageHeading(stringResource(R.string.seruven_name))
            Text(stringResource(R.string.seruven_intro), Modifier.padding(top = 10.dp), style = SeruvenType.intro, color = p.ink2)
            store.featured?.let { FeaturedBlock(it, env) }
        }
        val index = store.loaded
        if (index != null) {
            if (index.myths.isNotEmpty()) {
                Row(Modifier.gutter().padding(top = 34.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.seruven_myths_title), Modifier.weight(1f).semantics { heading() },
                        style = Typography.titleS, color = p.ink,
                    )
                    Text(
                        stringResource(R.string.seruven_all),
                        Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpenMyths).padding(vertical = 13.dp),
                        style = Typography.body15, color = p.accent,
                    )
                }
                MomentStrip(index.myths, env, Modifier.padding(top = 2.dp))
            }
            Text(
                stringResource(R.string.seruven_composers), Modifier.gutter().padding(top = 34.dp).semantics { heading() },
                style = Typography.titleS, color = p.ink,
            )
            val shown = if (showsAll) index.composers else index.composers.take(composerLimit)
            val open = expanded ?: index.composers.firstOrNull()?.id
            Column(Modifier.padding(top = 10.dp)) {
                shown.forEachIndexed { i, composer ->
                    ComposerRow(
                        composer, env, language = content.language, isExpanded = open == composer.id, first = i == 0,
                        reduceMotion = reduceMotion,
                        onToggle = { expanded = if (open == composer.id) "" else composer.id },
                        onOpenComposer = { onOpenComposer(composer.id) },
                    )
                }
                if (shown.size < index.composers.size) {
                    Text(
                        stringResource(R.string.seruven_composers_all, index.composers.size),
                        Modifier.gutter().hairlineTop().clickable(role = Role.Button) { showsAll = true }.padding(vertical = 18.dp),
                        style = Typography.body15, color = p.accent,
                    )
                }
            }
        } else if (store.index is Load.Failed) {
            ErrorBlock(Modifier.padding(top = 60.dp)) { scope.launch { store.reload(content.language) } }
        }
    }
}

@Composable
private fun FeaturedBlock(m: SeruvenSummary, env: SeruvenEnv) {
    val p = DC.palette
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.padding(top = 22.dp).fillMaxWidth().clickable(role = Role.Button) { env.openStory(m.id) }) {
        val frame = Modifier.fillMaxWidth().height(236.dp)
        if (m.hook == null) {
            SeruvenThumb(m, frame, radius = 16.dp)
        } else {
            SceneImage(m.hook.url, frame.clip(shape).border(0.5.dp, p.rule, shape), SceneCrop.thumb(m.id))
        }
        SectionLabel(stringResource(R.string.seruven_featured), Modifier.padding(top = 12.dp), color = p.accent)
        Text(md(m.title), Modifier.padding(top = 4.dp), style = Typography.titleM, color = p.ink)
        SeruvenMeta(m, env, Modifier.padding(top = 2.dp), showsComposer = true)
    }
}

@Composable
private fun ComposerRow(
    c: SeruvenComposer,
    env: SeruvenEnv,
    language: String,
    isExpanded: Boolean,
    first: Boolean,
    reduceMotion: Boolean,
    onToggle: () -> Unit,
    onOpenComposer: () -> Unit,
) {
    val p = DC.palette
    val read = c.moments.count { env.store.isRead(it.id) }
    val total = c.moments.size
    val metaMoments = pluralStringResource(R.plurals.seruven_composer_meta, total, total)
    val meta = if (read > 0) stringResource(R.string.seruven_composer_metaRead, metaMoments, read) else metaMoments
    val stateLabel = stringResource(if (isExpanded) R.string.seruven_expanded else R.string.seruven_collapsed)
    val rotation by animateFloatAsState(if (isExpanded) 180f else 0f, tween(if (reduceMotion) 0 else 250), label = "chevron")
    Row(
        Modifier.gutter().then(if (first) Modifier else Modifier.hairlineTop())
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics(mergeDescendants = true) { stateDescription = stateLabel }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ComposerPortrait(c, env)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(c.name, style = SeruvenType.literata18, color = p.ink)
            Text(meta, style = Typography.meta13, color = p.ink2)
        }
        Icon(painterResource(R.drawable.ic_chevron_down), null, Modifier.size(14.dp).rotate(rotation), tint = p.ink2)
    }
    AnimatedVisibility(
        isExpanded,
        enter = if (reduceMotion) EnterTransition.None else expandVertically(tween(250)) + fadeIn(tween(250)),
        exit = if (reduceMotion) ExitTransition.None else shrinkVertically(tween(250)) + fadeOut(tween(200)),
    ) {
        Column {
            MomentStrip(c.moments, env)
            Text(
                allMomentsLabel(c, env, language),
                Modifier.gutter().clickable(role = Role.Button, onClick = onOpenComposer).padding(top = 8.dp, bottom = 16.dp),
                style = Typography.body15, color = p.accent,
            )
        }
    }
}

/** "All Beethoven moments ›" / "Beethoven’ın tüm anları ›" / "Alle Momente von Beethoven ›". */
@Composable
private fun allMomentsLabel(c: SeruvenComposer, env: SeruvenEnv, language: String): String {
    val short = env.composers[c.id]?.shortName ?: c.shortName ?: c.name.split(" ").last()
    val possessive = if (language == "en") "$short’s" else env.store.genitives[c.id] ?: short
    return stringResource(R.string.seruven_composer_all, possessive, short)
}

@Composable
private fun ComposerPortrait(c: SeruvenComposer, env: SeruvenEnv) {
    val portrait = env.composers[c.id]?.portrait
    FocusImage(
        portrait?.thumbUrl ?: portrait?.imageUrl ?: c.portrait?.thumbUrl ?: c.portrait?.url,
        portrait?.placeholderColor ?: c.portrait?.placeholderColor,
        Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)),
        focalY = (portrait?.focalY ?: 0.25).toFloat(),
    )
}

@Composable
internal fun ErrorBlock(modifier: Modifier = Modifier, retry: () -> Unit) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        SearchEmptyState(stringResource(R.string.seruven_error_title), stringResource(R.string.seruven_error_message))
        TextButton(onClick = retry, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.state_retry), style = Typography.buttonS, color = DC.palette.accent)
        }
    }
}

// MARK: - S2 composer

/** S2: "THE COMPOSER'S JOURNEY", the composer's name, dates and counts, the moments, then their myths. */
@Composable
fun SeruvenComposerScreen(
    content: ContentRepository,
    store: SeruvenStore,
    composerId: String,
    premium: Boolean,
    onBack: () -> Unit,
    onOpenStory: (momentId: String) -> Unit,
) {
    val p = DC.palette
    val env = rememberEnv(content, store, premium, onOpenStory)
    val composer = store.loaded?.composers?.firstOrNull { it.id == composerId }
    val myths = store.loaded?.myths?.filter { it.composer?.id == composerId }.orEmpty()
    SeruvenPage(composer?.name ?: "", onBack) {
        Column(Modifier.gutter()) {
            SectionLabel(stringResource(R.string.seruven_name), color = p.accent)
            Text(
                composer?.name ?: "", Modifier.padding(top = 6.dp).semantics { heading() },
                style = Typography.titleXL, color = p.ink,
            )
            if (composer != null) {
                val read = composer.moments.count { store.isRead(it.id) }
                val known = env.composers[composer.id]
                val parts = buildList {
                    val b = composer.birthYear ?: known?.birthYear
                    val d = composer.deathYear ?: known?.deathYear
                    if (b != null && d != null) add("$b – $d")
                    add(pluralStringResource(R.plurals.seruven_moments, composer.moments.size, composer.moments.size))
                    if (read > 0) add(stringResource(R.string.seruven_readCount, read))
                }
                Text(parts.joinToString(" · "), Modifier.padding(top = 4.dp), style = Typography.meta14, color = p.ink2)
            }
            Column(Modifier.padding(top = 18.dp)) {
                composer?.moments?.forEach { SeruvenRow(it, env) }
            }
            if (myths.isNotEmpty()) {
                Text(
                    stringResource(R.string.seruven_myths_title),
                    Modifier.padding(top = 34.dp, bottom = 10.dp).semantics { heading() },
                    style = Typography.titleS, color = p.ink,
                )
                myths.forEach { SeruvenRow(it, env) }
            }
        }
        if (store.loaded == null && store.index is Load.Failed) {
            val scope = rememberCoroutineScope()
            ErrorBlock(Modifier.padding(top = 60.dp)) { scope.launch { store.reload(content.language) } }
        }
    }
}

// MARK: - All myths

@Composable
fun SeruvenMythsScreen(
    content: ContentRepository,
    store: SeruvenStore,
    premium: Boolean,
    onBack: () -> Unit,
    onOpenStory: (momentId: String) -> Unit,
) {
    val p = DC.palette
    val env = rememberEnv(content, store, premium, onOpenStory)
    SeruvenPage(stringResource(R.string.seruven_myths_title), onBack) {
        Column(Modifier.gutter()) {
            PageHeading(stringResource(R.string.seruven_myths_title))
            Text(stringResource(R.string.seruven_myths_intro), Modifier.padding(top = 10.dp), style = SeruvenType.intro, color = p.ink2)
            Column(Modifier.padding(top = 18.dp)) {
                store.loaded?.myths?.forEach { SeruvenRow(it, env) }
            }
        }
    }
}

// MARK: - S3 composer sheet section

/**
 * In the composer sheet, after the bio: "THE COMPOSER'S JOURNEY" with "7 moments ›" and the strip.
 * Shown only when the composer has moments. [onOpenComposer]: iOS closes the sheet, switches to
 * Keşfet and pushes Serüven home + this composer's page.
 */
@Composable
fun SeruvenComposerSection(
    content: ContentRepository,
    store: SeruvenStore,
    composerId: String,
    premium: Boolean,
    onOpenStory: (momentId: String) -> Unit,
    onOpenComposer: () -> Unit,
) {
    val p = DC.palette
    val env = rememberEnv(content, store, premium, onOpenStory)
    val composer = store.loaded?.composers?.firstOrNull { it.id == composerId } ?: return
    if (composer.moments.isEmpty()) return
    Column(Modifier.padding(top = 30.dp)) {
        Row(Modifier.gutter(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.seruven_name), Modifier.weight(1f))
            Text(
                pluralStringResource(R.plurals.seruven_momentsLink, composer.moments.size, composer.moments.size),
                Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpenComposer).padding(vertical = 13.dp),
                style = Typography.body15, color = p.accent,
            )
        }
        MomentStrip(composer.moments, env)
    }
}

// MARK: - S4 piece bridge

/**
 * At the end of a piece page: "THIS PIECE'S STORY" and a card to the moment (or myth) whose
 * "Listen now" card is this piece. Shown only when there is one. Pass `Modifier.gutter()`.
 */
@Composable
fun SeruvenPieceBridge(
    content: ContentRepository,
    store: SeruvenStore,
    pieceId: String,
    premium: Boolean,
    onOpenStory: (momentId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = DC.palette
    LaunchedEffect(content.language) { store.ensureLoaded(content.language) }
    val story = store.loaded?.stories(pieceId)?.firstOrNull() ?: return
    val locked = store.isLocked(story, premium)
    val lockedLabel = stringResource(R.string.common_locked)
    Column(modifier.padding(top = 36.dp)) {
        SectionLabel(stringResource(R.string.seruven_bridge_title))
        Row(
            Modifier.padding(top = 12.dp).fillMaxWidth().card()
                .clickable(role = Role.Button) { onOpenStory(story.id) }
                .semantics(mergeDescendants = true) { if (locked) stateDescription = lockedLabel }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SeruvenThumb(story, Modifier.size(84.dp, 112.dp), radius = 8.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(if (story.isMyth) R.string.seruven_myths_title else R.string.seruven_name),
                    style = Typography.stopTime, color = p.accent,
                )
                Text(md(story.title), Modifier.padding(top = 3.dp), style = Typography.titleS, color = p.ink)
                story.place?.let { Text(it, Modifier.padding(top = 3.dp), style = Typography.meta13, color = p.ink2) }
                Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (locked) {
                        Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(13.dp), tint = p.ink2)
                        Spacer(Modifier.width(4.dp))
                    }
                    story.cardCount?.let { n ->
                        val minutes = maxOf(1, (n + 3) / 4)
                        Text(
                            stringResource(
                                R.string.seruven_bridge_meta,
                                pluralStringResource(R.plurals.seruven_cards, n, n),
                                pluralStringResource(R.plurals.seruven_bridge_minutes, minutes, minutes),
                            ),
                            style = Typography.meta13, color = p.ink2,
                        )
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(8.dp, 14.dp), tint = p.ink3)
        }
    }
}

