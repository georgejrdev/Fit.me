package dev.georgejr.fitme.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Daily nutrient goals effective from an ISO local date. */
@Entity(
    tableName = "goal",
    indices = [Index(value = ["effective_from"], unique = true)],
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "effective_from") val effectiveFrom: String,
    @ColumnInfo(name = "kcal") val kcal: Double,
    @ColumnInfo(name = "protein_g") val proteinG: Double,
    @ColumnInfo(name = "carbs_g") val carbsG: Double,
    @ColumnInfo(name = "fat_total_g") val fatTotalG: Double,
    @ColumnInfo(name = "fat_saturated_g") val fatSaturatedG: Double,
    @ColumnInfo(name = "fat_poly_g") val fatPolyG: Double,
    @ColumnInfo(name = "fat_mono_g") val fatMonoG: Double,
    @ColumnInfo(name = "sodium_mg") val sodiumMg: Double,
)
