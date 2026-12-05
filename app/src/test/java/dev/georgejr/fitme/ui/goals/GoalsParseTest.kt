package dev.georgejr.fitme.ui.goals

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import org.junit.Test

class GoalsParseTest {
    @Test
    fun `should treat blank fields as zero`() {
        val result = parseGoals(emptyMap())

        assertThat(result).isInstanceOf(GoalsParseResult.Valid::class.java)
        assertThat((result as GoalsParseResult.Valid).nutrients).isEqualTo(Nutrients.ZERO)
    }

    @Test
    fun `should accept comma and dot as decimal marks`() {
        val result = parseGoals(
            mapOf(
                Nutrient.KCAL to "2300",
                Nutrient.PROTEIN to "91,5",
                Nutrient.SODIUM to "2300.5",
            ),
        )

        val nutrients = (result as GoalsParseResult.Valid).nutrients
        assertThat(nutrients.kcal).isWithin(1e-9).of(2300.0)
        assertThat(nutrients.proteinG).isWithin(1e-9).of(91.5)
        assertThat(nutrients.sodiumMg).isWithin(1e-9).of(2300.5)
    }

    @Test
    fun `should reject a non-numeric field`() {
        val result = parseGoals(mapOf(Nutrient.KCAL to "abc"))

        assertThat(result).isEqualTo(GoalsParseResult.Invalid(GoalError.INVALID_NUMBER))
    }

    @Test
    fun `should reject a negative field`() {
        val result = parseGoals(mapOf(Nutrient.CARBS to "-1"))

        assertThat(result).isEqualTo(GoalsParseResult.Invalid(GoalError.NEGATIVE))
    }

    @Test
    fun `should map every field to its nutrient`() {
        val result = parseGoals(
            Nutrient.values().associateWith { "1" },
        )

        assertThat((result as GoalsParseResult.Valid).nutrients).isEqualTo(
            Nutrients(kcal = 1.0, proteinG = 1.0, carbsG = 1.0, fatTotalG = 1.0, fatSaturatedG = 1.0, fatPolyG = 1.0, fatMonoG = 1.0, sodiumMg = 1.0),
        )
    }
}
