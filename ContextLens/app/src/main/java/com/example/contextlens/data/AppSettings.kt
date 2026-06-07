package com.example.contextlens.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val key: String = "global_settings",
    val provider: LlmProvider = LlmProvider.OPENAI,
    val baseUrl: String = "https://api.openai.com/v1/",
    val apiKey: String = "",
    val model: String = "gpt-4o-mini",
    val translatePrompt: String = "请将以下文本翻译成中文：\n\n{selected_text}",
    val explainPrompt: String = "请解释以下文本的含义：\n\n{selected_text}",
    val searchEngineUrl: String = "https://www.google.com/search?q={query}",
    val notionApiKey: String = "",
    val notionDatabaseId: String = ""
)

enum class LlmProvider {
    OPENAI,
    DEEPSEEK,
    GEMINI
}

object DefaultProviders {
    val OPENAI = Triple(
        "https://api.openai.com/v1/",
        "gpt-4o-mini",
        LlmProvider.OPENAI
    )
    val DEEPSEEK = Triple(
        "https://api.deepseek.com",
        "deepseek-chat",
        LlmProvider.DEEPSEEK
    )
    val GEMINI = Triple(
        "https://generativelanguage.googleapis.com/v1beta/openai/",
        "gemini-1.5-flash",
        LlmProvider.GEMINI
    )
}
