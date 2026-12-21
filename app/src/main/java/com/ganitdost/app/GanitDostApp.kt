package com.ganitdost.app

import android.app.Application
import com.ganitdost.app.data.local.GanitDostDatabase
import com.ganitdost.app.data.prefs.UserPreferences
import com.ganitdost.app.data.sync.GoogleSheetsSyncManager
import com.ganitdost.app.notifications.StudyReminderScheduler

class GanitDostApp : Application() {
    lateinit var database: GanitDostDatabase
        private set
    lateinit var preferences: UserPreferences
        private set
    lateinit var syncManager: GoogleSheetsSyncManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = GanitDostDatabase.getInstance(this)
        preferences = UserPreferences(this)
        syncManager = GoogleSheetsSyncManager(this, database.dao())
        StudyReminderScheduler.createNotificationChannel(this)
    }
}
