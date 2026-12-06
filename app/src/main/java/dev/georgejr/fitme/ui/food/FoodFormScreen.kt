package dev.georgejr.fitme.ui.food

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodViolation
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeField
import dev.georgejr.fitme.ui.common.FitMeLabelCell
import dev.georgejr.fitme.ui.common.FitMeLeftRounded
import dev.georgejr.fitme.ui.common.FitMeRightRounded
import dev.georgejr.fitme.ui.common.FitMeSquare
import dev.georgejr.fitme.ui.common.FitMeUnitCell
import dev.georgejr.fitme.ui.nutrients.nutrientLabel
import dev.georgejr.fitme.ui.nutrients.nutrientUnit
import dev.georgejr.fitme.ui.theme.ErrorRed
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink

/**
 * Creates or edits a food (frames `4:383` and `13:20`, R13, R23, R25).
 *
 * The frame omits "Gordura total", but the fixed set of eight nutrients (D9) is required, so the
 * form always shows all eight rows.
 */
@Composable
fun FoodFormScreen(
    state: FoodFormUiState,
    onNameChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onReferenceQuantityChange: (String) -> Unit,
    onUnitChange: (ReferenceUnit) -> Unit,
    onNutrientChange: (Nutrient, String) -> Unit,
    onSave: () -> Unit,
    onArchive: () -> Unit,
    onBack: () -> Unit,
    onConfirmDuplicate: () -> Unit,
    onDismissDuplicate: () -> Unit,
    onConfirmRefresh: () -> Unit,
    onDeclineRefresh: () -> Unit,
    onConfirmArchive: () -> Unit,
    onDismissArchive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDiscardDialog by remember { mutableStateOf(false) }
    val requestBack = {
        if (state.isDirty) showDiscardDialog = true else onBack()
    }

    BackHandler(enabled = state.isDirty) { showDiscardDialog = true }

    when {
        state.loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = Ink)
        }

        state.notFound -> Column(
            modifier = modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.food_not_found),
                style = FitMeType.description14,
                color = Ink,
            )
            Spacer(modifier = Modifier.height(16.dp))
            FitMeButton(text = stringResource(R.string.back), onClick = onBack)
        }

        else -> FoodForm(
            state = state,
            onNameChange = onNameChange,
            onBrandChange = onBrandChange,
            onReferenceQuantityChange = onReferenceQuantityChange,
            onUnitChange = onUnitChange,
            onNutrientChange = onNutrientChange,
            onSave = onSave,
            onArchive = onArchive,
            onBack = requestBack,
            modifier = modifier,
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(text = stringResource(R.string.food_discard_title)) },
            text = { Text(text = stringResource(R.string.food_discard_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) {
                    Text(text = stringResource(R.string.food_discard))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(text = stringResource(R.string.food_keep_editing))
                }
            },
        )
    }

    if (state.duplicateDialog) {
        AlertDialog(
            onDismissRequest = onDismissDuplicate,
            title = { Text(text = stringResource(R.string.food_duplicate_title)) },
            text = { Text(text = stringResource(R.string.food_duplicate_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmDuplicate) {
                    Text(text = stringResource(R.string.food_duplicate_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDuplicate) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
        )
    }

    if (state.refreshDialog) {
        AlertDialog(
            onDismissRequest = onDeclineRefresh,
            title = { Text(text = stringResource(R.string.food_refresh_title)) },
            text = { Text(text = stringResource(R.string.food_refresh_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmRefresh) {
                    Text(text = stringResource(R.string.food_refresh_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDeclineRefresh) {
                    Text(text = stringResource(R.string.food_refresh_decline))
                }
            },
        )
    }

    if (state.archiveDialog) {
        AlertDialog(
            onDismissRequest = onDismissArchive,
            title = { Text(text = stringResource(R.string.food_archive_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.food_archive_message))
                    Text(
                        text = pluralStringResource(
                            R.plurals.food_archive_usage,
                            state.archiveUsage,
                            state.archiveUsage,
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmArchive) {
                    Text(text = stringResource(R.string.food_archive_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissArchive) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun FoodForm(
    state: FoodFormUiState,
    onNameChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onReferenceQuantityChange: (String) -> Unit,
    onUnitChange: (ReferenceUnit) -> Unit,
    onNutrientChange: (Nutrient, String) -> Unit,
    onSave: () -> Unit,
    onArchive: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, end = 32.dp, top = 13.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(32.dp))

        FitMeField(
            value = state.name,
            onValueChange = onNameChange,
            placeholder = stringResource(R.string.food_form_name),
        )
        Spacer(modifier = Modifier.height(8.dp))

        FitMeField(
            value = state.brand,
            onValueChange = onBrandChange,
            placeholder = stringResource(R.string.food_form_brand),
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().height(32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FitMeField(
                value = state.referenceQuantity,
                onValueChange = onReferenceQuantityChange,
                modifier = Modifier.weight(1f),
                placeholder = stringResource(R.string.food_form_reference),
                keyboardType = KeyboardType.Decimal,
                textAlign = TextAlign.Center,
                shape = FitMeLeftRounded,
            )
            UnitSelector(unit = state.unit, onUnitChange = onUnitChange)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Nutrient.entries.forEach { nutrient ->
            Row(
                modifier = Modifier.fillMaxWidth().height(32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FitMeLabelCell(
                    text = nutrientLabel(nutrient),
                    modifier = Modifier.weight(1f),
                    shape = FitMeLeftRounded,
                )
                FitMeField(
                    value = state.nutrientTexts[nutrient].orEmpty(),
                    onValueChange = { onNutrientChange(nutrient, it) },
                    modifier = Modifier.width(64.dp),
                    keyboardType = KeyboardType.Decimal,
                    textAlign = TextAlign.Center,
                    shape = FitMeSquare,
                )
                FitMeUnitCell(
                    text = unitLabel(nutrient),
                    modifier = Modifier.width(63.dp),
                    shape = FitMeRightRounded,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        errorMessages(state).forEach { message ->
            Text(
                text = stringResource(message),
                color = ErrorRed,
                style = FitMeType.label12,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        if (state.saveFailed) {
            Text(
                text = stringResource(R.string.food_form_save_failed),
                color = ErrorRed,
                style = FitMeType.label12,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        FitMeButton(
            text = stringResource(
                if (state.isEditing) R.string.food_form_save else R.string.food_form_create,
            ),
            onClick = onSave,
            compact = true,
            filled = true,
        )

        if (state.isEditing) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onArchive,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.food_form_archive),
                    color = ErrorRed,
                    style = FitMeType.label12,
                )
            }
        }
    }
}

@Composable
private fun UnitSelector(
    unit: ReferenceUnit,
    onUnitChange: (ReferenceUnit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        FitMeUnitCell(
            text = unit.symbol(),
            modifier = Modifier
                .width(83.dp)
                .clickable(role = Role.Button) { expanded = true },
            shape = FitMeRightRounded,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ReferenceUnit.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.symbol()) },
                    onClick = {
                        expanded = false
                        onUnitChange(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun unitLabel(nutrient: Nutrient): String = if (nutrient == Nutrient.KCAL) {
    stringResource(R.string.goals_unit_kcal)
} else {
    nutrientUnit(nutrient)
}

@StringRes
private fun errorMessages(state: FoodFormUiState): List<Int> = buildList {
    if (state.missingKcal) {
        add(R.string.food_form_error_kcal)
    }
    state.violations.forEach { violation ->
        val message = when (violation) {
            FoodViolation.BLANK_NAME -> R.string.food_form_error_name
            FoodViolation.NAME_TOO_LONG -> R.string.food_form_error_name_long
            FoodViolation.BRAND_TOO_LONG -> R.string.food_form_error_brand_long
            FoodViolation.INVALID_REFERENCE_QUANTITY -> R.string.food_form_error_reference
            FoodViolation.INVALID_NUTRIENT -> R.string.food_form_error_nutrient
        }
        if (message !in this) {
            add(message)
        }
    }
}
