package co.dailyclassical.app.ui.settings

import android.Manifest
import android.app.LocaleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.LocaleList
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import co.dailyclassical.app.BuildConfig
import co.dailyclassical.app.R
import co.dailyclassical.app.data.ContentRepository
import co.dailyclassical.app.data.Load
import co.dailyclassical.app.data.Prefs
import co.dailyclassical.app.reminder.DailyReminder
import co.dailyclassical.app.ui.components.ChromeSurface
import co.dailyclassical.app.ui.components.SectionLabel
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Spacing
import co.dailyclassical.app.ui.theme.Typography
import java.util.Locale
import kotlinx.coroutines.launch

/** Grouped settings list on paper with surface rows (iOS Features/Settings). */
@Composable
fun SettingsScreen(
    prefs: Prefs, email: String?, entitlements: co.dailyclassical.app.data.Entitlements,
    onSignIn: () -> Unit, onOpen: (SettingsPage) -> Unit, onOpenPaywall: () -> Unit,
) {
    val p = DC.palette
    val context = LocalContext.current
    val accountPremium by entitlements.accountPremium.collectAsState()
    val testPremium by entitlements.testPremium.collectAsState()
    Column(Modifier.fillMaxSize().background(p.background).verticalScroll(rememberScrollState()).statusBarsPadding()) {
        Text(
            stringResource(R.string.settings_title), style = Typography.display, color = p.ink,
            modifier = Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 24.dp, bottom = 8.dp).semantics { heading() },
        )
        Group(stringResource(R.string.settings_section_account)) {
            if (email != null) Row_(email) { onOpen(SettingsPage.Account) }
            else Row_(stringResource(R.string.settings_sign_in), accent = true, onClick = onSignIn)
        }
        Group(stringResource(R.string.settings_section_reading)) {
            Row_(stringResource(R.string.settings_reminders), value = prefs.reminderMinutes?.let(::hhmm) ?: stringResource(R.string.settings_reminder_off)) { onOpen(SettingsPage.Reminders) }
            Row_(stringResource(R.string.settings_theme), value = themeName(prefs.theme), divider = true) { onOpen(SettingsPage.Theme) }
            // Per-app language is a system feature from Android 13.
            if (Build.VERSION.SDK_INT >= 33) {
                Row_(stringResource(R.string.settings_language), value = languageName(currentAppLanguage(context)), divider = true) { onOpen(SettingsPage.Language) }
            }
            // iOS Settings › Home Screen widget; here the launcher adds it itself, so no how-to card.
            if (co.dailyclassical.app.widget.TodayWidget.canPin(context)) {
                Row_(stringResource(R.string.settings_widget), accent = true, divider = true) { co.dailyclassical.app.widget.TodayWidget.requestPin(context) }
            }
        }
        Group(stringResource(R.string.settings_section_premium)) {
            // iOS premiumRow: the account's comp Premium, else (temporary, no Play Billing yet) test
            // Premium on this device, else Free, which opens the paywall. Restore purchases waits for billing.
            when {
                accountPremium -> Row_(stringResource(R.string.settings_premium_row), value = stringResource(R.string.settings_premium_status_account), chevron = false) {}
                testPremium -> Row_(stringResource(R.string.settings_premium_row), value = stringResource(R.string.settings_premium_status_test), chevron = false) {}
                else -> Row_(stringResource(R.string.settings_premium_row), value = stringResource(R.string.settings_premium_status_free), onClick = onOpenPaywall)
            }
            if (testPremium) {
                Row_(stringResource(R.string.settings_premium_test_off), accent = true, divider = true) { entitlements.setTestPremium(false) }
            }
            // Google Play promo codes are redeemed in the Play Store (decision 13 Dec).
            Row_(stringResource(R.string.settings_redeem_code), accent = true, divider = true) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/redeem".toUri())) }
            }
        }
        if (testPremium) Footer(stringResource(R.string.paywall_test_note))
        Group(stringResource(R.string.settings_section_about)) {
            Row_(stringResource(R.string.settings_about_credits)) { onOpen(SettingsPage.About) }
            Row_(stringResource(R.string.settings_about_sources), divider = true) { onOpen(SettingsPage.Sources) }
        }
        // Never in Play builds, so not localized (iOS Test section).
        if (BuildConfig.DEBUG) {
            Group("Test") {
                Row_("Günün eseri bildirimi (5 sn)", accent = true) { DailyReminder.ensureChannel(context); DailyReminder.testIn(context, 5) }
                Row_("Quiz bildirimi (5 sn)", accent = true) { co.dailyclassical.app.reminder.QuizReminder.testIn(context, 5) }
                // iOS Settings › Test "simulate birthday": the composer of yesterday's piece celebrates today.
                val simulated = co.dailyclassical.app.data.Birthdays.simulated
                Row_(if (simulated == null) "Doğum günü simüle et (dünkü besteci)" else "Doğum günü simülasyonunu kapat ($simulated)", accent = true) {
                    val app = context.applicationContext as co.dailyclassical.app.DailyClassicalApp
                    if (simulated != null) co.dailyclassical.app.data.Birthdays.simulate(null)
                    else {
                        val days = app.content.days.value
                        val id = days.getOrNull(days.size - 2)?.pieceId
                        val composer = (app.content.library.value as? Load.Loaded)?.value?.firstOrNull { it.id == id }?.composer?.id
                        co.dailyclassical.app.data.Birthdays.simulate(composer)
                    }
                }
                Row_("Quiz serisini ve okunan anları sıfırla", accent = true) {
                    val app = context.applicationContext as co.dailyclassical.app.DailyClassicalApp
                    app.quiz.resetAll(); app.seruven.resetRead()
                }
            }
        }
        Box(Modifier.padding(32.dp))
    }
}

enum class SettingsPage { Account, Reminders, Theme, Language, About, Sources }

private fun hhmm(minutes: Int) = "%02d:%02d".format(minutes / 60, minutes % 60)

@Composable
private fun themeName(theme: String) = stringResource(
    when (theme) { "light" -> R.string.settings_theme_light; "dark" -> R.string.settings_theme_dark; else -> R.string.settings_system }
)

@Composable
private fun languageName(tag: String?) = when (tag) {
    "en" -> "English"; "tr" -> "Türkçe"; "de" -> "Deutsch"; else -> stringResource(R.string.settings_system)
}

private fun currentAppLanguage(context: android.content.Context): String? =
    if (Build.VERSION.SDK_INT >= 33) context.getSystemService(LocaleManager::class.java).applicationLocales.get(0)?.language else null

@Composable
internal fun Group(title: String, content: @Composable () -> Unit) {
    val p = DC.palette
    Column(Modifier.padding(horizontal = 16.dp).padding(top = 22.dp)) {
        if (title.isNotEmpty()) SectionLabel(title, Modifier.padding(start = 16.dp, bottom = 6.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(p.surface)) { content() }
    }
}

@Composable
internal fun Row_(
    title: String, value: String? = null, accent: Boolean = false, divider: Boolean = false, color: Color? = null,
    chevron: Boolean = !accent, onClick: () -> Unit,
) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().then(if (divider) Modifier.padding(start = 16.dp).hairlineTop() else Modifier.padding(start = 16.dp))
            .clickable(onClick = onClick).heightIn(min = 52.dp).padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Typography.body17, color = color ?: if (accent) p.accent else p.ink, modifier = Modifier.weight(1f).padding(vertical = 14.dp))
        value?.let { Text(it, style = Typography.body17, color = p.ink2, modifier = Modifier.padding(start = 8.dp)) }
        if (chevron) Icon(painterResource(R.drawable.ic_chevron_forward_small), null, Modifier.padding(start = 10.dp).size(7.dp, 12.dp), tint = p.ink3)
    }
}

/** Pushed page with our own back circle and an Inter title (TOKENS: titled top bar 64 dp). */
@Composable
fun SettingsPageFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val p = DC.palette
    Column(Modifier.fillMaxSize().background(p.background).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            ChromeSurface(Modifier.size(44.dp), onClick = onBack) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_chevron_back), stringResource(R.string.common_back), Modifier.size(22.dp), tint = p.ink)
                }
            }
            Text(title, style = Typography.titleS, color = p.ink, modifier = Modifier.padding(start = 12.dp))
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 32.dp)) { content() }
    }
}

@Composable
internal fun Footer(text: String) {
    Text(text, style = Typography.meta13, color = DC.palette.ink3, modifier = Modifier.padding(horizontal = 32.dp).padding(top = 8.dp))
}

@Composable
private fun Choice(title: String, selected: Boolean, divider: Boolean, onClick: () -> Unit) {
    val p = DC.palette
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp).then(if (divider) Modifier.hairlineTop() else Modifier)
            .clickable(onClick = onClick).heightIn(min = 52.dp).padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
        if (selected) Icon(painterResource(R.drawable.ic_checkmark), null, Modifier.size(20.dp), tint = p.accent)
    }
}

@Composable
fun ThemePage(prefs: Prefs, onBack: () -> Unit) = SettingsPageFrame(stringResource(R.string.settings_theme), onBack) {
    Group("") {
        listOf("system" to R.string.settings_system, "light" to R.string.settings_theme_light, "dark" to R.string.settings_theme_dark)
            .forEachIndexed { i, (v, label) -> Choice(stringResource(label), prefs.theme == v, i > 0) { prefs.chooseTheme(v) } }
    }
}

@Composable
fun LanguagePage(onBack: () -> Unit) = SettingsPageFrame(stringResource(R.string.settings_language), onBack) {
    val context = LocalContext.current
    val current = currentAppLanguage(context)
    Group("") {
        listOf<Pair<String?, String>>(null to stringResource(R.string.settings_system), "en" to "English", "tr" to "Türkçe", "de" to "Deutsch")
            .forEachIndexed { i, (tag, label) ->
                Choice(label, current == tag, i > 0) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        context.getSystemService(LocaleManager::class.java).applicationLocales =
                            if (tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
                    }
                }
            }
    }
    Footer(stringResource(R.string.settings_language_footer))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersPage(prefs: Prefs, onBack: () -> Unit) = SettingsPageFrame(stringResource(R.string.settings_reminders), onBack) {
    val p = DC.palette
    val context = LocalContext.current
    var denied by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    fun enable(minutes: Int) { prefs.chooseReminder(minutes); DailyReminder.ensureChannel(context); DailyReminder.schedule(context) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) enable(prefs.reminderMinutes ?: 9 * 60)
    }
    fun turnOn() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) ask.launch(Manifest.permission.POST_NOTIFICATIONS) else enable(9 * 60)
    }
    Group(stringResource(R.string.settings_reminders_piece)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_reminder), style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
            Switch(
                checked = prefs.reminderMinutes != null,
                onCheckedChange = { on -> if (on) turnOn() else { prefs.chooseReminder(null); DailyReminder.schedule(context) } },
                colors = SwitchDefaults.colors(checkedTrackColor = p.accent, checkedThumbColor = p.onTint, uncheckedTrackColor = p.selected, uncheckedBorderColor = Color.Transparent, uncheckedThumbColor = p.chromeHigh),
            )
        }
        prefs.reminderMinutes?.let { m ->
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp).hairlineTop().clickable { picking = true }.heightIn(min = 52.dp).padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_time), style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
                Text(hhmm(m), style = Typography.body17, color = p.accent)
            }
        }
    }
    Footer(stringResource(if (denied) R.string.settings_reminder_denied else R.string.settings_reminder_footer))
    if (denied) {
        TextButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        }, modifier = Modifier.padding(start = 20.dp)) { Text(stringResource(R.string.settings_open_settings), style = Typography.buttonS, color = p.accent) }
    }
    co.dailyclassical.app.ui.quiz.QuizReminderGroup()
    if (picking) {
        val m = prefs.reminderMinutes ?: 540
        val state = rememberTimePickerState(m / 60, m % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            containerColor = p.chromeHigh,
            confirmButton = { TextButton({ enable(state.hour * 60 + state.minute); picking = false }) { Text(stringResource(R.string.common_ok), color = p.accent) } },
            dismissButton = { TextButton({ picking = false }) { Text(stringResource(R.string.common_cancel), color = p.ink2) } },
            text = {
                TimePicker(state)
            },
        )
    }
}

@Composable
fun AboutPage(onBack: () -> Unit) = SettingsPageFrame(stringResource(R.string.settings_about_credits), onBack) {
    val p = DC.palette
    val context = LocalContext.current
    val lang = Locale.getDefault().language.takeIf { it in setOf("en", "tr", "de") } ?: "en"
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) } }
    Text(stringResource(R.string.about_body), style = Typography.reading, color = p.ink, modifier = Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 8.dp))
    Group(stringResource(R.string.about_credits)) {
        listOf(
            R.string.about_paintings to R.string.about_paintings_detail,
            R.string.about_recordings to R.string.about_recordings_detail,
            R.string.about_typeface to R.string.about_typeface_detail,
        ).forEachIndexed { i, (t, d) ->
            Column(Modifier.fillMaxWidth().padding(start = 16.dp).then(if (i > 0) Modifier.hairlineTop() else Modifier).padding(end = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(t), style = Typography.body17, color = p.ink)
                Text(stringResource(d), style = Typography.meta13, color = p.ink2)
            }
        }
    }
    Group("") {
        Row_(stringResource(R.string.about_website), accent = true) { open("https://www.dailyclassical.co") }
        Row_(stringResource(R.string.about_terms), accent = true, divider = true) { open("https://www.dailyclassical.co/terms?locale=$lang") }
        Row_(stringResource(R.string.about_privacy), accent = true, divider = true) { open("https://www.dailyclassical.co/privacy?locale=$lang") }
        Row_(stringResource(R.string.about_imprint), accent = true, divider = true) { open("https://www.dailyclassical.co/imprint?locale=$lang") }
    }
    Footer(stringResource(R.string.about_version) + " " + BuildConfig.VERSION_NAME)
}

@Composable
fun SourcesPage(content: ContentRepository, onBack: () -> Unit) = SettingsPageFrame(stringResource(R.string.settings_about_sources), onBack) {
    val p = DC.palette
    val library by content.library.collectAsState()
    (library as? Load.Loaded)?.value?.forEach { piece ->
        Column(Modifier.padding(horizontal = Spacing.pageGutter).padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(piece.composer.name, style = Typography.meta13, color = p.ink2)
            Text(piece.title, style = Typography.rowTitleXS, color = p.ink)
            piece.painting?.let {
                Text(stringResource(R.string.sources_painting, "${it.artist}, ${it.title}, ${it.yearLabel}. ${it.collection}."), style = Typography.meta13, color = p.ink2)
            }
        }
    }
    Spacer(Modifier.padding(8.dp))
    Footer(stringResource(R.string.sources_footer))
}

/** Settings › Account (iOS AccountScreen): email, password link, sign out, delete. */
@Composable
fun AccountPage(session: co.dailyclassical.app.data.Session, language: String, onBack: () -> Unit) =
    SettingsPageFrame(stringResource(R.string.account_title), onBack) {
        val p = DC.palette
        val user by session.user.collectAsState()
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        val context = androidx.compose.ui.platform.LocalContext.current
        var passwordDialog by remember { mutableStateOf(false) }
        var passwordSent by remember { mutableStateOf(false) }
        var confirmDelete by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf<Int?>(null) }
        val email = user?.email ?: run { androidx.compose.runtime.LaunchedEffect(Unit) { onBack() }; return@SettingsPageFrame }
        Group("") {
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.account_email), style = Typography.body17, color = p.ink, modifier = Modifier.padding(end = 12.dp))
                Text(email, style = Typography.body17, color = p.ink2, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.MiddleEllipsis,
                    modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
            if (user?.password != false) Row_(stringResource(R.string.account_changePassword), divider = true) { passwordSent = false; passwordDialog = true }
        }
        // Without a password the address comes from the provider (iOS account.email.apple.footer).
        if (user?.password == false) user?.let {
            if (it.google) Footer(stringResource(R.string.account_email_google_footer))
            else if (it.apple) Footer(stringResource(R.string.account_email_apple_footer))
        }
        Group("") { Row_(stringResource(R.string.account_signOut), accent = true) { session.signOut(); scope.launch { co.dailyclassical.app.ui.account.forgetGoogleChoice(context) } } }
        Footer(stringResource(R.string.account_signOut_footer))
        Group("") { Row_(stringResource(R.string.account_delete), color = p.danger) { confirmDelete = true } }
        Footer(stringResource(R.string.account_delete_footer))

        if (passwordDialog) AlertDialog(
            onDismissRequest = { passwordDialog = false }, containerColor = p.chromeHigh,
            title = { Text(stringResource(if (passwordSent) R.string.auth_checkEmail_title else R.string.account_changePassword_title), style = Typography.titleS, color = p.ink) },
            text = {
                Text(if (passwordSent) stringResource(R.string.auth_checkEmail_body, email) else stringResource(R.string.account_changePassword_body, email),
                    style = Typography.body15, color = p.ink2)
            },
            confirmButton = {
                if (passwordSent) TextButton({ passwordDialog = false }) { Text(stringResource(R.string.common_ok), color = p.accent) }
                else TextButton({ scope.launch { runCatching { session.requestPasswordReset(email, language) }.onSuccess { passwordSent = true } } }) {
                    Text(stringResource(R.string.auth_reset_cta), color = p.accent)
                }
            },
            dismissButton = { if (!passwordSent) TextButton({ passwordDialog = false }) { Text(stringResource(R.string.common_cancel), color = p.ink2) } },
        )
        if (confirmDelete) AlertDialog(
            onDismissRequest = { confirmDelete = false }, containerColor = p.chromeHigh,
            title = { Text(stringResource(R.string.account_delete_alert_title), style = Typography.titleS, color = p.ink) },
            text = { Text(stringResource(R.string.account_delete_alert_message), style = Typography.body15, color = p.ink2) },
            confirmButton = {
                TextButton({
                    confirmDelete = false
                    scope.launch {
                        try { session.deleteAccount() } catch (e: co.dailyclassical.app.data.ApiError) {
                            deleteError = if (e is co.dailyclassical.app.data.ApiError.Offline) R.string.account_delete_error_offline else R.string.account_delete_error_generic
                        }
                    }
                }) { Text(stringResource(R.string.account_delete_alert_confirm), color = p.danger) }
            },
            dismissButton = { TextButton({ confirmDelete = false }) { Text(stringResource(R.string.account_delete_alert_cancel), color = p.ink2) } },
        )
        deleteError?.let { msg ->
            AlertDialog(
                onDismissRequest = { deleteError = null }, containerColor = p.chromeHigh,
                title = { Text(stringResource(R.string.account_delete_error_title), style = Typography.titleS, color = p.ink) },
                text = { Text(stringResource(msg), style = Typography.body15, color = p.ink2) },
                confirmButton = { TextButton({ deleteError = null }) { Text(stringResource(R.string.account_delete_error_ok), color = p.accent) } },
            )
        }
    }
