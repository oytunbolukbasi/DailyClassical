package co.dailyclassical.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colour tokens, 1:1 with ios/DailyClassical/DesignSystem/Palette.swift (project_information.md §8.3). */
@Immutable
data class Palette(
    val background: Color,
    val surface: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val rule: Color,
    val accent: Color,
    val onTint: Color,
    val skeleton: Color,
    val danger: Color,
    val stripeA: Color,
    val stripeB: Color,
    /** Every control that is glass on iOS (design/android/TOKENS.md §1). */
    val chrome: Color,
    /** The floating primary capsule only. */
    val chromeHigh: Color,
    val chromeLine: Color,
    val selected: Color,
    val fill: Color,
    val pressed: Color,
) {
    val tint: Color get() = accent

    companion object {
        val Light = Palette(
            background = Color(0xFFF5F2EC),
            surface = Color(0xFFFFFFFF),
            ink = Color(0xFF1E1B17),
            ink2 = Color(0xFF5E5852),
            ink3 = Color(0xFF8A837B),
            rule = Color(0x1F1E1B17),
            accent = Color(0xFF6B4A2B),
            onTint = Color(0xFFFFFFFF),
            skeleton = Color(0x141E1B17),
            danger = Color(0xFFB3261E),
            stripeA = Color(0xFFDDD7CE),
            stripeB = Color(0xFFE8E3DB),
            chrome = Color(0xFFFAF8F4),
            chromeHigh = Color(0xFFFFFFFF),
            chromeLine = Color(0x1A1E1B17),
            selected = Color(0x1F1E1B17),
            fill = Color(0x141E1B17),
            pressed = Color(0x141E1B17),
        )
        val Dark = Palette(
            background = Color(0xFF111010),
            surface = Color(0xFF1C1A18),
            ink = Color(0xFFF0EBE3),
            ink2 = Color(0xFFB3ABA1),
            ink3 = Color(0xFF7D766E),
            rule = Color(0x1FF0EBE3),
            accent = Color(0xFFD4AE84),
            onTint = Color(0xFF1E1B17),
            skeleton = Color(0x14F0EBE3),
            danger = Color(0xFFF28B82),
            stripeA = Color(0xFF262320),
            stripeB = Color(0xFF1C1A18),
            chrome = Color(0xFF262320),
            chromeHigh = Color(0xFF3A3632),
            chromeLine = Color(0x24F0EBE3),
            selected = Color(0x1FF0EBE3),
            fill = Color(0x14F0EBE3),
            pressed = Color(0x1AF0EBE3),
        )
    }
}

val LocalPalette = staticCompositionLocalOf { Palette.Light }

object DC {
    val palette: Palette @Composable get() = LocalPalette.current
}
