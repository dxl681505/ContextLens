package com.example.contextlens.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.contextlens.data.AppDatabase
import com.example.contextlens.data.AppSettings
import com.example.contextlens.data.LlmProvider
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsDao = AppDatabase.getDatabase(application).settingsDao()
    private val _settings = MutableLiveData<AppSettings>()
    val settings: LiveData<AppSettings> get() = _settings

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val s = settingsDao.getSettings()
            _settings.value = s ?: AppSettings()
        }
    }

    fun updateSettings(
        provider: LlmProvider,
        baseUrl: String,
        apiKey: String,
        model: String,
        translatePrompt: String,
        explainPrompt: String,
        searchEngineUrl: String,
        notionApiKey: String,
        notionDatabaseId: String
    ) {
        viewModelScope.launch {
            val existing = settingsDao.getSettings()
            if (existing != null) {
                settingsDao.updateSettings(
                    provider = provider,
                    baseUrl = baseUrl,
                    apiKey = apiKey,
                    model = model,
                    translatePrompt = translatePrompt,
                    explainPrompt = explainPrompt,
                    searchEngineUrl = searchEngineUrl,
                    notionApiKey = notionApiKey,
                    notionDatabaseId = notionDatabaseId
                )
            } else {
                settingsDao.saveSettings(
                    AppSettings(
                        provider = provider,
                        baseUrl = baseUrl,
                        apiKey = apiKey,
                        model = model,
                        translatePrompt = translatePrompt,
                        explainPrompt = explainPrompt,
                        searchEngineUrl = searchEngineUrl,
                        notionApiKey = notionApiKey,
                        notionDatabaseId = notionDatabaseId
                    )
                )
            }
            loadSettings()
        }
    }
}
