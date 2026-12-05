package dev.georgejr.fitme.ui.home

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import org.junit.Test

class PinsTest {
    @Test
    fun `should pin the first nutrient`() {
        val change = togglePinIn(emptyList(), Nutrient.PROTEIN)

        assertThat(change).isEqualTo(PinChange.Updated(listOf(Nutrient.PROTEIN)))
    }

    @Test
    fun `should pin a second nutrient after the first`() {
        val change = togglePinIn(listOf(Nutrient.PROTEIN), Nutrient.SODIUM)

        assertThat(change).isEqualTo(
            PinChange.Updated(listOf(Nutrient.PROTEIN, Nutrient.SODIUM)),
        )
    }

    @Test
    fun `should refuse a third nutrient and keep the previous two`() {
        val change = togglePinIn(listOf(Nutrient.PROTEIN, Nutrient.CARBS), Nutrient.SODIUM)

        assertThat(change).isEqualTo(PinChange.LimitReached)
    }

    @Test
    fun `should unpin an already pinned nutrient and keep the order`() {
        val change = togglePinIn(listOf(Nutrient.PROTEIN, Nutrient.CARBS), Nutrient.PROTEIN)

        assertThat(change).isEqualTo(PinChange.Updated(listOf(Nutrient.CARBS)))
    }
}
