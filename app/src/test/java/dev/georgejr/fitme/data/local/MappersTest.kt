package dev.georgejr.fitme.data.local

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.local.entity.FoodEntity
import dev.georgejr.fitme.data.local.entity.GoalEntity
import dev.georgejr.fitme.data.local.entity.MealEntity
import dev.georgejr.fitme.data.local.entity.MealItemEntity
import dev.georgejr.fitme.data.local.entity.PreferenceEntity
import dev.georgejr.fitme.data.local.relation.MealWithItemsEntity
import dev.georgejr.fitme.domain.model.DailyGoal
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.Preferences
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class MappersTest {
    @Test
    fun `should round trip a food through its entity`() {
        val food = foodDomain()

        val roundTripped = food.toEntity().toDomain()

        assertThat(roundTripped).isEqualTo(food)
    }

    @Test
    fun `should keep a null brand and a null last use through a food round trip`() {
        val food = foodDomain().copy(brand = null, lastUsedAt = null)

        val roundTripped = food.toEntity().toDomain()

        assertThat(roundTripped).isEqualTo(food)
    }

    @Test
    fun `should round trip a meal through its entity`() {
        val meal = mealDomain()

        val roundTripped = meal.toEntity().toDomain()

        assertThat(roundTripped).isEqualTo(meal)
    }

    @Test
    fun `should round trip a meal item and preserve its snapshot`() {
        val item = itemDomain()

        val roundTripped = item.toEntity().toDomain()

        assertThat(roundTripped).isEqualTo(item)
        assertThat(roundTripped.snapshot.nutrients).isEqualTo(item.snapshot.nutrients)
    }

    @Test
    fun `should round trip a goal through its entity`() {
        val goal = goalDomain()

        val roundTripped = goal.toEntity().toDomain()

        assertThat(roundTripped).isEqualTo(goal)
    }

    @Test
    fun `should map a meal with items relation to the domain`() {
        val relation = MealWithItemsEntity(meal = mealDomain().toEntity(), items = listOf(itemDomain().toEntity()))

        val mapped = relation.toDomain()

        assertThat(mapped.meal.type).isEqualTo(MealType.LUNCH)
        assertThat(mapped.items).hasSize(1)
        assertThat(mapped.items.single().snapshot.foodName).isEqualTo("Arroz")
    }

    @Test
    fun `should restore both pinned nutrients from the preference row`() {
        val mapped = PreferenceEntity(pinned1 = "PROTEIN", pinned2 = "CARBS").toDomain()

        assertThat(mapped.pinned).containsExactly(Nutrient.PROTEIN, Nutrient.CARBS).inOrder()
    }

    @Test
    fun `should drop an unknown pinned nutrient instead of failing`() {
        val mapped = PreferenceEntity(pinned1 = "FIBER", pinned2 = "CARBS").toDomain()

        assertThat(mapped.pinned).containsExactly(Nutrient.CARBS)
    }

    @Test
    fun `should persist at most the two pinned nutrients`() {
        val entity = Preferences(listOf(Nutrient.SODIUM)).toEntity()

        assertThat(entity.pinned1).isEqualTo("SODIUM")
        assertThat(entity.pinned2).isNull()
    }

    @Test
    fun `should fail with a clear message when the stored unit is unknown`() {
        val entity = foodDomain().toEntity().copy(unit = "LITRE")

        val error = assertThrows(IllegalArgumentException::class.java) { entity.toDomain() }

        assertThat(error).hasMessageThat().contains("unit")
        assertThat(error).hasMessageThat().contains("LITRE")
    }

    @Test
    fun `should fail with a clear message when the stored meal type is unknown`() {
        val entity = mealDomain().toEntity().copy(type = "BRUNCH")

        val error = assertThrows(IllegalArgumentException::class.java) { entity.toDomain() }

        assertThat(error).hasMessageThat().contains("meal type")
        assertThat(error).hasMessageThat().contains("BRUNCH")
    }

    private fun foodDomain(): Food = Food(
        id = 7,
        name = "Arroz integral",
        brand = "Camil",
        referenceQuantity = 100.0,
        unit = ReferenceUnit.GRAM,
        nutrients = Nutrients(
            kcal = 124.0,
            proteinG = 2.6,
            carbsG = 25.8,
            fatTotalG = 1.0,
            fatSaturatedG = 0.2,
            fatPolyG = 0.4,
            fatMonoG = 0.3,
            sodiumMg = 5.0,
        ),
        archived = false,
        lastUsedAt = Instant.parse("2026-12-03T18:00:00Z"),
        createdAt = Instant.parse("2026-12-01T10:00:00Z"),
        updatedAt = Instant.parse("2026-12-02T11:00:00Z"),
    )

    private fun mealDomain(): Meal = Meal(
        id = 3,
        localDate = LocalDate.parse("2026-12-04"),
        type = MealType.LUNCH,
        createdAt = Instant.parse("2026-12-04T12:00:00Z"),
        updatedAt = Instant.parse("2026-12-04T12:30:00Z"),
    )

    private fun itemDomain(): MealItem = MealItem(
        id = 9,
        mealId = 3,
        foodId = 7,
        snapshot = MealItemSnapshot(
            foodName = "Arroz",
            unit = ReferenceUnit.GRAM,
            referenceQuantity = 100.0,
            nutrients = Nutrients(kcal = 130.0, proteinG = 2.5, sodiumMg = 1.0),
        ),
        quantity = 150.0,
        createdAt = Instant.parse("2026-12-04T12:05:00Z"),
    )

    private fun goalDomain(): DailyGoal = DailyGoal(
        id = 2,
        effectiveFrom = LocalDate.parse("2026-12-01"),
        nutrients = Nutrients(kcal = 2000.0, proteinG = 120.0, sodiumMg = 2000.0),
    )
}
