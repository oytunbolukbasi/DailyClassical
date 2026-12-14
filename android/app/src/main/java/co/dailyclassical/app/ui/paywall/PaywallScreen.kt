package co.dailyclassical.app.ui.paywall

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import co.dailyclassical.app.R
import co.dailyclassical.app.ui.SystemBarIcons
import co.dailyclassical.app.ui.account.SolidButton
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.RichTextView
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Radius
import co.dailyclassical.app.ui.theme.Typography

private enum class Plan { Lifetime, Monthly }

/**
 * "More of this." (iOS Features/Paywall/PaywallScreen.swift, SPEC §4.10): a solid full-screen page
 * with Friedrich's Wanderer, four benefits, the lifetime (Best value) and monthly (preselected)
 * plans, the button, Terms and Privacy.
 *
 * TEMPORARY: there is no Play Billing yet. No prices are shown (a dash, as iOS shows before the
 * store answers), the button calls [onUnlock] (test Premium on this device, see
 * [co.dailyclassical.app.data.Entitlements]) and says so under it. Restore and offer codes are left
 * out. When billing lands, [onUnlock] becomes the purchase of the selected plan.
 */
@Composable
fun PaywallScreen(language: String, onUnlock: () -> Unit, onClose: () -> Unit) {
    val p = DC.palette
    val context = LocalContext.current
    var plan by rememberSaveable { mutableStateOf(Plan.Monthly) }
    BackHandler(onBack = onClose)
    SystemBarIcons(darkIcons = true)
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) } }

    // Swallows touches, so nothing under the page reacts.
    BoxWithConstraints(
        Modifier.fillMaxSize().background(p.background)
            .clickable(interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
    ) {
        // The page runs under the status bar: its 280 dp on an 844 dp frame, a third of shorter screens.
        val screen = maxHeight
        val painting = minOf(280.dp, screen * 0.34f)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // At least a screen tall, so the button block sits at the bottom (the weighted spacer).
            Column(Modifier.fillMaxWidth().heightIn(min = screen)) {
                // Cropped at 50 % / 30 %, as on iOS.
                Image(
                    painterResource(R.drawable.paywall_wanderer), stringResource(R.string.paywall_painting_a11y),
                    Modifier.fillMaxWidth().height(painting),
                    contentScale = ContentScale.Crop, alignment = BiasAlignment(0f, -0.4f),
                )
                RichTextView(
                    stringResource(R.string.paywall_painting_caption),
                    Modifier.padding(top = 10.dp).padding(horizontal = 24.dp),
                    style = Typography.caption, color = p.ink3,
                )
                Column(Modifier.padding(top = 22.dp).padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.paywall_title), style = Typography.titleL, color = p.ink, modifier = Modifier.semantics { heading() })
                    Text(stringResource(R.string.paywall_subtitle), style = Typography.body15, color = p.ink2)
                }
                Column(Modifier.padding(top = 18.dp).padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BenefitLine(stringResource(R.string.paywall_benefit_library))
                    BenefitLine(stringResource(R.string.paywall_benefit_search))
                    BenefitLine(stringResource(R.string.paywall_benefit_catch_up))
                    BenefitLine(stringResource(R.string.paywall_benefit_wallpaper))
                }
                Row(
                    Modifier.padding(top = 32.dp).padding(horizontal = 24.dp).height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlanCard(
                        stringResource(R.string.paywall_plan_lifetime_name), stringResource(R.string.paywall_plan_lifetime_detail),
                        selected = plan == Plan.Lifetime, badge = true, Modifier.weight(1f),
                    ) { plan = Plan.Lifetime }
                    PlanCard(
                        stringResource(R.string.paywall_plan_monthly_name), stringResource(R.string.paywall_plan_monthly_detail),
                        selected = plan == Plan.Monthly, badge = false, Modifier.weight(1f),
                    ) { plan = Plan.Monthly }
                }
                Spacer(Modifier.weight(1f).heightIn(min = 28.dp))
                Column(
                    Modifier.padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SolidButton(stringResource(R.string.paywall_cta_test), onClick = onUnlock)
                    Text(
                        stringResource(R.string.paywall_test_note), style = Typography.caption, color = p.ink3,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        LegalLink(stringResource(R.string.paywall_terms)) { open("https://www.dailyclassical.co/terms?locale=$language") }
                        LegalLink(stringResource(R.string.paywall_privacy)) { open("https://www.dailyclassical.co/privacy?locale=$language") }
                    }
                }
            }
        }
        // iOS: the only glass on the page, top trailing, lined up with the nav-row buttons.
        ChromeSurface(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 16.dp).size(44.dp), onClick = onClose) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_close), stringResource(R.string.common_close), Modifier.size(18.dp), tint = p.ink)
            }
        }
    }
}

/** Accent checkmark + 15 sp ink (SPEC §3.14). */
@Composable
private fun BenefitLine(text: String) {
    val p = DC.palette
    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.Top) {
        Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.padding(top = 2.dp).size(18.dp), tint = p.accent)
        Text(text, style = Typography.body15, color = p.ink, modifier = Modifier.padding(start = 10.dp))
    }
}

/** Solid plan card (SPEC §3.13): 2 dp accent ring when selected, optional "Best value" badge overhanging the top. */
@Composable
private fun PlanCard(name: String, detail: String, selected: Boolean, badge: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = DC.palette
    val shape = RoundedCornerShape(Radius.card)
    Box(modifier.fillMaxHeight()) {
        Column(
            Modifier.fillMaxSize().clip(shape).background(p.surface)
                .border(BorderStroke(if (selected) 2.dp else 0.5.dp, if (selected) p.accent else p.rule), shape)
                .clickable(role = Role.RadioButton, onClick = onClick)
                .semantics(mergeDescendants = true) { this.selected = selected }
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(name, style = Typography.planName, color = p.ink, modifier = Modifier.padding(top = 4.dp))
            // No store yet: no price to show (iOS shows the same dash until the products load).
            Text("—", style = Typography.price, color = p.ink, maxLines = 1)
            Text(detail, style = Typography.caption, color = p.ink2)
        }
        if (badge) {
            Text(
                stringResource(R.string.paywall_plan_badge_best_value).uppercase(java.util.Locale.getDefault()),
                Modifier.offset(x = 12.dp, y = (-10).dp).background(p.accent, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
                style = Typography.caption.copy(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
                color = p.onTint,
            )
        }
    }
}

@Composable
private fun LegalLink(text: String, onClick: () -> Unit) {
    Text(
        text, style = Typography.caption, color = DC.palette.ink3,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp),
    )
}
