package dev.georgejr.fitme.domain.nutrition

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class NutritionCalculatorTest {
    private val tolerance = 1e-9
    private val fixedInstant = Instant.parse("2026-12-04T10:00:00Z")
    private val fixedDate = LocalDate.parse("2026-12-04")

    private fun snapshot(
        referenceQuantity: Double = 100.0,
        nutrients: Nutrients = Nutrients(kcal = 250.0, proteinG = 10.0),
    ) = MealItemSnapshot(
        foodName = "Rice",
        unit = ReferenceUnit.GRAM,
        referenceQuantity = referenceQuantity,
        nutrients = nutrients,
    )

    private fun item(
        quantity: Double,
        snapshot: MealItemSnapshot = snapshot(),
        id: Long = 1,
        mealId: Long = 1,
    ) = MealItem(
        id = id,
        mealId = mealId,
        foodId = 1,
        snapshot = snapshot,
        quantity = quantity,
        createdAt = fixedInstant,
    )

    private fun meal(
        id: Long = 1,
        items: List<MealItem>,
    ) = MealWithItems(
        meal =
        Meal(
            id = id,
            localDate = fixedDate,
            type = MealType.LUNCH,
            createdAt = fixedInstant,
            updatedAt = fixedInstant,
        ),
        items = items,
    )

    private fun assertZero(nutrients: Nutrients) {
        assertThat(nutrients.kcal).isWithin(tolerance).of(0.0)
        assertThat(nutrients.proteinG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.carbsG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.fatTotalG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.fatSaturatedG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.fatPolyG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.fatMonoG).isWithin(tolerance).of(0.0)
        assertThat(nutrients.sodiumMg).isWithin(tolerance).of(0.0)
    }

    @Test
    fun `should scale calories and protein when quantity differs from reference`() {
        val mealItemSnapshot =
            snapshot(
                referenceQuantity = 100.0,
                nutrients = Nutrients(kcal = 250.0, proteinG = 10.0),
            )

        val result = NutritionCalculator.itemNutrients(quantity = 150.0, snapshot = mealItemSnapshot)

        assertThat(result.kcal).isWithin(tolerance).of(375.0)
        assertThat(result.proteinG).isWithin(tolerance).of(15.0)
    }

    @Test
    fun `should return the scaled item when the meal has one item`() {
        val items =
            listOf(
                item(
                    quantity = 200.0,
                    snapshot = snapshot(referenceQuantity = 100.0, nutrients = Nutrients(kcal = 250.0)),
                ),
            )

        val total = NutritionCalculator.mealTotal(items)

        assertThat(total.kcal).isWithin(tolerance).of(500.0)
    }

    @Test
    fun `should sum every item when the meal has multiple items`() {
        val items =
            listOf(
                item(quantity = 100.0, snapshot = snapshot(nutrients = Nutrients(kcal = 100.0)), id = 1),
                item(quantity = 200.0, snapshot = snapshot(nutrients = Nutrients(kcal = 100.0)), id = 2),
            )

        val total = NutritionCalculator.mealTotal(items)

        assertThat(total.kcal).isWithin(tolerance).of(300.0)
    }

    @Test
    fun `should return zero when the meal has no items`() {
        val total = NutritionCalculator.mealTotal(emptyList())

        assertZero(total)
    }

    @Test
    fun `should return zero when the day has no meals`() {
        val total = NutritionCalculator.dayTotal(emptyList())

        assertZero(total)
    }

    @Test
    fun `should sum every meal when the day has multiple meals`() {
        val meals =
            listOf(
                meal(
                    id = 1,
                    items =
                    listOf(
                        item(
                            quantity = 100.0,
                            snapshot = snapshot(nutrients = Nutrients(kcal = 100.0)),
                            mealId = 1,
                        ),
                    ),
                ),
                meal(
                    id = 2,
                    items =
                    listOf(
                        item(
                            quantity = 50.0,
                            snapshot = snapshot(nutrients = Nutrients(kcal = 100.0)),
                            mealId = 2,
                        ),
                    ),
                ),
            )

        val total = NutritionCalculator.dayTotal(meals)

        assertThat(total.kcal).isWithin(tolerance).of(150.0)
    }

    @Test
    fun `should throw when quantity is zero`() {
        val mealItemSnapshot = snapshot()

        assertThrows(IllegalArgumentException::class.java) {
            NutritionCalculator.itemNutrients(quantity = 0.0, snapshot = mealItemSnapshot)
        }
    }

    @Test
    fun `should throw when quantity is negative`() {
        val mealItemSnapshot = snapshot()

        assertThrows(IllegalArgumentException::class.java) {
            NutritionCalculator.itemNutrients(quantity = -1.0, snapshot = mealItemSnapshot)
        }
    }

    @Test
    fun `should throw when quantity is NaN`() {
        val mealItemSnapshot = snapshot()

        assertThrows(IllegalArgumentException::class.java) {
            NutritionCalculator.itemNutrients(quantity = Double.NaN, snapshot = mealItemSnapshot)
        }
    }

    @Test
    fun `should throw when reference quantity is zero`() {
        val mealItemSnapshot = snapshot(referenceQuantity = 0.0)

        assertThrows(IllegalArgumentException::class.java) {
            NutritionCalculator.itemNutrients(quantity = 100.0, snapshot = mealItemSnapshot)
        }
    }
}
