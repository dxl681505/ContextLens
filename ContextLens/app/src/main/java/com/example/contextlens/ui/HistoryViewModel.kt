package com.example.contextlens.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.contextlens.ContextLensApp
import com.example.contextlens.data.AppDatabase
import com.example.contextlens.data.SavedSnippet
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val snippetDao = AppDatabase.getDatabase(application).snippetDao()
    val snippets: LiveData<List<SavedSnippet>> = snippetDao.getAllSnippets()

    fun insertSnippet(snippet: SavedSnippet) {
        viewModelScope.launch {
            snippetDao.insertSnippet(snippet)
        }
    }

    fun deleteSnippet(id: Int) {
        viewModelScope.launch {
            snippetDao.deleteSnippet(id)
        }
    }

    fun deleteAllSnippets() {
        viewModelScope.launch {
            snippetDao.deleteAllSnippets()
        }
    }
}
