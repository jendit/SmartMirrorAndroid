package de.jendit.smartmirror

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import de.jendit.smartmirror.data.news.NewsRepository
import de.jendit.smartmirror.data.settings.DataStoreSettingsRepository
import de.jendit.smartmirror.data.settings.ScreenOrientationMode
import de.jendit.smartmirror.data.settings.mirrorDataStore
import de.jendit.smartmirror.data.time.SystemTimeProvider
import de.jendit.smartmirror.data.vgn.TransitousRepository
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.weather.WeatherRepository
import de.jendit.smartmirror.ui.composables.SmartMirror
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.utils.LocalAppLanguage
import de.jendit.smartmirror.utils.LocalAppResources
import de.jendit.smartmirror.utils.rememberLocalizedResources
import de.jendit.smartmirror.viewmodel.DateTimeViewModel
import de.jendit.smartmirror.viewmodel.DateTimeViewModelFactory
import de.jendit.smartmirror.viewmodel.NewsViewModel
import de.jendit.smartmirror.viewmodel.SettingsViewModel
import de.jendit.smartmirror.viewmodel.VgnViewModel
import de.jendit.smartmirror.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val settingsRepository by lazy {
        DataStoreSettingsRepository(applicationContext.mirrorDataStore)
    }

    private val dateTimeViewModel: DateTimeViewModel by viewModels {
        DateTimeViewModelFactory(SystemTimeProvider(), settingsRepository)
    }

    private val newsRepository by lazy { NewsRepository() }
    private val newsViewModel by viewModels<NewsViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NewsViewModel(newsRepository, settingsRepository) as T
            }
        }
    }

    private val weatherRepository by lazy { WeatherRepository() }
    private val weatherViewModel by viewModels<WeatherViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WeatherViewModel(weatherRepository, settingsRepository) as T
            }
        }
    }

    private val vgnRepository by lazy { VgnRepository() }
    private val transitousRepository by lazy { TransitousRepository() }
    private val vgnViewModel by viewModels<VgnViewModel> {
        VgnViewModel.Factory(vgnRepository, settingsRepository, transitousRepository)
    }

    private val settingsViewModel by viewModels<SettingsViewModel> {
        SettingsViewModel.Factory(settingsRepository, weatherRepository, vgnRepository, transitousRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        window.decorView.post { hideSystemBars() }

        setContent {
            val isDialogOpen by settingsViewModel.isDialogOpen.collectAsState()
            val savedSettings by settingsViewModel.savedSettings.collectAsState()
            val appResources = rememberLocalizedResources(savedSettings.appLanguage)

            LaunchedEffect(isDialogOpen) {
                hideSystemBars()
            }

            LaunchedEffect(savedSettings.screenOrientation) {
                val targetOrientation = when (savedSettings.screenOrientation) {
                    ScreenOrientationMode.SYSTEM -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    ScreenOrientationMode.REVERSE_PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                    ScreenOrientationMode.REVERSE_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                }
                if (requestedOrientation != targetOrientation) {
                    requestedOrientation = targetOrientation
                }
            }

            CompositionLocalProvider(
                LocalAppResources provides appResources,
                LocalAppLanguage provides savedSettings.appLanguage
            ) {
                SmartMirrorTheme(themeMode = savedSettings.themeMode) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        SmartMirror(
                            modifier = Modifier.padding(innerPadding),
                            dateTimeViewModel = dateTimeViewModel,
                            newsViewModel = newsViewModel,
                            weatherViewModel = weatherViewModel,
                            vgnViewModel = vgnViewModel,
                            settingsViewModel = settingsViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}
