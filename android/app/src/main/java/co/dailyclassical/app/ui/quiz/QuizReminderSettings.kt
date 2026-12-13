package co.dailyclassical.app.ui.quiz

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import co.dailyclassical.app.R
import co.dailyclassical.app.reminder.QuizReminder
import co.dailyclassical.app.ui.components.hairlineTop
import co.dailyclassical.app.ui.settings.Footer
import co.dailyclassical.app.ui.settings.Group
import co.dailyclassical.app.ui.theme.DC
import co.dailyclassical.app.ui.theme.Typography

/**
 * Settings › Reminders, the "Daily Quiz" group (iOS ReminderSettingsScreen, board N3): its own
 * switch and, when on, a time row (default 12:30) that opens the time picker. Drop it into
 * `RemindersPage` right after the piece reminder's group and footer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizReminderGroup() {
    val p = DC.palette
    val context = LocalContext.current
    QuizReminder.minutes(context)
    val minutes by QuizReminder.minutesState
    var denied by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) QuizReminder.set(context, QuizReminder.DEFAULT_MINUTES)
    }
    fun turnOn() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) ask.launch(Manifest.permission.POST_NOTIFICATIONS) else QuizReminder.set(context, QuizReminder.DEFAULT_MINUTES)
    }
    Group(stringResource(R.string.quiz_settings_reminders_section)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.quiz_settings_reminder), style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
            Switch(
                checked = minutes != null,
                onCheckedChange = { on -> if (on) turnOn() else QuizReminder.set(context, null) },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = p.accent, checkedThumbColor = p.onTint, uncheckedTrackColor = p.selected,
                    uncheckedBorderColor = Color.Transparent, uncheckedThumbColor = p.chromeHigh,
                ),
            )
        }
        minutes?.let { m ->
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp).hairlineTop().clickable { picking = true }.heightIn(min = 52.dp).padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_time), style = Typography.body17, color = p.ink, modifier = Modifier.weight(1f))
                Text("%02d:%02d".format(m / 60, m % 60), style = Typography.body17, color = p.accent)
            }
        }
    }
    if (denied) {
        Footer(stringResource(R.string.settings_reminder_denied))
        TextButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        }, modifier = Modifier.padding(start = 20.dp)) { Text(stringResource(R.string.settings_open_settings), style = Typography.buttonS, color = p.accent) }
    }
    if (picking) {
        val m = minutes ?: QuizReminder.DEFAULT_MINUTES
        val state = rememberTimePickerState(m / 60, m % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            containerColor = p.chromeHigh,
            confirmButton = {
                TextButton({ QuizReminder.set(context, state.hour * 60 + state.minute); picking = false }) {
                    Text(stringResource(R.string.common_ok), color = p.accent)
                }
            },
            dismissButton = { TextButton({ picking = false }) { Text(stringResource(R.string.common_cancel), color = p.ink2) } },
            text = { TimePicker(state) },
        )
    }
}
