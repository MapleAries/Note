package com.test.note.data

import kotlinx.coroutines.flow.Flow

class MemoRepository(private val dao: MemoDao) {
    fun getMemos(query: String): Flow<List<Memo>> = dao.getMemos(query)
    suspend fun upsert(memo: Memo) = dao.upsert(memo)
    suspend fun delete(memo: Memo) = dao.delete(memo)
}
