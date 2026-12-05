package dev.georgejr.fitme.ui.food

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodViolation
import dev.georgejr.fitme.ui.common.BackRow
import dev.georgejr.fitme.ui.nutrients.nutrientLabel
import dev.georgejr.fitme.ui.nutrients.nutrientUnit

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
            CircularProgressIndicator()
        }

        state.notFound -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.food_not_found),
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = stringResource(R.string.back))
            }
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
    val hasInvalidName = FoodViolation.BLANK_NAME in state.violations ||
        FoodViolation.NAME_TOO_LONG in state.violations
    val hasInvalidBrand = FoodViolation.BRAND_TOO_LONG in state.violations
    val hasInvalidReference = FoodViolation.INVALID_REFERENCE_QUANTITY in state.violations
    val hasInvalidNutrient = FoodViolation.INVALID_NUTRIENT in state.violations

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BackRow(onBack = onBack)
        HorizontalDivider()

        OutlinedTextField(
            value = state.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = hasInvalidName,
            placeholder = { Text(text = stringResource(R.string.food_form_name)) },
        )

        OutlinedTextField(
            value = state.brand,
            onValueChange = onBrandChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = hasInvalidBrand,
            placeholder = { Text(text = stringResource(R.string.food_form_brand)) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.referenceQuantity,
                onValueChange = onReferenceQuantityChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = hasInvalidReference,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                placeholder = { Text(text = stringResource(R.string.food_form_reference)) },
            )
            UnitSelector(unit = state.unit, onUnitChange = onUnitChange)
        }

        HorizontalDivider()

        Nutrient.entries.forEach { nutrient ->
            NutrientField(
                nutrient = nutrient,
                text = state.nutrientTexts[nutrient].orEmpty(),
                isError = hasInvalidNutrient || (nutrient == Nutrient.KCAL && state.missingKcal),
                onValueChange = { onNutrientChange(nutrient, it) },
            )
        }

        errorMessages(state).forEach { message ->
            Text(
                text = stringResource(message),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (state.saveFailed) {
            Text(
                text = stringResource(R.string.food_form_save_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
            Text(
                text = stringResource(
                    if (state.isEditing) R.string.food_form_save else R.string.food_form_create,
                ),
            )
        }

        if (state.isEditing) {
            TextButton(
                onClick = onArchive,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.food_form_archive),
                    color = MaterialTheme.colorScheme.error,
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
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.width(96.dp),
        ) {
            Text(text = unit.symbol())
        }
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
private fun NutrientField(
    nutrient: Nutrient,
    text: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = nutrientLabel(nutrient),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            value = text,
            onValueChange = onValueChange,
            modifier = Modifier.width(104.dp),
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        Text(
            text = if (nutrient == Nutrient.KCAL) {
                stringResource(R.string.goals_unit_kcal)
            } else {
                nutrientUnit(nutrient)
            },
            modifier = Modifier.width(44.dp),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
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
