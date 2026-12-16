package co.dailyclassical.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.ZoneId

/**
 * "Günün eseri" on the home screen (board S5-Widget; iOS DailyClassicalWidget). One resizable widget:
 * small, medium or large by the size the reader gives it ([WidgetViews]). It draws what it has at
 * once, then refreshes its feed; a new day comes with an alarm just after midnight.
 */
class TodayWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_NEW_DAY, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_LOCALE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED -> update(context, goAsync())
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = update(context, goAsync())

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        draw(context, intArrayOf(id))
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(newDayPending(context))
    }

    companion object {
        private const val ACTION_NEW_DAY = "co.dailyclassical.app.WIDGET_NEW_DAY"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val lock = Mutex()

        private fun component(context: Context) = ComponentName(context, TodayWidget::class.java)

        private fun ids(context: Context): IntArray =
            AppWidgetManager.getInstance(context)?.getAppWidgetIds(component(context)) ?: IntArray(0)

        /** Redraws the widgets on the home screen and fetches the coming days. Does nothing without a widget. */
        fun update(context: Context, pending: android.content.BroadcastReceiver.PendingResult? = null) {
            val app = context.applicationContext
            val job = scope.launch {
                if (ids(app).isEmpty()) return@launch
                scheduleNewDay(app)
                draw(app, ids(app))
                val language = WidgetViews.language(app)
                if (lock.withLock { WidgetFeed.refresh(app, language, LocalDate.now()) }) draw(app, ids(app))
                // Offline with nothing to show: try again soon, not at the next six-hourly update.
                else if (WidgetFeed.cached(app, language)?.day(LocalDate.now()) == null) {
                    schedule(app, System.currentTimeMillis() + 15 * 60_000L)
                }
            }
            // A receiver may run for about 10 s; a slower download goes on as long as the process lives.
            if (pending != null) scope.launch {
                withTimeoutOrNull(9_000) { job.join() }
                pending.finish()
            }
        }

        /** The app was opened: the widget follows, and from Android 15 the widget picker shows today's piece. */
        fun appOpened(context: Context) {
            update(context)
            if (Build.VERSION.SDK_INT >= 35) publishPreview(context.applicationContext)
        }

        private fun draw(context: Context, ids: IntArray) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            ids.forEach { id -> manager.updateAppWidget(id, WidgetViews.build(context, manager.getAppWidgetOptions(id))) }
        }

        /** The picker's live preview, once per day and language (the system limits how often it may change). */
        @androidx.annotation.RequiresApi(35)
        private fun publishPreview(context: Context) {
            scope.launch {
                val language = WidgetViews.language(context)
                val today = LocalDate.now()
                val key = "$today-$language"
                val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
                if (prefs.getString("preview", null) == key) return@launch
                lock.withLock {
                    if (WidgetFeed.cached(context, language)?.day(today) == null) WidgetFeed.refresh(context, language, today)
                }
                if (WidgetFeed.cached(context, language)?.day(today) == null) return@launch
                val done = runCatching {
                    AppWidgetManager.getInstance(context).setWidgetPreview(
                        component(context), AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN, WidgetViews.medium(context),
                    )
                }.getOrDefault(false)
                if (done) prefs.edit().putString("preview", key).apply()
            }
        }

        fun canPin(context: Context): Boolean =
            AppWidgetManager.getInstance(context)?.isRequestPinAppWidgetSupported == true

        /** Settings › Home screen widget: the launcher's own "add widget" dialog, with today's piece in it. */
        fun requestPin(context: Context) {
            val app = context.applicationContext
            scope.launch {
                val language = WidgetViews.language(app)
                if (WidgetFeed.cached(app, language)?.day(LocalDate.now()) == null) {
                    lock.withLock { WidgetFeed.refresh(app, language, LocalDate.now()) }
                }
                val extras = Bundle().apply { putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, WidgetViews.medium(app)) }
                runCatching { AppWidgetManager.getInstance(app).requestPinAppWidget(component(app), extras, null) }
            }
        }

        /** Just after midnight, without waking a sleeping phone: the widget is right when the screen comes on. */
        private fun scheduleNewDay(context: Context) {
            val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            schedule(context, midnight + 1_000)
        }

        private fun schedule(context: Context, at: Long) = context.getSystemService(AlarmManager::class.java)
            .setWindow(AlarmManager.RTC, at, 10 * 60_000L, newDayPending(context))

        private fun newDayPending(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 3, Intent(context, TodayWidget::class.java).setAction(ACTION_NEW_DAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
