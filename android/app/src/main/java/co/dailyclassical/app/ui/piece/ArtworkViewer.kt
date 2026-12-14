package co.dailyclassical.app.ui.piece

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Piece
import co.dailyclassical.app.ui.SystemBarIcons
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage

/** Black full-screen painting with pinch zoom; double tap toggles 2.5×; caption below (TOKENS viewer colours). */
@Composable
fun ArtworkViewer(piece: Piece, premium: Boolean, onClose: () -> Unit) {
    val painting = piece.painting ?: return
    SystemBarIcons(darkIcons = false)
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showChrome by remember { mutableStateOf(true) }
    var showWallpaper by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val state = rememberTransformableState { zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 6f)
        offset = if (scale == 1f) Offset.Zero else offset + pan * scale
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AsyncImage(
            model = painting.fullUrl ?: painting.imageUrl,
            contentDescription = stringResource(R.string.today_painting_a11y, painting.title, painting.artist),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showChrome = !showChrome },
                        onDoubleTap = { if (scale > 1f) { scale = 1f; offset = Offset.Zero } else scale = 2.5f },
                    )
                }
                .transformable(state)
                .graphicsLayer { scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y },
        )
        if (showChrome) {
            Surface(
                onClick = onClose, shape = CircleShape, color = Color(0xB8111010),
                modifier = Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp).size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_back), Modifier.size(18.dp), tint = Color(0xFFF0EBE3))
                }
            }
            // Premium (iOS): the painting as a wallpaper; free readers see the paywall first.
            val access = co.dailyclassical.app.ui.paywall.LocalAccess.current
            Surface(
                onClick = { if (premium) showWallpaper = true else access.openPaywall() }, shape = CircleShape, color = Color(0xB8111010),
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 16.dp, top = 8.dp).size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_wallpaper), stringResource(R.string.wallpaper_button_a11y), Modifier.size(20.dp), tint = Color(0xFFF0EBE3))
                }
            }
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().navigationBarsPadding().padding(24.dp)) {
                Text(
                    buildAnnotatedString {
                        append("${painting.artist}, ")
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(painting.title) }
                        append(", ${painting.yearLabel}")
                    },
                    style = Typography.caption, color = Color(0xFFF0EBE3),
                )
                Text(painting.collection, style = Typography.caption, color = Color(0xFFB3ABA1))
            }
        }
        if (showWallpaper) WallpaperScreen(piece, onClose = { showWallpaper = false })
    }
}
