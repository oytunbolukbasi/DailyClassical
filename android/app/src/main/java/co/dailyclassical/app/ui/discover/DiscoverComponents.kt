package co.dailyclassical.app.ui.discover

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.dailyclassical.app.BuildConfig
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Composer
import co.dailyclassical.app.data.PieceSummary
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Literata
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Typography

/**
 * Chrome search capsule (TOKENS.md §4: 48 dp, padding 16, icon 20 / glossary 18 at 70 %, Inter 17;
 * focused border 1.5 dp ink). The iOS G1 glass search field.
 */
@Composable
internal fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onFocusChange: (Boolean) -> Unit = {},
    onSubmit: () -> Unit = {},
) {
    val p = DC.palette
    var focused by remember { mutableStateOf(false) }
    val border = if (focused) BorderStroke(1.5.dp, p.ink) else BorderStroke(1.dp, p.chromeLine)
    Surface(
        onClick = { focusRequester.requestFocus() },
        modifier = modifier.height(48.dp), shape = CircleShape, color = p.chrome, contentColor = p.ink,
        shadowElevation = 2.dp, border = border,
    ) {
        Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(iconSize).alpha(0.7f), tint = p.ink)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, style = Typography.body17, color = p.ink2, maxLines = 1)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = Typography.body17.copy(color = p.ink),
                    cursorBrush = SolidColor(p.accent),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                        .onFocusChanged { focused = it.isFocused; onFocusChange(it.isFocused) },
                )
            }
            if (value.isNotEmpty()) {
                val label = stringResource(R.string.discover_search_clear)
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .clickable(role = Role.Button) { onValueChange("") }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_close), null, Modifier.size(16.dp), tint = p.ink2)
                }
            } else {
                Spacer(Modifier.width(16.dp))
            }
        }
    }
}

/** 44 dp chrome circle with the app's back chevron (PieceScreen's CircleButton). */
@Composable
internal fun BackCircle(onClick: () -> Unit, label: String = stringResource(R.string.common_back)) {
    ChromeSurface(Modifier.size(44.dp), onClick = onClick) {
        Box(Modifier.fillMaxSize().semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_chevron_back), null, Modifier.size(22.dp), tint = DC.palette.ink)
        }
    }
}

/**
 * Pushed page's bar (TOKENS.md §4 "Top bar (titled pages)"): 64 dp under the status bar, back circle
 * at 16 dp, Inter 600 17 title 12 dp after it. [titleAlpha] fades the title in once the page's own
 * Literata title has scrolled away; the bar's paper fades in with it.
 */
@Composable
internal fun PageTopBar(title: String, onBack: () -> Unit, titleAlpha: Float = 1f, backgroundAlpha: Float = 1f) {
    val p = DC.palette
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier.matchParentSize().alpha(backgroundAlpha)
                .background(Brush.verticalGradient(0f to p.background, 0.85f to p.background, 1f to p.background.copy(alpha = 0f)))
        )
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackCircle(onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                title, Modifier.alpha(titleAlpha), maxLines = 1,
                style = Typography.body17.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp), color = p.ink,
            )
        }
    }
}

/** 0 → 1 over 200 ms once [away] (the page's own title has scrolled out of sight). */
@Composable
internal fun scrolledAway(away: Boolean): Float =
    animateFloatAsState(if (away) 1f else 0f, tween(200), label = "titleAway").value

@Composable
internal fun Chevron(modifier: Modifier = Modifier) {
    Icon(painterResource(R.drawable.ic_chevron_forward_small), null, modifier.size(8.dp, 14.dp), tint = DC.palette.ink3)
}

/** SPEC §4.26 empty state, search variant: no icon, Literata 20, body 15 (iOS EmptyStateView). */
@Composable
internal fun SearchEmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    val p = DC.palette
    Column(
        modifier.fillMaxWidth().padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = Typography.titleS, color = p.ink, textAlign = TextAlign.Center)
        Text(body, style = Typography.body15, color = p.ink2, textAlign = TextAlign.Center)
    }
}

/** An image cropped to its frame around a vertical focal point (0 top … 1 bottom); the placeholder colour shows while loading. */
@Composable
internal fun FocusImage(url: String?, placeholder: String?, modifier: Modifier = Modifier, focalY: Float = 0.5f) {
    val p = DC.palette
    val bg = placeholder?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() } ?: p.stripeA
    Box(modifier.background(bg)) {
        if (url != null) {
            coil3.compose.AsyncImage(
                model = url, contentDescription = null, contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, (focalY.coerceIn(0f, 1f) * 2f) - 1f),
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** A piece's painting by id: the Library's copy if the piece is published, else the server's file (iOS `BrowseArt.painting`). */
internal data class Art(val url: String?, val placeholder: String?, val focalY: Float = 0.5f)

internal fun paintingArt(pieceId: String, library: Map<String, PieceSummary>, thumb: Boolean): Art {
    val painting = library[pieceId]?.painting
    val url = (if (thumb) painting?.thumbUrl else painting?.imageUrl)
        ?: "${BuildConfig.API_BASE_URL}/images/paintings/$pieceId-${if (thumb) "thumb" else "hero"}.heic"
    return Art(url, painting?.placeholderColor)
}

/**
 * The composer's portrait (face-centred), or, for composers with no usable portrait (Pachelbel,
 * Barber, Rodrigo), a card: the initial in Literata on their era's colour.
 */
@Composable
internal fun ComposerThumb(composer: Composer, size: Dp) {
    val portrait = composer.portrait
    val url = portrait?.thumbUrl ?: portrait?.imageUrl
    val shape = RoundedCornerShape(Radius.thumbM)
    if (url != null) {
        FocusImage(url, portrait?.placeholderColor, Modifier.size(size).clip(shape), focalY = (portrait?.focalY ?: 0.25).toFloat())
    } else {
        ComposerInitialCard(composer, size, Modifier.clip(shape))
    }
}

@Composable
private fun ComposerInitialCard(composer: Composer, size: Dp, modifier: Modifier) {
    // Quiet, painting-like tones per era, dark enough for a light initial in both themes.
    val tone = when (composer.era) {
        "renaissance" -> Color(0.54f, 0.44f, 0.30f)
        "baroque" -> Color(0.42f, 0.31f, 0.24f)
        "classical" -> Color(0.37f, 0.44f, 0.47f)
        "romantic" -> Color(0.36f, 0.40f, 0.31f)
        "late_romantic" -> Color(0.43f, 0.33f, 0.41f)
        "modern" -> Color(0.31f, 0.35f, 0.40f)
        else -> Color(0.43f, 0.42f, 0.39f)
    }
    val inset = size * 0.08f
    Box(
        modifier.size(size).background(Brush.verticalGradient(listOf(lerp(tone, Color.White, 0.08f), lerp(tone, Color.Black, 0.18f)))),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.matchParentSize().padding(inset)
                .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(maxOf(2.dp, Radius.thumbM - inset)))
        )
        Text(
            composer.shortName.take(1),
            Modifier.offset(y = -size * 0.02f),
            style = TextStyle(fontFamily = Literata, fontWeight = FontWeight.Medium, fontSize = (size.value * 0.46f).sp),
            color = Color(0.96f, 0.95f, 0.93f),
        )
    }
}
