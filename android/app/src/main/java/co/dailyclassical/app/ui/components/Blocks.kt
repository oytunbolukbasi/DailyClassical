package co.dailyclassical.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import java.util.Locale

/** Small caps-style overline ("GENEL BAKIŞ"). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = DC.palette.ink2, keepsCase: Boolean = false) {
    Text(if (keepsCase) text else text.uppercase(Locale.getDefault()), modifier, style = Typography.sectionLabel, color = color)
}

/** Surface fill, 16 dp corners, 0.5 dp rule ring (iOS `.card()`). */
@Composable
fun Modifier.card(radius: Dp = Radius.card): Modifier {
    val p = DC.palette
    val shape = RoundedCornerShape(radius)
    return this.clip(shape).background(p.surface, shape).border(0.5.dp, p.rule, shape)
}

/** 1 dp top hairline across the block. */
@Composable
fun Modifier.hairlineTop(width: Dp = 1.dp): Modifier {
    val c = DC.palette.rule
    return if (width == 0.dp) this else drawBehind {
        drawLine(c, Offset(0f, width.toPx() / 2), Offset(size.width, width.toPx() / 2), width.toPx())
    }
}

/** Page gutter, capped at the readable width and centred on wide screens. */
fun Modifier.gutter(): Modifier =
    this.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = Spacing.readableWidth + Spacing.pageGutter * 2)
        .fillMaxWidth()
        .padding(horizontal = Spacing.pageGutter)
