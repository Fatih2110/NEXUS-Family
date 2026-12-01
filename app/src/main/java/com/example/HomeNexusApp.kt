package com.example

import android.app.Application
import com.example.data.local.HomeNexusDatabase
import com.example.data.local.HomeNexusRepository
import com.example.notifications.ReminderReceiver

class HomeNexusApp : Application() {
    val database: HomeNexusDatabase by lazy { HomeNexusDatabase.getInstance(this) }
    val repository: HomeNexusRepository by lazy { HomeNexusRepository(database) }

    override fun onCreate() {
        super.onCreate()
        ReminderReceiver.ensureChannel(this)
    }
}
