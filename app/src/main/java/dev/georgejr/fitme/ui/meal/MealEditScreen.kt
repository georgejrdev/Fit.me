package dev.georgejr.fitme.ui.meal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeBottomRounded
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeButtonKind
import dev.georgejr.fitme.ui.common.FitMeDialog
import dev.georgejr.fitme.ui.common.FitMeDialogAction
import dev.georgejr.fitme.ui.common.FitMeField
import dev.georgejr.fitme.ui.common.FitMeSectionTitle
import dev.georgejr.fitme.ui.common.FitMeShape
import dev.georgejr.fitme.ui.common.FitMeTopRounded
import dev.georgejr.fitme.ui.common.ShortDivider
import dev.georgejr.fitme.ui.common.fitMeTextHeight
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.theme.ErrorText
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.MenuSelected
import dev.georgejr.fitme.ui.theme.NavControl
import dev.georgejr.fitme.ui.theme.Neutral
import dev.georgejr.fitme.ui.theme.PanelLight
import dev.georgejr.fitme.ui.theme.Paper
import dev.georgejr.fitme.ui.theme.Secondary

/** Test tag on the 16 dp downward triangle in the meal-type selector. */
const val MEAL_TYPE_SELECTOR_ARROW_TAG = "mealTypeSelectorArrow"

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
    var pendingRemoveKey by remember { mutableStateOf<Long?>(null) }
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
            onRequestRemove = { pendingRemoveKey = it },
            onSave = onSave,
            modifier = modifier,
        )
    }

    pendingRemoveKey?.let { key ->
        FitMeDialog(
            onDismissRequest = { pendingRemoveKey = null },
            title = stringResource(R.string.meal_remove_item_title),
            message = stringResource(R.string.meal_remove_item_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { pendingRemoveKey = null },
                )
                FitMeDialogAction(
                    text = stringResource(R.string.meal_delete_confirm),
                    onClick = {
                        pendingRemoveKey = null
                        onRemoveItem(key)
                    },
                )
            },
        )
    }

    if (showDiscardDialog) {
        FitMeDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = stringResource(R.string.meal_discard_title),
            message = stringResource(R.string.meal_discard_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.meal_keep_editing),
                    onClick = { showDiscardDialog = false },
                )
                FitMeDialogAction(
                    text = stringResource(R.string.meal_discard),
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                )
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
    onRequestRemove: (Long) -> Unit,
    onSave: () -> Unit,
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
        MealTypeSelector(type = state.type, onTypeChange = onTypeChange)
        Spacer(modifier = Modifier.height(16.dp))
        FitMeButton(
            text = stringResource(R.string.meal_add_food),
            onClick = onAddFood,
            kind = FitMeButtonKind.Secondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ShortDivider() }
        Spacer(modifier = Modifier.height(48.dp))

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
                MealItemRow(item = item, onRemove = { onRequestRemove(item.key) })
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
                color = ErrorText,
                style = FitMeType.label12,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        FitMeButton(
            text = stringResource(R.string.meal_save),
            onClick = onSave,
            enabled = state.items.isNotEmpty(),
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
            .background(Secondary)
            .border(BorderStroke(1.dp, Ink), FitMeShape),
        verticalArrangement = if (expanded) Arrangement.spacedBy((-1).dp) else Arrangement.Top,
    ) {
        SelectorRow(
            text = mealTypeSelectorLabel(type),
            onClick = { expanded = !expanded },
            background = Secondary,
            bordered = false,
            showArrow = true,
        )
        if (expanded) {
            MealType.entries.forEach { option ->
                SelectorRow(
                    text = mealTypeSelectorLabel(option),
                    onClick = {
                        expanded = false
                        onTypeChange(option)
                    },
                    background = if (option == type) MenuSelected else Secondary,
                    bordered = true,
                )
            }
        }
    }
}

@Composable
private fun SelectorRow(
    text: String,
    onClick: () -> Unit,
    background: Color,
    bordered: Boolean,
    showArrow: Boolean = false,
) {
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onClick)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fitMeTextHeight(32.dp)
                        .background(background)
                        .then(
                            if (bordered) {
                                Modifier.border(BorderStroke(1.dp, Ink))
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = text,
                            style = FitMeType.button16,
                            color = Ink,
                            textAlign = TextAlign.Center,
                        )
                        if (showArrow) SelectorArrow()
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
        val child = measurables.single().measure(
            constraints.copy(
                minWidth = width,
                maxWidth = if (constraints.hasBoundedWidth) width else constraints.maxWidth,
                minHeight = 0,
                maxHeight = androidx.compose.ui.unit.Constraints.Infinity,
            ),
        )
        val extra = 16.dp.roundToPx()
        val visualHeight = (child.height - extra).coerceAtLeast(32.dp.roundToPx())
        layout(width, visualHeight) {
            child.placeRelative(0, -8.dp.roundToPx())
        }
    }
}

@Composable
private fun SelectorArrow() {
    Canvas(
        modifier = Modifier
            .size(16.dp)
            .testTag(MEAL_TYPE_SELECTOR_ARROW_TAG),
    ) {
        val stroke = 1.dp.toPx()
        val inset = stroke / 2f
        val path = Path().apply {
            moveTo(inset, inset)
            lineTo(size.width - inset, inset)
            lineTo(size.width / 2f, size.height - inset)
            close()
        }
        drawPath(path = path, color = Ink, style = Stroke(width = stroke))
    }
}

@Composable
private fun MealItemRow(
    item: MealItemDraft,
    onRemove: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(PanelLight, FitMeShape)
            .border(BorderStroke(1.dp, Ink), FitMeShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 8.dp, end = 56.dp, bottom = 4.dp),
        ) {
            Text(
                text = item.snapshot.foodName,
                style = FitMeType.description14,
                color = Ink,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = quantityLabel(item),
                style = FitMeType.caption10,
                color = Ink,
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(48.dp)
                .clickable(role = Role.Button, onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.meal_remove_item),
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp).offset(x = (-4).dp),
            )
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
        modifier = modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(15.dp))

        FitMeField(
            value = picker.query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.food_search_hint),
            textAlign = TextAlign.Center,
            textStyle = FitMeType.button16,
        )
        Spacer(modifier = Modifier.height(16.dp))
        FitMeButton(
            text = stringResource(R.string.food_create_new),
            onClick = onCreateFood,
            kind = FitMeButtonKind.Secondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ShortDivider() }
        Spacer(modifier = Modifier.height(48.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
                val expanded = picker.expandedFoodId == food.id
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FoodPickerCard(
                            food = food,
                            expanded = expanded,
                            quantityText = picker.quantityText,
                            onClick = { onFoodClick(food.id) },
                            onEdit = { onEditFood(food.id) },
                            onQuantityChange = onQuantityChange,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Spacer(modifier = Modifier.width(32.dp))
                    }
                    SelectionCircle(
                        selected = expanded,
                        label = food.name,
                        onClick = { onFoodClick(food.id) },
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
            if (picker.expandedFoodId != null) {
                if (picker.quantityError) {
                    item {
                        Text(
                            text = stringResource(R.string.food_quantity_invalid),
                            modifier = Modifier.padding(top = 8.dp),
                            color = ErrorText,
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
        modifier = modifier,
        verticalArrangement = if (expanded) Arrangement.spacedBy((-2).dp) else Arrangement.Top,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(enabled = !expanded, role = Role.Button, onClick = onClick)
                .background(
                    if (expanded) Neutral else Color.Transparent,
                    if (expanded) FitMeTopRounded else FitMeShape,
                )
                .border(BorderStroke(1.dp, Ink), if (expanded) FitMeTopRounded else FitMeShape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 8.dp, end = 56.dp, bottom = 4.dp),
            ) {
                Text(
                    text = food.name,
                    style = FitMeType.description14,
                    color = Ink,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = food.brand ?: "${formatNumber(food.referenceQuantity, maxFractionDigits = 1)} ${food.unit.symbol()}",
                    style = FitMeType.caption10,
                    color = Ink,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clickable(role = Role.Button, onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.food_edit),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp).offset(x = 4.dp),
                )
            }
        }
        if (expanded) {
            QuantityRow(
                food = food,
                quantityText = quantityText,
                onQuantityChange = onQuantityChange,
            )
        }
    }
}

@Composable
private fun QuantityRow(
    food: Food,
    quantityText: String,
    onQuantityChange: (String) -> Unit,
) {
    val semanticLabel = stringResource(R.string.food_quantity_hint)
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            BasicTextField(
                value = quantityText,
                onValueChange = onQuantityChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = semanticLabel
                    },
                singleLine = true,
                textStyle = FitMeType.caption10.copy(color = Ink),
                cursorBrush = SolidColor(Ink),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fitMeTextHeight(48.dp)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fitMeTextHeight(24.dp)
                                .background(Paper, FitMeBottomRounded)
                                .border(BorderStroke(1.dp, Ink), FitMeBottomRounded)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (quantityText.isEmpty()) {
                                        Text(
                                            text = semanticLabel,
                                            style = FitMeType.caption10,
                                            color = Ink,
                                        )
                                    }
                                    innerTextField()
                                }
                                Text(text = food.unit.symbol(), style = FitMeType.caption10, color = Ink)
                            }
                        }
                    }
                },
            )
        },
    ) { measurables, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
        val child = measurables.single().measure(
            constraints.copy(
                minWidth = width,
                maxWidth = if (constraints.hasBoundedWidth) width else constraints.maxWidth,
                minHeight = 0,
                maxHeight = androidx.compose.ui.unit.Constraints.Infinity,
            ),
        )
        val extra = 24.dp.roundToPx()
        val visualHeight = (child.height - extra).coerceAtLeast(24.dp.roundToPx())
        layout(width, visualHeight) {
            child.placeRelative(0, -12.dp.roundToPx())
        }
    }
}

@Composable
private fun SelectionCircle(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = label
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .offset(x = 8.dp)
                .clip(CircleShape)
                .border(BorderStroke(1.dp, Ink), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(NavControl))
            }
        }
    }
}
