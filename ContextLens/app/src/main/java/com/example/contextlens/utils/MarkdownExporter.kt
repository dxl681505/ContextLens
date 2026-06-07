package com.example.contextlens.utils

import com.example.contextlens.data.ActionType
import com.example.contextlens.data.SavedSnippet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MarkdownExporter {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun exportSnippetsToMarkdown(snippets: List<SavedSnippet>): String {
        val sb = StringBuilder()
        sb.appendLine("# ContextLens 导出记录")
        sb.appendLine()
        sb.appendLine("*导出时间：${dateFormat.format(Date())}*")
        sb.appendLine()
        sb.appendLine("---")
        sb.appendLine()

        for ((index, snippet) in snippets.withIndex()) {
            val header = when (snippet.actionType) {
                ActionType.TRANSLATE -> "🔤 翻译"
                ActionType.EXPLAIN -> "💡 解释"
                ActionType.SEARCH -> "🔍 搜索"
                ActionType.SAVE -> "📌 保存"
            }
            sb.appendLine("## ${index + 1}. $header")
            sb.appendLine()
            sb.appendLine("> **原文**\n> ")
            sb.appendLine(snippet.text.trim())
            sb.appendLine()
            snippet.aiResult?.let {
                if (it.isNotBlank()) {
                    sb.appendLine("> **AI 结果**\n> ")
                    sb.appendLine(it.trim())
                    sb.appendLine()
                }
            }
            sb.appendLine("*来源：${snippet.sourceApp ?: "未知应用"}*")
            sb.appendLine("*时间：${dateFormat.format(Date(snippet.createdAt))}*")
            sb.appendLine()
            sb.appendLine("---")
            sb.appendLine()
        }
        return sb.toString()
    }

    fun exportSingleSnippetToMarkdown(snippet: SavedSnippet): String {
        val sb = StringBuilder()
        val header = when (snippet.actionType) {
            ActionType.TRANSLATE -> "🔤 翻译"
            ActionType.EXPLAIN -> "💡 解释"
            ActionType.SEARCH -> "🔍 搜索"
            ActionType.SAVE -> "📌 保存"
        }
        sb.appendLine("# $header")
        sb.appendLine()
        sb.appendLine("> **原文**\n> ")
        sb.appendLine(snippet.text.trim())
        sb.appendLine()
        snippet.aiResult?.let {
            if (it.isNotBlank()) {
                sb.appendLine("> **AI 结果**\n> ")
                sb.appendLine(it.trim())
                sb.appendLine()
            }
        }
        sb.appendLine("*来源：${snippet.sourceApp ?: "未知应用"}*")
        sb.appendLine("*时间：${dateFormat.format(Date(snippet.createdAt))}*")
        return sb.toString()
    }
}
