package dev.georgejr.fitme.data

import dev.georgejr.fitme.domain.model.Preferences
import kotlinx.coroutines.flow.Flow

/** The single preferences row: the pinned nutrients (D10, D49). */
interface PreferenceRepository {
    /** Emits [Preferences] with protein and carbohydrates pinned when nothing was saved yet. */
    fun observe(): Flow<Preferences>

    suspend fun save(preferences: Preferences)
}
