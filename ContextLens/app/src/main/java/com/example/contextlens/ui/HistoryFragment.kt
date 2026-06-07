package com.example.contextlens.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contextlens.R
import com.example.contextlens.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: SnippetAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[HistoryViewModel::class.java]
        setupRecyclerView()
        setupToolbar()
        observeSnippets()
    }

    private fun setupRecyclerView() {
        adapter = SnippetAdapter { snippet ->
            showSnippetOptions(snippet)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun setupToolbar() {
        binding.btnClearAll.setOnClickListener { showClearConfirmation() }
        binding.btnExportMarkdown.setOnClickListener { exportAllMarkdown() }
    }

    private fun observeSnippets() {
        viewModel.snippets.observe(viewLifecycleOwner) { snippets ->
            adapter.submitList(snippets)
            binding.tvEmpty.visibility = if (snippets.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showSnippetOptions(snippet: com.example.contextlens.data.SavedSnippet) {
        val items = arrayOf("查看详情", "导出本条 Markdown", "删除")
        AlertDialog.Builder(requireContext())
            .setTitle("操作")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        Toast.makeText(requireContext(), "原文：${snippet.text}", Toast.LENGTH_LONG).show()
                    }
                    1 -> exportSingleMarkdown(snippet)
                    2 -> viewModel.deleteSnippet(snippet.id)
                }
            }
            .show()
    }

    private fun exportSingleMarkdown(snippet: com.example.contextlens.data.SavedSnippet) {
        val markdown = com.example.contextlens.utils.MarkdownExporter.exportSingleSnippetToMarkdown(snippet)
        com.example.contextlens.utils.ClipboardUtils.copyToClipboard(requireContext(), "ContextLens", markdown)
        Toast.makeText(requireContext(), "已复制到剪贴板", Toast.LENGTH_SHORT).show()
    }

    private fun exportAllMarkdown() {
        viewModel.snippets.value?.let { snippets ->
            val markdown = com.example.contextlens.utils.MarkdownExporter.exportSnippetsToMarkdown(snippets)
            com.example.contextlens.utils.ClipboardUtils.copyToClipboard(requireContext(), "ContextLens 全部", markdown)
            Toast.makeText(requireContext(), "已导出到剪贴板", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showClearConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("确认清空")
            .setMessage("确定要删除所有历史记录吗？此操作不可撤销。")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteAllSnippets()
                Toast.makeText(requireContext(), "已清空", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
