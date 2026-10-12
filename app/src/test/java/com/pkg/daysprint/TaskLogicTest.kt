package com.pkg.daysprint

import com.pkg.daysprint.data.TaskEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TaskLogicTest {

    @Test
    fun testProgressCalculation() {
        val tasks = listOf(
            TaskEntity(id = 1, title = "Task 1", category = "Work", isDone = true),
            TaskEntity(id = 2, title = "Task 2", category = "Work", isDone = false)
        )
        val completed = tasks.count { it.isDone }
        val progress = completed.toFloat() / tasks.size
        assertEquals(0.5f, progress, 0.001f)
    }

    @Test
    fun testEmptyTaskListProgress() {
        val tasks = emptyList<TaskEntity>()
        val completed = tasks.count { it.isDone }
        val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
        assertEquals(0f, progress, 0.001f)
    }

    @Test
    fun testFilterLogic() {
        val todayMillis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val tomorrowMillis = todayMillis + 24 * 60 * 60 * 1000L
        val yesterdayMillis = todayMillis - 24 * 60 * 60 * 1000L

        val tasks = listOf(
            TaskEntity(id = 1, title = "Today Task", category = "Work", dueDate = todayMillis),
            TaskEntity(id = 2, title = "Upcoming Task", category = "Work", dueDate = tomorrowMillis),
            TaskEntity(id = 3, title = "Overdue Task", category = "Work", dueDate = yesterdayMillis, isDone = false),
            TaskEntity(id = 4, title = "No Date Task", category = "Work", dueDate = null)
        )

        val todayTasks = tasks.filter { it.dueDate != null && it.dueDate >= todayMillis && it.dueDate < tomorrowMillis }
        assertEquals(1, todayTasks.size)
        assertEquals("Today Task", todayTasks[0].title)

        val overdueTasks = tasks.filter { it.dueDate != null && it.dueDate < todayMillis && !it.isDone }
        assertEquals(1, overdueTasks.size)
        assertEquals("Overdue Task", overdueTasks[0].title)
    }
}
