package com.example.tasks_lab9.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tasks_lab9.TasksViewModel
import com.example.tasks_lab9.data.TaskEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val editDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    taskId: Long,
    viewModel: TasksViewModel,
    onBack: () -> Unit,
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val taskFlow = remember(taskId) {
        if (taskId == 0L) kotlinx.coroutines.flow.flowOf<TaskEntity?>(null)
        else viewModel.observeTask(taskId)
    }
    val existingTask by taskFlow.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(selectedDate) }
    val currentTime = remember { LocalTime.now() }
    var hour by remember { mutableIntStateOf(currentTime.hour) }
    var minute by remember { mutableIntStateOf(currentTime.minute) }
    val context = LocalContext.current

    LaunchedEffect(existingTask?.id) {
        existingTask?.let { task ->
            title = task.title
            description = task.description
            date = LocalDate.ofEpochDay(task.dateEpochDay)
            hour = task.timeMinutes / 60
            minute = task.timeMinutes % 60
        }
    }

    fun openDatePicker() {
        DatePickerDialog(
            context,
            { _, year, month, day -> date = LocalDate.of(year, month + 1, day) },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth,
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1_000
        }.show()
    }

    fun openTimePicker() {
        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                hour = selectedHour
                minute = selectedMinute
            },
            hour,
            minute,
            true,
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == 0L) "Новая задача" else "Редактирование") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(onClick = { openDatePicker() }) {
                    Text(date.format(editDateFormatter))
                }
                Button(onClick = { openTimePicker() }) {
                    Text("%02d:%02d".format(hour, minute))
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    viewModel.saveTask(
                        TaskEntity(
                            id = existingTask?.id ?: 0,
                            title = title.trim(),
                            description = description.trim(),
                            dateEpochDay = date.toEpochDay(),
                            timeMinutes = hour * 60 + minute,
                        ),
                        onSaved = onBack,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank(),
            ) {
                Text("Сохранить")
            }
        }
    }
}
