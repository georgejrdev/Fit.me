package dev.georgejr.fitme.core

import android.content.Context
import androidx.room.Room
import dev.georgejr.fitme.data.FoodRepository
import dev.georgejr.fitme.data.GoalRepository
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.data.PreferenceRepository
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.repository.RoomFoodRepository
import dev.georgejr.fitme.data.repository.RoomGoalRepository
import dev.georgejr.fitme.data.repository.RoomMealRepository
import dev.georgejr.fitme.data.repository.RoomPreferenceRepository

/**
 * The manual dependency graph (D34).
 *
 * One instance lives in [dev.georgejr.fitme.FitMeApplication] and is passed down; no DI framework.
 */
class AppContainer(context: Context) {
    private val database: FitMeDatabase = Room
        .databaseBuilder(context.applicationContext, FitMeDatabase::class.java, FitMeDatabase.NAME)
        .build()

    val foodRepository: FoodRepository = RoomFoodRepository(database)

    val mealRepository: MealRepository = RoomMealRepository(database)

    val goalRepository: GoalRepository = RoomGoalRepository(database)

    val preferenceRepository: PreferenceRepository = RoomPreferenceRepository(database)
}
