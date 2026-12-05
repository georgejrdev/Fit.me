package dev.georgejr.fitme.ui.meal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.ui.common.BackRow
import dev.georgejr.fitme.ui.format.formatNumber

/**
 * The add/edit meal screen (frames `4:200` and `13:208`) with the add-food step (`20:28`).
 *
 * The picker is a state of this screen, not a destination, so the draft survives it.
 */
@Composable
fun MealEditScreen(
    state: MealEditUiState,
    onBack: () -> Unit,
    onTypeChange: (MealType) -> Unit,
    onAddFood: () -> Unit,
    onRemoveItem: (Long) -> Unit,
    onSave: () -> Unit,
    onClosePicker: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFoodClick: (Long) -> Unit,
    onQuantityChange: (String) -> Unit,
    onAddSelected: () -> Unit,
    onCreateFood: () -> Unit,
    onEditFood: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDiscardDialog by remember { mutableStateOf(false) }
    val requestBack = {
        when {
            state.picker != null -> onClosePicker()
            state.isDirty -> showDiscardDialog = true
            else -> onBack()
        }
    }

    BackHandler(enabled = state.picker != null || state.isDirty) { requestBack() }

    when {
        state.loading -> LoadingState(modifier)

        state.notFound -> NotFoundState(onBack = onBack, modifier = modifier)

        state.picker != null -> FoodPicker(
            state = state,
            picker = state.picker,
            onBack = requestBack,
            onQueryChange = onQueryChange,
            onFoodClick = onFoodClick,
            onQuantityChange = onQuantityChange,
            onAddSelected = onAddSelected,
            onCreateFood = onCreateFood,
            onEditFood = onEditFood,
            modifier = modifier,
        )

        else -> MealForm(
            state = state,
            onBack = requestBack,
            onTypeChange = onTypeChange,
            onAddFood = onAddFood,
            onRemoveItem = onRemoveItem,
            onSave = onSave,
            modifier = modifier,
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(text = stringResource(R.string.meal_discard_title)) },
            text = { Text(text = stringResource(R.string.meal_discard_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) {
                    Text(text = stringResource(R.string.meal_discard))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(text = stringResource(R.string.meal_keep_editing))
                }
            },
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun NotFoundState(
    onBack: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = stringResource(R.string.meal_not_found), style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
            Text(text = stringResource(R.string.back))
        }
    }
}

@Composable
private fun MealForm(
    state: MealEditUiState,
    onBack: () -> Unit,
    onTypeChange: (MealType) -> Unit,
    onAddFood: () -> Unit,
    onRemoveItem: (Long) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BackRow(onBack = onBack)
        HorizontalDivider()
        MealTypeSelector(type = state.type, onTypeChange = onTypeChange)
        OutlinedButton(onClick = onAddFood, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.meal_add_food))
        }

        HorizontalDivider()

        if (state.items.isEmpty()) {
            Text(
                text = stringResource(R.string.meal_empty_items),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            state.items.forEach { item ->
                MealItemRow(item = item, onRemove = { onRemoveItem(item.key) })
            }
        }

        Text(
            text = stringResource(R.string.meal_nutrients_title),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
        )
        NutrientSummary(totals = state.totals)

        state.saveError?.let { error ->
            Text(
                text = stringResource(
                    when (error) {
                        MealSaveError.NO_ITEMS -> R.string.meal_save_no_items
                        MealSaveError.FAILED -> R.string.meal_save_failed
                    },
                ),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = onSave,
            enabled = state.items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
            Text(text = stringResource(R.string.meal_save))
        }
    }
}

@Composable
private fun MealTypeSelector(
    type: MealType,
    onTypeChange: (MealType) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = mealTypeLabel(type) + "  \u25be")
        }

        // Frame 13:293: the open selector is inline and pushes the form down, not an overlay.
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    MealType.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    expanded = false
                                    onTypeChange(option)
                                }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = mealTypeLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealItemRow(
    item: MealItemDraft,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.snapshot.foodName,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = quantityLabel(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.meal_remove_item),
                )
            }
        }
    }
}

private fun quantityLabel(item: MealItemDraft): String = "${formatNumber(item.quantity, maxFractionDigits = 1)} ${item.snapshot.unit.symbol()}"

@Composable
private fun FoodPicker(
    state: MealEditUiState,
    picker: FoodPickerState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFoodClick: (Long) -> Unit,
    onQuantityChange: (String) -> Unit,
    onAddSelected: () -> Unit,
    onCreateFood: () -> Unit,
    onEditFood: (Long) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BackRow(onBack = onBack)
        HorizontalDivider()

        OutlinedTextField(
            value = picker.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(text = stringResource(R.string.food_search_hint)) },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
        )

        OutlinedButton(onClick = onCreateFood, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.food_create_new))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.visibleFoods.isEmpty()) {
                item {
                    Text(
                        text = stringResource(
                            if (state.catalog.isEmpty()) {
                                R.string.food_picker_no_catalog
                            } else {
                                R.string.food_picker_empty
                            },
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            items(items = state.visibleFoods, key = { it.id }) { food ->
                FoodPickerCard(
                    food = food,
                    expanded = picker.expandedFoodId == food.id,
                    quantityText = picker.quantityText,
                    quantityError = picker.quantityError,
                    canAdd = state.canAddSelected,
                    onClick = { onFoodClick(food.id) },
                    onEdit = { onEditFood(food.id) },
                    onQuantityChange = onQuantityChange,
                    onAdd = onAddSelected,
                )
            }
        }
    }
}

@Composable
private fun FoodPickerCard(
    food: Food,
    expanded: Boolean,
    quantityText: String,
    quantityError: Boolean,
    canAdd: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onQuantityChange: (String) -> Unit,
    onAdd: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = if (expanded) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.surface
        },
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = food.name, style = MaterialTheme.typography.bodyLarge)
                    food.brand?.let { brand ->
                        Text(
                            text = brand,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${formatNumber(food.referenceQuantity, maxFractionDigits = 1)} ${food.unit.symbol()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.food_edit),
                    )
                }
                RadioButton(selected = expanded, onClick = onClick)
            }

            if (expanded) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = onQuantityChange,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    singleLine = true,
                    isError = quantityError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    placeholder = { Text(text = stringResource(R.string.food_quantity_hint)) },
                    suffix = { Text(text = food.unit.symbol()) },
                )
                if (quantityError) {
                    Text(
                        text = stringResource(R.string.food_quantity_invalid),
                        modifier = Modifier.padding(top = 4.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    onClick = onAdd,
                    enabled = canAdd,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                ) {
                    Text(text = stringResource(R.string.add_to_meal))
                }
            }
        }
    }
}
