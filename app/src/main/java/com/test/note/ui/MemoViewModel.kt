package com.test.note.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.test.note.data.Memo
import com.test.note.data.MemoDatabase
import com.test.note.data.MemoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MemoViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = MemoRepository(
        MemoDatabase.getInstance(application).memoDao()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val memos: StateFlow<List<Memo>> = _searchQuery
        .flatMapLatest { query -> repo.getMemos(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun upsert(memo: Memo) = viewModelScope.launch { repo.upsert(memo) }

    fun delete(memo: Memo) = viewModelScope.launch { repo.delete(memo) }

    fun togglePin(memo: Memo) = viewModelScope.launch {
        repo.upsert(memo.copy(isPinned = !memo.isPinned, updatedAt = System.currentTimeMillis()))
    }
}
