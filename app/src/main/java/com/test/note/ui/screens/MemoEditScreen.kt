package com.test.note.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.test.note.data.Memo
import com.test.note.ui.MemoViewModel
import com.test.note.ui.components.ColorPickerRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoEditScreen(viewModel: MemoViewModel, memoId: Long?, onBack: () -> Unit) {
    val memos by viewModel.memos.collectAsStateWithLifecycle()
    val existing = remember(memoId, memos) { memos.find { it.id == memoId } }

    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var content by remember(existing) { mutableStateOf(existing?.content ?: "") }
    var colorIndex by remember(existing) { mutableIntStateOf(existing?.colorIndex ?: 0) }

    fun save() {
        if (title.isBlank() && content.isBlank()) { onBack(); return }
        val memo = Memo(
            id = existing?.id ?: 0,
            title = title.trim(),
            content = content.trim(),
            colorIndex = colorIndex,
            isPinned = existing?.isPinned ?: false,
            updatedAt = System.currentTimeMillis()
        )
        viewModel.upsert(memo)
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (memoId == null) "New Memo" else "Edit Memo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = ::save) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Title") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("Note...") },
                keyboardOptions = KeyboardOptions(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorPickerRow(selected = colorIndex, onSelect = { colorIndex = it })
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
