package com.test.note

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.test.note.ui.MemoViewModel
import com.test.note.ui.navigation.AppNavigation
import com.test.note.ui.theme.TestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel: MemoViewModel by viewModels()
        setContent {
            TestTheme {
                AppNavigation(viewModel)
            }
        }
    }
}
