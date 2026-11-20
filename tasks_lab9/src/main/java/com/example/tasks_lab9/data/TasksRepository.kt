package com.example.tasks_lab9.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

enum class SortOption { DATE_ASC, DATE_DESC, ALPHABETICAL }

class TasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>,
) {
    private val selectedDateKey = longPreferencesKey("selected_date")
    private val sortOptionKey = stringPreferencesKey("sort_option")

    val selectedDate: Flow<LocalDate> = dataStore.data.map { preferences ->
        val savedDate = LocalDate.ofEpochDay(
            preferences[selectedDateKey] ?: LocalDate.now().toEpochDay(),
        )
        if (savedDate.isBefore(LocalDate.now())) LocalDate.now() else savedDate
    }

    val sortOption: Flow<SortOption> = dataStore.data.map { preferences ->
        runCatching { SortOption.valueOf(preferences[sortOptionKey].orEmpty()) }
            .getOrDefault(SortOption.DATE_ASC)
    }

    fun tasksForDate(date: LocalDate): Flow<List<TaskEntity>> =
        combine(taskDao.observeForDate(date.toEpochDay()), sortOption) { tasks, sorting ->
            when (sorting) {
                SortOption.DATE_ASC -> tasks.sortedBy { it.timeMinutes }
                SortOption.DATE_DESC -> tasks.sortedByDescending { it.timeMinutes }
                SortOption.ALPHABETICAL -> tasks.sortedBy { it.title.lowercase() }
            }
        }

    fun observeTask(id: Long): Flow<TaskEntity?> = taskDao.observeById(id)

    suspend fun getTask(id: Long): TaskEntity? = taskDao.getById(id)

    suspend fun setSelectedDate(date: LocalDate) {
        dataStore.edit { it[selectedDateKey] = date.toEpochDay() }
    }

    suspend fun setSortOption(option: SortOption) {
        dataStore.edit { it[sortOptionKey] = option.name }
    }

    suspend fun saveTask(task: TaskEntity) = taskDao.save(task)

    suspend fun deleteTask(task: TaskEntity) = taskDao.delete(task)
}
