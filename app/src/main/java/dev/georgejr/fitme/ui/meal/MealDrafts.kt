package dev.georgejr.fitme.ui.meal

import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.domain.validation.QuantityValidator
import java.time.Instant

/**
 * A meal item while the form is open.
 *
 * [key] keeps the list stable across edits; it is not persisted.
 */
data class MealItemDraft(
    val key: Long,
    val foodId: Long,
    val snapshot: MealItemSnapshot,
    val quantity: Double,
    val createdAt: Instant,
)

/** Parses a quantity field: comma and dot are both decimal marks, there is no grouping separator. */
fun parseQuantity(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/**
 * Builds a draft of [food] with [text] as quantity, or null when the quantity is missing or invalid.
 */
fun draftOf(
    food: Food,
    key: Long,
    text: String,
    createdAt: Instant,
): MealItemDraft? {
    val quantity = parseQuantity(text) ?: return null
    if (!QuantityValidator.isValid(quantity)) {
        return null
    }

    return MealItemDraft(
        key = key,
        foodId = food.id,
        snapshot = MealItemSnapshot(
            foodName = food.name,
            unit = food.unit,
            referenceQuantity = food.referenceQuantity,
            nutrients = food.nutrients,
        ),
        quantity = quantity,
        createdAt = createdAt,
    )
}

/** Totals of the drafts, each scaled by `quantity / referenceQuantity`. */
fun totalsOf(items: List<MealItemDraft>): Nutrients = items.fold(Nutrients.ZERO) { total, draft ->
    total + NutritionCalculator.itemNutrients(draft.quantity, draft.snapshot)
}

/** Converts the drafts into items for [mealId]. */
fun List<MealItemDraft>.toItems(mealId: Long): List<MealItem> = map { draft ->
    MealItem(
        mealId = mealId,
        foodId = draft.foodId,
        snapshot = draft.snapshot,
        quantity = draft.quantity,
        createdAt = draft.createdAt,
    )
}
