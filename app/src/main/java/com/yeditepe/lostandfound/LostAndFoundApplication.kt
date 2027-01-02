package com.yeditepe.lostandfound

import android.app.Application
import com.yeditepe.lostandfound.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point initializing the shared [AppContainer] and seeding the local
 * Room database on a background IO dispatcher so cold-start stays fast (< 2s).
 */
class LostAndFoundApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.lostAndFoundRepository.ensureSeeded()
        }
    }
}
