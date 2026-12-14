package co.dailyclassical.app.ui.piece

import android.app.WallpaperManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Piece
import co.dailyclassical.app.ui.theme.Typography
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val ViewerInk = Color(0xFFF0EBE3)
private val ViewerInk2 = Color(0xFFB3ABA1)
private val Accent = Color(0xFFD4AE84)

/**
 * The painting as a phone wallpaper (iOS WallpaperSheet). A screen-shaped window over the painting
 * that the reader drags to choose the crop. Android sets it directly (home, lock or both) instead of
 * saving to Photos: the crop goes in at up to the screen's pixel size, never upscaled. Always dark.
 */
@Composable
fun WallpaperScreen(piece: Piece, onClose: () -> Unit) {
    val painting = piece.painting ?: return
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val metrics = context.resources.displayMetrics
    // Portrait pixel size of this screen; the wallpaper fills it.
    val screenW = minOf(metrics.widthPixels, metrics.heightPixels)
    val screenH = maxOf(metrics.widthPixels, metrics.heightPixels)
    val aspect = screenW.toFloat() / screenH

    var image by remember { mutableStateOf<Bitmap?>(null) }
    // Saveable: setting a wallpaper re-themes the app (Material You), which recreates the activity.
    var focusX by rememberSaveable { mutableFloatStateOf(0.5f) }
    var focusY by rememberSaveable { mutableFloatStateOf(0.5f) }
    val focus = Offset(focusX, focusY)
    var state by rememberSaveable { mutableStateOf(SetState.Idle) }
    var choosing by remember { mutableStateOf(false) }

    LaunchedEffect(painting) {
        val request = ImageRequest.Builder(context).data(painting.fullUrl ?: painting.imageUrl).allowHardware(false).build()
        image = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap()
    }

    fun apply(which: Int) {
        val source = image ?: return
        choosing = false
        state = SetState.Setting
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val wallpaper = render(source, focus, aspect, screenW, screenH)
                    WallpaperManager.getInstance(context).setBitmap(wallpaper, null, true, which)
                }.isSuccess
            }
            state = if (ok) SetState.Done else SetState.Failed
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Text(stringResource(R.string.wallpaper_title), style = Typography.titleM, color = ViewerInk, modifier = Modifier.padding(top = 28.dp))
            Text(
                stringResource(R.string.wallpaper_hint), style = Typography.body15, color = ViewerInk2,
                textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp),
            )
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val height = minOf(maxHeight, maxWidth * 0.62f / aspect)
                val width = height * aspect
                Preview(image, focus, width, height, onDrag = { focusX = it.x; focusY = it.y; if (state == SetState.Done) state = SetState.Idle })
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val enabled = image != null && state != SetState.Setting && state != SetState.Done
                Surface(
                    onClick = { choosing = true }, enabled = enabled, shape = CircleShape,
                    color = if (enabled || state == SetState.Done) Accent else Accent.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state == SetState.Setting) CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFF1E1B17), strokeWidth = 2.dp)
                        else Text(
                            stringResource(if (state == SetState.Done) R.string.wallpaper_done else R.string.wallpaper_set),
                            style = Typography.button, color = Color(0xFF1E1B17),
                        )
                    }
                }
                Text(
                    when (state) {
                        SetState.Done -> stringResource(R.string.wallpaper_done_hint)
                        SetState.Failed -> stringResource(R.string.wallpaper_error_failed)
                        else -> " "
                    },
                    style = Typography.caption, color = ViewerInk2, textAlign = TextAlign.Center,
                    modifier = Modifier.heightIn(min = 34.dp),
                )
            }
        }
        Surface(
            onClick = onClose, shape = CircleShape, color = Color(0xB8111010),
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 16.dp, top = 8.dp).size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(18.dp), tint = ViewerInk)
            }
        }
    }

    if (choosing) {
        AlertDialog(
            onDismissRequest = { choosing = false },
            title = { Text(stringResource(R.string.wallpaper_where)) },
            text = {
                Column {
                    listOf(
                        R.string.wallpaper_home to WallpaperManager.FLAG_SYSTEM,
                        R.string.wallpaper_lock to WallpaperManager.FLAG_LOCK,
                        R.string.wallpaper_both to (WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK),
                    ).forEach { (label, which) ->
                        Text(
                            stringResource(label), style = Typography.body17,
                            modifier = Modifier.fillMaxWidth().clickable { apply(which) }.padding(vertical = 14.dp),
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { choosing = false }) { Text(stringResource(R.string.common_cancel), color = Accent) } },
            containerColor = Color(0xFF221F1C), titleContentColor = ViewerInk, textContentColor = ViewerInk,
        )
    }
}

private enum class SetState { Idle, Setting, Done, Failed }

/** The painting aspect-filled into the screen-shaped frame, offset by [focus]; dragging moves it. */
@Composable
private fun Preview(image: Bitmap?, focus: Offset, width: Dp, height: Dp, onDrag: (Offset) -> Unit) {
    val density = LocalDensity.current
    val shape = RoundedCornerShape(width * 0.12f)
    val a11y = stringResource(R.string.wallpaper_preview_a11y)
    Box(
        Modifier.size(width, height).clip(shape).border(BorderStroke(1.dp, ViewerInk.copy(alpha = 0.35f)), shape)
            .background(Color(0xFF1F1F1F)).semantics { contentDescription = a11y },
        contentAlignment = Alignment.Center,
    ) {
        if (image == null) { CircularProgressIndicator(Modifier.size(24.dp), color = ViewerInk2, strokeWidth = 2.dp); return@Box }
        val frameW = with(density) { width.toPx() }
        val frameH = with(density) { height.toPx() }
        val scale = maxOf(frameW / image.width, frameH / image.height)
        val fillW = image.width * scale
        val fillH = image.height * scale
        var current by remember { mutableStateOf(focus) }
        current = focus
        Image(
            image.asImageBitmap(), null, contentScale = ContentScale.FillBounds,
            modifier = Modifier.requiredSize(with(density) { fillW.toDp() }, with(density) { fillH.toDp() })
                .graphicsLayer {
                    translationX = (0.5f - focus.x) * (fillW - frameW)
                    translationY = (0.5f - focus.y) * (fillH - frameH)
                },
        )
        Box(Modifier.matchParentSize().pointerInput(fillW, fillH) {
            detectDragGestures { change, drag ->
                change.consume()
                val overX = fillW - frameW
                val overY = fillH - frameH
                current = Offset(
                    if (overX > 0) (current.x - drag.x / overX).coerceIn(0f, 1f) else 0.5f,
                    if (overY > 0) (current.y - drag.y / overY).coerceIn(0f, 1f) else 0.5f,
                )
                onDrag(current)
            }
        })
    }
}

/** The chosen crop at up to the screen's pixel size (never upscaled); iOS WallpaperSheet.render. */
private fun render(source: Bitmap, focus: Offset, aspect: Float, maxW: Int, maxH: Int): Bitmap {
    val w = source.width.toFloat(); val h = source.height.toFloat()
    val (x, y, cw, ch) = if (w / h > aspect) {
        val cw = h * aspect
        listOf((w - cw) * focus.x, 0f, cw, h)
    } else {
        val ch = w / aspect
        listOf(0f, (h - ch) * focus.y, w, ch)
    }
    val cropped = Bitmap.createBitmap(source, x.toInt(), y.toInt(), cw.toInt().coerceAtMost(source.width), ch.toInt().coerceAtMost(source.height))
    val scale = minOf(1f, maxW / cropped.width.toFloat(), maxH / cropped.height.toFloat())
    return if (scale >= 1f) cropped
    else Bitmap.createScaledBitmap(cropped, (cropped.width * scale).toInt(), (cropped.height * scale).toInt(), true)
}
