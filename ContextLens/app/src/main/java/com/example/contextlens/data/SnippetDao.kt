package com.example.contextlens.data

import androidx.room.*

@Dao
interface SnippetDao {
    @Query("SELECT * FROM snippets ORDER BY createdAt DESC")
    fun getAllSnippets(): kotlinx.coroutines.flow.Flow<List<SavedSnippet>>

    @Query("SELECT * FROM snippets WHERE id = :id")
    suspend fun getSnippetById(id: Int): SavedSnippet?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnippet(snippet: SavedSnippet): Long

    @Query("DELETE FROM snippets WHERE id = :id")
    suspend fun deleteSnippet(id: Int)

    @Query("DELETE FROM snippets")
    suspend fun deleteAllSnippets()
}
