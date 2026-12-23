package dev.georgejr.fitme.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.ui.common.FitMeBottomRounded
import dev.georgejr.fitme.ui.common.FitMeButton
import dev.georgejr.fitme.ui.common.FitMeDialog
import dev.georgejr.fitme.ui.common.FitMeDialogAction
import dev.georgejr.fitme.ui.common.FitMeIconAction
import dev.georgejr.fitme.ui.common.FitMeSectionTitle
import dev.georgejr.fitme.ui.common.FitMeTopRounded
import dev.georgejr.fitme.ui.common.VisoresHeader
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.meal.mealTypeLabel
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Paper
import dev.georgejr.fitme.ui.theme.Secondary

/**
 * The home frame (`1:3`): visores header, the new-meal button and one card per meal.
 *
 * The 32 dp top bar and the 64 dp navbar are drawn by `FitMeNavHost`; this screen starts below the
 * top bar.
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
        item {
            VisoresHeader(
                consumed = state.consumed,
                goal = state.goal,
                pinned = state.pinned,
                linkLabel = stringResource(R.string.home_see_all),
                onLinkClick = onOpenNutrients,
            )
        }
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
        FitMeDialog(
            onDismissRequest = { pendingDelete = null },
            title = stringResource(R.string.meal_delete_title),
            message = stringResource(R.string.meal_delete_message),
            actions = {
                FitMeDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = { pendingDelete = null },
                )
                FitMeDialogAction(
                    text = stringResource(R.string.meal_delete_confirm),
                    onClick = {
                        pendingDelete = null
                        onDeleteMeal(mealId)
                    },
                )
            },
        )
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
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((-1).dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 117.dp)
                .border(1.dp, Ink, FitMeTopRounded),
        ) {
            Text(
                text = meal.items.joinToString(separator = "; ") { it.snapshot.foodName },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                style = FitMeType.description14,
                color = Ink,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(Secondary, FitMeBottomRounded)
                .border(1.dp, Ink, FitMeBottomRounded),
        ) {
            Text(
                text = stringResource(R.string.meal_calories_format, formatKcal(kcal)),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp),
                style = FitMeType.title16,
                color = Ink,
            )
            FitMeIconAction(
                icon = painterResource(R.drawable.ic_eye),
                contentDescription = stringResource(R.string.action_view_meal),
                onClick = onView,
                modifier = Modifier.align(Alignment.TopStart).offset(x = 182.dp),
            )
            FitMeIconAction(
                icon = painterResource(R.drawable.ic_edit),
                contentDescription = stringResource(R.string.action_edit_meal),
                onClick = onEdit,
                modifier = Modifier.align(Alignment.TopStart).offset(x = 230.dp),
            )
            FitMeIconAction(
                icon = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.action_delete_meal),
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopStart).offset(x = 278.dp),
            )
        }
    }
}
