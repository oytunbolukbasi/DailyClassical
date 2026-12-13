package co.dailyclassical.app.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import co.dailyclassical.app.DailyClassicalApp
import co.dailyclassical.app.MainActivity
import co.dailyclassical.app.R
import co.dailyclassical.app.data.QuizStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

/**
 * The Daily Quiz notification (iOS QuizReminder, boards N1–N3): separate from the daily piece
 * reminder, with its own switch and time in Settings › Reminders (default 12:30) and its own
 * channel. One inexact alarm a day, re-armed after each delivery, reboot, time-zone or language
 * change. At delivery it checks the day: no notification once today's quiz is done; the body names
 * the composer of the day's piece, on that composer's birthday the title says so, and a streak that
 * is still going is mentioned. Copy addresses the reader as "sen" / "du". Tapping it opens
 * `dailyclassical://quiz` in [MainActivity].
 */
object QuizReminder {
    const val DEFAULT_MINUTES = 12 * 60 + 30
    const val DEEP_LINK = "dailyclassical://quiz"
    private const val CHANNEL = "quiz"
    private const val ACTION_FIRE = "co.dailyclassical.app.QUIZ_REMINDER"
    private const val KEY = "reminder"
    private const val NOTIFICATION_ID = 2

    /** Minutes after midnight, or null when the quiz reminder is off; observable from Compose. */
    val minutesState = mutableStateOf<Int?>(null)
    private var loaded = false

    fun minutes(context: Context): Int? {
        val m = prefs(context).getInt(KEY, -1).takeIf { it >= 0 }
        if (!loaded) { minutesState.value = m; loaded = true }
        return m
    }

    /** Saves the time (null turns it off) and re-arms the alarm. Ask for POST_NOTIFICATIONS first. */
    fun set(context: Context, minutes: Int?) {
        prefs(context).edit().putInt(KEY, minutes ?: -1).apply()
        minutesState.value = minutes
        loaded = true
        if (minutes != null) ensureChannel(context)
        schedule(context)
    }

    fun schedule(context: Context) {
        val minutes = minutes(context)
        val alarms = context.getSystemService(AlarmManager::class.java)
        val pending = firePending(context)
        alarms.cancel(pending)
        if (minutes == null) return
        val now = LocalDateTime.now()
        var at = LocalDateTime.of(LocalDate.now(), LocalTime.of(minutes / 60, minutes % 60))
        if (!at.isAfter(now)) at = at.plusDays(1)
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        // A 10-minute window: no exact-alarm permission needed, still on time in Doze.
        alarms.setWindow(AlarmManager.RTC_WAKEUP, millis, 10 * 60_000L, pending)
    }

    /** Test builds: the real alarm path, a few seconds from now; delivery re-arms the daily one. */
    fun testIn(context: Context, seconds: Int) {
        context.getSystemService(AlarmManager::class.java)
            .set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + seconds * 1000L, firePending(context, test = true))
    }

    fun ensureChannel(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.quiz_settings_reminders_section), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(QuizStore.PREFS, Context.MODE_PRIVATE)

    private fun firePending(context: Context, test: Boolean = false): PendingIntent = PendingIntent.getBroadcast(
        context, if (test) 3 else 2,
        Intent(context, QuizReminderReceiver::class.java).setAction(ACTION_FIRE).putExtra(EXTRA_TEST, test),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private const val EXTRA_TEST = "test"

    internal fun isFire(intent: Intent) = intent.action == ACTION_FIRE
    internal fun isTest(intent: Intent) = intent.getBooleanExtra(EXTRA_TEST, false)

    /** Today's notification, unless today's quiz is already done (a test always shows). */
    internal suspend fun show(context: Context, test: Boolean) {
        val day = LocalDate.now().toString()
        if (!test && QuizStore.isDone(context, day)) return
        ensureChannel(context)
        val (title, body) = copy(context, day)
        val open = PendingIntent.getActivity(
            context, 2,
            Intent(Intent.ACTION_VIEW, Uri.parse(DEEP_LINK), context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF6B4A2B.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, n) }
            .onFailure { android.util.Log.w("QuizReminder", "notify failed", it) }
    }

    private class Who(val shortName: String, val possessive: String, val hasBirthday: Boolean)

    /** N1/N2 copy: birthday, composer of the day's piece, streak (iOS QuizReminder.notification). */
    private suspend fun copy(context: Context, day: String): Pair<String, String> {
        val res = context.resources
        val language = Locale.getDefault().language.takeIf { it in setOf("en", "tr", "de") } ?: "en"
        val streak = QuizStore.storedStreak(context, day)
        val who = withTimeoutOrNull(8_000) { runCatching { composerOfTheDay(context, day, language) }.getOrNull() }
        if (who?.hasBirthday == true) {
            return context.getString(R.string.quiz_notification_birthday_title, who.possessive) to
                context.getString(R.string.quiz_notification_birthday_body)
        }
        val title = context.getString(R.string.quiz_notification_title)
        val body = when {
            who != null && streak > 1 -> res.getQuantityString(R.plurals.quiz_notification_body_streak, streak, who.shortName, streak)
            who != null -> context.getString(R.string.quiz_notification_body, who.shortName)
            streak > 1 -> res.getQuantityString(R.plurals.quiz_notification_body_generic_streak, streak, streak)
            else -> context.getString(R.string.quiz_notification_body_generic)
        }
        return title to body
    }

    /** The day's piece composer (cached Today response or the API) and whether it is their birthday. */
    private suspend fun composerOfTheDay(context: Context, day: String, language: String): Who? {
        val api = (context.applicationContext as DailyClassicalApp).content.api
        val ref = api.today(day, language).piece.composer
        val list = api.json.parseToJsonElement(api.getText("v1/composers", emptyMap(), language, "composers"))
        val composer = ((list as? JsonObject)?.get("composers") as? JsonArray)
            ?.mapNotNull { it as? JsonObject }
            ?.firstOrNull { (it["id"] as? JsonPrimitive)?.content == ref.id }
        val birthday = (composer?.get("birthday") as? JsonPrimitive)?.takeIf { it.isString }?.content
        val genitive = (composer?.get("shortGenitive") as? JsonPrimitive)?.takeIf { it.isString }?.content
        val possessive = if (language == "en") "${ref.shortName}’s" else genitive ?: ref.shortName
        return Who(ref.shortName, possessive, birthday != null && monthDay(birthday, LocalDate.parse(day)) == day.substring(5))
    }

    /** 29 February is celebrated on 28 February outside leap years (iOS Birthdays.monthDay). */
    private fun monthDay(birthday: String, date: LocalDate): String =
        if (birthday == "02-29" && !date.isLeapYear) "02-28" else birthday

}

class QuizReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                if (QuizReminder.isFire(intent)) QuizReminder.show(context, QuizReminder.isTest(intent))
                QuizReminder.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}
