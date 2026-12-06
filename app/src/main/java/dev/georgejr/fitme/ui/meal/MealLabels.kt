package dev.georgejr.fitme.ui.meal

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.MealType

/** The pt-BR name of [type], shared by Home and the meal screens. */
@Composable
fun mealTypeLabel(type: MealType): String = when (type) {
    MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
    MealType.LUNCH -> stringResource(R.string.meal_lunch)
    MealType.DINNER -> stringResource(R.string.meal_dinner)
    MealType.OTHER -> stringResource(R.string.meal_other)
}
