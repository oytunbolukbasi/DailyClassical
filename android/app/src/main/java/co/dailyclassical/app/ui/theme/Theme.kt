package co.dailyclassical.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/** Material 3 underneath, our tokens on top: Material components get our paper/ink/accent, never dynamic colour. */
@Composable
fun DailyClassicalTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (dark) Palette.Dark else Palette.Light
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = p.accent, onPrimary = p.onTint,
        background = p.background, onBackground = p.ink,
        surface = p.background, onSurface = p.ink,
        surfaceContainer = p.surface, surfaceContainerLow = p.surface, surfaceContainerHigh = p.surface,
        onSurfaceVariant = p.ink2, outline = p.ink3, outlineVariant = p.rule, error = p.danger,
        secondaryContainer = p.selected, onSecondaryContainer = p.ink,
        scrim = androidx.compose.ui.graphics.Color.Black, surfaceTint = androidx.compose.ui.graphics.Color.Transparent,
    )
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
