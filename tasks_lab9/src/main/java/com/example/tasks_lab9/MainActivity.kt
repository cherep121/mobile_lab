package com.example.tasks_lab9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.tasks_lab9.data.TasksDatabase
import com.example.tasks_lab9.data.TasksRepository
import com.example.tasks_lab9.ui.TaskListScreen
import com.example.tasks_lab9.ui.TaskEditScreen
import com.example.tasks_lab9.ui.TaskDetailsScreen

private val ComponentActivity.dataStore by preferencesDataStore(name = "task_settings")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = Room.databaseBuilder(
            applicationContext,
            TasksDatabase::class.java,
            "tasks.db",
        ).build()
        val repository = TasksRepository(database.taskDao(), dataStore)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val tasksViewModel: TasksViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                                TasksViewModel(repository) as T
                        },
                    )
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "tasks") {
                        composable("tasks") {
                            TaskListScreen(
                                viewModel = tasksViewModel,
                                onCreateTask = { navController.navigate("edit/0") },
                                onOpenTask = { navController.navigate("details/$it") },
                            )
                        }
                        composable("edit/{taskId}") { backStackEntry ->
                            TaskEditScreen(
                                taskId = backStackEntry.arguments?.getString("taskId")?.toLongOrNull() ?: 0,
                                viewModel = tasksViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("details/{taskId}") { backStackEntry ->
                            val taskId = backStackEntry.arguments
                                ?.getString("taskId")
                                ?.toLongOrNull()
                                ?: return@composable
                            TaskDetailsScreen(
                                taskId = taskId,
                                viewModel = tasksViewModel,
                                onBack = { navController.popBackStack() },
                                onEdit = { navController.navigate("edit/$taskId") },
                            )
                        }
                    }
                }
            }
        }
    }
}
