package dev.georgejr.fitme.domain.nutrition

import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients

/** Builds progress for the eight nutrients from consumed totals and goals. */
object ProgressCalculator {
    /**
     * Returns one entry per [Nutrient], in enum order.
     *
     * A goal of 0.0 maps to a null goal, meaning "no goal".
     */
    fun progress(
        consumed: Nutrients,
        goals: Nutrients,
    ): List<NutrientProgress> = Nutrient.values().map { nutrient ->
        val goal = goals.amountOf(nutrient)
        NutrientProgress(
            nutrient = nutrient,
            consumed = consumed.amountOf(nutrient),
            goal = if (goal > 0.0) goal else null,
        )
    }

    /** True when at least one nutrient has a positive goal. Null goals mean unset. */
    fun hasAnyGoal(goals: Nutrients?): Boolean = goals != null && Nutrient.values().any { goals.amountOf(it) > 0.0 }

    /** True when no nutrient has a positive goal. Null goals mean unset. */
    fun allGoalsUnset(goals: Nutrients?): Boolean = goals == null || Nutrient.values().all { goals.amountOf(it) <= 0.0 }
}
