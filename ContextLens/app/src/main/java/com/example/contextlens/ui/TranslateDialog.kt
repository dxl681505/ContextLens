package com.example.contextlens.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.contextlens.R
import com.example.contextlens.databinding.DialogTranslateBinding

class TranslateDialog : DialogFragment() {
    private var _binding: DialogTranslateBinding? = null
    private val binding get() = _binding!!
    private lateinit var settingsViewModel: SettingsViewModel

    companion object {
        private const val TAG = "TranslateDialog"
        private const val EXTRA_TEXT = "selected_text"
        private const val EXTRA_SOURCE_APP = "source_app"

        fun show(context: android.app.Activity, text: String, sourceApp: String?) {
            val dialog = TranslateDialog()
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
        _binding = DialogTranslateBinding.inflate(inflater, container, false)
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
        settingsViewModel = ViewModelProvider(requireActivity())[SettingsViewModel::class.java]
        val text = arguments?.getString(EXTRA_TEXT) ?: ""
        val sourceApp = arguments?.getString(EXTRA_SOURCE_APP)

        binding.tvSourceText.text = text
        binding.tvSourceApp.text = "来源：${sourceApp ?: "未知"}"

        binding.btnTranslateSubmit.setOnClickListener {
            translateText(text)
        }

        binding.btnTranslateCopy.setOnClickListener {
            val result = binding.tvResult.text.toString()
            com.example.contextlens.utils.ClipboardUtils.copyToClipboard(
                requireContext(), "ContextLens", result
            )
            Toast.makeText(requireContext(), "已复制", Toast.LENGTH_SHORT).show()
        }
    }

    private fun translateText(text: String) {
        settingsViewModel.settings.value?.let { settings ->
            if (settings.apiKey.isBlank()) {
                Toast.makeText(requireContext(), "请先在设置中配置 API Key", Toast.LENGTH_SHORT).show()
                return
            }
            binding.tvResult.text = "翻译中..."
            binding.btnTranslateSubmit.isEnabled = false

            lifecycleScope.launchWhenStarted {
                try {
                    val result = com.example.contextlens.utils.LlmService.translate(
                        settings, text
                    )
                    activity?.runOnUiThread {
                        binding.tvResult.text = result
                        binding.btnTranslateSubmit.isEnabled = true
                        Toast.makeText(requireContext(), "翻译完成", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    activity?.runOnUiThread {
                        binding.tvResult.text = "翻译失败: ${e.message}"
                        binding.btnTranslateSubmit.isEnabled = true
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
