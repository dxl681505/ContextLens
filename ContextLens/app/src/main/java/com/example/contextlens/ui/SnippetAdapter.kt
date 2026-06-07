package com.example.contextlens.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contextlens.R
import com.example.contextlens.data.ActionType
import com.example.contextlens.data.SavedSnippet
import java.text.SimpleDateFormat
import java.util.Locale

class SnippetAdapter(
    private val onItemClick: (SavedSnippet) -> Unit
) : ListAdapter<SavedSnippet, SnippetAdapter.ViewHolder>(SnippetDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_snippet, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        private val tvSource: TextView = view.findViewById(R.id.tvSource)
        private val tvText: TextView = view.findViewById(R.id.tvText)
        private val tvTime: TextView = view.findViewById(R.id.tvTime)

        fun bind(snippet: SavedSnippet) {
            val actionText = when (snippet.actionType) {
                ActionType.TRANSLATE -> "翻译"
                ActionType.EXPLAIN -> "解释"
                ActionType.SEARCH -> "搜索"
                ActionType.SAVE -> "保存"
            }
            tvTitle.text = actionText
            tvSource.text = snippet.sourceApp ?: "未知应用"
            tvText.text = snippet.text
            tvTime.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(java.util.Date(snippet.createdAt))

            itemView.setOnClickListener { onItemClick(snippet) }
        }
    }

    class SnippetDiffCallback : DiffUtil.ItemCallback<SavedSnippet>() {
        override fun areItemsTheSame(oldItem: SavedSnippet, newItem: SavedSnippet) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: SavedSnippet, newItem: SavedSnippet) =
            oldItem == newItem
    }
}
