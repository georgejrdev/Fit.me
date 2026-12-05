package dev.georgejr.fitme.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.georgejr.fitme.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

/**
 * Persistence for goals versioned by their effective date.
 *
 * There is at most one goal per date; saving the same date again replaces the previous row.
 */
@Dao
interface GoalDao {
    @Query("SELECT * FROM goal ORDER BY effective_from DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goal WHERE effective_from <= :date ORDER BY effective_from DESC LIMIT 1")
    suspend fun latestOnOrBefore(date: String): GoalEntity?

    @Query("SELECT * FROM goal WHERE effective_from = :date LIMIT 1")
    suspend fun findByDate(date: String): GoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: GoalEntity): Long

    @Query("DELETE FROM goal WHERE id = :id")
    suspend fun deleteById(id: Long)
}
