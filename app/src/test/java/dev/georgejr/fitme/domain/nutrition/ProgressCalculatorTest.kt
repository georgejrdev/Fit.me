package dev.georgejr.fitme.domain.nutrition

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import org.junit.Test

class ProgressCalculatorTest {
    private val tolerance = 1e-9

    @Test
    fun `should have no goal when goal is null`() {
        val progress = NutrientProgress(nutrient = Nutrient.KCAL, consumed = 500.0, goal = null)

        assertThat(progress.hasGoal).isFalse()
        assertThat(progress.ratio).isNull()
        assertThat(progress.isExceeded).isFalse()
    }

    @Test
    fun `should have no goal when goal is zero`() {
        val progress = NutrientProgress(nutrient = Nutrient.KCAL, consumed = 500.0, goal = 0.0)

        assertThat(progress.hasGoal).isFalse()
        assertThat(progress.ratio).isNull()
        assertThat(progress.isExceeded).isFalse()
    }

    @Test
    fun `should have ratio one and not be exceeded when consumed equals goal`() {
        val progress = NutrientProgress(nutrient = Nutrient.KCAL, consumed = 2000.0, goal = 2000.0)

        assertThat(progress.ratio).isWithin(tolerance).of(1.0)
        assertThat(progress.isExceeded).isFalse()
    }

    @Test
    fun `should be exceeded when consumed is above goal`() {
        val progress = NutrientProgress(nutrient = Nutrient.KCAL, consumed = 2001.0, goal = 2000.0)

        assertThat(progress.isExceeded).isTrue()
    }

    @Test
    fun `should not be exceeded when consumed is below goal`() {
        val progress = NutrientProgress(nutrient = Nutrient.KCAL, consumed = 1999.0, goal = 2000.0)

        assertThat(progress.isExceeded).isFalse()
    }

    @Test
    fun `should return one entry per nutrient in enum order when building progress`() {
        val consumed = Nutrients()
        val goals = Nutrients()

        val result = ProgressCalculator.progress(consumed = consumed, goals = goals)

        assertThat(result.map { it.nutrient })
            .containsExactlyElementsIn(Nutrient.values().toList())
            .inOrder()
    }

    @Test
    fun `should map every zero goal to null when building progress`() {
        val consumed = Nutrients(kcal = 500.0)
        val goals = Nutrients()

        val result = ProgressCalculator.progress(consumed = consumed, goals = goals)
        val kcalProgress = result.first { it.nutrient == Nutrient.KCAL }

        assertThat(result.all { it.goal == null }).isTrue()
        assertThat(kcalProgress.ratio).isNull()
        assertThat(kcalProgress.isExceeded).isFalse()
    }

    @Test
    fun `should map a positive goal when building progress`() {
        val consumed = Nutrients(kcal = 500.0)
        val goals = Nutrients(kcal = 2000.0)

        val kcalProgress =
            ProgressCalculator.progress(consumed = consumed, goals = goals)
                .first { it.nutrient == Nutrient.KCAL }

        assertThat(kcalProgress.goal).isWithin(tolerance).of(2000.0)
        assertThat(kcalProgress.ratio).isWithin(tolerance).of(0.25)
        assertThat(kcalProgress.isExceeded).isFalse()
    }

    @Test
    fun `should report a goal when at least one goal is positive`() {
        assertThat(ProgressCalculator.hasAnyGoal(Nutrients(kcal = 2000.0))).isTrue()
    }

    @Test
    fun `should report no goal when goals are null`() {
        assertThat(ProgressCalculator.hasAnyGoal(null)).isFalse()
    }

    @Test
    fun `should report no goal when all goals are zero`() {
        assertThat(ProgressCalculator.hasAnyGoal(Nutrients())).isFalse()
    }

    @Test
    fun `should report all goals unset when goals are null`() {
        assertThat(ProgressCalculator.allGoalsUnset(null)).isTrue()
    }

    @Test
    fun `should report all goals unset when all goals are zero`() {
        assertThat(ProgressCalculator.allGoalsUnset(Nutrients())).isTrue()
    }

    @Test
    fun `should report goals are not all unset when one goal is positive`() {
        assertThat(ProgressCalculator.allGoalsUnset(Nutrients(proteinG = 150.0))).isFalse()
    }
}
