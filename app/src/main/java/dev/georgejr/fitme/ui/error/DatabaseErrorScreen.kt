package dev.georgejr.fitme.ui.error

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeTopBar
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Paper

/** A blank paper frame while the database opens; the open is synchronous and normally instant. */
@Composable
fun StartupLoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(Paper))
}

/**
 * SPEC D67 / AC-24: a failed database open (a migration, a corrupted file) fails closed.
 *
 * There is no Figma frame for this state; it reuses the serif type and the frame's black-on-paper
 * palette so it does not introduce a second visual language.
 */
@Composable
fun DatabaseErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().background(Paper),
    ) {
        FitMeTopBar()
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.database_error_title),
                style = FitMeType.title16,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.database_error_message),
                style = FitMeType.description14,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            FitMeButton(
                text = stringResource(R.string.database_error_retry),
                onClick = onRetry,
            )
        }
    }
}
