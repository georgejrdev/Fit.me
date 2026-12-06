package dev.georgejr.fitme.domain.validation

import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit

/** Validates the editable fields of a food. */
object FoodValidator {
    const val MAX_NAME_LENGTH = 80
    const val MAX_BRAND_LENGTH = 80

    /**
     * Returns every violation, in [FoodViolation] order, so a form can show them together.
     *
     * [unit] is part of the signature for stability and produces no violation.
     */
    fun validate(
        name: String,
        brand: String?,
        referenceQuantity: Double,
        unit: ReferenceUnit,
        nutrients: Nutrients,
    ): List<FoodViolation> {
        val violations = mutableListOf<FoodViolation>()

        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            violations += FoodViolation.BLANK_NAME
        }
        if (trimmedName.length > MAX_NAME_LENGTH) {
            violations += FoodViolation.NAME_TOO_LONG
        }

        val trimmedBrand = brand?.trim()
        if (trimmedBrand != null && trimmedBrand.length > MAX_BRAND_LENGTH) {
            violations += FoodViolation.BRAND_TOO_LONG
        }

        if (!referenceQuantity.isFinite() || referenceQuantity <= 0.0) {
            violations += FoodViolation.INVALID_REFERENCE_QUANTITY
        }

        if (!nutrients.isNonNegativeFinite) {
            violations += FoodViolation.INVALID_NUTRIENT
        }

        return violations
    }
}
