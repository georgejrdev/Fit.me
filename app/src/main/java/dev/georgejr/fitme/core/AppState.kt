package dev.georgejr.fitme.core

/**
 * Process-wide startup state (SPEC D67, AC-24).
 *
 * The UI does not show Home until the database is open: a failed migration must fail closed with a
 * clear error instead of a crash or a wiped database.
 */
sealed interface AppState {
    data object Loading : AppState

    data class Ready(val container: AppContainer) : AppState

    data class Failed(val error: Throwable) : AppState
}
