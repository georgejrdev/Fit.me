package dev.georgejr.fitme.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import dev.georgejr.fitme.data.local.entity.MealItemEntity
import kotlinx.coroutines.flow.Flow

/** Persistence for the foods inside a meal. */
@Dao
interface MealItemDao {
    @Query("SELECT * FROM meal_item WHERE meal_id = :mealId ORDER BY created_at")
    fun observeByMeal(mealId: Long): Flow<List<MealItemEntity>>

    @Query("SELECT * FROM meal_item WHERE meal_id = :mealId ORDER BY created_at")
    suspend fun itemsForMeal(mealId: Long): List<MealItemEntity>

    @Insert
    suspend fun insertAll(items: List<MealItemEntity>): List<Long>

    @Update
    suspend fun update(item: MealItemEntity)

    @Query("DELETE FROM meal_item WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM meal_item WHERE meal_id = :mealId")
    suspend fun deleteByMeal(mealId: Long)
}
