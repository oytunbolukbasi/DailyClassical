package co.dailyclassical.app.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import co.dailyclassical.app.MainActivity
import co.dailyclassical.app.R
import co.dailyclassical.app.data.Prefs
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * The daily "today's piece" notification (iOS DailyReminder): one inexact alarm a day at the
 * chosen time, re-armed after each delivery, reboot, time-zone or language change.
 */
object DailyReminder {
    private const val CHANNEL = "daily"
    private const val ACTION_FIRE = "co.dailyclassical.app.REMINDER"

    fun schedule(context: Context) {
        val minutes = Prefs.reminder(context)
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
            .set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + seconds * 1000L, firePending(context))
    }

    private fun firePending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 1, Intent(context, ReminderReceiver::class.java).setAction(ACTION_FIRE),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    fun show(context: Context) {
        ensureChannel(context)
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(R.string.reminder_body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(1, n) }
            .onFailure { android.util.Log.w("DailyReminder", "notify failed", it) }
    }

    internal fun isFire(intent: Intent) = intent.action == ACTION_FIRE
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.i("DailyReminder", "received ${intent.action}")
        if (DailyReminder.isFire(intent)) DailyReminder.show(context)
        DailyReminder.schedule(context)
    }
}
