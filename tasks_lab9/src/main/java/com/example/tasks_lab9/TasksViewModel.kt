package com.example.tasks_lab9

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks_lab9.data.SortOption
import com.example.tasks_lab9.data.TaskEntity
import com.example.tasks_lab9.data.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TasksViewModel(private val repository: TasksRepository) : ViewModel() {
    val selectedDate: StateFlow<LocalDate> = repository.selectedDate.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LocalDate.now(),
    )

    val sortOption: StateFlow<SortOption> = repository.sortOption.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SortOption.DATE_ASC,
    )

    val tasks: StateFlow<List<TaskEntity>> = selectedDate
        .flatMapLatest(repository::tasksForDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectDate(date: LocalDate) {
        if (!date.isBefore(LocalDate.now())) {
            viewModelScope.launch { repository.setSelectedDate(date) }
        }
    }

    fun selectSort(option: SortOption) {
        viewModelScope.launch { repository.setSortOption(option) }
    }

    fun observeTask(id: Long) = repository.observeTask(id)

    fun saveTask(task: TaskEntity, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.saveTask(task)
            repository.setSelectedDate(LocalDate.ofEpochDay(task.dateEpochDay))
            onSaved()
        }
    }

    fun deleteTask(task: TaskEntity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteTask(task)
            onDeleted()
        }
    }
}
