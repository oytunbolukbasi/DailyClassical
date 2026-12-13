package co.dailyclassical.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.data.Painting
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography
import coil3.compose.AsyncImage

/** The painting, filling its frame; its average colour shows while it loads. */
@Composable
fun PaintingImage(url: String?, placeholder: String?, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val p = DC.palette
    val bg = placeholder?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() } ?: p.stripeA
    Box(modifier.background(bg)) {
        if (url != null) {
            AsyncImage(model = url, contentDescription = contentDescription, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        }
    }
}

/** "— Isaac Levitan, *Above Eternal Peace*, 1894. State Tretyakov Gallery, Moscow." */
@Composable
fun PaintingCaption(painting: Painting, withDash: Boolean = false) {
    val p = DC.palette
    Row(verticalAlignment = Alignment.Top) {
        if (withDash) {
            Box(Modifier.offset(y = 8.dp).width(14.dp).height(1.dp).background(p.ink3))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            buildAnnotatedString {
                append("${painting.artist}, ")
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(painting.title) }
                append(", ${painting.yearLabel}. ${painting.collection}.")
            },
            style = Typography.caption, color = p.ink3,
        )
    }
}
