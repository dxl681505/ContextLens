package com.example.contextlens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.contextlens.data.ActionType
import com.example.contextlens.databinding.ActivityProcessTextBinding
import com.example.contextlens.ui.ExplainDialog
import com.example.contextlens.ui.SaveDialog
import com.example.contextlens.ui.SearchDialog
import com.example.contextlens.ui.TranslateDialog

class ProcessTextActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProcessTextBinding

    companion object {
        const val EXTRA_ACTION_TYPE = "action_type"
        private const val TAG = "ProcessTextActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProcessTextBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val text = intent.getStringExtra("android.intent.extra.PROCESS_TEXT") ?: ""
        val sourceApp = intent.getStringExtra("android.intent.extra.PROCESS_TEXT_READONLY")
        val actionName = intent.getStringExtra(EXTRA_ACTION_TYPE)

        Log.d(TAG, "Text: $text, Action: $actionName, Source: $sourceApp")

        if (text.isBlank()) {
            Toast.makeText(this, "未检测到选中文本", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val actionType = when (actionName) {
            "translate" -> ActionType.TRANSLATE
            "explain" -> ActionType.EXPLAIN
            "search" -> ActionType.SEARCH
            "save" -> ActionType.SAVE
            else -> ActionType.SAVE
        }

        when (actionType) {
            ActionType.TRANSLATE -> TranslateDialog.show(this, text, sourceApp)
            ActionType.EXPLAIN -> ExplainDialog.show(this, text, sourceApp)
            ActionType.SEARCH -> SearchDialog.show(this, text)
            ActionType.SAVE -> SaveDialog.show(this, text, sourceApp)
        }
        finish()
    }
}
