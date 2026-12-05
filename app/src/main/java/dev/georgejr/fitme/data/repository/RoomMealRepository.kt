package dev.georgejr.fitme.data.repository

import androidx.room.withTransaction
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.toDomain
import dev.georgejr.fitme.data.local.toEntity
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.validation.QuantityValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

internal class RoomMealRepository(
    private val database: FitMeDatabase,
) : MealRepository {
    private val mealDao = database.mealDao()
    private val itemDao = database.mealItemDao()

    override fun observeDay(date: LocalDate): Flow<List<MealWithItems>> = mealDao
        .observeByDate(date.toString())
        .map { meals -> meals.map { it.toDomain() } }

    override suspend fun mealWithItems(id: Long): MealWithItems? = mealDao.withItems(id)?.toDomain()

    override suspend fun saveMeal(meal: Meal, items: List<MealItem>): Long = database.withTransaction {
        require(items.isNotEmpty()) { "A meal needs at least one item" }
        require(items.all { QuantityValidator.isValid(it.quantity) }) {
            "Every item quantity must be finite and greater than zero"
        }

        val mealId = if (meal.id == 0L) {
            mealDao.insert(meal.toEntity())
        } else {
            mealDao.update(meal.toEntity())
            meal.id
        }

        itemDao.deleteByMeal(mealId)
        itemDao.insertAll(items.map { it.copy(mealId = mealId).toEntity() })

        mealId
    }

    override suspend fun deleteMeal(id: Long) {
        mealDao.deleteById(id)
    }
}
