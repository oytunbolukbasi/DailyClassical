package co.dailyclassical.app.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Birthdays
import co.dailyclassical.app.data.ComposerRef
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.PaintingImage
import co.dailyclassical.app.ui.components.PieceMetaLine
import co.dailyclassical.app.ui.components.RowTrailing
import co.dailyclassical.app.ui.components.lockedClickLabel
import co.dailyclassical.app.ui.components.lockedSemantics
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.sheets.eraName
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

/** Library filters; Discover's browse rows set them (iOS `router.libraryFilter`). */
@Stable
class LibraryFilters {
    var form by mutableStateOf<String?>(null)
    var composer by mutableStateOf<String?>(null)
    var era by mutableStateOf<String?>(null)
    var favourites by mutableStateOf(false)
    val any get() = form != null || composer != null || era != null
    fun clear() { form = null; composer = null; era = null }
    fun apply(form: String?, era: String?, composer: String?) {
        favourites = false; this.form = form; this.era = era; this.composer = composer
    }
}

private val FORMS = listOf(
    "symphony", "piano-concerto", "violin-concerto", "cello-concerto", "wind-concerto", "concerto",
    "piano-sonata", "sonata", "string-quartet", "chamber", "orchestral", "choral", "other",
)
private val ERAS = listOf("renaissance", "baroque", "classical", "romantic", "late_romantic", "modern", "other")

@Composable
fun formName(form: String): String = stringResource(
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

private val PieceSummary.kind: String get() = form?.takeIf { it in FORMS } ?: if (form == null) "symphony" else "other"

/** Library (iOS Features/Library/LibraryScreen.swift, Android board E5). */
@Composable
fun LibraryScreen(
    content: ContentRepository, filters: LibraryFilters,
    onOpenPiece: (String) -> Unit, onOpenComposer: (String, String) -> Unit, onOpenGlossary: () -> Unit,
    favourites: Map<String, String>? = null, onSignIn: () -> Unit = {}, onRemoveFavourite: (String) -> Unit = {},
) {
    val p = DC.palette
    val library by content.library.collectAsState()
    val today by content.today.collectAsState()
    val todayId = (today as? Load.Loaded)?.value?.id
    val scope = rememberCoroutineScope()
    val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
    // Free readers see every piece with a small lock; a locked one opens the paywall (iOS `open(_:locked:)`).
    val open = { id: String -> if (access.isLocked(id)) access.openPaywall() else onOpenPiece(id) }
    val all = (library as? Load.Loaded)?.value.orEmpty()
    val ordered = remember(all, todayId) {
        val t = all.firstOrNull { it.id == todayId }
        if (t == null) all else listOf(t) + all.filter { it.id != todayId }
    }
    val composers = remember(all) {
        val c = Collator.getInstance(Locale.forLanguageTag(content.language))
        all.map { it.composer }.distinctBy { it.id }.sortedWith { a, b -> c.compare(a.shortName, b.shortName) }
    }
    val forms = remember(all) { FORMS.filter { f -> all.any { it.kind == f } } }
    val eras = remember(all) { ERAS.filter { e -> all.any { it.era == e } } }
    val shown = ordered.filter { piece ->
        (filters.form == null || piece.kind == filters.form) &&
            (filters.composer == null || piece.composer.id == filters.composer) &&
            (filters.era == null || piece.era == filters.era)
    }

    LazyColumn(Modifier.fillMaxSize().background(p.background), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.statusBarsPadding().padding(start = Spacing.pageGutter, end = Spacing.pageGutter, top = 24.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.library_title), style = Typography.display, color = p.ink, modifier = Modifier.semantics { heading() })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Segmented(
                        listOf(stringResource(R.string.library_all), stringResource(R.string.library_favourites)),
                        selected = if (filters.favourites) 1 else 0,
                    ) { filters.favourites = it == 1 }
                    Spacer(Modifier.weight(1f))
                    ChromeSurface(Modifier.height(40.dp), onClick = onOpenGlossary) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_glossary_book), null, Modifier.size(18.dp), tint = p.ink)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.library_glossary), style = Typography.chip, color = p.ink)
                        }
                    }
                }
                if (!filters.favourites) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (forms.size > 1) FilterChip(
                            filters.form?.let { formName(it) } ?: stringResource(R.string.library_filter_form),
                            stringResource(R.string.library_all_forms), forms.map { it to formName(it) }, filters.form,
                        ) { filters.form = it }
                        FilterChip(
                            composers.firstOrNull { it.id == filters.composer }?.shortName ?: stringResource(R.string.library_filter_composer),
                            stringResource(R.string.library_all_composers), composers.map { it.id to it.name }, filters.composer,
                        ) { filters.composer = it }
                        FilterChip(
                            filters.era?.let { eraName(it) } ?: stringResource(R.string.library_filter_era),
                            stringResource(R.string.library_all_eras), eras.map { it to eraName(it) }, filters.era,
                        ) { filters.era = it }
                    }
                    composers.firstOrNull { it.id == filters.composer }?.let { ref ->
                        ComposerPageLink(ref) { onOpenComposer(ref.id, ref.name) }
                    }
                }
            }
        }
        if (filters.favourites) {
            val saved = favourites?.keys?.mapNotNull { id -> all.firstOrNull { it.id == id } }.orEmpty()
            when {
                favourites == null -> item { FavouritesEmpty(guest = true, onSignIn) }
                favourites.isEmpty() -> item { FavouritesEmpty(guest = false, onSignIn) }
                library is Load.Loading -> items(3) { SkeletonRow() }
                else -> {
                    items(saved, key = { "fav-" + it.id }) { piece ->
                        SwipeToRemove(onRemove = { onRemoveFavourite(piece.id) }) {
                            LibraryRow(piece, isToday = piece.id == todayId) { open(piece.id) }
                        }
                    }
                    item {
                        Text(stringResource(R.string.favourites_footer), style = Typography.meta13, color = p.ink3,
                            modifier = Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 14.dp))
                    }
                }
            }
        } else when (val l = library) {
            is Load.Loading -> items(6) { SkeletonRow() }
            is Load.Failed -> item {
                Column(Modifier.padding(horizontal = Spacing.pageGutter, vertical = 48.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.state_offline_title), style = Typography.titleS, color = p.ink)
                    Text(stringResource(R.string.library_offline_body), style = Typography.body15, color = p.ink2)
                    TextButton(onClick = { scope.launch { content.loadCatalog() } }) {
                        Text(stringResource(R.string.state_retry), style = Typography.buttonS, color = p.accent)
                    }
                }
            }
            is Load.Loaded -> {
            // Free readers only (iOS birthdayNotes): the birthday gift, or the day after, that it closed again.
            if (!access.premium) item(key = "birthday") {
                BirthdayNotes(access, content, onShow = { filters.composer = it })
            }
            if (shown.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.library_empty_title), style = Typography.titleS, color = p.ink)
                    Text(stringResource(R.string.library_empty_body), style = Typography.body15, color = p.ink2)
                    Surface(onClick = { filters.clear() }, shape = CircleShape, color = p.fill, modifier = Modifier.padding(top = 6.dp).height(40.dp)) {
                        Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.library_clear_filters), style = Typography.chip, color = p.ink)
                        }
                    }
                }
            } else items(shown, key = { it.id }) { piece ->
                LibraryRow(
                    piece, isToday = piece.id == todayId, locked = access.isLocked(piece.id), gift = access.isBirthdayGift(piece.id),
                ) { open(piece.id) }
            }
            }
        }
    }
}

/**
 * One line under the filters (iOS LibraryScreen.birthdayNotes, A3): on a birthday, "Mozart’s
 * birthday: all Mozart pieces are open today." with "Show them" (filters to the composer); the day
 * after a reader opened a gift piece, a dismissible line that the pieces closed again, with the paywall.
 */
@Composable
private fun BirthdayNotes(access: co.dailyclassical.app.ui.paywall.Access, content: ContentRepository, onShow: (String) -> Unit) {
    val p = DC.palette
    val language = content.language
    val celebrated = access.birthdayComposers.firstOrNull()
    if (celebrated != null) {
        Column(Modifier.padding(horizontal = Spacing.pageGutter).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.birthday_library_line, Birthdays.possessive(celebrated, language), celebrated.shortName),
                style = Typography.body15, color = p.ink,
            )
            AccentLink(stringResource(R.string.birthday_library_show)) { onShow(celebrated.id) }
        }
        return
    }
    val composers by content.composers.collectAsState()
    val revision = Birthdays.giftLineRevision
    val endedId = remember(revision) { Birthdays.giftEndedComposerId(java.time.LocalDate.now()) }
    val ended = endedId?.let { composers[it] } ?: return
    Row(Modifier.padding(start = Spacing.pageGutter, end = 12.dp).padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.birthday_library_ended, Birthdays.possessive(ended, language)), style = Typography.body15, color = p.ink)
            AccentLink(stringResource(R.string.birthday_library_premium), access.openPaywall)
        }
        Box(
            Modifier.offset(y = (-12).dp).size(44.dp).clip(CircleShape)
                .clickable { Birthdays.dismissGiftEndedLine(java.time.LocalDate.now()) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(14.dp), tint = p.ink3)
        }
    }
}

@Composable
private fun AccentLink(text: String, onClick: () -> Unit) {
    val p = DC.palette
    Row(Modifier.clickable(onClick = onClick).padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = Typography.body15.copy(fontWeight = FontWeight.Medium), color = p.accent)
        Spacer(Modifier.width(4.dp))
        Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(7.dp, 12.dp), tint = p.accent)
    }
}

/** Two-segment control: chrome track, ink pill on the selected segment (board E5). */
@Composable
private fun Segmented(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val p = DC.palette
    ChromeSurface(Modifier.height(40.dp)) {
        Row(Modifier.padding(4.dp)) {
            labels.forEachIndexed { i, label ->
                val on = i == selected
                Box(
                    Modifier.height(32.dp).clip(CircleShape).background(if (on) p.ink else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { onSelect(i) }.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = if (on) Typography.chip.copy(fontWeight = FontWeight.SemiBold) else Typography.chip, color = if (on) p.background else p.ink2)
                }
            }
        }
    }
}

/** Chip with a disclosure chevron; a menu picks one value or "All …". */
@Composable
private fun FilterChip(title: String, allLabel: String, options: List<Pair<String, String>>, selected: String?, onSelect: (String?) -> Unit) {
    val p = DC.palette
    var open by remember { mutableStateOf(false) }
    Box {
        ChromeSurface(Modifier.height(36.dp), onClick = { open = true }) {
            Row(Modifier.padding(start = 14.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = if (selected != null) Typography.chip.copy(fontWeight = FontWeight.SemiBold) else Typography.chip, color = p.ink)
                Spacer(Modifier.width(4.dp))
                Icon(painterResource(R.drawable.ic_chevron_down), null, Modifier.size(14.dp), tint = p.ink2)
            }
        }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = p.chromeHigh, shape = RoundedCornerShape(16.dp)) {
            (listOf<Pair<String?, String>>(null to allLabel) + options).forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(label, style = Typography.body15, color = p.ink) },
                    trailingIcon = if (value == selected) { { Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.size(18.dp), tint = p.accent) } } else null,
                    onClick = { onSelect(value); open = false },
                )
            }
        }
    }
}

@Composable
private fun ComposerPageLink(ref: ComposerRef, onClick: () -> Unit) {
    val p = DC.palette
    Row(Modifier.height(32.dp).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.library_composer_page, ref.shortName), style = Typography.meta13.copy(fontWeight = FontWeight.SemiBold), color = p.accent)
        Spacer(Modifier.width(6.dp))
        Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(6.dp, 11.dp), tint = p.accent)
    }
}

/**
 * 60 dp thumb, meta, Literata title, chevron (board E5); a lock instead of the chevron when the
 * piece needs Premium. Locked rows are never dimmed: the painting and title sell what is inside (iOS LibraryRow).
 */
@Composable
private fun LibraryRow(piece: PieceSummary, isToday: Boolean, locked: Boolean = false, gift: Boolean = false, onClick: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.pageGutter).hairlineTop()
            .clickable(onClickLabel = lockedClickLabel(locked), onClick = onClick)
            .lockedSemantics(locked).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PaintingImage(
            piece.painting?.thumbUrl ?: piece.painting?.imageUrl, piece.painting?.placeholderColor,
            Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)),
        )
        Column(Modifier.padding(start = 14.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PieceMetaLine(piece, isToday, gift)
            Text(piece.title, style = Typography.rowTitleS, color = p.ink)
        }
        RowTrailing(locked, Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun SkeletonRow() {
    val p = DC.palette
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.pageGutter).hairlineTop().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(p.skeleton))
        Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(110.dp, 11.dp).background(p.skeleton))
            Box(Modifier.size(190.dp, 15.dp).background(p.skeleton))
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToRemove(onRemove: () -> Unit, content: @Composable () -> Unit) {
    val p = DC.palette
    val state = androidx.compose.material3.rememberSwipeToDismissBoxState()
    androidx.compose.runtime.LaunchedEffect(state.currentValue) {
        if (state.currentValue == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart) { onRemove(); state.snapTo(androidx.compose.material3.SwipeToDismissBoxValue.Settled) }
    }
    androidx.compose.material3.SwipeToDismissBox(
        state, enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(Modifier.fillMaxSize().background(p.danger).padding(end = 24.dp), contentAlignment = Alignment.CenterEnd) {
                Text(stringResource(R.string.favourites_remove), style = Typography.buttonS, color = androidx.compose.ui.graphics.Color.White)
            }
        },
    ) { Box(Modifier.background(p.background)) { content() } }
}

@Composable
private fun FavouritesEmpty(guest: Boolean, onSignIn: () -> Unit) {
    val p = DC.palette
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp).padding(top = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_heart), null, Modifier.size(32.dp), tint = p.ink3)
        Text(stringResource(R.string.favourites_empty_title), style = Typography.titleM, color = p.ink,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(stringResource(if (guest) R.string.favourites_empty_body_guest else R.string.favourites_empty_body), style = Typography.body15, color = p.ink2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (guest) Surface(onClick = onSignIn, shape = CircleShape, color = p.fill, modifier = Modifier.padding(top = 6.dp).height(40.dp)) {
            Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.favourites_empty_guest_cta), style = Typography.chip, color = p.accent)
            }
        }
    }
}
