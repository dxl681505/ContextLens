package com.example.contextlens

import android.app.Application
import com.example.contextlens.data.AppSettings
import com.example.contextlens.data.AppDatabase
import com.example.contextlens.data.DefaultProviders
import com.example.contextlens.data.LlmProvider
import com.example.contextlens.data.SettingsDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ContextLensApp : Application() {
    private val applicationScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getDatabase(this)
        applicationScope.launch {
            if (database.settingsDao().getSettings() == null) {
                database.settingsDao().saveSettings(
                    AppSettings(
                        provider = LlmProvider.OPENAI,
                        baseUrl = DefaultProviders.OPENAI.first,
                        apiKey = DefaultProviders.OPENAI.second,
                        model = DefaultProviders.OPENAI.third
                    )
                )
            }
        }
    }
}
