package co.dailyclassical.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Small app settings in SharedPreferences, observable from Compose. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** "system" | "light" | "dark" */
    var theme by mutableStateOf(sp.getString("theme", "system") ?: "system")
        private set
    fun chooseTheme(value: String) { theme = value; sp.edit().putString("theme", value).apply() }

    /** Minutes after midnight, or null when the daily reminder is off. */
    var reminderMinutes by mutableStateOf(sp.getInt("reminder", -1).takeIf { it >= 0 })
        private set
    fun chooseReminder(minutes: Int?) {
        reminderMinutes = minutes
        sp.edit().putInt("reminder", minutes ?: -1).apply()
    }

    companion object {
        fun reminder(context: Context): Int? =
            context.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt("reminder", -1).takeIf { it >= 0 }
    }
}
