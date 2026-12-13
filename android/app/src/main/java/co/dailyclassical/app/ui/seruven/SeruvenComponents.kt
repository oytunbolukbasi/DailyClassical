package co.dailyclassical.app.ui.seruven

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Composer
import co.dailyclassical.app.data.SeruvenStore
import co.dailyclassical.app.data.SeruvenSummary
import co.dailyclassical.app.ui.components.RichText
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// Shared pieces of Bestecinin Serüveni (iOS Features/Seruven/SeruvenViews.swift and the scene
// helpers of Features/Quiz/DiscoverTiles.swift).

/** What the Serüven lists need: the store, the composers (short names, portraits), Premium and the viewer. */
internal class SeruvenEnv(
    val store: SeruvenStore,
    val composers: Map<String, Composer>,
    val premium: Boolean,
    val openStory: (String) -> Unit,
)

/** Illustration paper and ink (the hook paintings' ground): the viewer's ground and image placeholders. */
internal object PaperInk {
    val paper = Color(0xFFF4EDDF)
    val ink = Color(0xFF141210)
}

/** Type roles that iOS sets inline (Literata 18 rows, the 19 pt narrative, the quote…). */
internal object SeruvenType {
    val literata18 = Typography.rowTitle.copy(fontSize = 18.sp, lineHeight = 22.5.sp)
    val narrative = Typography.reading.copy(fontSize = 19.sp, lineHeight = 29.45.sp)
    val quote = Typography.titleM.copy(fontSize = 28.sp, lineHeight = 35.84.sp)
    val original = Typography.readingItalic.copy(fontSize = 16.sp, lineHeight = 23.2.sp)
    val intro = Typography.body15.copy(lineHeight = 22.5.sp)
    val sourcesBody = Typography.body15.copy(lineHeight = 23.25.sp)
    val caption = Typography.caption.copy(lineHeight = 17.4.sp)
    val lockMessage = Typography.body17.copy(fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em)
    val listenComposer = Typography.body15.copy(lineHeight = 20.sp)
    val tileName = Typography.rowTitle.copy(lineHeight = 21.25.sp)
    val storyLabel = Typography.sectionLabel
}

/** Inline markdown from content (*italics*), iOS `quizMarkdown`. */
internal fun md(s: String): AnnotatedString = RichText.annotate(s, Color.Unspecified, null)

/** The system "Remove animations" setting (TOKENS §7: all custom motion off). */
@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
            .getOrDefault(false)
    }
}

// MARK: - Scene crops

/**
 * Where each hook illustration is cropped in a small frame (design tools/core.py SCFOCUS and the
 * K1 tile crops): zoom over the frame width, and the focus point as shares of the 9:16 image.
 */
internal data class SceneCrop(val zoom: Float, val cx: Float, val cy: Float) {
    companion object {
        fun tile(id: String): SceneCrop = when (id) {
            "beethoven-a" -> SceneCrop(1.28f, 0.505f, 0.618f)
            "beethoven-b" -> SceneCrop(1.28f, 0.47f, 0.64f)
            else -> SceneCrop(1.28f, 0.5f, 0.62f)
        }

        fun thumb(id: String): SceneCrop = when (id) {
            "beethoven-b" -> SceneCrop(1.12f, 0.47f, 0.63f)
            "beethoven-c" -> SceneCrop(1.12f, 0.5f, 0.64f)
            "myth-d" -> SceneCrop(1.12f, 0.5f, 0.56f)
            else -> SceneCrop(1.12f, 0.5f, 0.61f)
        }
    }
}

/**
 * A 9:16 hook illustration in any frame (iOS SceneImage): `w = frame width × zoom` (never narrower
 * or shorter than the frame), `h = w × 16/9`, the focus point centred and the edges clamped so the
 * frame is always covered. Give it a fixed size.
 */
@Composable
internal fun SceneImage(url: String?, modifier: Modifier = Modifier, crop: SceneCrop = SceneCrop(1.12f, 0.5f, 0.6f)) {
    Box(modifier.background(PaperInk.paper).clipToBounds()) {
        if (url != null) {
            AsyncImage(
                model = url, contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.layout { measurable, constraints ->
                    val bw = constraints.maxWidth.toFloat()
                    val bh = constraints.maxHeight.toFloat()
                    val w = max(bw * crop.zoom, bh * 9f / 16f)
                    val h = w * 16f / 9f
                    val left = min(0f, max(bw - w, bw / 2 - crop.cx * w))
                    val top = min(0f, max(bh - h, bh / 2 - crop.cy * h))
                    val placeable = measurable.measure(Constraints.fixed(w.roundToInt(), h.roundToInt()))
                    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(left.roundToInt(), top.roundToInt()) }
                },
            )
        }
    }
}

/** A moment's hook as a thumbnail; a dashed paper card with the myth (or doc) mark when it has none yet. */
@Composable
internal fun SeruvenThumb(summary: SeruvenSummary, modifier: Modifier, radius: Dp = 12.dp) {
    val p = DC.palette
    val shape = RoundedCornerShape(radius)
    val hook = summary.hook
    if (hook != null) {
        SceneImage(hook.url, modifier.clip(shape), SceneCrop.thumb(summary.id))
    } else {
        val dash = p.ink3.copy(alpha = 0.6f)
        Box(
            modifier.clip(shape).background(p.surface).drawBehind {
                val w = 1.dp.toPx()
                drawRoundRect(
                    dash, topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w),
                    cornerRadius = CornerRadius(radius.toPx()),
                    style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                )
            },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(if (summary.isMyth) R.drawable.ic_seruven_myth else R.drawable.ic_seruven_doc), null,
                Modifier.size(22.dp), tint = p.ink3,
            )
        }
    }
}

/** 28 dp check badge on a page-coloured disc (read moments, the tile once read). */
@Composable
internal fun ReadBadge(modifier: Modifier = Modifier) {
    val p = DC.palette
    Box(
        modifier.size(28.dp).clip(CircleShape).background(p.background).border(0.5.dp, p.rule, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.size(16.dp), tint = p.accent)
    }
}

// MARK: - Meta lines

/** "Ludwig van Beethoven · 1802 · 9 cards · Free", "🔒 9 cards", "Read". */
@Composable
internal fun SeruvenMeta(
    summary: SeruvenSummary,
    env: SeruvenEnv,
    modifier: Modifier = Modifier,
    showsComposer: Boolean = false,
    style: TextStyle = Typography.meta13,
) {
    val p = DC.palette
    val store = env.store
    val read = store.isRead(summary.id)
    val locked = store.isLocked(summary, env.premium)
    val parts = mutableListOf<String>()
    if (showsComposer) {
        val name = store.loaded?.composerOf(summary.id)?.name
            ?: summary.composer?.let { ref -> env.composers[ref.id]?.name ?: ref.name.ifEmpty { null } }
        name?.let { parts += it }
        if (summary.year != null && !summary.isMyth) parts += summary.year.toString()
    }
    if (read) {
        parts += stringResource(R.string.seruven_read)
    } else {
        summary.cardCount?.let { parts += pluralStringResource(R.plurals.seruven_cards, it, it) }
        if ((summary.free || summary.isMyth) && !env.premium) parts += stringResource(R.string.seruven_free)
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (locked && !read) {
            Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(13.dp), tint = p.ink2)
            Spacer(Modifier.width(4.dp))
        }
        Text(parts.joinToString(" · "), style = style, color = p.ink2)
    }
}

// MARK: - Strip of moment cards

/** A horizontal strip of 132 dp cards (S1, S3): the hook at 132 × 176, the year (or the myth's composer), title, meta. */
@Composable
internal fun MomentStrip(items: List<SeruvenSummary>, env: SeruvenEnv, modifier: Modifier = Modifier) {
    LazyRow(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Spacing.pageGutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items, key = { it.id }) { item -> MomentCard(item, env) { env.openStory(item.id) } }
    }
}

@Composable
internal fun MomentCard(summary: SeruvenSummary, env: SeruvenEnv, onClick: () -> Unit) {
    val p = DC.palette
    val overline = if (summary.isMyth) {
        summary.composer?.let { ref -> env.composers[ref.id]?.shortName ?: ref.name.ifEmpty { ref.id.replaceFirstChar { it.uppercase() } } } ?: ""
    } else summary.year?.toString() ?: ""
    Column(
        Modifier.width(132.dp).clickable(role = Role.Button, onClick = onClick).semantics(mergeDescendants = true) {},
    ) {
        Box {
            SeruvenThumb(summary, Modifier.size(132.dp, 176.dp))
            if (env.store.isRead(summary.id)) ReadBadge(Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
        Text(overline, Modifier.padding(top = 9.dp), style = Typography.stopTime, color = p.accent)
        Text(
            md(summary.title), Modifier.padding(top = 2.dp), style = Typography.rowTitleXS.copy(lineHeight = 18.75.sp),
            color = p.ink, maxLines = 3, overflow = TextOverflow.Ellipsis,
        )
        SeruvenMeta(summary, env, Modifier.padding(top = 3.dp), style = Typography.caption)
    }
}

// MARK: - S2 row

/**
 * S2 row: 66 × 88 thumbnail, the year (accent), the title (Literata 18), place and cards, a check
 * once read, a lock when Premium; myths end with a chevron.
 */
@Composable
internal fun SeruvenRow(summary: SeruvenSummary, env: SeruvenEnv) {
    val p = DC.palette
    val locked = env.store.isLocked(summary, env.premium)
    val read = env.store.isRead(summary.id)
    val readLabel = stringResource(R.string.seruven_read)
    val lockedLabel = stringResource(R.string.common_locked)
    val meta = buildList {
        summary.placeName?.takeIf { it.isNotEmpty() }?.let { add(it) }
        summary.cardCount?.let { add(pluralStringResource(R.plurals.seruven_cards, it, it)) }
        if (summary.isMyth && !env.premium) add(stringResource(R.string.seruven_free))
    }.joinToString(" · ")
    Row(
        Modifier.fillMaxWidth().hairlineTop()
            .clickable(role = Role.Button) { env.openStory(summary.id) }
            .semantics(mergeDescendants = true) {
                if (read) stateDescription = readLabel else if (locked) stateDescription = lockedLabel
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeruvenThumb(summary, Modifier.size(66.dp, 88.dp), radius = 8.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (summary.year != null && !summary.isMyth) {
                Text(summary.year.toString(), style = Typography.stopTime, color = p.accent)
            }
            Text(md(summary.title), style = SeruvenType.literata18, color = p.ink)
            if (meta.isNotEmpty()) Text(meta, style = Typography.meta13, color = p.ink2)
        }
        Spacer(Modifier.width(14.dp))
        when {
            summary.isMyth -> Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.size(8.dp, 14.dp), tint = p.ink3)
            read -> Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.size(18.dp), tint = p.accent)
            locked -> Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(18.dp), tint = p.ink3)
        }
    }
}
