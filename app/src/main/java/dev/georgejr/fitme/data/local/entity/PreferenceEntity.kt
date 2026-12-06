package dev.georgejr.fitme.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** The single preferences row, holding up to two pinned nutrient names. */
@Entity(tableName = "preference")
data class PreferenceEntity(
    @PrimaryKey val id: Int = 0,
    @ColumnInfo(name = "pinned_1") val pinned1: String? = null,
    @ColumnInfo(name = "pinned_2") val pinned2: String? = null,
)
