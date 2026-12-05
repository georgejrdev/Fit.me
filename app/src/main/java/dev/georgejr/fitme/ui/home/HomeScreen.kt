package dev.georgejr.fitme.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.meal.mealTypeLabel
import dev.georgejr.fitme.ui.nutrients.nutrientShortLabel

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenNutrients: () -> Unit,
    onNewMeal: () -> Unit,
    onSetGoals: () -> Unit,
    onViewMeal: (Long) -> Unit,
    onEditMeal: (Long) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { AppTopBar(onSetGoals = onSetGoals) }
        item { Header(state = state, onOpenNutrients = onOpenNutrients) }
        item { NewMealButton(onClick = onNewMeal) }

        if (state.allGoalsUnset) {
            item { GoalsPrompt(onSetGoals = onSetGoals) }
        }

        if (state.meals.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_empty_meals),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            MealType.entries.forEach { type ->
                val meals = state.meals.filter { it.meal.type == type }
                if (meals.isNotEmpty()) {
                    item(key = "section-$type") {
                        Text(
                            text = mealTypeLabel(type),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    items(items = meals, key = { it.meal.id }) { meal ->
                        MealCard(
                            meal = meal,
                            onView = { onViewMeal(meal.meal.id) },
                            onEdit = { onEditMeal(meal.meal.id) },
                            onDelete = { pendingDelete = meal.meal.id },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { mealId ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = stringResource(R.string.meal_delete_title)) },
            text = { Text(text = stringResource(R.string.meal_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDeleteMeal(mealId)
                    },
                ) {
                    Text(text = stringResource(R.string.meal_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun AppTopBar(onSetGoals: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(4.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
            )
            TextButton(onClick = onSetGoals) {
                Text(text = stringResource(R.string.goals_action))
            }
        }
    }
}

@Composable
private fun Header(
    state: HomeUiState,
    onOpenNutrients: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PinnedCounter(nutrient = state.pinned.getOrNull(0), consumed = state.consumed)
            KcalRing(consumed = state.consumed.kcal, goal = state.goal?.kcal)
            PinnedCounter(nutrient = state.pinned.getOrNull(1), consumed = state.consumed)
        }

        TextButton(
            onClick = onOpenNutrients,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.home_see_all), style = MaterialTheme.typography.labelMedium)
        }

        HorizontalDivider()
    }
}

@Composable
private fun KcalRing(
    consumed: Double,
    goal: Double?,
) {
    val target = goal?.takeIf { it > 0.0 }
    val ratio = target?.let { (consumed / it).coerceIn(0.0, 1.0).toFloat() } ?: 0f
    val exceeded = target != null && consumed > target
    val arcColor = if (exceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val ringColor = MaterialTheme.colorScheme.outline

    Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val radius = size.minDimension / 2 - stroke / 2
            drawCircle(color = ringColor, radius = radius, style = Stroke(width = stroke))
            drawCircle(
                color = ringColor,
                radius = radius - 6.dp.toPx(),
                style = Stroke(width = 1.dp.toPx()),
            )
            if (ratio > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (target != null) {
                    stringResource(R.string.home_kcal_format, formatKcal(consumed), formatKcal(target))
                } else {
                    formatKcal(consumed)
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = stringResource(R.string.home_kcal), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PinnedCounter(
    nutrient: Nutrient?,
    consumed: Nutrients,
) {
    Surface(
        modifier = Modifier.size(64.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (nutrient != null) {
                Text(
                    text = formatNumber(consumed.amountOf(nutrient), maxFractionDigits = 0),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = nutrientShortLabel(nutrient),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun NewMealButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Text(
            text = stringResource(R.string.home_new_meal),
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun GoalsPrompt(onSetGoals: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.goals_prompt),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onSetGoals) {
                Text(text = stringResource(R.string.goals_action))
            }
        }
    }
}

@Composable
private fun MealCard(
    meal: MealWithItems,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val kcal = NutritionCalculator.mealTotal(meal.items).kcal

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column {
            Text(
                text = meal.items.joinToString(separator = "; ") { it.snapshot.foodName },
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.meal_calories_format, formatKcal(kcal)),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                IconButton(onClick = onView) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = stringResource(R.string.action_view_meal),
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.action_edit_meal),
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.action_delete_meal),
                    )
                }
            }
        }
    }
}
