package com.pkg.daysprint

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pkg.daysprint.data.AppDatabase
import com.pkg.daysprint.data.TaskDao
import com.pkg.daysprint.data.TaskEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        taskDao = database.taskDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun writeAndReadTask() = runBlocking {
        val task = TaskEntity(title = "Test Task", category = "Testing", isDone = false, dueDate = System.currentTimeMillis())
        val id = taskDao.insertTask(task)
        val tasks = taskDao.getAllTasks().first()
        assertEquals(1, tasks.size)
        assertEquals("Test Task", tasks[0].title)
        assertEquals(id, tasks[0].id.toLong())
    }

    @Test
    fun updateAndVerifyTask() = runBlocking {
        val task = TaskEntity(title = "Initial Title", category = "Work", isDone = false)
        taskDao.insertTask(task)
        val inserted = taskDao.getAllTasks().first().first()

        val updated = inserted.copy(title = "Updated Title", isDone = true)
        taskDao.updateTask(updated)

        val result = taskDao.getAllTasks().first().first()
        assertEquals("Updated Title", result.title)
        assertEquals(true, result.isDone)
    }
}
