package co.dailyclassical.app

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.util.DebugLogger
import co.dailyclassical.app.data.ApiClient
import co.dailyclassical.app.data.ContentRepository

class DailyClassicalApp : Application(), SingletonImageLoader.Factory {
    lateinit var content: ContentRepository
        private set
    lateinit var prefs: co.dailyclassical.app.data.Prefs
        private set
    lateinit var session: co.dailyclassical.app.data.Session
        private set
    lateinit var quiz: co.dailyclassical.app.data.QuizStore
        private set
    lateinit var seruven: co.dailyclassical.app.data.SeruvenStore
        private set

    /**
     * Premium on Android. There is no Play Billing yet, so every test build (preview, Firebase,
     * Play internal/closed testing) opens everything, as the founder decided on 13 Dec.
     * Must be backed by RevenueCat before a production release.
     */
    val premium: Boolean = true

    /** A dailyclassical:// link waiting for RootScreen (from a notification or another app). */
    val deepLink = kotlinx.coroutines.flow.MutableStateFlow<android.net.Uri?>(null)

    override fun onCreate() {
        super.onCreate()
        val api = ApiClient(this)
        content = ContentRepository(api)
        session = co.dailyclassical.app.data.Session(this, api)
        prefs = co.dailyclassical.app.data.Prefs(this)
        quiz = co.dailyclassical.app.data.QuizStore(this, api)
        seruven = co.dailyclassical.app.data.SeruvenStore(this, api)
        co.dailyclassical.app.reminder.DailyReminder.schedule(this)
        co.dailyclassical.app.reminder.QuizReminder.schedule(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .apply { if (BuildConfig.DEBUG) logger(DebugLogger()) }
            .build()
}
