package com.example

import android.app.Application
import com.example.data.local.MiqatDatabase
import com.example.data.local.MiqatPreferences
import com.example.data.repository.MiqatRepository
import com.example.service.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MiqatApplication : Application() {

    lateinit var database: MiqatDatabase
        private set
    lateinit var repository: MiqatRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        database = MiqatDatabase.getInstance(this)
        val prefs = MiqatPreferences(this)
        repository = MiqatRepository(this, database.dao(), prefs)

        CoroutineScope(Dispatchers.IO).launch {
            repository.ensureQuizQuestionsSeeded()
            repository.evaluateAndSyncLockState()
        }
    }
}
