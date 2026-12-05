package dev.georgejr.fitme.data

import dev.georgejr.fitme.domain.model.Food
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** The user's own food catalog. There is no external source. */
interface FoodRepository {
    /** Emits the whole catalog, archived foods included; callers filter with `FoodSearch`. */
    fun observeCatalog(): Flow<List<Food>>

    suspend fun findById(id: Long): Food?

    /** Inserts or updates [food]. Throws when the food fails [dev.georgejr.fitme.domain.validation.FoodValidator]. */
    suspend fun save(food: Food): Long

    /** Archives instead of deleting, so history keeps working (D30). */
    suspend fun archive(id: Long, at: Instant)

    /** Records that the food was used now, so search orders it first (D46). */
    suspend fun markUsed(id: Long, at: Instant)

    /** How many meal items reference the food; the archive confirmation needs it. */
    suspend fun usageCount(foodId: Long): Int

    /** Foods with the same normalized name and brand, for the non-blocking duplicate warning (D47). */
    suspend fun findDuplicates(name: String, brand: String?): List<Food>

    /** Refreshes the snapshots of every item that uses [food], on user consent (D38). */
    suspend fun refreshSnapshots(food: Food): Int
}
