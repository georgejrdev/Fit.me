package dev.georgejr.fitme.ui.navigation

import kotlinx.serialization.Serializable

/** Type-safe destinations (SPEC D35). */
@Serializable
object HomeRoute

@Serializable
object NutrientDetailRoute

@Serializable
object GoalsRoute

@Serializable
object AddMealRoute

@Serializable
data class EditMealRoute(
    val mealId: Long,
)

@Serializable
data class ViewMealRoute(
    val mealId: Long,
)

@Serializable
object AddFoodRoute

@Serializable
data class EditFoodRoute(
    val foodId: Long,
)

/** Temporary destination for screens that are not implemented yet. */
@Serializable
data class ComingSoonRoute(
    val title: String,
)
