package dev.georgejr.fitme.ui.goals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient

@Composable
fun GoalsScreen(
    state: GoalsUiState,
    onValueChange: (Nutrient, String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDiscardDialog by remember { mutableStateOf(false) }
    val requestBack = {
        if (state.isDirty) showDiscardDialog = true else onBack()
    }

    BackHandler(enabled = state.isDirty) { showDiscardDialog = true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = requestBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
            Text(
                text = stringResource(R.string.goals_title),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
            // Keeps the title centered next to the back button.
            Column(modifier = Modifier.width(48.dp)) {}
        }

        Text(
            text = stringResource(R.string.goals_subtitle),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )

        HorizontalDivider()

        Nutrient.entries.forEach { nutrient ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = goalLabel(nutrient),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = state.values[nutrient].orEmpty(),
                    onValueChange = { onValueChange(nutrient, it) },
                    modifier = Modifier.width(96.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Text(
                    text = goalUnit(nutrient),
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        state.error?.let { error ->
            Text(
                text = stringResource(
                    when (error) {
                        GoalError.INVALID_NUMBER -> R.string.goals_error_invalid
                        GoalError.NEGATIVE -> R.string.goals_error_negative
                    },
                ),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.goals_save))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(text = stringResource(R.string.goals_discard_title)) },
            text = { Text(text = stringResource(R.string.goals_discard_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) {
                    Text(text = stringResource(R.string.goals_discard))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(text = stringResource(R.string.goals_keep_editing))
                }
            },
        )
    }
}

@Composable
private fun goalLabel(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> stringResource(R.string.nutrient_kcal)
    Nutrient.PROTEIN -> stringResource(R.string.goals_label_protein)
    Nutrient.CARBS -> stringResource(R.string.nutrient_carbs)
    Nutrient.FAT_TOTAL -> stringResource(R.string.nutrient_fat_total)
    Nutrient.FAT_SATURATED -> stringResource(R.string.nutrient_fat_saturated)
    Nutrient.FAT_POLY -> stringResource(R.string.nutrient_fat_poly)
    Nutrient.FAT_MONO -> stringResource(R.string.nutrient_fat_mono)
    Nutrient.SODIUM -> stringResource(R.string.nutrient_sodium)
}

@Composable
private fun goalUnit(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> stringResource(R.string.goals_unit_kcal)
    Nutrient.SODIUM -> stringResource(R.string.goals_unit_mg)
    else -> stringResource(R.string.goals_unit_g)
}
