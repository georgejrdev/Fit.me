package dev.georgejr.fitme.ui.food

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodViolation
import org.junit.Test

class FoodFormInputTest {
    @Test
    fun `should reject a blank name`() {
        val result = parse(name = "   ", kcal = "130")

        assertThat(result).isInstanceOf(FoodInputResult.Invalid::class.java)
        val invalid = result as FoodInputResult.Invalid
        assertThat(invalid.violations).containsExactly(FoodViolation.BLANK_NAME)
        assertThat(invalid.missingKcal).isFalse()
    }

    @Test
    fun `should require the kcal field`() {
        val result = parse(name = "Arroz", kcal = "")

        val invalid = result as FoodInputResult.Invalid
        assertThat(invalid.missingKcal).isTrue()
        assertThat(invalid.violations).isEmpty()
    }

    @Test
    fun `should reject a reference quantity that is zero or blank`() {
        for (quantity in listOf("", "0", "0,0")) {
            val invalid = parse(name = "Arroz", kcal = "130", referenceQuantity = quantity)
                as FoodInputResult.Invalid

            assertThat(invalid.violations).contains(FoodViolation.INVALID_REFERENCE_QUANTITY)
        }
    }

    @Test
    fun `should reject negative and non-numeric nutrients`() {
        for (text in listOf("-1", "abc", "1,2,3")) {
            val invalid = parse(name = "Arroz", kcal = text) as FoodInputResult.Invalid

            assertThat(invalid.violations).contains(FoodViolation.INVALID_NUTRIENT)
        }
    }

    @Test
    fun `should default the blank nutrients to zero and trim the name`() {
        val valid = parse(name = "  Arroz  ", kcal = "130") as FoodInputResult.Valid

        assertThat(valid.input.name).isEqualTo("Arroz")
        assertThat(valid.input.brand).isNull()
        assertThat(valid.input.referenceQuantity).isEqualTo(100.0)
        assertThat(valid.input.nutrients.kcal).isEqualTo(130.0)
        assertThat(valid.input.nutrients.proteinG).isEqualTo(0.0)
        assertThat(valid.input.nutrients.sodiumMg).isEqualTo(0.0)
    }

    @Test
    fun `should accept comma and dot as decimal marks`() {
        val comma = parse(name = "Arroz", kcal = "130", protein = "2,8") as FoodInputResult.Valid
        val dot = parse(name = "Arroz", kcal = "130", protein = "2.8") as FoodInputResult.Valid

        assertThat(comma.input.nutrients.proteinG).isEqualTo(2.8)
        assertThat(dot.input.nutrients.proteinG).isEqualTo(2.8)
    }

    @Test
    fun `should keep the brand and the chosen unit`() {
        val valid = parse(
            name = "Leite",
            kcal = "60",
            brand = "  Italac ",
            referenceQuantity = "200",
            unit = ReferenceUnit.MILLILITRE,
        ) as FoodInputResult.Valid

        assertThat(valid.input.brand).isEqualTo("Italac")
        assertThat(valid.input.unit).isEqualTo(ReferenceUnit.MILLILITRE)
        assertThat(valid.input.referenceQuantity).isEqualTo(200.0)
    }

    private fun parse(
        name: String,
        kcal: String,
        brand: String = "",
        referenceQuantity: String = "100",
        unit: ReferenceUnit = ReferenceUnit.GRAM,
        protein: String = "",
    ): FoodInputResult {
        val nutrients = Nutrient.entries.associateWith { nutrient ->
            when (nutrient) {
                Nutrient.KCAL -> kcal
                Nutrient.PROTEIN -> protein
                else -> ""
            }
        }

        return parseFoodInput(
            name = name,
            brand = brand,
            referenceQuantity = referenceQuantity,
            unit = unit,
            nutrientTexts = nutrients,
        )
    }
}
