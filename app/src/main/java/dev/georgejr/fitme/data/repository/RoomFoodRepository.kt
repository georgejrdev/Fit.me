package dev.georgejr.fitme.data.repository

import dev.georgejr.fitme.data.FoodRepository
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.toDomain
import dev.georgejr.fitme.data.local.toEntity
import dev.georgejr.fitme.data.local.withSnapshot
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.search.FoodSearch
import dev.georgejr.fitme.domain.validation.FoodValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

internal class RoomFoodRepository(
    private val database: FitMeDatabase,
) : FoodRepository {
    private val dao = database.foodDao()

    override fun observeCatalog(): Flow<List<Food>> = dao.observeAll().map { foods ->
        foods.map { it.toDomain() }
    }

    override suspend fun findById(id: Long): Food? = dao.findById(id)?.toDomain()

    override suspend fun save(food: Food): Long {
        val violations = FoodValidator.validate(
            name = food.name,
            brand = food.brand,
            referenceQuantity = food.referenceQuantity,
            unit = food.unit,
            nutrients = food.nutrients,
        )
        require(violations.isEmpty()) { "Invalid food $violations" }

        return if (food.id == 0L) {
            dao.insert(food.toEntity())
        } else {
            dao.update(food.toEntity())
            food.id
        }
    }

    override suspend fun archive(id: Long, at: Instant) {
        dao.archive(id, at.toEpochMilli())
    }

    override suspend fun markUsed(id: Long, at: Instant) {
        dao.touchLastUsed(id, at.toEpochMilli())
    }

    override suspend fun usageCount(foodId: Long): Int = dao.usageCount(foodId)

    override suspend fun findDuplicates(name: String, brand: String?): List<Food> {
        val normalizedName = FoodSearch.normalize(name)
        val normalizedBrand = FoodSearch.normalize(brand.orEmpty())

        return dao.findAll()
            .asSequence()
            .filter { !it.archived }
            .filter {
                FoodSearch.normalize(it.name) == normalizedName &&
                    FoodSearch.normalize(it.brand.orEmpty()) == normalizedBrand
            }
            .map { it.toDomain() }
            .toList()
    }

    override suspend fun refreshSnapshots(food: Food): Int {
        val items = dao.itemsUsing(food.id)
        val snapshot = MealItemSnapshot(
            foodName = food.name,
            unit = food.unit,
            referenceQuantity = food.referenceQuantity,
            nutrients = food.nutrients,
        )
        items.forEach { item ->
            database.mealItemDao().update(item.withSnapshot(snapshot))
        }

        return items.size
    }
}
