package dev.georgejr.fitme

import android.app.Application
import dev.georgejr.fitme.core.AppContainer
import dev.georgejr.fitme.core.AppState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Owns the process-wide dependency graph and reports whether the database could be opened. */
open class FitMeApplication : Application() {
    private val _state = MutableStateFlow<AppState>(AppState.Loading)

    /** [AppState.Loading] until the database opens; [AppState.Failed] shows the error screen. */
    val state: StateFlow<AppState> = _state.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        open()
    }

    /** Retries the database open after the error screen's button (AC-24). */
    fun retry() {
        if (_state.value is AppState.Failed) {
            open()
        }
    }

    private fun open() {
        _state.value = AppState.Loading
        _state.value = try {
            AppState.Ready(createContainer())
        } catch (error: Exception) {
            AppState.Failed(error)
        }
    }

    /** Separated so a test can force the failure path without a broken database file. */
    protected open fun createContainer(): AppContainer = AppContainer(this)
}
