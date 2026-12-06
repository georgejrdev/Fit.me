package dev.georgejr.fitme.domain.model

/** A meal together with its items. */
data class MealWithItems(
    val meal: Meal,
    val items: List<MealItem>,
)
