package dev.georgejr.fitme.data

import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealWithItems
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Meals of a local date, with their items. */
interface MealRepository {
    fun observeDay(date: LocalDate): Flow<List<MealWithItems>>

    suspend fun mealWithItems(id: Long): MealWithItems?

    /**
     * Inserts a new meal when [meal] has id 0, otherwise replaces the meal and its items.
     *
     * The write is transactional: either the meal and every item are stored, or nothing is.
     * Throws when [items] is empty (D42) or any quantity is invalid (D41).
     */
    suspend fun saveMeal(meal: Meal, items: List<MealItem>): Long

    /** Deletes the meal and cascades to its items (AC-5). */
    suspend fun deleteMeal(id: Long)
}
