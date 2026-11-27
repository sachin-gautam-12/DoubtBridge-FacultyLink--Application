package com.doubtbridge.app

import android.app.Application
import com.doubtbridge.app.di.AppContainer

/**
 * Application entry point and manual-DI root.
 */
class DoubtBridgeApplication : Application() {

    /** Single container shared by every ViewModel for the lifetime of the process. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = AppContainer(this)
    }

    companion object {
        /**
         * Process-wide reference. Only used as a fallback by the ViewModel factory when
         * `CreationExtras` does not expose the Application (e.g. unusual hosts); the normal
         * path always uses `APPLICATION_KEY`.
         */
        @Volatile
        lateinit var instance: DoubtBridgeApplication
            private set
    }
}