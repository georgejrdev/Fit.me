package dev.georgejr.fitme.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.georgejr.fitme.data.local.entity.PreferenceEntity
import kotlinx.coroutines.flow.Flow

/** Persistence for the single preferences row. */
@Dao
interface PreferenceDao {
    @Query("SELECT * FROM preference WHERE id = 0")
    fun observe(): Flow<PreferenceEntity?>

    @Query("SELECT * FROM preference WHERE id = 0")
    suspend fun get(): PreferenceEntity?

    @Upsert
    suspend fun upsert(preference: PreferenceEntity)
}
