package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.ui.theme.NavCurrent
import dev.georgejr.fitme.ui.theme.NavIdle
import dev.georgejr.fitme.ui.theme.TopBar

/** The two destinations of the frame's bottom bar. */
enum class FitMeTab {
    Home,
    Goals,
}

/**
 * The 64 dp bottom bar from the frames: grey `#D9D9D9` with two 32 dp squares (the current one
 * `#404040`, the other `#787878`).
 *
 * The squares are placeholders in the Figma file, so the labels live in the accessibility tree
 * instead of on screen. Each square keeps a 48 dp touch target.
 */
@Composable
fun FitMeBottomBar(
    current: FitMeTab,
    onHome: () -> Unit,
    onGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(64.dp)
            .background(TopBar)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabSquare(
            selected = current == FitMeTab.Home,
            label = stringResource(R.string.nav_home),
            onClick = onHome,
        )
        TabSquare(
            selected = current == FitMeTab.Goals,
            label = stringResource(R.string.nav_goals),
            onClick = onGoals,
        )
    }
}

@Composable
private fun TabSquare(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
                role = Role.Tab
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(if (selected) NavCurrent else NavIdle),
        )
    }
}
