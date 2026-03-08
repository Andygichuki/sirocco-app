package com.siroco.hotel

import android.app.Application
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.siroco.hotel.sync.SyncWorker
import com.siroco.hotel.utils.PreferencesHelper
import java.util.concurrent.TimeUnit

class HotelApplication : Application(), Configuration.Provider {

    companion object {
        lateinit var prefs: PreferencesHelper
            private set
    }

    override fun onCreate() {
        super.onCreate()
        prefs = PreferencesHelper(this)
        
        setupFirebasePersistence()
        scheduleSyncWork()
    }

    private fun setupFirebasePersistence() {
        // Realtime Database persistence
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        
        // Firestore persistence (enabled by default, but we can configure it)
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
    }

    private fun scheduleSyncWork() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DataSyncWork",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}