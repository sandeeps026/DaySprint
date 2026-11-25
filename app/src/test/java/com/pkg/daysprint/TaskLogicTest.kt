package com.pkg.daysprint

import com.pkg.daysprint.data.TaskEntity
import com.pkg.daysprint.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TaskLogicTest {

    @Test
    fun testProgressCalculation() {
        val tasks = listOf(
            TaskEntity(id = 1, title = "Task 1", category = "Work", isDone = true),
            TaskEntity(id = 2, title = "Task 2", category = "Work", isDone = false),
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
        val todayMillis = DateUtils.todayMidnightMillis()
        val tomorrowMillis = DateUtils.tomorrowMidnightMillis(todayMillis)
        val yesterdayMillis = DateUtils.yesterdayMidnightMillis(todayMillis)

        val todayWithTime = todayMillis + 9 * 60 * 60 * 1000L

        val tasks = listOf(
            TaskEntity(id = 1, title = "Today Task", category = "Work", dueDate = todayWithTime),
            TaskEntity(id = 2, title = "Upcoming Task", category = "Work", dueDate = tomorrowMillis),
            TaskEntity(id = 3, title = "Overdue Task", category = "Work", dueDate = yesterdayMillis, isDone = false),
            TaskEntity(id = 4, title = "No Date Task", category = "Work", dueDate = null),
            TaskEntity(id = 5, title = "Old Daily Habit", category = "Personal", dueDate = yesterdayMillis, isDaily = true, repeatInterval = "Daily"),
        )

        val todayTasks = tasks.filter { DateUtils.isTaskDueToday(it, todayMillis) }
        assertEquals(2, todayTasks.size)
        assertTrue(todayTasks.any { it.title == "Today Task" })
        assertTrue(todayTasks.any { it.title == "Old Daily Habit" })

        val upcomingTasks = tasks.filter { DateUtils.isTaskUpcoming(it, todayMillis) }
        assertEquals(1, upcomingTasks.size)
        assertEquals("Upcoming Task", upcomingTasks[0].title)

        val overdueTasks = tasks.filter { DateUtils.isTaskOverdue(it, todayMillis) }
        assertEquals(1, overdueTasks.size)
        assertEquals("Overdue Task", overdueTasks[0].title)
    }

    @Test
    fun testRepeatIntervalDetection() {
        val noneTask = TaskEntity(id = 1, title = "One-off", category = "Personal", repeatInterval = "None")
        val neverTask = TaskEntity(id = 2, title = "Legacy Never", category = "Personal", repeatInterval = "Never")
        val dailyTask = TaskEntity(id = 3, title = "Daily", category = "Personal", repeatInterval = "Daily")
        val weeklyTask = TaskEntity(id = 4, title = "Weekly", category = "Work", repeatInterval = "Weekly")

        assertFalse(DateUtils.isRepeatingTask(noneTask))
        assertFalse(DateUtils.isRepeatingTask(neverTask))
        assertTrue(DateUtils.isRepeatingTask(dailyTask))
        assertTrue(DateUtils.isDailyHabit(dailyTask))
        assertTrue(DateUtils.isRepeatingTask(weeklyTask))
        assertFalse(DateUtils.isDailyHabit(weeklyTask))
    }

    @Test
    fun testUtcPickerRoundTripPreservesCalendarDate() {
        val localCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 26, 15, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val utcMillis = DateUtils.localMillisToUtcPickerMillis(localCal.timeInMillis)
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        assertEquals(2026, utcCal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, utcCal.get(Calendar.MONTH))
        assertEquals(26, utcCal.get(Calendar.DAY_OF_MONTH))

        val restoredLocal = DateUtils.utcPickerMillisToLocalMidnight(utcMillis)
        assertTrue(DateUtils.isSameDay(localCal.timeInMillis, restoredLocal))
        assertEquals(DateUtils.dayStartMillis(localCal.timeInMillis), restoredLocal)
    }

    @Test
    fun testParseSubtasks() {
        assertTrue(DateUtils.parseSubtasks("").isEmpty())
        assertTrue(DateUtils.parseSubtasks(" | ").isEmpty())
        assertEquals(listOf("Buy milk", "Buy bread"), DateUtils.parseSubtasks("Buy milk|Buy bread|"))
    }
}
