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

/** Temporary destination for screens that are not implemented yet. */
@Serializable
data class ComingSoonRoute(
    val title: String,
)
