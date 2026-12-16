package co.dailyclassical.app.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Composer
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.QuizStore
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Dimension
import kotlin.math.roundToInt

/**
 * Keşfet's Daily Quiz tile (iOS DiscoverTiles, board K1): a round composer portrait on a ringed
 * tile (a different composer each time Keşfet shows it), a check badge once today's quiz is done,
 * and the Literata name; no meta line. Sits left of the Serüven tile, 12 dp apart, both
 * `Modifier.weight(1f)` in a Row.
 *
 * iOS: a tap opens the quiz (full screen) while today's quiz waits, and pushes the "done" page
 * ([QuizDoneScreen]) on Keşfet's stack once it's finished: [onOpenQuiz] / [onOpenDone].
 */
@Composable
fun QuizTile(
    content: ContentRepository,
    store: QuizStore,
    onOpenQuiz: () -> Unit,
    onOpenDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = DC.palette
    val composers by content.composers.collectAsState()
    var portraitId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(composers.isNotEmpty()) {
        if (portraitId == null) {
            portraitId = composers.values
                .filter { it.portrait?.imageUrl != null && it.id !in EXCLUDED }
                .map { it.id }.randomOrNull()
        }
    }
    val done = store.isTodayDone
    val doneLabel = stringResource(R.string.quiz_tile_done_accessibility_value)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.fillMaxWidth()
            .clickable(role = Role.Button) { if (done) onOpenDone() else onOpenQuiz() }
            .semantics(mergeDescendants = true) { if (done) stateDescription = doneLabel },
    ) {
        Box(
            Modifier.fillMaxWidth().height(171.dp).background(p.background, shape).border(1.5.dp, p.rule, shape),
            contentAlignment = Alignment.Center,
        ) {
            val portrait = portraitId?.let { composers[it]?.portrait }
            Box(Modifier.size(150.dp).clip(CircleShape).background(p.surface)) {
                if (portrait?.imageUrl != null) ComposerPortraitDisc(portrait)
            }
            if (done) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp)
                        .background(p.background, CircleShape).border(0.5.dp, p.rule, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.size(16.dp), tint = p.accent)
                }
            }
        }
        // No gap: Literata's tall line box already leaves iOS's 8 pt above the capitals.
        Text(stringResource(R.string.quiz_name), style = Typography.rowTitle, color = p.ink)
    }
}

/** Checked one by one on a contact sheet (iOS, 13 Dec): scenes, groups or extreme close-ups. */
private val EXCLUDED = setOf(
    "bartok", "mahler", "rimsky-korsakov", "shostakovich", "vaughan-williams",
    "wagner", "grieg", "gershwin", "rachmaninoff", "schoenberg",
)

/**
 * A composer's portrait cropped round on the face: the window is 62 % of the portrait's width, the
 * face (focalY + 0.07) 42 % down it, clamped to the picture.
 */
@Composable
private fun ComposerPortraitDisc(portrait: Composer.Portrait) {
    val context = LocalContext.current
    val widthPx = with(LocalDensity.current) { (150.dp / 0.62f).roundToPx() }
    val request = remember(portrait.imageUrl, widthPx) {
        ImageRequest.Builder(context).data(portrait.imageUrl).size(coil3.size.Size(Dimension(widthPx), Dimension.Undefined)).build()
    }
    val faceY = (portrait.focalY ?: 0.25).toFloat() + 0.07f
    AsyncImage(
        model = request, contentDescription = null,
        contentScale = DiscScale, alignment = remember(faceY) { FaceAlignment(faceY) },
        modifier = Modifier.size(150.dp).clearAndSetSemantics {},
    )
}

/** The picture at 1 / 0.62 of the disc's width. */
private object DiscScale : ContentScale {
    override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor {
        val s = if (srcSize.width > 0f) (dstSize.width / 0.62f) / srcSize.width else 1f
        return ScaleFactor(s, s)
    }
}

private class FaceAlignment(private val faceY: Float) : androidx.compose.ui.Alignment {
    override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection): IntOffset {
        val d = space.width.toFloat()
        val top = (faceY * size.height - 0.42f * d).coerceIn(0f, maxOf(size.height - d, 0f))
        return IntOffset(-((size.width - space.width) / 2), -top.roundToInt())
    }
}
