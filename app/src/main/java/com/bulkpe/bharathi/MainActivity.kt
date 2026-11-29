package com.bulkpe.bharathi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bulkpe.bharathi.presentation.navigation.BharathiNavHost
import com.bulkpe.bharathi.presentation.viewmodel.SettingsViewModel
import com.bulkpe.bharathi.services.notifications.NotificationScheduler
import com.bulkpe.bharathi.ui.language.AppLanguage
import com.bulkpe.bharathi.ui.language.LocalAppLanguage
import com.bulkpe.bharathi.ui.theme.BharathiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        NotificationScheduler.createNotificationChannel(this)
        NotificationScheduler.scheduleDailyNotification(this)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()
            val uiLanguage by settingsViewModel.uiLanguage.collectAsState()

            val appLanguage = if (uiLanguage == "english") AppLanguage.ENGLISH else AppLanguage.TAMIL

            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                BharathiTheme(themeMode = themeMode) {
                    BharathiNavHost()
                }
            }
        }
    }
}
