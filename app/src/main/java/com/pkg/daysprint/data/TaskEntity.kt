package com.pkg.daysprint.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val category: String,
    val priority: String = "Medium",
    val repeatInterval: String = "None",
    val isDone: Boolean = false,
    val dueDate: Long? = null,
    val reminderTime: Long? = null,
    val isReminderEnabled: Boolean = false,
    val isDaily: Boolean = false,
    val lastCompletedDate: Long? = null,
    val streakCount: Int = 0,
    val subtasks: String = "",
)


