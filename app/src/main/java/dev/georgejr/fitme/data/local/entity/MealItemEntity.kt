package dev.georgejr.fitme.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A food with a quantity inside a meal, including the food snapshot. */
@Entity(
    tableName = "meal_item",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["meal_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = FoodEntity::class,
            parentColumns = ["id"],
            childColumns = ["food_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("meal_id"), Index("food_id")],
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "meal_id") val mealId: Long,
    @ColumnInfo(name = "food_id") val foodId: Long,
    @ColumnInfo(name = "food_name") val foodName: String,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "reference_quantity") val referenceQuantity: Double,
    @ColumnInfo(name = "kcal") val kcal: Double,
    @ColumnInfo(name = "protein_g") val proteinG: Double,
    @ColumnInfo(name = "carbs_g") val carbsG: Double,
    @ColumnInfo(name = "fat_total_g") val fatTotalG: Double,
    @ColumnInfo(name = "fat_saturated_g") val fatSaturatedG: Double,
    @ColumnInfo(name = "fat_poly_g") val fatPolyG: Double,
    @ColumnInfo(name = "fat_mono_g") val fatMonoG: Double,
    @ColumnInfo(name = "sodium_mg") val sodiumMg: Double,
    @ColumnInfo(name = "quantity") val quantity: Double,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
