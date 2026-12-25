package com.repforge.app.di

import android.content.Context
import com.repforge.app.data.local.RepForgeDatabase
import com.repforge.app.data.prefs.UserPreferences
import com.repforge.app.data.repository.RepForgeRepository
import com.repforge.app.sensor.FeedbackHelper
import com.repforge.app.widget.RepForgeWidgetProvider

/**
 * Simple manual dependency container owned by RepForgeApp.
 * Transparent, zero annotation-processor overhead, easy for any developer or AI to navigate.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: RepForgeDatabase by lazy {
        RepForgeDatabase.create(appContext)
    }

    val userPreferences: UserPreferences by lazy {
        UserPreferences(appContext)
    }

    val repository: RepForgeRepository by lazy {
        RepForgeRepository(
            db = database,
            prefs = userPreferences,
            onDataChanged = { RepForgeWidgetProvider.refreshAll(appContext) }
        )
    }

    val feedbackHelper: FeedbackHelper by lazy {
        FeedbackHelper(appContext)
    }
}
