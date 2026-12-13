package co.dailyclassical.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import co.dailyclassical.app.R
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography

/**
 * The solid stand-in for iOS Liquid Glass (design/android/TOKENS.md §1–2): `chrome` fill, 1 dp
 * `chromeLine`, 2 dp shadow. Every control that is glass on iOS is drawn with this.
 */
@Composable
fun ChromeSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val p = DC.palette
    val border = BorderStroke(1.dp, p.chromeLine)
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = CircleShape, color = p.chrome, contentColor = p.ink,
            shadowElevation = 2.dp, border = border, content = content)
    } else {
        Surface(modifier = modifier, shape = CircleShape, color = p.chrome, contentColor = p.ink,
            shadowElevation = 2.dp, border = border, content = content)
    }
}

/** Floating primary capsule ("Dinlemeye başla"): chromeHigh, 56 dp, 8 dp shadow, 32 dp side padding. */
@Composable
fun PrimaryCapsule(text: String, modifier: Modifier = Modifier, locked: Boolean = false, onClick: () -> Unit) {
    val p = DC.palette
    Surface(
        onClick = onClick, modifier = modifier.height(56.dp), shape = CircleShape, color = p.chromeHigh,
        contentColor = p.ink, shadowElevation = 8.dp, border = BorderStroke(1.dp, p.chromeLine),
    ) {
        Row(Modifier.padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
            if (locked) {
                Icon(painterResource(R.drawable.ic_lock), null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = Typography.button)
        }
    }
}

/** Composer name in accent with a small chevron (iOS ComposerLink); 48 dp touch height. */
@Composable
fun ComposerLink(name: String, style: androidx.compose.ui.text.TextStyle = Typography.composerLink, onClick: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = style, color = p.accent)
        Spacer(Modifier.width(6.dp))
        Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.width(8.dp).height(12.dp).alpha(0.7f), tint = p.accent)
    }
}

@Composable
fun CenterBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) =
    Box(modifier, contentAlignment = Alignment.Center) { content() }
