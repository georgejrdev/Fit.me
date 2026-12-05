package dev.georgejr.fitme.ui.food

import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodValidator
import dev.georgejr.fitme.domain.validation.FoodViolation

/** The validated values of the food form. */
data class FoodInput(
    val name: String,
    val brand: String?,
    val referenceQuantity: Double,
    val unit: ReferenceUnit,
    val nutrients: Nutrients,
)

sealed interface FoodInputResult {
    data class Valid(val input: FoodInput) : FoodInputResult

    data class Invalid(
        val violations: List<FoodViolation>,
        val missingKcal: Boolean,
    ) : FoodInputResult
}

/**
 * Parses the food form.
 *
 * Blank nutrient fields become 0 (R23), a blank kcal field is reported through [FoodInputResult.Invalid.missingKcal],
 * and invalid text becomes NaN so [FoodValidator] reports it as an invalid nutrient.
 */
fun parseFoodInput(
    name: String,
    brand: String,
    referenceQuantity: String,
    unit: ReferenceUnit,
    nutrientTexts: Map<Nutrient, String>,
): FoodInputResult {
    val quantity = parseDecimal(referenceQuantity) ?: 0.0
    val nutrients = Nutrients(
        kcal = parseNutrient(nutrientTexts[Nutrient.KCAL]),
        proteinG = parseNutrient(nutrientTexts[Nutrient.PROTEIN]),
        carbsG = parseNutrient(nutrientTexts[Nutrient.CARBS]),
        fatTotalG = parseNutrient(nutrientTexts[Nutrient.FAT_TOTAL]),
        fatSaturatedG = parseNutrient(nutrientTexts[Nutrient.FAT_SATURATED]),
        fatPolyG = parseNutrient(nutrientTexts[Nutrient.FAT_POLY]),
        fatMonoG = parseNutrient(nutrientTexts[Nutrient.FAT_MONO]),
        sodiumMg = parseNutrient(nutrientTexts[Nutrient.SODIUM]),
    )
    val trimmedBrand = brand.trim().takeIf { it.isNotEmpty() }
    val violations = FoodValidator.validate(
        name = name,
        brand = trimmedBrand,
        referenceQuantity = quantity,
        unit = unit,
        nutrients = nutrients,
    )
    val missingKcal = nutrientTexts[Nutrient.KCAL].orEmpty().isBlank()

    if (violations.isNotEmpty() || missingKcal) {
        return FoodInputResult.Invalid(violations = violations, missingKcal = missingKcal)
    }

    return FoodInputResult.Valid(
        FoodInput(
            name = name.trim(),
            brand = trimmedBrand,
            referenceQuantity = quantity,
            unit = unit,
            nutrients = nutrients,
        ),
    )
}

/** Parses a field: comma and dot are decimal marks, blank means "not filled". */
internal fun parseDecimal(text: String?): Double? {
    val trimmed = text.orEmpty().trim()
    if (trimmed.isEmpty()) {
        return null
    }

    return trimmed.replace(',', '.').toDoubleOrNull()
}

private fun parseNutrient(text: String?): Double {
    val trimmed = text.orEmpty().trim()
    if (trimmed.isEmpty()) {
        return 0.0
    }

    // NaN is not finite, so FoodValidator reports the invalid nutrient.
    return trimmed.replace(',', '.').toDoubleOrNull() ?: Double.NaN
}
