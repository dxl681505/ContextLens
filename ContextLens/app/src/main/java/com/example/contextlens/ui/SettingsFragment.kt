package com.example.contextlens.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.contextlens.R
import com.example.contextlens.data.DefaultProviders
import com.example.contextlens.data.LlmProvider
import com.example.contextlens.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var settingsViewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settingsViewModel = ViewModelProvider(requireActivity())[SettingsViewModel::class.java]
        setupProviderSpinner()
        loadSettings()
        setupListeners()
    }

    private fun setupProviderSpinner() {
        val providerOptions = listOf("OpenAI", "DeepSeek", "Gemini")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            providerOptions
        )
        binding.spinnerProvider.adapter = adapter
    }

    private fun loadSettings() {
        settingsViewModel.settings.observe(viewLifecycleOwner) { settings ->
            binding.etBaseUrl.setText(settings.baseUrl)
            binding.etApiKey.setText(settings.apiKey)
            binding.etModel.setText(settings.model)
            binding.etTranslatePrompt.setText(settings.translatePrompt)
            binding.etExplainPrompt.setText(settings.explainPrompt)
            binding.etSearchEngine.setText(settings.searchEngineUrl)
            binding.etNotionApiKey.setText(settings.notionApiKey)
            binding.etNotionDatabaseId.setText(settings.notionDatabaseId)
            binding.spinnerProvider.setSelection(
                when (settings.provider) {
                    LlmProvider.OPENAI -> 0
                    LlmProvider.DEEPSEEK -> 1
                    LlmProvider.GEMINI -> 2
                    else -> 0
                }
            )
        }
    }

    private fun setupListeners() {
        binding.btnPresetOpenAI.setOnClickListener { fillPreset(DefaultProviders.OPENAI) }
        binding.btnPresetDeepSeek.setOnClickListener { fillPreset(DefaultProviders.DEEPSEEK) }
        binding.btnPresetGemini.setOnClickListener { fillPreset(DefaultProviders.GEMINI) }
        binding.btnSave.setOnClickListener { saveSettings() }
        binding.btnTestConnection.setOnClickListener { testConnection() }
    }

    private fun fillPreset(preset: Triple<String, String, LlmProvider>) {
        binding.etBaseUrl.setText(preset.first)
        binding.etModel.setText(preset.second)
        binding.spinnerProvider.setSelection(
            when (preset.third) {
                LlmProvider.OPENAI -> 0
                LlmProvider.DEEPSEEK -> 1
                LlmProvider.GEMINI -> 2
                else -> 0
            }
        )
        val name = when (preset.third) {
            LlmProvider.OPENAI -> "OpenAI"
            LlmProvider.DEEPSEEK -> "DeepSeek"
            LlmProvider.GEMINI -> "Gemini"
            else -> "未知"
        }
        Toast.makeText(requireContext(), "已填入 $name 预设", Toast.LENGTH_SHORT).show()
    }

    private fun saveSettings() {
        val baseUrl = binding.etBaseUrl.text.toString().trim()
        val apiKey = binding.etApiKey.text.toString().trim()
        val model = binding.etModel.text.toString().trim()
        val translatePrompt = binding.etTranslatePrompt.text.toString().trim()
        val explainPrompt = binding.etExplainPrompt.text.toString().trim()
        val searchEngine = binding.etSearchEngine.text.toString().trim()
        val notionApiKey = binding.etNotionApiKey.text.toString().trim()
        val notionDatabaseId = binding.etNotionDatabaseId.text.toString().trim()
        val providerIndex = binding.spinnerProvider.selectedItemPosition

        val provider = when (providerIndex) {
            0 -> LlmProvider.OPENAI
            1 -> LlmProvider.DEEPSEEK
            2 -> LlmProvider.GEMINI
            else -> LlmProvider.OPENAI
        }

        settingsViewModel.updateSettings(
            provider = provider,
            baseUrl = baseUrl,
            apiKey = apiKey,
            model = model,
            translatePrompt = translatePrompt,
            explainPrompt = explainPrompt,
            searchEngineUrl = searchEngine,
            notionApiKey = notionApiKey,
            notionDatabaseId = notionDatabaseId
        )
        Toast.makeText(requireContext(), "设置已保存", Toast.LENGTH_SHORT).show()
    }

    private fun testConnection() {
        val baseUrl = binding.etBaseUrl.text.toString().trim()
        val apiKey = binding.etApiKey.text.toString().trim()
        val model = binding.etModel.text.toString().trim()

        if (baseUrl.isBlank() || apiKey.isBlank() || model.isBlank()) {
            Toast.makeText(requireContext(), "请填写完整信息", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnTestConnection.isEnabled = false
        binding.btnTestConnection.text = "测试中..."

        lifecycleScope.launchWhenStarted {
            val result = com.example.contextlens.utils.LlmService.testConnection(
                baseUrl, apiKey, model
            )
            activity?.runOnUiThread {
                binding.btnTestConnection.isEnabled = true
                binding.btnTestConnection.text = "测试连接"
                if (result.isSuccess) {
                    Toast.makeText(requireContext(), result.getOrNull() ?: "连接成功", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), "连接失败: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
