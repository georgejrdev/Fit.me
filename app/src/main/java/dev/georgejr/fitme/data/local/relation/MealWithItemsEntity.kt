package dev.georgejr.fitme.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import dev.georgejr.fitme.data.local.entity.MealEntity
import dev.georgejr.fitme.data.local.entity.MealItemEntity

/** A meal joined with its items in one query. */
data class MealWithItemsEntity(
    @Embedded val meal: MealEntity,
    @Relation(parentColumn = "id", entityColumn = "meal_id")
    val items: List<MealItemEntity>,
)
