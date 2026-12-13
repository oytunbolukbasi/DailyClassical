package co.dailyclassical.app.ui.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.R

val Literata = FontFamily(
    Font(R.font.literata_regular, FontWeight.Normal),
    Font(R.font.literata_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.literata_medium, FontWeight.Medium),
    Font(R.font.literata_medium_italic, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.literata_semi_bold, FontWeight.SemiBold),
)

/** Inter stands in for SF Pro (founder's decision, design/android/DECISIONS.md). */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semi_bold, FontWeight.SemiBold),
)

/** Type scale from design/android/TOKENS.md §5 (1:1 with ios/DailyClassical/DesignSystem/Typography.swift). */
object Typography {
    private val centred = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    private val noPadding = PlatformTextStyle(includeFontPadding = false)

    private fun literata(size: Float, line: Float, weight: FontWeight = FontWeight.Medium, italic: Boolean = false, tracking: Float = 0f) =
        TextStyle(
            fontFamily = Literata, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal, letterSpacing = tracking.em,
            lineHeightStyle = centred, platformStyle = noPadding,
        )

    private fun inter(size: Float, line: Float, weight: FontWeight = FontWeight.Normal, tracking: Float = 0f) =
        TextStyle(
            fontFamily = Inter, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = tracking.em,
            fontFeatureSettings = "tnum", lineHeightStyle = centred, platformStyle = noPadding,
        )

    val display = literata(34f, 37f, tracking = -0.01f)
    val titleXL = literata(30f, 34.5f, tracking = -0.01f)
    val titleL = literata(28f, 32f, tracking = -0.01f)
    val titleToday = literata(27f, 31f, tracking = -0.01f)
    val titleM = literata(24f, 30f)
    val titleS = literata(20f, 25f)
    val dateNumeral = literata(24f, 24f, tracking = -0.02f)
    val price = literata(22f, 26f)
    val hookL = literata(19f, 27.5f, FontWeight.Normal, italic = true)
    val hookM = literata(17f, 24.5f, FontWeight.Normal, italic = true)
    val reading = literata(17f, 27f, FontWeight.Normal)
    val readingItalic = literata(17f, 27f, FontWeight.Normal, italic = true)
    val readingMedium = literata(17f, 24f)
    val rowTitle = literata(17f, 22f)
    val rowTitleS = literata(16f, 21f)
    val rowTitleXS = literata(15f, 19.5f)
    val noTimeLabel = literata(12f, 16f, italic = true)

    val button = inter(17f, 22f, FontWeight.SemiBold, -0.012f)
    val body17 = inter(17f, 22f, tracking = -0.012f)
    val composerLink = inter(17f, 22f, FontWeight.Medium, -0.012f)
    val body15 = inter(15f, 22f, tracking = -0.009f)
    val chip = inter(14f, 20f, FontWeight.Medium, -0.006f)
    val buttonS = inter(14f, 20f, FontWeight.SemiBold, -0.006f)
    val meta14 = inter(14f, 19f, tracking = -0.006f)
    val meta13 = inter(13f, 18f, tracking = -0.004f)
    val planName = inter(13f, 18f, FontWeight.SemiBold, -0.004f)
    val caption = inter(12f, 17f)
    val sectionLabel = inter(12f, 16f, FontWeight.SemiBold, 0.1f)
    val stopTime = inter(12f, 16f, FontWeight.SemiBold, 0.04f)
    val micro = inter(11f, 14f, FontWeight.SemiBold, 0.06f)
    val tabLabel = inter(11f, 16f, FontWeight.Medium, 0.01f)
}
