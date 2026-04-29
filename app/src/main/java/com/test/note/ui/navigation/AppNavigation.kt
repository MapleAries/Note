package com.test.note.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.test.note.ui.MemoViewModel
import com.test.note.ui.screens.MemoEditScreen
import com.test.note.ui.screens.MemoListScreen

sealed class Screen(val route: String) {
    object List : Screen("list")
    object Edit : Screen("edit?memoId={memoId}") {
        fun createRoute(memoId: Long? = null) =
            if (memoId != null) "edit?memoId=$memoId" else "edit"
    }
}

@Composable
fun AppNavigation(viewModel: MemoViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.List.route) {
        composable(Screen.List.route) {
            MemoListScreen(
                viewModel = viewModel,
                onNavigateToEdit = { id -> navController.navigate(Screen.Edit.createRoute(id)) }
            )
        }
        composable(
            route = Screen.Edit.route,
            arguments = listOf(navArgument("memoId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val memoId = backStackEntry.arguments?.getLong("memoId")?.takeIf { it != -1L }
            MemoEditScreen(
                viewModel = viewModel,
                memoId = memoId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
