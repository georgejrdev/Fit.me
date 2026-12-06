package dev.georgejr.fitme.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FitMeColorScheme =
    lightColorScheme(
        primary = Ink,
        onPrimary = Paper,
        primaryContainer = Panel,
        onPrimaryContainer = Ink,
        secondary = Ink,
        onSecondary = Paper,
        secondaryContainer = Panel,
        onSecondaryContainer = Ink,
        background = Paper,
        onBackground = Ink,
        surface = Paper,
        onSurface = Ink,
        surfaceVariant = Panel,
        onSurfaceVariant = Ink,
        outline = Ink,
        outlineVariant = Ink,
        error = ErrorRed,
        onError = Paper,
    )

/** Radii from the frames: 7 px for cards, buttons and inputs, 14 px for the counters. */
private val FitMeShapes =
    Shapes(
        extraSmall = RoundedCornerShape(7.dp),
        small = RoundedCornerShape(7.dp),
        medium = RoundedCornerShape(7.dp),
        large = RoundedCornerShape(14.dp),
        extraLarge = RoundedCornerShape(14.dp),
    )

@Composable
fun FitMeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitMeColorScheme,
        typography = FitMeTypography,
        shapes = FitMeShapes,
        content = content,
    )
}
