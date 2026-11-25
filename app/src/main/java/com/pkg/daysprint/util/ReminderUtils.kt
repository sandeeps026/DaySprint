package com.pkg.daysprint.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pkg.daysprint.data.TaskEntity
import com.pkg.daysprint.receiver.ReminderReceiver
import java.util.Calendar

object ReminderUtils {
    fun scheduleReminder(context: Context, task: TaskEntity) {
        if (!task.isReminderEnabled || task.reminderTime == null || task.isDone) {
            cancelReminder(context, task.id)
            return
        }

        val now = System.currentTimeMillis()
        var triggerAtMillis = task.reminderTime
        if (triggerAtMillis <= now) {
            if (DateUtils.isDailyHabit(task)) {
                val cal = Calendar.getInstance().apply { timeInMillis = triggerAtMillis }
                while (cal.timeInMillis <= now) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                triggerAtMillis = cal.timeInMillis
            } else {
                cancelReminder(context, task.id)
                return
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("TASK_ID", task.id)
            putExtra("TASK_TITLE", task.title)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val canUseExactAlarms = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        if (canUseExactAlarms) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
                return
            } catch (_: SecurityException) {
                // Fall back to inexact idle-safe alarm below
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
        )
    }

    fun cancelReminder(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
