package dev.georgejr.fitme.data.local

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
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.Preferences
import dev.georgejr.fitme.domain.model.ReferenceUnit
import java.time.Instant
import java.time.LocalDate

/**
 * Conversions between primitive storage rows and the domain model.
 *
 * This file is the only place where enum names, ISO dates and epoch millis are encoded.
 */
internal fun FoodEntity.toDomain(): Food = Food(
    id = id,
    name = name,
    brand = brand,
    referenceQuantity = referenceQuantity,
    unit = unit.toReferenceUnit(),
    nutrients = nutrients(),
    archived = archived,
    lastUsedAt = lastUsedAt?.toInstant(),
    createdAt = createdAt.toInstant(),
    updatedAt = updatedAt.toInstant(),
)

internal fun Food.toEntity(): FoodEntity = FoodEntity(
    id = id,
    name = name,
    brand = brand,
    referenceQuantity = referenceQuantity,
    unit = unit.name,
    kcal = nutrients.kcal,
    proteinG = nutrients.proteinG,
    carbsG = nutrients.carbsG,
    fatTotalG = nutrients.fatTotalG,
    fatSaturatedG = nutrients.fatSaturatedG,
    fatPolyG = nutrients.fatPolyG,
    fatMonoG = nutrients.fatMonoG,
    sodiumMg = nutrients.sodiumMg,
    archived = archived,
    lastUsedAt = lastUsedAt?.toEpochMilli(),
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)

internal fun MealEntity.toDomain(): Meal = Meal(
    id = id,
    localDate = LocalDate.parse(localDate),
    type = type.toMealType(),
    createdAt = createdAt.toInstant(),
    updatedAt = updatedAt.toInstant(),
)

internal fun Meal.toEntity(): MealEntity = MealEntity(
    id = id,
    localDate = localDate.toString(),
    type = type.name,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)

internal fun MealItemEntity.toDomain(): MealItem = MealItem(
    id = id,
    mealId = mealId,
    foodId = foodId,
    snapshot = MealItemSnapshot(
        foodName = foodName,
        unit = unit.toReferenceUnit(),
        referenceQuantity = referenceQuantity,
        nutrients = nutrients(),
    ),
    quantity = quantity,
    createdAt = createdAt.toInstant(),
)

internal fun MealItem.toEntity(): MealItemEntity = MealItemEntity(
    id = id,
    mealId = mealId,
    foodId = foodId,
    foodName = snapshot.foodName,
    unit = snapshot.unit.name,
    referenceQuantity = snapshot.referenceQuantity,
    kcal = snapshot.nutrients.kcal,
    proteinG = snapshot.nutrients.proteinG,
    carbsG = snapshot.nutrients.carbsG,
    fatTotalG = snapshot.nutrients.fatTotalG,
    fatSaturatedG = snapshot.nutrients.fatSaturatedG,
    fatPolyG = snapshot.nutrients.fatPolyG,
    fatMonoG = snapshot.nutrients.fatMonoG,
    sodiumMg = snapshot.nutrients.sodiumMg,
    quantity = quantity,
    createdAt = createdAt.toEpochMilli(),
)

internal fun MealWithItemsEntity.toDomain(): MealWithItems = MealWithItems(
    meal = meal.toDomain(),
    items = items.map { it.toDomain() },
)

/** Replaces the frozen nutrition of an item, keeping its id, meal, food and quantity. */
internal fun MealItemEntity.withSnapshot(snapshot: MealItemSnapshot): MealItemEntity = copy(
    foodName = snapshot.foodName,
    unit = snapshot.unit.name,
    referenceQuantity = snapshot.referenceQuantity,
    kcal = snapshot.nutrients.kcal,
    proteinG = snapshot.nutrients.proteinG,
    carbsG = snapshot.nutrients.carbsG,
    fatTotalG = snapshot.nutrients.fatTotalG,
    fatSaturatedG = snapshot.nutrients.fatSaturatedG,
    fatPolyG = snapshot.nutrients.fatPolyG,
    fatMonoG = snapshot.nutrients.fatMonoG,
    sodiumMg = snapshot.nutrients.sodiumMg,
)

internal fun GoalEntity.toDomain(): DailyGoal = DailyGoal(
    id = id,
    effectiveFrom = LocalDate.parse(effectiveFrom),
    nutrients = nutrients(),
)

internal fun DailyGoal.toEntity(): GoalEntity = GoalEntity(
    id = id,
    effectiveFrom = effectiveFrom.toString(),
    kcal = nutrients.kcal,
    proteinG = nutrients.proteinG,
    carbsG = nutrients.carbsG,
    fatTotalG = nutrients.fatTotalG,
    fatSaturatedG = nutrients.fatSaturatedG,
    fatPolyG = nutrients.fatPolyG,
    fatMonoG = nutrients.fatMonoG,
    sodiumMg = nutrients.sodiumMg,
)

internal fun PreferenceEntity.toDomain(): Preferences = Preferences(
    pinned = listOfNotNull(
        pinned1?.toNutrientOrNull(),
        pinned2?.toNutrientOrNull(),
    ),
)

internal fun Preferences.toEntity(): PreferenceEntity = PreferenceEntity(
    id = 0,
    pinned1 = pinned.getOrNull(0)?.name,
    pinned2 = pinned.getOrNull(1)?.name,
)

private fun MealItemEntity.nutrients(): Nutrients = Nutrients(
    kcal = kcal,
    proteinG = proteinG,
    carbsG = carbsG,
    fatTotalG = fatTotalG,
    fatSaturatedG = fatSaturatedG,
    fatPolyG = fatPolyG,
    fatMonoG = fatMonoG,
    sodiumMg = sodiumMg,
)

private fun FoodEntity.nutrients(): Nutrients = Nutrients(
    kcal = kcal,
    proteinG = proteinG,
    carbsG = carbsG,
    fatTotalG = fatTotalG,
    fatSaturatedG = fatSaturatedG,
    fatPolyG = fatPolyG,
    fatMonoG = fatMonoG,
    sodiumMg = sodiumMg,
)

private fun GoalEntity.nutrients(): Nutrients = Nutrients(
    kcal = kcal,
    proteinG = proteinG,
    carbsG = carbsG,
    fatTotalG = fatTotalG,
    fatSaturatedG = fatSaturatedG,
    fatPolyG = fatPolyG,
    fatMonoG = fatMonoG,
    sodiumMg = sodiumMg,
)

private fun String.toReferenceUnit(): ReferenceUnit = enumValueOrThrow("unit")

private fun String.toMealType(): MealType = enumValueOrThrow("meal type")

private fun String.toNutrientOrNull(): Nutrient? = Nutrient.entries.firstOrNull { it.name == this }

private inline fun <reified T : Enum<T>> String.enumValueOrThrow(what: String): T = runCatching { enumValueOf<T>(this) }.getOrElse {
    throw IllegalArgumentException("Unknown stored $what '$this'", it)
}

private fun Long.toInstant(): Instant = Instant.ofEpochMilli(this)
