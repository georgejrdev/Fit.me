package dev.georgejr.fitme.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A user-created food, stored with primitive columns only. */
@Entity(tableName = "food", indices = [Index("name")])
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "brand") val brand: String? = null,
    @ColumnInfo(name = "reference_quantity") val referenceQuantity: Double,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "kcal") val kcal: Double,
    @ColumnInfo(name = "protein_g", defaultValue = "0") val proteinG: Double = 0.0,
    @ColumnInfo(name = "carbs_g", defaultValue = "0") val carbsG: Double = 0.0,
    @ColumnInfo(name = "fat_total_g", defaultValue = "0") val fatTotalG: Double = 0.0,
    @ColumnInfo(name = "fat_saturated_g", defaultValue = "0") val fatSaturatedG: Double = 0.0,
    @ColumnInfo(name = "fat_poly_g", defaultValue = "0") val fatPolyG: Double = 0.0,
    @ColumnInfo(name = "fat_mono_g", defaultValue = "0") val fatMonoG: Double = 0.0,
    @ColumnInfo(name = "sodium_mg", defaultValue = "0") val sodiumMg: Double = 0.0,
    @ColumnInfo(name = "archived") val archived: Boolean,
    @ColumnInfo(name = "last_used_at") val lastUsedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
