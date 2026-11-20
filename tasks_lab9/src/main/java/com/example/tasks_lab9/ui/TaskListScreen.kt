package com.example.tasks_lab9.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tasks_lab9.TasksViewModel
import com.example.tasks_lab9.data.SortOption
import com.example.tasks_lab9.data.TaskEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: TasksViewModel,
    onCreateTask: () -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    var sortExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun openCalendar() {
        DatePickerDialog(
            context,
            { _, year, month, day -> viewModel.selectDate(LocalDate.of(year, month + 1, day)) },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth,
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1_000
        }.show()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Задачи") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateTask) { Text("+") }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Button(
                    onClick = { viewModel.selectDate(selectedDate.minusDays(1)) },
                    enabled = selectedDate.isAfter(LocalDate.now()),
                ) { Text("Назад") }
                Text(
                    text = selectedDate.format(dateFormatter),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { openCalendar() },
                )
                Button(onClick = { viewModel.selectDate(selectedDate.plusDays(1)) }) {
                    Text("Вперёд")
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = { openCalendar() }) { Text("Календарь") }
                Box {
                    Button(onClick = { sortExpanded = true }) {
                        Text(sortOption.title)
                    }
                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.title) },
                                onClick = {
                                    viewModel.selectSort(option)
                                    sortExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (tasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("На этот день задач нет")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        TaskCard(task = task, onClick = { onOpenTask(task.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: TaskEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold)
            Text(task.timeText)
            if (task.description.isNotBlank()) Text(task.description, maxLines = 2)
        }
    }
}

val TaskEntity.timeText: String
    get() = "%02d:%02d".format(timeMinutes / 60, timeMinutes % 60)

private val SortOption.title: String
    get() = when (this) {
        SortOption.DATE_ASC -> "Сначала ранние"
        SortOption.DATE_DESC -> "Сначала поздние"
        SortOption.ALPHABETICAL -> "По алфавиту"
    }
