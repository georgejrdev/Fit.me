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
 *
 * [databaseFactory] exists for tests and for the forced-failure case (AC-24). The `init` block
 * opens the database eagerly so a failed migration becomes a startup failure the UI can explain,
 * instead of an exception on the first screen. Room's default is fail-closed: there is no
 * `fallbackToDestructiveMigration`, so a failed open leaves the database file untouched (D67).
 *
 * A failed open closes the connection before rethrowing, so a retry does not leak a SQLite handle.
 */
class AppContainer(
    context: Context,
    databaseFactory: (Context) -> FitMeDatabase = ::createDatabase,
) {
    private val database: FitMeDatabase = databaseFactory(context)

    init {
        try {
            database.openHelper.writableDatabase
        } catch (error: Exception) {
            runCatching { database.close() }
            throw error
        }
    }

    val foodRepository: FoodRepository = RoomFoodRepository(database)

    val mealRepository: MealRepository = RoomMealRepository(database)

    val goalRepository: GoalRepository = RoomGoalRepository(database)

    val preferenceRepository: PreferenceRepository = RoomPreferenceRepository(database)

    /** Releases the SQLite connection; only a failed container is closed by the application. */
    fun close() {
        database.close()
    }
}

private fun createDatabase(context: Context): FitMeDatabase = Room
    .databaseBuilder(context.applicationContext, FitMeDatabase::class.java, FitMeDatabase.NAME)
    .build()
