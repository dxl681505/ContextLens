package com.example.contextlens.network

import com.google.gson.annotations.SerializedName

interface LlmApi {
    data class Request(
        val model: String,
        val messages: List<Message>,
        val stream: Boolean = false
    )

    data class Message(
        val role: String,
        val content: String
    )

    data class Response(
        val choices: List<Choice>
    )

    data class Choice(
        val message: Message
    )

    @retrofit2.http.POST("chat/completions")
    suspend fun chatCompletion(@retrofit2.http.Body request: Request): Response
}
