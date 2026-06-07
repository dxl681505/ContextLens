package com.example.contextlens.network

import com.google.gson.annotations.SerializedName

interface NotionApi {
    data class Request(
        val parent: Parent,
        val properties: Map<String, Property>,
        val children: List<ContentBlock>? = null
    )

    data class Parent(
        val database_id: String
    )

    data class Property(
        @SerializedName("title")
        val title: List<TitleBlock>? = null
    )

    data class TitleBlock(
        val text: Text
    )

    data class Text(
        val content: String
    )

    data class ContentBlock(
        val object: String,
        val type: String,
        val paragraph: Paragraph? = null
    )

    data class Paragraph(
        val rich_text: List<RichTextBlock>
    )

    data class RichTextBlock(
        val type: String,
        val text: BlockText? = null
    )

    data class BlockText(
        val content: String
    )

    @retrofit2.http.POST("v1/pages")
    suspend fun createPage(@retrofit2.http.Body request: Request): NotionResponse
}

data class NotionResponse(
    val id: String,
    val url: String
)
