package dev.georgejr.fitme.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.entity.FoodEntity
import dev.georgejr.fitme.data.local.entity.GoalEntity
import dev.georgejr.fitme.data.local.entity.MealEntity
import dev.georgejr.fitme.data.local.entity.MealItemEntity
import dev.georgejr.fitme.data.local.entity.PreferenceEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class FitMeDatabaseTest {
    private lateinit var database: FitMeDatabase

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                FitMeDatabase::class.java,
            )
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should round trip every nutrient and a nullable brand when a food is stored`() = runBlocking<Unit> {
        val food = FoodEntity(
            name = "Iogurte natural",
            brand = "Vigor",
            referenceQuantity = 170.0,
            unit = "GRAM",
            kcal = 62.0,
            proteinG = 3.4,
            carbsG = 4.7,
            fatTotalG = 3.2,
            fatSaturatedG = 2.1,
            fatPolyG = 0.2,
            fatMonoG = 0.9,
            sodiumMg = 51.0,
            archived = false,
            lastUsedAt = null,
            createdAt = CREATED_AT,
            updatedAt = UPDATED_AT,
        )

        database.foodDao().insert(food)
        val stored = database.foodDao().findAll().single()

        assertThat(stored.name).isEqualTo("Iogurte natural")
        assertThat(stored.brand).isEqualTo("Vigor")
        assertThat(stored.kcal).isWithin(1e-9).of(62.0)
        assertThat(stored.proteinG).isWithin(1e-9).of(3.4)
        assertThat(stored.carbsG).isWithin(1e-9).of(4.7)
        assertThat(stored.fatTotalG).isWithin(1e-9).of(3.2)
        assertThat(stored.fatSaturatedG).isWithin(1e-9).of(2.1)
        assertThat(stored.fatPolyG).isWithin(1e-9).of(0.2)
        assertThat(stored.fatMonoG).isWithin(1e-9).of(0.9)
        assertThat(stored.sodiumMg).isWithin(1e-9).of(51.0)
    }

    @Test
    fun `should keep a null brand and a null last use when the food has none`() = runBlocking<Unit> {
        database.foodDao().insert(food(name = "Arroz", brand = null))

        val stored = database.foodDao().findAll().single()

        assertThat(stored.brand).isNull()
        assertThat(stored.lastUsedAt).isNull()
    }

    @Test
    fun `should default the seven optional nutrients to zero when only kcal is written`() = runBlocking<Unit> {
        database.openHelper.writableDatabase.execSQL(
            """
            INSERT INTO food (name, reference_quantity, unit, kcal, archived, created_at, updated_at)
            VALUES ('Arroz', 100, 'GRAM', 130, 0, $CREATED_AT, $UPDATED_AT)
            """.trimIndent(),
        )

        val stored = database.foodDao().findAll().single()

        assertThat(stored.kcal).isWithin(1e-9).of(130.0)
        assertThat(stored.proteinG).isWithin(1e-9).of(0.0)
        assertThat(stored.carbsG).isWithin(1e-9).of(0.0)
        assertThat(stored.fatTotalG).isWithin(1e-9).of(0.0)
        assertThat(stored.fatSaturatedG).isWithin(1e-9).of(0.0)
        assertThat(stored.fatPolyG).isWithin(1e-9).of(0.0)
        assertThat(stored.fatMonoG).isWithin(1e-9).of(0.0)
        assertThat(stored.sodiumMg).isWithin(1e-9).of(0.0)
    }

    @Test
    fun `should delete every meal item when its meal is deleted`() = runBlocking<Unit> {
        val foodId = database.foodDao().insert(food())
        val mealId = database.mealDao().insert(meal())
        database.mealItemDao().insertAll(listOf(item(mealId, foodId), item(mealId, foodId, quantity = 50.0)))

        database.mealDao().deleteById(mealId)

        assertThat(database.mealItemDao().itemsForMeal(mealId)).isEmpty()
        assertThat(database.mealDao().findById(mealId)).isNull()
    }

    @Test
    fun `should refuse to delete a food while a meal item still uses it`() = runBlocking<Unit> {
        val foodId = database.foodDao().insert(food())
        val mealId = database.mealDao().insert(meal())
        database.mealItemDao().insertAll(listOf(item(mealId, foodId)))

        assertThrows(SQLiteConstraintException::class.java) {
            database.openHelper.writableDatabase.execSQL("DELETE FROM food WHERE id = $foodId")
        }
        assertThat(database.foodDao().findById(foodId)).isNotNull()
    }

    @Test
    fun `should keep one goal per date and apply the latest values when the same date is saved twice`() = runBlocking<Unit> {
        database.goalDao().upsert(goal(kcal = 2000.0))
        database.goalDao().upsert(goal(kcal = 2100.0))

        val stored = database.goalDao().observeAll().first()

        assertThat(stored).hasSize(1)
        assertThat(stored.single().kcal).isWithin(1e-9).of(2100.0)
    }

    @Test
    fun `should pick the most recent goal on or before the date`() = runBlocking<Unit> {
        database.goalDao().upsert(goal(date = "2026-11-01", kcal = 1900.0))
        database.goalDao().upsert(goal(date = "2026-12-01", kcal = 2000.0))

        val onSecond = database.goalDao().latestOnOrBefore("2026-12-04")
        val onFirst = database.goalDao().latestOnOrBefore("2026-11-15")
        val beforeAll = database.goalDao().latestOnOrBefore("2026-10-31")

        assertThat(onSecond?.kcal).isWithin(1e-9).of(2000.0)
        assertThat(onFirst?.kcal).isWithin(1e-9).of(1900.0)
        assertThat(beforeAll).isNull()
    }

    @Test
    fun `should declare the indexes required by the spec`() {
        val mealIndexes = indexNames("meal")
        val foodIndexes = indexNames("food")
        val goalIndexes = indexNames("goal")

        assertThat(mealIndexes).contains("index_meal_local_date")
        assertThat(foodIndexes).contains("index_food_name")
        assertThat(goalIndexes).contains("index_goal_effective_from")
    }

    @Test
    fun `should mark the goal effective date index as unique`() {
        val unique = database.openHelper.writableDatabase
            .query("PRAGMA index_list('goal')")
            .use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                val uniqueIndex = cursor.getColumnIndex("unique")
                var found = false
                while (cursor.moveToNext()) {
                    if (cursor.getString(nameIndex) == "index_goal_effective_from") {
                        found = cursor.getInt(uniqueIndex) == 1
                    }
                }
                found
            }

        assertThat(unique).isTrue()
    }

    @Test
    fun `should emit the stored food when the catalog is observed`() = runBlocking<Unit> {
        database.foodDao().observeAll().test {
            assertThat(awaitItem()).isEmpty()

            database.foodDao().insert(food(name = "Feijão"))

            assertThat(awaitItem().single().name).isEqualTo("Feijão")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should store both pinned nutrients when preferences are saved`() = runBlocking<Unit> {
        database.preferenceDao().upsert(PreferenceEntity(pinned1 = "PROTEIN", pinned2 = "CARBS"))

        val stored = database.preferenceDao().get()

        assertThat(stored?.pinned1).isEqualTo("PROTEIN")
        assertThat(stored?.pinned2).isEqualTo("CARBS")
    }

    private fun indexNames(table: String): List<String> = database.openHelper.writableDatabase
        .query("PRAGMA index_list('$table')")
        .use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.getString(nameIndex))
                }
            }
        }

    private fun food(
        name: String = "Arroz",
        brand: String? = null,
    ): FoodEntity = FoodEntity(
        name = name,
        brand = brand,
        referenceQuantity = 100.0,
        unit = "GRAM",
        kcal = 130.0,
        archived = false,
        createdAt = CREATED_AT,
        updatedAt = UPDATED_AT,
    )

    private fun meal(date: String = DATE): MealEntity = MealEntity(
        localDate = date,
        type = "LUNCH",
        createdAt = CREATED_AT,
        updatedAt = UPDATED_AT,
    )

    private fun item(
        mealId: Long,
        foodId: Long,
        quantity: Double = 100.0,
    ): MealItemEntity = MealItemEntity(
        mealId = mealId,
        foodId = foodId,
        foodName = "Arroz",
        unit = "GRAM",
        referenceQuantity = 100.0,
        kcal = 130.0,
        proteinG = 2.5,
        carbsG = 28.0,
        fatTotalG = 0.3,
        fatSaturatedG = 0.1,
        fatPolyG = 0.1,
        fatMonoG = 0.1,
        sodiumMg = 1.0,
        quantity = quantity,
        createdAt = CREATED_AT,
    )

    private fun goal(
        date: String = DATE,
        kcal: Double = 2000.0,
    ): GoalEntity = GoalEntity(
        effectiveFrom = date,
        kcal = kcal,
        proteinG = 120.0,
        carbsG = 250.0,
        fatTotalG = 60.0,
        fatSaturatedG = 20.0,
        fatPolyG = 10.0,
        fatMonoG = 20.0,
        sodiumMg = 2000.0,
    )

    private companion object {
        const val DATE = "2026-12-04"
        const val CREATED_AT = 1_800_000_000_000L
        const val UPDATED_AT = 1_800_000_100_000L
    }
}
