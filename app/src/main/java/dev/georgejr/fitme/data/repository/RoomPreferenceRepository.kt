package dev.georgejr.fitme.data.repository

import dev.georgejr.fitme.data.PreferenceRepository
import dev.georgejr.fitme.data.local.FitMeDatabase
import dev.georgejr.fitme.data.local.toDomain
import dev.georgejr.fitme.data.local.toEntity
import dev.georgejr.fitme.domain.model.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomPreferenceRepository(
    private val database: FitMeDatabase,
) : PreferenceRepository {
    private val dao = database.preferenceDao()

    /** Protein and carbohydrates are pinned until the user changes it (D49). */
    override fun observe(): Flow<Preferences> = dao.observe().map { stored ->
        stored?.toDomain() ?: Preferences()
    }

    override suspend fun save(preferences: Preferences) {
        dao.upsert(preferences.toEntity())
    }
}
