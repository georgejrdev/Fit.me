package dev.georgejr.fitme.domain.validation

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Test

class FoodValidatorTest {
    private val validNutrients = Nutrients(kcal = 100.0)

    private fun validate(
        name: String = "Rice",
        brand: String? = null,
        referenceQuantity: Double = 100.0,
        unit: ReferenceUnit = ReferenceUnit.GRAM,
        nutrients: Nutrients = validNutrients,
    ): List<FoodViolation> = FoodValidator.validate(name, brand, referenceQuantity, unit, nutrients)

    @Test
    fun `should report a blank name when the name is empty`() {
        val violations = validate(name = "")

        assertThat(violations).containsExactly(FoodViolation.BLANK_NAME)
    }

    @Test
    fun `should report a blank name when the name is only whitespace`() {
        val violations = validate(name = "   ")

        assertThat(violations).containsExactly(FoodViolation.BLANK_NAME)
    }

    @Test
    fun `should report a long name when the name has 81 characters`() {
        val violations = validate(name = "a".repeat(81))

        assertThat(violations).containsExactly(FoodViolation.NAME_TOO_LONG)
    }

    @Test
    fun `should accept the name when it has exactly 80 characters`() {
        val violations = validate(name = "a".repeat(80))

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should accept the name when it has surrounding whitespace`() {
        val violations = validate(name = "  Rice  ")

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should report a long brand when the brand has 81 characters`() {
        val violations = validate(brand = "b".repeat(81))

        assertThat(violations).containsExactly(FoodViolation.BRAND_TOO_LONG)
    }

    @Test
    fun `should accept the brand when it is null`() {
        val violations = validate(brand = null)

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should accept the brand when it is blank`() {
        val violations = validate(brand = "   ")

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should accept the brand when it has exactly 80 characters`() {
        val violations = validate(brand = "b".repeat(80))

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should report an invalid reference quantity when it is zero`() {
        val violations = validate(referenceQuantity = 0.0)

        assertThat(violations).containsExactly(FoodViolation.INVALID_REFERENCE_QUANTITY)
    }

    @Test
    fun `should report an invalid reference quantity when it is negative`() {
        val violations = validate(referenceQuantity = -1.0)

        assertThat(violations).containsExactly(FoodViolation.INVALID_REFERENCE_QUANTITY)
    }

    @Test
    fun `should report an invalid reference quantity when it is NaN`() {
        val violations = validate(referenceQuantity = Double.NaN)

        assertThat(violations).containsExactly(FoodViolation.INVALID_REFERENCE_QUANTITY)
    }

    @Test
    fun `should accept the reference quantity when it is a tiny positive value`() {
        val violations = validate(referenceQuantity = 0.001)

        assertThat(violations).isEmpty()
    }

    @Test
    fun `should report an invalid nutrient when a value is negative`() {
        val violations = validate(nutrients = Nutrients(kcal = 100.0, proteinG = -1.0))

        assertThat(violations).containsExactly(FoodViolation.INVALID_NUTRIENT)
    }

    @Test
    fun `should report an invalid nutrient when a value is NaN`() {
        val violations = validate(nutrients = Nutrients(kcal = Double.NaN))

        assertThat(violations).containsExactly(FoodViolation.INVALID_NUTRIENT)
    }

    @Test
    fun `should report every violation in enum order when all fields are invalid`() {
        val violations =
            validate(
                name = "a".repeat(81),
                brand = "b".repeat(81),
                referenceQuantity = 0.0,
                nutrients = Nutrients(kcal = -1.0),
            )

        assertThat(violations)
            .containsExactly(
                FoodViolation.NAME_TOO_LONG,
                FoodViolation.BRAND_TOO_LONG,
                FoodViolation.INVALID_REFERENCE_QUANTITY,
                FoodViolation.INVALID_NUTRIENT,
            ).inOrder()
    }

    @Test
    fun `should accept every reference unit when the rest is valid`() {
        ReferenceUnit.values().forEach { unit ->
            assertThat(validate(unit = unit)).isEmpty()
        }
    }
}
