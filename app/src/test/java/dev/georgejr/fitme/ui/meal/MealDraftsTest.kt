package dev.georgejr.fitme.ui.meal

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Test
import java.time.Instant

class MealDraftsTest {
    @Test
    fun `should parse a comma or dot quantity`() {
        assertThat(parseQuantity("150")).isEqualTo(150.0)
        assertThat(parseQuantity("91,5")).isEqualTo(91.5)
        assertThat(parseQuantity("91.5")).isEqualTo(91.5)
        assertThat(parseQuantity(" 20 ")).isEqualTo(20.0)
    }

    @Test
    fun `should reject blank, zero, negative and non-numeric quantities`() {
        assertThat(parseQuantity("")).isNull()
        assertThat(parseQuantity("0")).isEqualTo(0.0)
        assertThat(parseQuantity("-1")).isEqualTo(-1.0)
        assertThat(parseQuantity("abc")).isNull()
        assertThat(parseQuantity("1,2,3")).isNull()
    }

    @Test
    fun `should build a draft that copies the food snapshot`() {
        val draft = draftOf(food(), key = 7, text = "50", createdAt = CREATED_AT)

        assertThat(draft).isNotNull()
        assertThat(draft!!.key).isEqualTo(7)
        assertThat(draft.foodId).isEqualTo(1)
        assertThat(draft.quantity).isEqualTo(50.0)
        assertThat(draft.snapshot.foodName).isEqualTo("Arroz")
        assertThat(draft.snapshot.unit).isEqualTo(ReferenceUnit.GRAM)
        assertThat(draft.snapshot.referenceQuantity).isEqualTo(100.0)
        assertThat(draft.snapshot.nutrients.kcal).isEqualTo(130.0)
    }

    @Test
    fun `should return null for an invalid quantity`() {
        assertThat(draftOf(food(), key = 1, text = "", createdAt = CREATED_AT)).isNull()
        assertThat(draftOf(food(), key = 1, text = "0", createdAt = CREATED_AT)).isNull()
        assertThat(draftOf(food(), key = 1, text = "-3", createdAt = CREATED_AT)).isNull()
    }

    @Test
    fun `should scale the totals by each quantity over its reference quantity`() {
        val draft = draftOf(food(), key = 1, text = "50", createdAt = CREATED_AT)!!

        val totals = totalsOf(listOf(draft))

        assertThat(totals.kcal).isWithin(1e-9).of(65.0)
        assertThat(totals.proteinG).isWithin(1e-9).of(1.4)
    }

    @Test
    fun `should total zero for an empty draft list`() {
        assertThat(totalsOf(emptyList())).isEqualTo(Nutrients.ZERO)
    }

    private fun food(): Food = Food(
        id = 1,
        name = "Arroz",
        brand = "Camil",
        referenceQuantity = 100.0,
        unit = ReferenceUnit.GRAM,
        nutrients = Nutrients(kcal = 130.0, proteinG = 2.8),
        createdAt = CREATED_AT,
        updatedAt = CREATED_AT,
    )

    private companion object {
        val CREATED_AT: Instant = Instant.parse("2026-12-05T12:00:00Z")
    }
}
