package dev.georgejr.fitme.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.toEntity
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.search.FoodSearch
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
class RoomFoodRepositoryTest {
    private lateinit var database: FitMeDatabase
    private lateinit var repository: RoomFoodRepository

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FitMeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomFoodRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should emit a saved food when the catalog is observed`() = runBlocking<Unit> {
        repository.save(food(name = "Arroz"))

        val catalog = repository.observeCatalog().first()

        assertThat(catalog).hasSize(1)
        assertThat(catalog.single().name).isEqualTo("Arroz")
        assertThat(catalog.single().nutrients.kcal).isWithin(1e-9).of(130.0)
    }

    @Test
    fun `should update the same row when a food with an id is saved`() = runBlocking<Unit> {
        val id = repository.save(food(name = "Arroz"))

        repository.save(food(id = id, name = "Arroz integral"))

        assertThat(repository.observeCatalog().first()).hasSize(1)
        assertThat(repository.findById(id)?.name).isEqualTo("Arroz integral")
    }

    @Test
    fun `should refuse to save a food with a negative nutrient when it is invalid`() {
        val invalid = food().copy(nutrients = Nutrients(kcal = -1.0))

        assertThrows(IllegalArgumentException::class.java) { runBlocking { repository.save(invalid) } }

        assertThat(runBlocking { repository.observeCatalog().first() }).isEmpty()
    }

    @Test
    fun `should find a duplicate when the accent differs from the stored name`() = runBlocking<Unit> {
        repository.save(food(name = "Café"))

        val duplicates = repository.findDuplicates("cafe", null)

        assertThat(duplicates.map { it.name }).containsExactly("Café")
    }

    @Test
    fun `should not report a duplicate when the brand differs`() = runBlocking<Unit> {
        repository.save(food(name = "Café", brand = "Pilão"))

        val duplicates = repository.findDuplicates("cafe", "Outra")

        assertThat(duplicates).isEmpty()
    }

    @Test
    fun `should not report archived foods as duplicates`() = runBlocking<Unit> {
        val id = repository.save(food(name = "Café"))
        repository.archive(id, NOW)

        assertThat(repository.findDuplicates("cafe", null)).isEmpty()
    }

    @Test
    fun `should move a used food to the front of the search result`() = runBlocking<Unit> {
        repository.save(food(name = "Aveia"))
        val coffeeId = repository.save(food(name = "Café"))
        repository.save(food(name = "Banana"))

        repository.markUsed(coffeeId, NOW)

        val sorted = FoodSearch.filterAndSort(repository.observeCatalog().first(), "")
        assertThat(sorted.first().name).isEqualTo("Café")
    }

    @Test
    fun `should count how many meal items use a food`() = runBlocking<Unit> {
        val foodId = repository.save(food())
        insertMealWith(items = listOf(item(foodId = foodId), item(foodId = foodId)))

        assertThat(repository.usageCount(foodId)).isEqualTo(2)
    }

    @Test
    fun `should refresh the snapshot of every item that uses the food`() = runBlocking<Unit> {
        val foodId = repository.save(food(name = "Arroz"))
        insertMealWith(items = listOf(item(foodId = foodId, mealId = 1)))

        val refreshed = repository.refreshSnapshots(food(id = foodId, name = "Arroz cozido", kcal = 128.0))

        val stored = database.mealItemDao().itemsForMeal(1).single()
        assertThat(refreshed).isEqualTo(1)
        assertThat(stored.foodName).isEqualTo("Arroz cozido")
        assertThat(stored.kcal).isWithin(1e-9).of(128.0)
    }

    private suspend fun insertMealWith(items: List<MealItem>) {
        val mealId = database.mealDao().insert(
            dev.georgejr.fitme.data.local.entity.MealEntity(
                localDate = DATE.toString(),
                type = "LUNCH",
                createdAt = CREATED_AT.toEpochMilli(),
                updatedAt = CREATED_AT.toEpochMilli(),
            ),
        )
        database.mealItemDao().insertAll(items.map { it.copy(mealId = mealId).toEntity() })
    }

    private fun food(
        id: Long = 0,
        name: String = "Arroz",
        brand: String? = null,
        kcal: Double = 130.0,
    ): Food = Food(
        id = id,
        name = name,
        brand = brand,
        referenceQuantity = 100.0,
        unit = ReferenceUnit.GRAM,
        nutrients = Nutrients(kcal = kcal, proteinG = 2.5, carbsG = 28.0),
        createdAt = CREATED_AT,
        updatedAt = CREATED_AT,
    )

    private fun item(
        foodId: Long,
        mealId: Long = 0,
    ): MealItem = MealItem(
        mealId = mealId,
        foodId = foodId,
        snapshot = MealItemSnapshot(
            foodName = "Arroz",
            unit = ReferenceUnit.GRAM,
            referenceQuantity = 100.0,
            nutrients = Nutrients(kcal = 130.0),
        ),
        quantity = 100.0,
        createdAt = CREATED_AT,
    )

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
        val NOW: Instant = Instant.parse("2026-12-04T12:00:00Z")
    }
}
