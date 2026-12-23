package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.NavControl
import dev.georgejr.fitme.ui.theme.Neutral

/** The two destinations of the frame's bottom bar. */
enum class FitMeTab {
    Home,
    Goals,
}

/**
 * The 64 dp `navbar - modo calorias` from the frames (SPEC R39, D83): `Neutral` strip, 56 dp logo,
 * two 48 dp inert mode buttons, a 1×32 divider and two 32 dp context buttons in 48 dp hit areas.
 *
 * The mode buttons are rendered inert (no click action) while exercise mode is out of scope. The
 * context buttons expose their selected state and navigate through [onHome] and [onGoals].
 */
@Composable
fun FitMeBottomBar(
    current: FitMeTab,
    onHome: () -> Unit,
    onGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Neutral)
            .navigationBarsPadding(),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(64.dp)) {
            // Logo placeholder at (8,4), 56×56, no click action.
            Box(
                modifier = Modifier
                    .offset(x = 8.dp, y = 4.dp)
                    .size(56.dp)
                    .background(NavControl),
            )
            ModeButton(
                label = stringResource(R.string.nav_calorias),
                x = 72,
            )
            ModeButton(
                label = stringResource(R.string.nav_exercicios),
                x = 128,
            )
            Box(
                modifier = Modifier
                    .offset(x = 184.dp, y = 16.dp)
                    .width(1.dp)
                    .height(32.dp)
                    .background(Ink),
            )
            ContextButton(
                selected = current == FitMeTab.Home,
                label = stringResource(R.string.nav_home),
                onClick = onHome,
                hitX = 193,
                visualStartAligned = false,
            )
            ContextButton(
                selected = current == FitMeTab.Goals,
                label = stringResource(R.string.nav_goals),
                onClick = onGoals,
                hitX = 241,
                visualStartAligned = true,
            )
        }
    }
}

@Composable
private fun ModeButton(
    label: String,
    x: Int,
) {
    Box(
        modifier = Modifier
            .offset(x = x.dp, y = 8.dp)
            .size(48.dp)
            .background(NavControl)
            .semantics { contentDescription = label },
    )
}

@Composable
private fun ContextButton(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    hitX: Int,
    visualStartAligned: Boolean,
) {
    Box(
        modifier = Modifier
            .offset(x = hitX.dp, y = 8.dp)
            .size(48.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
                role = Role.Tab
            },
        contentAlignment = if (visualStartAligned) Alignment.CenterStart else Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(NavControl),
        )
    }
}
