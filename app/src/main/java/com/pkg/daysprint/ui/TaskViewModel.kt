package com.pkg.daysprint.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pkg.daysprint.data.AppDatabase
import com.pkg.daysprint.data.TaskEntity
import com.pkg.daysprint.data.TaskRepository
import com.pkg.daysprint.util.ReminderUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class TaskFilter {
    ALL, TODAY, UPCOMING, OVERDUE, DAILY
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository

    val tasks: StateFlow<List<TaskEntity>>

    var currentFilter by mutableStateOf(TaskFilter.ALL)
        private set

    fun setFilter(filter: TaskFilter) {
        currentFilter = filter
    }

    init {
        val taskDao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        tasks = repository.allTasks
            .map { list ->
                val todayMidnight = getTodayMidnightMillis()
                list.map { task ->
                    val isPastMidnight = (task.lastCompletedDate != null) && (task.lastCompletedDate < todayMidnight)
                    if (task.isDaily && task.isDone && isPastMidnight) {
                        val resetTask = task.copy(isDone = false, lastCompletedDate = null)
                        viewModelScope.launch {
                            repository.update(resetTask)
                        }
                        resetTask
                    } else {
                        task
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )
    }

    private fun getTodayMidnightMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun addTask(title: String, category: String, dueDate: Long?, reminderTime: Long?, isReminderEnabled: Boolean, isDaily: Boolean) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title,
                category = category,
                isDone = false,
                dueDate = dueDate,
                reminderTime = reminderTime,
                isReminderEnabled = isReminderEnabled,
                isDaily = isDaily,
            )
            val id = repository.insert(task)
            val insertedTask = task.copy(id = id.toInt())
            ReminderUtils.scheduleReminder(getApplication(), insertedTask)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            val updated = if ((task.isDaily && task.isDone) && (task.lastCompletedDate == null)) {
                task.copy(lastCompletedDate = System.currentTimeMillis())
            } else if (task.isDaily && !task.isDone) {
                task.copy(lastCompletedDate = null)
            } else {
                task
            }
            repository.update(updated)
            ReminderUtils.scheduleReminder(getApplication(), updated)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            ReminderUtils.cancelReminder(getApplication(), task.id)
            repository.delete(task)
        }
    }
}
