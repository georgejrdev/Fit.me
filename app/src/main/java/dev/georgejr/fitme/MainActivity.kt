package dev.georgejr.fitme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.georgejr.fitme.ui.PlaceholderScreen
import dev.georgejr.fitme.ui.theme.FitMeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitMeTheme {
                PlaceholderScreen()
            }
        }
    }
}
