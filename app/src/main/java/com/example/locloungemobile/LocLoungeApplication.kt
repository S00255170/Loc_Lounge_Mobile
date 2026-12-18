package com.example.locloungemobile

import android.app.Application
import com.example.locloungemobile.data.LocLoungeDatabase
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.worker.TidyUpWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LocLoungeApplication : Application() {
    val repository by lazy { LocLoungeRepository(LocLoungeDatabase.getDatabase(this)) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.seedServicesIfEmpty()
            // Tidy-up runs unless the client turned it off in Settings
            if (repository.getProfileOnce()?.tidyUpEnabled != false) {
                TidyUpWorker.schedule(this@LocLoungeApplication)
            }
        }
    }
}
