package dev.georgejr.fitme.ui.goals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeField
import dev.georgejr.fitme.ui.common.FitMeLabelCell
import dev.georgejr.fitme.ui.common.FitMeLeftRounded
import dev.georgejr.fitme.ui.common.FitMeRightRounded
import dev.georgejr.fitme.ui.common.FitMeScreenHeader
import dev.georgejr.fitme.ui.common.FitMeSquare
import dev.georgejr.fitme.ui.common.FitMeUnitCell
import dev.georgejr.fitme.ui.theme.ErrorRed
import dev.georgejr.fitme.ui.theme.FitMeType

/**
 * The goals frame (`16:28`): title, subtitle, short divider and the eight 32 dp rows.
 *
 * The frame has no save button and no "voltar"; the system back still leaves the form, with the
 * discard guard. The save button is the app's addition, drawn with the frame's grey/black style.
 */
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
            .padding(start = 32.dp, end = 32.dp, top = 25.dp, bottom = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        FitMeScreenHeader(
            title = stringResource(R.string.goals_title),
            subtitle = stringResource(R.string.goals_subtitle),
        )
        Spacer(modifier = Modifier.height(48.dp))

        Nutrient.entries.forEach { nutrient ->
            Row(
                modifier = Modifier.fillMaxWidth().height(32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FitMeLabelCell(
                    text = goalLabel(nutrient),
                    modifier = Modifier.weight(1f),
                    shape = FitMeLeftRounded,
                )
                FitMeField(
                    value = state.values[nutrient].orEmpty(),
                    onValueChange = { onValueChange(nutrient, it) },
                    modifier = Modifier.width(64.dp),
                    keyboardType = KeyboardType.Decimal,
                    textAlign = TextAlign.Center,
                    shape = FitMeSquare,
                )
                FitMeUnitCell(
                    text = goalUnit(nutrient),
                    modifier = Modifier.width(63.dp),
                    shape = FitMeRightRounded,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        state.error?.let { error ->
            Text(
                text = stringResource(
                    when (error) {
                        GoalError.INVALID_NUMBER -> R.string.goals_error_invalid
                        GoalError.NEGATIVE -> R.string.goals_error_negative
                    },
                ),
                color = ErrorRed,
                style = FitMeType.label12,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        FitMeButton(
            text = stringResource(R.string.goals_save),
            onClick = onSave,
            compact = true,
            filled = true,
        )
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
