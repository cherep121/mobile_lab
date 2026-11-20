package com.example.tasks_lab9.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tasks_lab9.TasksViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val detailsDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailsScreen(
    taskId: Long,
    viewModel: TasksViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val task by viewModel.observeTask(taskId).collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задача") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
            )
        },
    ) { padding ->
        val currentTask = task
        if (currentTask == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Задача не найдена")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            ) {
                Text(currentTask.title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Дата: ${LocalDate.ofEpochDay(currentTask.dateEpochDay).format(detailsDateFormatter)}")
                Text("Время: ${currentTask.timeText}")
                Spacer(Modifier.height(12.dp))
                Text(if (currentTask.description.isBlank()) "Описание отсутствует" else currentTask.description)
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Изменить")
                    }
                    Button(
                        onClick = { viewModel.deleteTask(currentTask, onBack) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Удалить")
                    }
                }
            }
        }
    }
}
