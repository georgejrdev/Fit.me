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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodViolation
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeDialog
import dev.georgejr.fitme.ui.common.FitMeDialogAction
import dev.georgejr.fitme.ui.common.FitMeField
import dev.georgejr.fitme.ui.common.FitMeLeftRounded
import dev.georgejr.fitme.ui.common.FitMeNutrientInput
import dev.georgejr.fitme.ui.common.FitMeRightRounded
import dev.georgejr.fitme.ui.common.FitMeUnitCell
import dev.georgejr.fitme.ui.nutrients.nutrientLabel
import dev.georgejr.fitme.ui.nutrients.nutrientUnit
import dev.georgejr.fitme.ui.theme.ErrorText
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Paper
import dev.georgejr.fitme.ui.theme.UnitChip

/**
 * Creates or edits a food (frames `4:383` and `13:20`, R13, R23, R25).
 *
 * The frame omits "Gordura total", but the fixed set of eight nutrients (D9) is required, so the
 * form always shows all eight rows. Both modes save with the primary "salvar" button; editing
 * keeps the "arquivar alimento" action below it.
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
        FitMeDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = stringResource(R.string.food_discard_title),
            message = stringResource(R.string.food_discard_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.food_keep_editing),
                    onClick = { showDiscardDialog = false },
                )
                FitMeDialogAction(
                    text = stringResource(R.string.food_discard),
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                )
            },
        )
    }

    if (state.duplicateDialog) {
        FitMeDialog(
            onDismissRequest = onDismissDuplicate,
            title = stringResource(R.string.food_duplicate_title),
            message = stringResource(R.string.food_duplicate_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissDuplicate,
                )
                FitMeDialogAction(
                    text = stringResource(R.string.food_duplicate_confirm),
                    onClick = onConfirmDuplicate,
                )
            },
        )
    }

    if (state.refreshDialog) {
        FitMeDialog(
            onDismissRequest = onDeclineRefresh,
            title = stringResource(R.string.food_refresh_title),
            message = stringResource(R.string.food_refresh_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.food_refresh_decline),
                    onClick = onDeclineRefresh,
                )
                FitMeDialogAction(
                    text = stringResource(R.string.food_refresh_confirm),
                    onClick = onConfirmRefresh,
                )
            },
        )
    }

    if (state.archiveDialog) {
        FitMeDialog(
            onDismissRequest = onDismissArchive,
            title = stringResource(R.string.food_archive_title),
            message = stringResource(R.string.food_archive_message),
            detail = pluralStringResource(
                R.plurals.food_archive_usage,
                state.archiveUsage,
                state.archiveUsage,
            ),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissArchive,
                )
                FitMeDialogAction(
                    text = stringResource(R.string.food_archive_confirm),
                    onClick = onConfirmArchive,
                )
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
            .padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(15.dp))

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
            modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Nutrient.entries.forEach { nutrient ->
                FitMeNutrientInput(
                    label = nutrientLabel(nutrient),
                    value = state.nutrientTexts[nutrient].orEmpty(),
                    onValueChange = { onNutrientChange(nutrient, it) },
                    unit = unitLabel(nutrient),
                )
            }
        }

        errorMessages(state).forEach { message ->
            Text(
                text = stringResource(message),
                color = ErrorText,
                style = FitMeType.label12,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (state.saveFailed) {
            Text(
                text = stringResource(R.string.food_form_save_failed),
                color = ErrorText,
                style = FitMeType.label12,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        FitMeButton(
            text = stringResource(
                if (state.isEditing) R.string.food_form_save else R.string.food_form_create,
            ),
            onClick = onSave,
        )

        if (state.isEditing) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onArchive,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.food_form_archive),
                    color = ErrorText,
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
        Layout(
            modifier = Modifier.width(83.dp),
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button) { expanded = true }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    FitMeUnitCell(
                        text = unit.symbol(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = FitMeRightRounded,
                        fill = UnitChip,
                        textColor = Paper,
                    )
                }
            },
        ) { measurables, constraints ->
            val width = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
            val child = measurables.single().measure(
                constraints.copy(
                    minWidth = width,
                    maxWidth = if (constraints.hasBoundedWidth) width else constraints.maxWidth,
                    minHeight = 0,
                    maxHeight = Constraints.Infinity,
                ),
            )
            val extra = 16.dp.roundToPx()
            val visualHeight = (child.height - extra).coerceAtLeast(32.dp.roundToPx())
            layout(width, visualHeight) {
                child.placeRelative(0, -8.dp.roundToPx())
            }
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
