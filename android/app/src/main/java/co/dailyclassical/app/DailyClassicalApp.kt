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

    override fun onCreate() {
        super.onCreate()
        val api = ApiClient(this)
        content = ContentRepository(api)
        session = co.dailyclassical.app.data.Session(this, api)
        prefs = co.dailyclassical.app.data.Prefs(this)
        co.dailyclassical.app.reminder.DailyReminder.schedule(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .apply { if (BuildConfig.DEBUG) logger(DebugLogger()) }
            .build()
}
