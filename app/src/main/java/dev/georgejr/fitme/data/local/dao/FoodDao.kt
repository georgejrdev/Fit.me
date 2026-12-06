package dev.georgejr.fitme.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import dev.georgejr.fitme.data.local.entity.FoodEntity
import dev.georgejr.fitme.data.local.entity.MealItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Persistence for the user's own food catalog.
 *
 * Accent and case insensitive matching and recent-use ordering are done in memory by
 * `FoodSearch`, because SQLite's `lower()` is ASCII-only.
 */
@Dao
interface FoodDao {
    @Query("SELECT * FROM food ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food ORDER BY name COLLATE NOCASE")
    suspend fun findAll(): List<FoodEntity>

    @Query("SELECT * FROM food WHERE id = :id")
    suspend fun findById(id: Long): FoodEntity?

    @Query("SELECT * FROM food WHERE id IN (:ids)")
    suspend fun findByIds(ids: List<Long>): List<FoodEntity>

    @Insert
    suspend fun insert(food: FoodEntity): Long

    @Update
    suspend fun update(food: FoodEntity)

    @Query("UPDATE food SET archived = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long)

    @Query("UPDATE food SET last_used_at = :usedAt WHERE id = :id")
    suspend fun touchLastUsed(id: Long, usedAt: Long)

    /** How many meal items reference [foodId]; drives the archive warning. */
    @Query("SELECT COUNT(*) FROM meal_item WHERE food_id = :foodId")
    suspend fun usageCount(foodId: Long): Int

    @Query("SELECT DISTINCT meal_id FROM meal_item WHERE food_id = :foodId")
    suspend fun mealIdsUsing(foodId: Long): List<Long>

    @Query("SELECT * FROM meal_item WHERE food_id = :foodId")
    suspend fun itemsUsing(foodId: Long): List<MealItemEntity>
}
