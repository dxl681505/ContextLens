package com.example.contextlens.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.contextlens.R
import com.example.contextlens.data.ActionType
import com.example.contextlens.data.SavedSnippet
import com.example.contextlens.databinding.DialogSaveBinding
import java.text.SimpleDateFormat
import java.util.Locale

class SaveDialog : DialogFragment() {
    private var _binding: DialogSaveBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "SaveDialog"
        private const val EXTRA_TEXT = "selected_text"
        private const val EXTRA_SOURCE_APP = "source_app"

        fun show(context: android.app.Activity, text: String, sourceApp: String?) {
            val dialog = SaveDialog()
            dialog.arguments = Bundle().apply {
                putString(EXTRA_TEXT, text)
                putString(EXTRA_SOURCE_APP, sourceApp)
            }
            dialog.show(context.supportFragmentManager, TAG)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FrostedDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSaveBinding.inflate(inflater, container, false)
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setWindowAnimations(android.R.style.Animation_Dialog)
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val historyViewModel = ViewModelProvider(requireActivity())[HistoryViewModel::class.java]
        val text = arguments?.getString(EXTRA_TEXT) ?: ""
        val sourceApp = arguments?.getString(EXTRA_SOURCE_APP)

        binding.tvSourceText.text = text
        binding.tvSourceApp.text = "来源：${sourceApp ?: "未知"}"

        binding.btnSaveLocal.setOnClickListener {
            saveToLocal(historyViewModel, text, sourceApp)
        }

        binding.btnSaveObsidian.setOnClickListener {
            saveToObsidian(historyViewModel, text, sourceApp)
        }

        binding.btnSaveNotion.setOnClickListener {
            saveToNotion(historyViewModel, text, sourceApp)
        }
    }

    private fun saveToLocal(vm: HistoryViewModel, text: String, sourceApp: String?) {
        val snippet = SavedSnippet(
            text = text,
            sourceApp = sourceApp,
            actionType = ActionType.SAVE
        )
        vm.insertSnippet(snippet)
        Toast.makeText(requireContext(), "已保存到本地", Toast.LENGTH_SHORT).show()
        dismiss()
    }

    private fun saveToObsidian(vm: HistoryViewModel, text: String, sourceApp: String?) {
        if (com.example.contextlens.utils.ObsidianHelper.isObsidianInstalled(requireContext())) {
            val markdown = com.example.contextlens.utils.ObsidianHelper.buildMarkdownCard(
                text = text,
                aiResult = null,
                actionType = ActionType.SAVE,
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(System.currentTimeMillis()),
                sourceApp = sourceApp
            )
            val success = com.example.contextlens.utils.ObsidianHelper.openInObsidian(
                requireContext(), markdown
            )
            if (success) {
                saveToLocal(vm, text, sourceApp)
                Toast.makeText(requireContext(), "已发送到 Obsidian", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "发送失败", Toast.LENGTH_SHORT).show()
            }
            dismiss()
        } else {
            val markdown = com.example.contextlens.utils.ObsidianHelper.buildMarkdownCard(
                text = text,
                aiResult = null,
                actionType = ActionType.SAVE,
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(System.currentTimeMillis()),
                sourceApp = sourceApp
            )
            com.example.contextlens.utils.ClipboardUtils.copyToClipboard(requireContext(), "Obsidian Card", markdown)
            val snippet = SavedSnippet(
                text = text,
                sourceApp = sourceApp,
                actionType = ActionType.SAVE,
                aiResult = markdown
            )
            vm.insertSnippet(snippet)
            Toast.makeText(requireContext(), "未安装 Obsidian，已保存 Markdown 到剪贴板", Toast.LENGTH_LONG).show()
            dismiss()
        }
    }

    private fun saveToNotion(vm: HistoryViewModel, text: String, sourceApp: String?) {
        val mainActivity = requireActivity() as? com.example.contextlens.ui.MainActivity
        val settingsVm = mainActivity?.let {
            ViewModelProvider(it)[SettingsViewModel::class.java]
        }
        val settings = settingsVm?.settings?.value

        if (settings == null || settings.notionApiKey.isBlank() || settings.notionDatabaseId.isBlank()) {
            Toast.makeText(requireContext(), "请在设置中配置 Notion API Key 和 Database ID", Toast.LENGTH_LONG).show()
            return
        }

        Toast.makeText(requireContext(), "正在同步到 Notion...", Toast.LENGTH_SHORT).show()
        val snippet = SavedSnippet(
            text = text,
            sourceApp = sourceApp,
            actionType = ActionType.SAVE
        )
        vm.insertSnippet(snippet)
        Toast.makeText(requireContext(), "已保存到本地，Notion 同步待实现", Toast.LENGTH_LONG).show()
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
