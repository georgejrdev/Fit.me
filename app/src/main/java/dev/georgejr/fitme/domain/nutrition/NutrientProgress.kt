package dev.georgejr.fitme.domain.nutrition

import dev.georgejr.fitme.domain.model.Nutrient

/**
 * Progress of one nutrient against its goal.
 *
 * A null or non-positive goal means "no goal": there is no ratio and nothing is exceeded.
 */
data class NutrientProgress(
    val nutrient: Nutrient,
    val consumed: Double,
    val goal: Double?,
) {
    /** True when a positive goal exists. */
    val hasGoal: Boolean
        get() = goal != null && goal > 0.0

    /** Consumed divided by goal, or null when there is no goal. Never divides by zero. */
    val ratio: Double?
        get() {
            val goalValue = goal ?: return null
            return if (goalValue > 0.0) consumed / goalValue else null
        }

    /** True only when a goal exists and consumption is strictly above it. */
    val isExceeded: Boolean
        get() {
            val goalValue = goal ?: return false
            return goalValue > 0.0 && consumed > goalValue
        }
}
