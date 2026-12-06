package dev.georgejr.fitme.domain.nutrition

import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrients

/** Pure nutrition math. Totals are always derived from item quantities and snapshots. */
object NutritionCalculator {
    /**
     * Scales a snapshot to [quantity].
     *
     * The guards are programming errors, not user input errors.
     */
    fun itemNutrients(
        quantity: Double,
        snapshot: MealItemSnapshot,
    ): Nutrients {
        require(quantity > 0.0 && quantity.isFinite()) {
            "Quantity must be finite and greater than zero, got $quantity"
        }
        require(snapshot.referenceQuantity > 0.0 && snapshot.referenceQuantity.isFinite()) {
            "Reference quantity must be finite and greater than zero, got ${snapshot.referenceQuantity}"
        }

        return snapshot.nutrients * (quantity / snapshot.referenceQuantity)
    }

    /** Sums every item in [items], returning [Nutrients.ZERO] for an empty list. */
    fun mealTotal(items: List<MealItem>): Nutrients = items.fold(Nutrients.ZERO) { total, item ->
        total + itemNutrients(item.quantity, item.snapshot)
    }

    /** Sums every meal in [meals], returning [Nutrients.ZERO] for an empty day. */
    fun dayTotal(meals: List<MealWithItems>): Nutrients = meals.fold(Nutrients.ZERO) { total, meal ->
        total + mealTotal(meal.items)
    }
}
