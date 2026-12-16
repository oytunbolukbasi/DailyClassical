package co.dailyclassical.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import co.dailyclassical.app.ui.RootScreen
import co.dailyclassical.app.ui.theme.DailyClassicalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DailyClassicalApp
        if (savedInstanceState == null) intent?.data?.let { app.deepLink.value = it }
        // Store screenshots (iOS ScreenshotScene): show a fixed day on Today. Debug builds only.
        if (BuildConfig.DEBUG) intent?.getStringExtra("shotDay")?.let { app.content.dayOverride = it }
        // Also after a language change, which recreates the activity.
        co.dailyclassical.app.widget.TodayWidget.appOpened(this)
        setContent {
            val dark = when (app.prefs.theme) {
                "light" -> false
                "dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            DailyClassicalTheme(dark) { RootScreen(app) }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.data?.let { (application as DailyClassicalApp).deepLink.value = it }
    }
}
