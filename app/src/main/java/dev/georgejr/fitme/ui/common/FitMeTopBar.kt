package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.ui.theme.TopBar

/**
 * The 390×32 top bar drawn on every screen (SPEC R31, AC-32).
 *
 * The background also fills the status bar inset so the green bar reaches the top edge on
 * Android 15+, while the 32 dp content stays below the status bar with the light status icons.
 */
@Composable
fun FitMeTopBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(TopBar)
            .statusBarsPadding()
            .height(32.dp),
    )
}
