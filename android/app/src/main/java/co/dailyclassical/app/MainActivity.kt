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
        setContent {
            val dark = when (app.prefs.theme) {
                "light" -> false
                "dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            DailyClassicalTheme(dark) { RootScreen(app.content, app.prefs, app.session) }
        }
    }
}
