package dev.georgejr.fitme.ui.meal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeField
import dev.georgejr.fitme.ui.common.FitMeIconAction
import dev.georgejr.fitme.ui.common.FitMeRightRounded
import dev.georgejr.fitme.ui.common.FitMeSectionTitle
import dev.georgejr.fitme.ui.common.FitMeShape
import dev.georgejr.fitme.ui.common.FitMeSquare
import dev.georgejr.fitme.ui.common.FitMeUnitCell
import dev.georgejr.fitme.ui.common.ShortDivider
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.theme.ErrorRed
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Panel
import dev.georgejr.fitme.ui.theme.Paper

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
        CircularProgressIndicator(color = Ink)
    }
}

@Composable
private fun NotFoundState(
    onBack: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = stringResource(R.string.meal_not_found), style = FitMeType.description14, color = Ink)
        Spacer(modifier = Modifier.height(16.dp))
        FitMeButton(text = stringResource(R.string.back), onClick = onBack)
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
            .padding(start = 32.dp, end = 32.dp, top = 13.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(32.dp))
        MealTypeSelector(type = state.type, onTypeChange = onTypeChange)
        Spacer(modifier = Modifier.height(16.dp))
        FitMeButton(text = stringResource(R.string.meal_add_food), onClick = onAddFood)
        Spacer(modifier = Modifier.height(32.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ShortDivider() }
        Spacer(modifier = Modifier.height(60.dp))

        if (state.items.isEmpty()) {
            Text(
                text = stringResource(R.string.meal_empty_items),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = FitMeType.description14,
                color = Ink,
            )
        } else {
            state.items.forEachIndexed { index, item ->
                if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                MealItemRow(item = item, onRemove = { onRemoveItem(item.key) })
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        FitMeSectionTitle(text = stringResource(R.string.meal_nutrients_title))
        Spacer(modifier = Modifier.height(32.dp))
        NutrientSummary(totals = state.totals)

        state.saveError?.let { error ->
            Text(
                text = stringResource(
                    when (error) {
                        MealSaveError.NO_ITEMS -> R.string.meal_save_no_items
                        MealSaveError.FAILED -> R.string.meal_save_failed
                    },
                ),
                modifier = Modifier.padding(top = 8.dp),
                color = ErrorRed,
                style = FitMeType.label12,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        FitMeButton(
            text = stringResource(R.string.meal_save),
            onClick = onSave,
            enabled = state.items.isNotEmpty(),
            compact = true,
            filled = true,
        )
    }
}

@Composable
private fun MealTypeSelector(
    type: MealType,
    onTypeChange: (MealType) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FitMeShape)
            .border(BorderStroke(1.dp, Ink), FitMeShape)
            .background(Paper),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(role = Role.Button) { expanded = !expanded },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = mealTypeLabel(type) + "  \u25be",
                style = FitMeType.button16,
                color = Ink,
                textAlign = TextAlign.Center,
            )
        }

        // Frame 13:293: the open selector is inline and pushes the form down, not an overlay.
        if (expanded) {
            MealType.entries.forEach { option ->
                HorizontalDivider(color = Ink, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(role = Role.Button) {
                            expanded = false
                            onTypeChange(option)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mealTypeLabel(option),
                        style = FitMeType.button16,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(BorderStroke(1.dp, Ink), FitMeShape)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.snapshot.foodName, style = FitMeType.label12, color = Ink)
            Text(text = quantityLabel(item), style = FitMeType.caption10, color = Ink)
        }
        FitMeIconAction(
            icon = painterResource(R.drawable.ic_delete),
            contentDescription = stringResource(R.string.meal_remove_item),
            onClick = onRemove,
        )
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
        modifier = modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp, top = 13.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(32.dp))

        FitMeField(
            value = picker.query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.food_search_hint),
            textAlign = TextAlign.Center,
            textStyle = FitMeType.button16,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FitMeButton(
            text = stringResource(R.string.food_create_new),
            onClick = onCreateFood,
            compact = true,
        )
        Spacer(modifier = Modifier.height(32.dp))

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
                        style = FitMeType.description14,
                        color = Ink,
                    )
                }
            }
            items(items = state.visibleFoods, key = { it.id }) { food ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    FoodPickerCard(
                        food = food,
                        expanded = picker.expandedFoodId == food.id,
                        quantityText = picker.quantityText,
                        onClick = { onFoodClick(food.id) },
                        onEdit = { onEditFood(food.id) },
                        onQuantityChange = onQuantityChange,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SelectionCircle(
                        selected = picker.expandedFoodId == food.id,
                        onClick = { onFoodClick(food.id) },
                    )
                }
            }
            if (picker.expandedFoodId != null) {
                if (picker.quantityError) {
                    item {
                        Text(
                            text = stringResource(R.string.food_quantity_invalid),
                            modifier = Modifier.padding(top = 8.dp),
                            color = ErrorRed,
                            style = FitMeType.caption10,
                        )
                    }
                }
                item {
                    Column {
                        Spacer(modifier = Modifier.height(32.dp))
                        FitMeButton(
                            text = stringResource(R.string.add_to_meal),
                            onClick = onAddSelected,
                            enabled = state.canAddSelected,
                            compact = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodPickerCard(
    food: Food,
    expanded: Boolean,
    quantityText: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onQuantityChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(70.dp)
            .clip(FitMeShape)
            .border(BorderStroke(1.dp, Ink), FitMeShape)
            .background(if (expanded) Panel else Paper)
            .clickable(enabled = !expanded, role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(46.dp).padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = food.name, style = FitMeType.label12, color = Ink)
                Text(
                    text = food.brand ?: "${formatNumber(food.referenceQuantity, maxFractionDigits = 1)} ${food.unit.symbol()}",
                    style = FitMeType.caption10,
                    color = Ink,
                )
            }
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(46.dp)
                    .clickable(role = Role.Button, onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.food_edit),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        HorizontalDivider(color = Ink, thickness = 1.dp)
        Row(
            modifier = Modifier.fillMaxWidth().height(23.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (expanded) {
                BasicTextField(
                    value = quantityText,
                    onValueChange = onQuantityChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = FitMeType.label12.copy(color = Ink),
                    cursorBrush = SolidColor(Ink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                            if (quantityText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.food_quantity_hint),
                                    style = FitMeType.caption10,
                                    color = Ink,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                Text(text = food.unit.symbol(), style = FitMeType.label12, color = Ink)
            } else {
                Text(
                    text = stringResource(R.string.food_quantity_hint),
                    style = FitMeType.caption10,
                    color = Ink,
                )
            }
        }
    }
}

@Composable
private fun SelectionCircle(
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(BorderStroke(1.dp, Ink), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(Ink))
            }
        }
    }
}
