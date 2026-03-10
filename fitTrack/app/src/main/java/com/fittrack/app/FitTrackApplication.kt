package com.fittrack.app

import android.app.Application
import com.fittrack.app.data.FitTrackDatabase
import com.fittrack.app.repository.FitTrackRepository
import com.fittrack.app.service.MidnightResetReceiver

class FitTrackApplication : Application() {

    val database: FitTrackDatabase by lazy {
        FitTrackDatabase.getInstance(this)
    }

    val repository: FitTrackRepository by lazy {
        FitTrackRepository(database)
    }

    override fun onCreate() {
        super.onCreate()
        // Schedule nightly step-reset alarm
        MidnightResetReceiver.schedule(this)
    }
}
