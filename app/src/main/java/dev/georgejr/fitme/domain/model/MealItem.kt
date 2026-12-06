package dev.georgejr.fitme.domain.model

import java.time.Instant

/** The food data captured when an item was added, so history does not drift. */
data class MealItemSnapshot(
    val foodName: String,
    val unit: ReferenceUnit,
    val referenceQuantity: Double,
    val nutrients: Nutrients,
)

/** A food with a quantity inside a meal. */
data class MealItem(
    val id: Long = 0,
    val mealId: Long,
    val foodId: Long,
    val snapshot: MealItemSnapshot,
    val quantity: Double,
    val createdAt: Instant,
)
