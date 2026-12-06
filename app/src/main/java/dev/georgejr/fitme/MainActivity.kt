package dev.georgejr.fitme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.georgejr.fitme.core.AppState
import dev.georgejr.fitme.ui.error.DatabaseErrorScreen
import dev.georgejr.fitme.ui.error.StartupLoadingScreen
import dev.georgejr.fitme.ui.navigation.FitMeNavHost
import dev.georgejr.fitme.ui.theme.FitMeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as FitMeApplication
        setContent {
            FitMeTheme {
                val state by app.state.collectAsStateWithLifecycle()
                when (val current = state) {
                    AppState.Loading -> StartupLoadingScreen()
                    is AppState.Failed -> DatabaseErrorScreen(onRetry = app::retry)
                    is AppState.Ready -> FitMeNavHost(container = current.container)
                }
            }
        }
    }
}
