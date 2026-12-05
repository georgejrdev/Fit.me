package dev.georgejr.fitme

import android.app.Application
import dev.georgejr.fitme.core.AppContainer

/** Owns the process-wide dependency graph. */
class FitMeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
