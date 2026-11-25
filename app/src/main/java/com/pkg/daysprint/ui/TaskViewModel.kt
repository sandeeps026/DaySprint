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
import com.pkg.daysprint.util.DateUtils
import com.pkg.daysprint.util.ReminderUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )
        refreshForNewDay()
    }

    fun refreshForNewDay() {
        viewModelScope.launch {
            val todayMidnight = DateUtils.todayMidnightMillis()
            val yesterdayMidnight = DateUtils.yesterdayMidnightMillis()
            val currentTasks = repository.allTasks.first()

            currentTasks.forEach { task ->
                if (!DateUtils.isDailyHabit(task)) return@forEach

                val lastCompleted = task.lastCompletedDate
                val needsDailyReset = task.isDone && lastCompleted != null && lastCompleted < todayMidnight
                val missedYesterday = !task.isDone && lastCompleted != null &&
                    lastCompleted < yesterdayMidnight && task.streakCount > 0

                if (needsDailyReset || missedYesterday) {
                    val streakLost = lastCompleted < yesterdayMidnight
                    val updatedTask = task.copy(
                        isDone = false,
                        lastCompletedDate = if (needsDailyReset) null else lastCompleted,
                        streakCount = if (streakLost) 0 else task.streakCount,
                    )
                    repository.update(updatedTask)
                    if (needsDailyReset && updatedTask.isReminderEnabled) {
                        ReminderUtils.scheduleReminder(getApplication(), updatedTask)
                    }
                }
            }
        }
    }

    fun addTask(
        title: String,
        category: String,
        description: String = "",
        priority: String = "Medium",
        repeatInterval: String = "None",
        dueDate: Long? = null,
        reminderTime: Long? = null,
        isReminderEnabled: Boolean = false,
        isDaily: Boolean = false,
        subtasks: String = "",
    ) {
        viewModelScope.launch {
            val normalizedRepeat = when {
                repeatInterval.equals("Never", ignoreCase = true) -> "None"
                isDaily && repeatInterval.equals("None", ignoreCase = true) -> "Daily"
                else -> repeatInterval
            }
            val task = TaskEntity(
                title = title,
                description = description,
                category = category,
                priority = priority,
                repeatInterval = normalizedRepeat,
                isDone = false,
                dueDate = dueDate,
                reminderTime = reminderTime,
                isReminderEnabled = isReminderEnabled,
                isDaily = isDaily || normalizedRepeat.equals("Daily", ignoreCase = true),
                streakCount = 0,
                subtasks = subtasks,
            )
            val id = repository.insert(task)
            val insertedTask = task.copy(id = id.toInt())
            ReminderUtils.scheduleReminder(getApplication(), insertedTask)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            val todayMidnight = DateUtils.todayMidnightMillis()
            val isRepeating = DateUtils.isRepeatingTask(task)

            val updated = if (isRepeating) {
                if (task.isDone && task.lastCompletedDate == null) {
                    task.copy(
                        lastCompletedDate = System.currentTimeMillis(),
                        streakCount = task.streakCount + 1,
                    )
                } else if (!task.isDone && task.lastCompletedDate != null) {
                    val completedToday = task.lastCompletedDate >= todayMidnight
                    task.copy(
                        lastCompletedDate = null,
                        streakCount = if (completedToday) (task.streakCount - 1).coerceAtLeast(0) else task.streakCount,
                    )
                } else {
                    task
                }
            } else {
                if (task.isDone && task.lastCompletedDate == null) {
                    task.copy(lastCompletedDate = System.currentTimeMillis())
                } else if (!task.isDone && task.lastCompletedDate != null) {
                    task.copy(lastCompletedDate = null)
                } else {
                    task
                }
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
