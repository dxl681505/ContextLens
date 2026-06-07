package com.example.contextlens.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.contextlens.R
import com.example.contextlens.databinding.DialogSearchBinding
import com.example.contextlens.utils.PromptTemplate

class SearchDialog : DialogFragment() {
    private var _binding: DialogSearchBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val EXTRA_TEXT = "selected_text"

        fun show(context: android.app.Activity, text: String) {
            val dialog = SearchDialog()
            dialog.arguments = Bundle().apply {
                putString(EXTRA_TEXT, text)
            }
            dialog.show(context.supportFragmentManager, "SearchDialog")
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
        _binding = DialogSearchBinding.inflate(inflater, container, false)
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
        val text = arguments?.getString(EXTRA_TEXT) ?: ""
        binding.tvSourceText.text = text
        binding.etCustomQuery.hint = "自定义搜索内容..."

        binding.btnSearchGoogle.setOnClickListener {
            val query = binding.etCustomQuery.text?.toString()?.ifBlank { text } ?: text
            openSearch("https://www.google.com/search?q=${Uri.encode(query)}")
        }

        binding.btnSearchBaidu.setOnClickListener {
            val query = binding.etCustomQuery.text?.toString()?.ifBlank { text } ?: text
            openSearch("https://www.baidu.com/s?wd=${Uri.encode(query)}")
        }

        binding.btnSearchDuckDuckGo.setOnClickListener {
            val query = binding.etCustomQuery.text?.toString()?.ifBlank { text } ?: text
            openSearch("https://duckduckgo.com/?q=${Uri.encode(query)}")
        }

        binding.btnSearchCustom.setOnClickListener {
            val query = binding.etCustomQuery.text?.toString()?.ifBlank { text } ?: text
            val mainActivity = requireActivity() as? com.example.contextlens.ui.MainActivity
            val settingsVm = mainActivity?.let {
                ViewModelProvider(it)[SettingsViewModel::class.java]
            }
            val settings = settingsVm?.settings?.value
            val customUrl = settings?.searchEngineUrl ?: "https://www.google.com/search?q={query}"
            val searchUrl = PromptTemplate.processSearchUrl(customUrl, query)
            openSearch(searchUrl)
        }
    }

    private fun openSearch(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            dismiss()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "无法打开浏览器", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
