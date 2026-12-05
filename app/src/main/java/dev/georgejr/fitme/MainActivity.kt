package dev.georgejr.fitme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.georgejr.fitme.ui.navigation.FitMeNavHost
import dev.georgejr.fitme.ui.theme.FitMeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as FitMeApplication).container
        setContent {
            FitMeTheme {
                FitMeNavHost(container = container)
            }
        }
    }
}
