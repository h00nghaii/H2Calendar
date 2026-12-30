package net.h00nghaii.h2calendar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.content.ContextCompat
import net.h00nghaii.h2calendar.ui.AppState
import net.h00nghaii.h2calendar.ui.AppTab
import net.h00nghaii.h2calendar.ui.H2CalendarApp
import net.h00nghaii.h2calendar.ui.theme.H2CalendarTheme
import net.h00nghaii.h2calendar.ui.theme.ThemeMode
import net.h00nghaii.h2calendar.widget.LunarWidgetUpdater

class MainActivity : ComponentActivity() {
    private lateinit var appState: AppState

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        appState.rescheduleNotifications()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appState = AppState(applicationContext)
        handleDeepLink(intent)
        LunarWidgetUpdater.refreshAll(applicationContext)

        setContent {
            val darkTheme = when (appState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            H2CalendarTheme(darkTheme = darkTheme) {
                H2CalendarApp(
                    appState = appState,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                this,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }

    override fun onResume() {
        super.onResume()
        appState.refreshOnResume()
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != "h2calendar" && data.scheme != "hupvoiamlich") return
        when (data.host) {
            "memorials" -> appState.selectedTab = AppTab.MEMORIALS
            "year" -> appState.selectedTab = AppTab.YEAR
            "converter" -> appState.selectedTab = AppTab.CONVERTER
            else -> {
                appState.goToToday()
                appState.selectedTab = AppTab.MONTH
            }
        }
    }
}
