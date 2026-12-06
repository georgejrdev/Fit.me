package dev.georgejr.fitme.data

import dev.georgejr.fitme.domain.model.DailyGoal
import dev.georgejr.fitme.domain.model.Nutrients
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Daily goals versioned by their effective date (D29). */
interface GoalRepository {
    fun observeGoals(): Flow<List<DailyGoal>>

    /** The goal in effect on [date], or null when no goal was ever set. */
    suspend fun goalFor(date: LocalDate): DailyGoal?

    /** Saves the goals effective from [effectiveFrom], replacing an existing goal for that date. */
    suspend fun save(nutrients: Nutrients, effectiveFrom: LocalDate): Long
}
