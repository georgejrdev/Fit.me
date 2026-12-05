package dev.georgejr.fitme.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.georgejr.fitme.data.local.entity.MealEntity
import dev.georgejr.fitme.data.local.relation.MealWithItemsEntity
import kotlinx.coroutines.flow.Flow

/** Persistence for meals of a local date. */
@Dao
interface MealDao {
    @Transaction
    @Query("SELECT * FROM meal WHERE local_date = :date ORDER BY created_at")
    fun observeByDate(date: String): Flow<List<MealWithItemsEntity>>

    @Transaction
    @Query("SELECT * FROM meal WHERE local_date = :date ORDER BY created_at")
    suspend fun mealsByDate(date: String): List<MealWithItemsEntity>

    @Query("SELECT * FROM meal WHERE id = :id")
    suspend fun findById(id: Long): MealEntity?

    @Transaction
    @Query("SELECT * FROM meal WHERE id = :id")
    suspend fun withItems(id: Long): MealWithItemsEntity?

    @Insert
    suspend fun insert(meal: MealEntity): Long

    @Update
    suspend fun update(meal: MealEntity)

    @Query("DELETE FROM meal WHERE id = :id")
    suspend fun deleteById(id: Long)
}
