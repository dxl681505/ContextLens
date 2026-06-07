package com.example.contextlens.utils

import android.content.Context

object PromptTemplate {
    private const val SELECTED_TEXT_PLACEHOLDER = "{selected_text}"
    private const val TARGET_LANG_PLACEHOLDER = "{target_lang}"
    private const val QUERY_PLACEHOLDER = "{query}"
    private const val SOURCE_APP_PLACEHOLDER = "{source_app}"

    fun processTranslatePrompt(template: String, selectedText: String, targetLang: String = "中文", sourceApp: String? = null): String {
        var result = template.replace(SELECTED_TEXT_PLACEHOLDER, selectedText.ifBlank { "（无文本）" })
            .replace(TARGET_LANG_PLACEHOLDER, targetLang)
        if (sourceApp != null) {
            result = result.replace(SOURCE_APP_PLACEHOLDER, sourceApp)
        }
        return result
    }

    fun processExplainPrompt(template: String, selectedText: String, sourceApp: String? = null): String {
        var result = template.replace(SELECTED_TEXT_PLACEHOLDER, selectedText.ifBlank { "（无文本）" })
        if (sourceApp != null) {
            result = result.replace(SOURCE_APP_PLACEHOLDER, sourceApp)
        }
        return result
    }

    fun processSearchUrl(template: String, query: String): String {
        return template.replace(QUERY_PLACEHOLDER, query)
    }
}
