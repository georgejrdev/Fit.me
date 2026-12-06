package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.georgejr.fitme.R

/** The "voltar" link the secondary screens show at the top. */
@Composable
fun BackRow(onBack: () -> Unit) {
    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.back))
    }
}
