package dev.georgejr.fitme.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeIconAction
import dev.georgejr.fitme.ui.common.FitMeSectionTitle
import dev.georgejr.fitme.ui.common.ShortDivider
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.meal.mealTypeLabel
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Panel
import dev.georgejr.fitme.ui.theme.Paper

/**
 * The home frame (`1:3`): day counters, the new-meal button and one card per meal.
 *
 * It deliberately has no top app bar: the frame reserves the top 32 px for the system status strip
 * and puts Home/Metas in the bottom bar (D-17).
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenNutrients: () -> Unit,
    onNewMeal: () -> Unit,
    onViewMeal: (Long) -> Unit,
    onEditMeal: (Long) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 32.dp, end = 32.dp, top = 25.dp, bottom = 24.dp),
    ) {
        item { Header(state = state, onOpenNutrients = onOpenNutrients) }
        item { Spacer(modifier = Modifier.height(48.dp)) }
        item {
            FitMeButton(
                text = stringResource(R.string.home_new_meal),
                onClick = onNewMeal,
            )
        }

        if (state.meals.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_empty_meals),
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    textAlign = TextAlign.Center,
                    style = FitMeType.description14,
                    color = Ink,
                )
            }
        } else {
            MealType.entries.forEach { type ->
                val meals = state.meals.filter { it.meal.type == type }
                if (meals.isNotEmpty()) {
                    item(key = "section-$type") {
                        Column {
                            Spacer(modifier = Modifier.height(32.dp))
                            FitMeSectionTitle(text = mealTypeLabel(type))
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                    itemsIndexed(items = meals, key = { _, meal -> meal.meal.id }) { index, meal ->
                        MealCard(
                            meal = meal,
                            onView = { onViewMeal(meal.meal.id) },
                            onEdit = { onEditMeal(meal.meal.id) },
                            onDelete = { pendingDelete = meal.meal.id },
                            modifier = Modifier.padding(top = if (index == 0) 0.dp else 8.dp),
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
private fun Header(
    state: HomeUiState,
    onOpenNutrients: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DayCounters(
            consumed = state.consumed,
            goal = state.goal,
            pinned = state.pinned,
        )
        Spacer(modifier = Modifier.height(19.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clickable(role = Role.Button, onClick = onOpenNutrients),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.home_see_all),
                textAlign = TextAlign.Center,
                style = FitMeType.caption10,
                color = Ink,
            )
        }
        Spacer(modifier = Modifier.height(11.dp))
        ShortDivider()
    }
}

@Composable
private fun MealCard(
    meal: MealWithItems,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val kcal = NutritionCalculator.mealTotal(meal.items).kcal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Paper)
            .border(1.dp, Ink),
    ) {
        Text(
            text = meal.items.joinToString(separator = "; ") { it.snapshot.foodName },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 116.dp)
                .padding(16.dp),
            style = FitMeType.description14,
            color = Ink,
        )
        HorizontalDivider(color = Ink, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Panel),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.meal_calories_format, formatKcal(kcal)),
                modifier = Modifier.weight(1f).padding(start = 16.dp),
                style = FitMeType.title16,
                color = Ink,
            )
            Row(
                modifier = Modifier.padding(end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FitMeIconAction(
                    icon = painterResource(R.drawable.ic_eye),
                    contentDescription = stringResource(R.string.action_view_meal),
                    onClick = onView,
                )
                FitMeIconAction(
                    icon = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.action_edit_meal),
                    onClick = onEdit,
                )
                FitMeIconAction(
                    icon = painterResource(R.drawable.ic_delete),
                    contentDescription = stringResource(R.string.action_delete_meal),
                    onClick = onDelete,
                )
            }
        }
    }
}
