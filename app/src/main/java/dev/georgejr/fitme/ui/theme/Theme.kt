package dev.georgejr.fitme.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FitMeColorScheme =
    lightColorScheme(
        primary = FitMePrimary,
        secondary = FitMeSecondary,
        background = FitMeBackground,
        onBackground = FitMeOnBackground,
        surface = FitMeBackground,
        onSurface = FitMeOnBackground,
    )

@Composable
fun FitMeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitMeColorScheme,
        typography = FitMeTypography,
        content = content,
    )
}
