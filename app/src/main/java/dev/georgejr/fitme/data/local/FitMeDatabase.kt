package dev.georgejr.fitme.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.georgejr.fitme.data.local.dao.FoodDao
import dev.georgejr.fitme.data.local.dao.GoalDao
import dev.georgejr.fitme.data.local.dao.MealDao
import dev.georgejr.fitme.data.local.dao.MealItemDao
import dev.georgejr.fitme.data.local.dao.PreferenceDao
import dev.georgejr.fitme.data.local.entity.FoodEntity
import dev.georgejr.fitme.data.local.entity.GoalEntity
import dev.georgejr.fitme.data.local.entity.MealEntity
import dev.georgejr.fitme.data.local.entity.MealItemEntity
import dev.georgejr.fitme.data.local.entity.PreferenceEntity

/**
 * The single on-device database.
 *
 * Schema v1 is exported to `app/schemas` and must be committed: migrations are tested against it.
 */
@Database(
    entities = [
        FoodEntity::class,
        MealEntity::class,
        MealItemEntity::class,
        GoalEntity::class,
        PreferenceEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FitMeDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao

    abstract fun mealDao(): MealDao

    abstract fun mealItemDao(): MealItemDao

    abstract fun goalDao(): GoalDao

    abstract fun preferenceDao(): PreferenceDao

    companion object {
        const val NAME = "fitme.db"
    }
}
