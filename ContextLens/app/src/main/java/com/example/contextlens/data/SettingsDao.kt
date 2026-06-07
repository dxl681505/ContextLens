package com.example.contextlens.data

import androidx.room.*

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings LIMIT 1")
    suspend fun getSettings(): AppSettings?

    @Query("UPDATE app_settings SET provider=:provider, baseUrl=:baseUrl, apiKey=:apiKey, model=:model, translatePrompt=:translatePrompt, explainPrompt=:explainPrompt, searchEngineUrl=:searchEngineUrl, notionApiKey=:notionApiKey, notionDatabaseId=:notionDatabaseId WHERE key='global_settings'")
    suspend fun updateSettings(
        provider: LlmProvider,
        baseUrl: String,
        apiKey: String,
        model: String,
        translatePrompt: String,
        explainPrompt: String,
        searchEngineUrl: String,
        notionApiKey: String,
        notionDatabaseId: String
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettings)
}
