package dev.georgejr.fitme.domain.validation

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Test
import java.time.Instant

class MealValidatorTest {
    private val fixedInstant = Instant.parse("2026-12-04T10:00:00Z")

    private fun item(
        quantity: Double,
        id: Long = 1,
    ) = MealItem(
        id = id,
        mealId = 1,
        foodId = 1,
        snapshot = MealItemSnapshot("Rice", ReferenceUnit.GRAM, 100.0, Nutrients(kcal = 100.0)),
        quantity = quantity,
        createdAt = fixedInstant,
    )

    @Test
    fun `should report empty when the meal has no items`() {
        val violations = MealValidator.validate(emptyList())

        assertThat(violations).containsExactly(MealViolation.EMPTY)
    }

    @Test
    fun `should report invalid quantity when an item has zero quantity`() {
        val violations = MealValidator.validate(listOf(item(quantity = 0.0)))

        assertThat(violations).containsExactly(MealViolation.INVALID_QUANTITY)
    }

    @Test
    fun `should report invalid quantity when one of several items is invalid`() {
        val violations =
            MealValidator.validate(
                listOf(
                    item(quantity = 100.0, id = 1),
                    item(quantity = -1.0, id = 2),
                ),
            )

        assertThat(violations).containsExactly(MealViolation.INVALID_QUANTITY)
    }

    @Test
    fun `should report no violations when every item has a valid quantity`() {
        val violations =
            MealValidator.validate(
                listOf(
                    item(quantity = 100.0, id = 1),
                    item(quantity = 0.001, id = 2),
                ),
            )

        assertThat(violations).isEmpty()
    }
}
