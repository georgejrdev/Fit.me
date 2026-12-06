package dev.georgejr.fitme.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class NutrientsTest {
    private val tolerance = 1e-9

    private fun nutrients(
        kcal: Double = 0.0,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatTotalG: Double = 0.0,
        fatSaturatedG: Double = 0.0,
        fatPolyG: Double = 0.0,
        fatMonoG: Double = 0.0,
        sodiumMg: Double = 0.0,
    ) = Nutrients(
        kcal = kcal,
        proteinG = proteinG,
        carbsG = carbsG,
        fatTotalG = fatTotalG,
        fatSaturatedG = fatSaturatedG,
        fatPolyG = fatPolyG,
        fatMonoG = fatMonoG,
        sodiumMg = sodiumMg,
    )

    @Test
    fun `should add every nutrient component-wise when two nutrients are added`() {
        val left = nutrients(kcal = 100.0, proteinG = 10.0, carbsG = 20.0, sodiumMg = 50.0)
        val right = nutrients(kcal = 50.0, proteinG = 5.0, carbsG = 10.0, sodiumMg = 25.0)

        val sum = left + right

        assertThat(sum.kcal).isWithin(tolerance).of(150.0)
        assertThat(sum.proteinG).isWithin(tolerance).of(15.0)
        assertThat(sum.carbsG).isWithin(tolerance).of(30.0)
        assertThat(sum.sodiumMg).isWithin(tolerance).of(75.0)
    }

    @Test
    fun `should return the other nutrients when zero is added`() {
        val original = nutrients(kcal = 250.0, proteinG = 10.0, carbsG = 30.0, sodiumMg = 200.0)

        val sum = Nutrients.ZERO + original

        assertThat(sum.kcal).isWithin(tolerance).of(250.0)
        assertThat(sum.proteinG).isWithin(tolerance).of(10.0)
        assertThat(sum.carbsG).isWithin(tolerance).of(30.0)
        assertThat(sum.sodiumMg).isWithin(tolerance).of(200.0)
    }

    @Test
    fun `should return the same nutrients when multiplied by one`() {
        val original = nutrients(kcal = 250.0, proteinG = 10.0, carbsG = 30.0, sodiumMg = 200.0)

        val scaled = original * 1.0

        assertThat(scaled.kcal).isWithin(tolerance).of(250.0)
        assertThat(scaled.proteinG).isWithin(tolerance).of(10.0)
        assertThat(scaled.carbsG).isWithin(tolerance).of(30.0)
        assertThat(scaled.sodiumMg).isWithin(tolerance).of(200.0)
    }

    @Test
    fun `should return zero when multiplied by zero`() {
        val original = nutrients(kcal = 250.0, proteinG = 10.0, carbsG = 30.0, sodiumMg = 200.0)

        val scaled = original * 0.0

        assertThat(scaled.kcal).isWithin(tolerance).of(0.0)
        assertThat(scaled.proteinG).isWithin(tolerance).of(0.0)
        assertThat(scaled.carbsG).isWithin(tolerance).of(0.0)
        assertThat(scaled.sodiumMg).isWithin(tolerance).of(0.0)
    }

    @Test
    fun `should scale every nutrient when multiplied by a non-integer factor`() {
        val original = nutrients(kcal = 250.0, proteinG = 10.0, carbsG = 30.0, sodiumMg = 200.0)

        val scaled = original * 1.5

        assertThat(scaled.kcal).isWithin(tolerance).of(375.0)
        assertThat(scaled.proteinG).isWithin(tolerance).of(15.0)
        assertThat(scaled.carbsG).isWithin(tolerance).of(45.0)
        assertThat(scaled.sodiumMg).isWithin(tolerance).of(300.0)
    }

    @Test
    fun `should return the matching field for every nutrient when amountOf is called`() {
        val nutrients =
            nutrients(
                kcal = 1.0,
                proteinG = 2.0,
                carbsG = 3.0,
                fatTotalG = 4.0,
                fatSaturatedG = 5.0,
                fatPolyG = 6.0,
                fatMonoG = 7.0,
                sodiumMg = 8.0,
            )

        assertThat(nutrients.amountOf(Nutrient.KCAL)).isWithin(tolerance).of(1.0)
        assertThat(nutrients.amountOf(Nutrient.PROTEIN)).isWithin(tolerance).of(2.0)
        assertThat(nutrients.amountOf(Nutrient.CARBS)).isWithin(tolerance).of(3.0)
        assertThat(nutrients.amountOf(Nutrient.FAT_TOTAL)).isWithin(tolerance).of(4.0)
        assertThat(nutrients.amountOf(Nutrient.FAT_SATURATED)).isWithin(tolerance).of(5.0)
        assertThat(nutrients.amountOf(Nutrient.FAT_POLY)).isWithin(tolerance).of(6.0)
        assertThat(nutrients.amountOf(Nutrient.FAT_MONO)).isWithin(tolerance).of(7.0)
        assertThat(nutrients.amountOf(Nutrient.SODIUM)).isWithin(tolerance).of(8.0)
    }

    @Test
    fun `should be non-negative finite when every value is valid`() {
        val nutrients = nutrients(kcal = 250.0, proteinG = 10.0, sodiumMg = 0.0)

        assertThat(nutrients.isNonNegativeFinite).isTrue()
    }

    @Test
    fun `should not be non-negative finite when a value is negative`() {
        val nutrients = nutrients(kcal = 250.0, proteinG = -1.0)

        assertThat(nutrients.isNonNegativeFinite).isFalse()
    }

    @Test
    fun `should not be non-negative finite when a value is NaN`() {
        val nutrients = nutrients(kcal = Double.NaN)

        assertThat(nutrients.isNonNegativeFinite).isFalse()
    }

    @Test
    fun `should not be non-negative finite when a value is infinite`() {
        val nutrients = nutrients(sodiumMg = Double.POSITIVE_INFINITY)

        assertThat(nutrients.isNonNegativeFinite).isFalse()
    }
}
