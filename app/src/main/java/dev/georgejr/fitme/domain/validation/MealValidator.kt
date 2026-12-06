package dev.georgejr.fitme.domain.validation

import dev.georgejr.fitme.domain.model.MealItem

/** Every reason a meal input can be rejected. The declaration order is the report order. */
enum class MealViolation {
    EMPTY,
    INVALID_QUANTITY,
}

/** Validates a meal's items. */
object MealValidator {
    /** Returns every violation, in [MealViolation] order. */
    fun validate(items: List<MealItem>): List<MealViolation> {
        val violations = mutableListOf<MealViolation>()

        if (items.isEmpty()) {
            violations += MealViolation.EMPTY
        }
        if (items.any { !QuantityValidator.isValid(it.quantity) }) {
            violations += MealViolation.INVALID_QUANTITY
        }

        return violations
    }
}
