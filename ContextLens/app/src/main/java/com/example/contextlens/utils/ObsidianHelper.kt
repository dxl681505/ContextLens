package com.example.contextlens.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.contextlens.data.ActionType
import com.example.contextlens.data.DefaultProviders
import com.example.contextlens.data.LlmProvider

object ObsidianHelper {
    private const val OBSIDIAN_PACKAGE = "md.obsidian"
    private const val DEFAULT_FILE_PREFIX = "ContextLens_"

    fun buildMarkdownCard(text: String, aiResult: String?, actionType: ActionType, timestamp: String, sourceApp: String?): String {
        val header = when (actionType) {
            ActionType.TRANSLATE -> "🔤 **翻译**"
            ActionType.EXPLAIN -> "💡 **解释**"
            ActionType.SEARCH -> "🔍 **搜索**"
            ActionType.SAVE -> "📌 **保存**"
        }
        val sb = StringBuilder()
        sb.appendLine("# $header")
        sb.appendLine()
        sb.appendLine("> **原文**\n> ")
        sb.appendLine(text.trim())
        sb.appendLine()
        aiResult?.let {
            if (it.isNotBlank()) {
                sb.appendLine("> **AI 分析**\n> ")
                sb.appendLine(it.trim())
                sb.appendLine()
            }
        }
        sb.appendLine("---")
        sb.appendLine("*来源：${sourceApp ?: "未知应用"}*")
        sb.appendLine("*时间：$timestamp*")
        return sb.toString()
    }

    fun openInObsidian(context: Context, markdownContent: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("obsidian://new?vault=Notes&file=$DEFAULT_FILE_PREFIX${System.currentTimeMillis()}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun isObsidianInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo(OBSIDIAN_PACKAGE, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun getDefaultProvider(): Triple<String, String, LlmProvider> {
        return DefaultProviders.OPENAI
    }

    fun getProviderOptions(): List<Triple<String, String, LlmProvider>> {
        return listOf(DefaultProviders.OPENAI, DefaultProviders.DEEPSEEK, DefaultProviders.GEMINI)
    }
}
