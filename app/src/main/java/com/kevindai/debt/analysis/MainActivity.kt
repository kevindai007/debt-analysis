package com.kevindai.debt.analysis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kevindai.debt.analysis.navigation.Routes
import com.kevindai.debt.analysis.ui.screens.CollectScreen
import com.kevindai.debt.analysis.ui.screens.HomeScreen
import com.kevindai.debt.analysis.ui.screens.TaskDetailScreen
import com.kevindai.debt.analysis.ui.screens.TaskListScreen
import com.kevindai.debt.analysis.ui.theme.DebtanalysisTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DebtanalysisTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = Routes.Home) {
                        composable(Routes.Home) {
                            HomeScreen(
                                onGoCollect = { navController.navigate(Routes.Collect) },
                                onGoTasks = { navController.navigate(Routes.Tasks) }
                            )
                        }
                        composable(Routes.Collect) {
                            CollectScreen(
                                onFinished = { navController.popBackStack() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.Tasks) {
                            TaskListScreen(
                                onBack = { navController.popBackStack() },
                                onOpenDetail = { taskId ->
                                    navController.navigate(Routes.taskDetail(taskId))
                                }
                            )
                        }
                        composable(Routes.TaskDetail) { backStackEntry ->
                            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
                            TaskDetailScreen(
                                taskId = taskId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
