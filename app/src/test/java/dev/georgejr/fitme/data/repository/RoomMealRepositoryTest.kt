package dev.georgejr.fitme.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.entity.FoodEntity
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class RoomMealRepositoryTest {
    private lateinit var database: FitMeDatabase
    private lateinit var repository: RoomMealRepository

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FitMeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomMealRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should persist a meal with its items and expose the day with computed totals`() = runBlocking<Unit> {
        val foodId = seedFood()
        val id = repository.saveMeal(meal(), listOf(item(foodId, quantity = 150.0), item(foodId, quantity = 50.0)))

        val day = repository.observeDay(DATE).first()

        assertThat(id).isGreaterThan(0L)
        assertThat(day).hasSize(1)
        assertThat(day.single().items).hasSize(2)
        val total = NutritionCalculator.dayTotal(day)
        assertThat(total.kcal).isWithin(1e-9).of(260.0)
    }

    @Test
    fun `should refuse a meal with no items and leave no row`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.saveMeal(meal(), emptyList()) }
        }

        assertThat(runBlocking { repository.observeDay(DATE).first() }).isEmpty()
    }

    @Test
    fun `should refuse a meal with an invalid quantity and leave no row`() {
        val foodId = runBlocking { seedFood() }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.saveMeal(meal(), listOf(item(foodId, quantity = 0.0))) }
        }

        assertThat(runBlocking { repository.observeDay(DATE).first() }).isEmpty()
    }

    @Test
    fun `should remove the meal and its items when the meal is deleted`() = runBlocking<Unit> {
        val foodId = seedFood()
        val id = repository.saveMeal(meal(), listOf(item(foodId), item(foodId)))

        repository.deleteMeal(id)

        assertThat(repository.observeDay(DATE).first()).isEmpty()
        assertThat(database.mealItemDao().itemsForMeal(id)).isEmpty()
    }

    @Test
    fun `should replace the items when an existing meal is saved again`() = runBlocking<Unit> {
        val foodId = seedFood()
        val id = repository.saveMeal(meal(), listOf(item(foodId), item(foodId), item(foodId)))

        repository.saveMeal(meal(id = id), listOf(item(foodId, quantity = 200.0)))

        val stored = repository.mealWithItems(id)
        assertThat(stored?.items).hasSize(1)
        assertThat(stored?.items?.single()?.quantity).isWithin(1e-9).of(200.0)
    }

    @Test
    fun `should keep other days untouched when a meal is saved`() = runBlocking<Unit> {
        val foodId = seedFood()
        repository.saveMeal(meal(date = DATE.minusDays(1)), listOf(item(foodId)))

        repository.saveMeal(meal(date = DATE), listOf(item(foodId)))

        assertThat(repository.observeDay(DATE.minusDays(1)).first()).hasSize(1)
        assertThat(repository.observeDay(DATE).first()).hasSize(1)
    }

    @Test
    fun `should return null when the meal does not exist`() = runBlocking<Unit> {
        assertThat(repository.mealWithItems(999L)).isNull()
    }

    private fun meal(
        id: Long = 0,
        date: LocalDate = DATE,
    ): Meal = Meal(
        id = id,
        localDate = date,
        type = MealType.LUNCH,
        createdAt = CREATED_AT,
        updatedAt = CREATED_AT,
    )

    private suspend fun seedFood(): Long = database.foodDao().insert(
        FoodEntity(
            name = "Arroz",
            referenceQuantity = 100.0,
            unit = "GRAM",
            kcal = 130.0,
            archived = false,
            createdAt = CREATED_AT.toEpochMilli(),
            updatedAt = CREATED_AT.toEpochMilli(),
        ),
    )

    private fun item(
        foodId: Long,
        quantity: Double = 100.0,
    ): MealItem = MealItem(
        mealId = 0,
        foodId = foodId,
        snapshot = MealItemSnapshot(
            foodName = "Arroz",
            unit = ReferenceUnit.GRAM,
            referenceQuantity = 100.0,
            nutrients = Nutrients(kcal = 130.0),
        ),
        quantity = quantity,
        createdAt = CREATED_AT,
    )

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
    }
}
