package dev.georgejr.fitme.data.repository

import dev.georgejr.fitme.data.GoalRepository
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.toDomain
import dev.georgejr.fitme.data.local.toEntity
import dev.georgejr.fitme.domain.model.DailyGoal
import dev.georgejr.fitme.domain.model.Nutrients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

internal class RoomGoalRepository(
    private val database: FitMeDatabase,
) : GoalRepository {
    private val dao = database.goalDao()

    override fun observeGoals(): Flow<List<DailyGoal>> = dao.observeAll().map { goals ->
        goals.map { it.toDomain() }
    }

    override suspend fun goalFor(date: LocalDate): DailyGoal? = dao.latestOnOrBefore(date.toString())?.toDomain()

    override suspend fun save(nutrients: Nutrients, effectiveFrom: LocalDate): Long {
        require(nutrients.isNonNegativeFinite) { "Goals must be finite and non-negative" }

        return dao.upsert(DailyGoal(effectiveFrom = effectiveFrom, nutrients = nutrients).toEntity())
    }
}
