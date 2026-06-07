package com.example.contextlens.utils

import com.example.contextlens.data.AppSettings
import com.example.contextlens.network.ApiClient
import com.example.contextlens.network.LlmApi

object LlmService {
    suspend fun translate(
        settings: AppSettings,
        selectedText: String,
        targetLang: String = "中文"
    ): String {
        val prompt = PromptTemplate.processTranslatePrompt(
            settings.translatePrompt, selectedText, targetLang
        )
        return callLlm(settings, prompt)
    }

    suspend fun explain(
        settings: AppSettings,
        selectedText: String
    ): String {
        val prompt = PromptTemplate.processExplainPrompt(
            settings.explainPrompt, selectedText
        )
        return callLlm(settings, prompt)
    }

    private suspend fun callLlm(
        settings: AppSettings,
        userPrompt: String
    ): String {
        val retrofit = ApiClient.createClient(
            settings.baseUrl,
            settings.apiKey
        )
        val api = retrofit.create(LlmApi::class.java)

        val messages = listOf(
            LlmApi.Message("system", "You are a helpful assistant."),
            LlmApi.Message("user", userPrompt)
        )

        val request = LlmApi.Request(
            model = settings.model,
            messages = messages
        )

        val response = api.chatCompletion(request)
        return response.choices.firstOrNull()?.message?.content ?: "未获取到回复"
    }

    suspend fun testConnection(
        baseUrl: String,
        apiKey: String,
        model: String
    ): Result<String> {
        return try {
            val retrofit = ApiClient.createClient(baseUrl, apiKey)
            val api = retrofit.create(LlmApi::class.java)
            val request = LlmApi.Request(
                model = model,
                messages = listOf(
                    LlmApi.Message("system", "You are a test assistant."),
                    LlmApi.Message("user", "Reply with exactly: OK")
                )
            )
            val response = api.chatCompletion(request)
            val reply = response.choices.firstOrNull()?.message?.content?.trim()
            if (reply == "OK") Result.success("连接成功！模型可用")
            else Result.success("连接成功，但模型未返回预期回复")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
