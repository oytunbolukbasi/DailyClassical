package co.dailyclassical.app.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography

/**
 * The API's lightweight markup (iOS Core/Text/RichText.swift):
 *   [[term-id|surface]]  → a glossary term (accent; tap opens the term)
 *   *emphasis*           → italic
 */
object RichText {
    fun plain(source: String): String = annotate(source, Color.Unspecified, null).text

    fun annotate(source: String, termColor: Color, onTerm: ((String) -> Unit)?): AnnotatedString = buildAnnotatedString {
        var rest = source
        while (rest.isNotEmpty()) {
            val link = rest.indexOf("[[")
            val em = rest.indexOf('*')
            val linkFirst = link >= 0 && (em < 0 || link <= em)
            val close = if (link >= 0) rest.indexOf("]]", link + 2) else -1
            if (linkFirst && close >= 0) {
                append(rest.substring(0, link))
                val inner = rest.substring(link + 2, close)
                val id = inner.substringBefore('|')
                val surface = if (inner.contains('|')) inner.substringAfter('|') else inner
                val style = TextLinkStyles(SpanStyle(color = termColor))
                if (onTerm != null) {
                    withLink(LinkAnnotation.Clickable(id, style) { onTerm(id) }) { append(surface) }
                } else {
                    withStyle(SpanStyle(color = termColor)) { append(surface) }
                }
                rest = rest.substring(close + 2)
            } else if (em >= 0 && rest.indexOf('*', em + 1) > em) {
                val end = rest.indexOf('*', em + 1)
                append(rest.substring(0, em))
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(rest.substring(em + 1, end)) }
                rest = rest.substring(end + 1)
            } else {
                append(rest); break
            }
        }
    }
}

/** Opens a glossary term by id; provided by the screen that hosts the glossary sheet. */
val LocalGlossaryTap = androidx.compose.runtime.staticCompositionLocalOf<((String) -> Unit)?> { null }

@Composable
fun RichTextView(
    source: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Typography.reading,
    color: Color = DC.palette.ink,
    termColor: Color = DC.palette.accent,
    prefix: AnnotatedString? = null,
) {
    val onTerm = LocalGlossaryTap.current
    val text = remember(source, termColor, onTerm, prefix) {
        val body = RichText.annotate(source, termColor, onTerm)
        if (prefix != null) prefix + body else body
    }
    // Tappable terms carry a dotted accent underline, as on iOS (RichTextView.swift), so they read as links.
    val terms = remember(text) { text.getLinkAnnotations(0, text.length).map { it.start until it.end } }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        if (terms.isEmpty()) modifier else modifier.drawBehind { layout?.let { drawDottedUnderlines(it, terms, termColor) } },
        style = style, color = color, onTextLayout = { layout = it },
    )
}

/** One dotted line under each line fragment of each term, just below the baseline. */
private fun DrawScope.drawDottedUnderlines(layout: TextLayoutResult, terms: List<IntRange>, color: Color) {
    val stroke = 1.3.dp.toPx()
    val dots = PathEffect.dashPathEffect(floatArrayOf(0.01f, 3.dp.toPx()))
    val drop = 3.dp.toPx()
    for (range in terms) {
        if (range.isEmpty()) continue
        for (line in layout.getLineForOffset(range.first)..layout.getLineForOffset(range.last)) {
            val start = maxOf(range.first, layout.getLineStart(line))
            val end = minOf(range.last, layout.getLineEnd(line, visibleEnd = true) - 1)
            if (end < start) continue
            val left = layout.getBoundingBox(start).left
            val right = layout.getBoundingBox(end).right
            val y = layout.getLineBaseline(line) + drop
            drawLine(color, Offset(minOf(left, right), y), Offset(maxOf(left, right), y), stroke, StrokeCap.Round, dots)
        }
    }
}
