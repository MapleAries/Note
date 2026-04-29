package com.test.note.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoDao {
    @Query("""
        SELECT * FROM memos
        WHERE (:query = '' OR title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%')
        ORDER BY isPinned DESC, updatedAt DESC
    """)
    fun getMemos(query: String): Flow<List<Memo>>

    @Upsert
    suspend fun upsert(memo: Memo)

    @Delete
    suspend fun delete(memo: Memo)
}
