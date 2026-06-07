package com.example.contextlens.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "snippets")
data class SavedSnippet(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val sourceApp: String?,
    val actionType: ActionType,
    val aiResult: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val obsidianFilename: String? = null,
    val notionPageId: String? = null
)

enum class ActionType {
    TRANSLATE,
    EXPLAIN,
    SEARCH,
    SAVE
}
