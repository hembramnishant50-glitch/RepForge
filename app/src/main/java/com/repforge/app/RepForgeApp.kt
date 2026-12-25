package com.repforge.app

import android.app.Application
import com.repforge.app.di.AppContainer
import com.repforge.app.reminders.NotificationHelper

class RepForgeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
    }
}
