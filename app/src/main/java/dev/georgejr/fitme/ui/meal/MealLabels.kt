package dev.georgejr.fitme.ui.meal

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.MealType

/** The pt-BR section name of [type], capitalized for Home, shared by the meal screens. */
@Composable
fun mealTypeLabel(type: MealType): String = when (type) {
    MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
    MealType.LUNCH -> stringResource(R.string.meal_lunch)
    MealType.DINNER -> stringResource(R.string.meal_dinner)
    MealType.OTHER -> stringResource(R.string.meal_other)
}

/** The lowercase selector label of [type] used by the meal-type selector (R43). */
@Composable
fun mealTypeSelectorLabel(type: MealType): String = when (type) {
    MealType.BREAKFAST -> stringResource(R.string.meal_selector_breakfast)
    MealType.LUNCH -> stringResource(R.string.meal_selector_lunch)
    MealType.DINNER -> stringResource(R.string.meal_selector_dinner)
    MealType.OTHER -> stringResource(R.string.meal_selector_other)
}
