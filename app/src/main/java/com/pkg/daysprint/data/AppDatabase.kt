package com.pkg.daysprint.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN dueDate INTEGER DEFAULT NULL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN reminderTime INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE tasks ADD COLUMN isReminderEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN isDaily INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tasks ADD COLUMN lastCompletedDate INTEGER DEFAULT NULL")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daysprint_database",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val todayMillis = System.currentTimeMillis()
                db.execSQL("INSERT INTO tasks (title, category, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate) VALUES ('Finish project report', 'Work', 0, $todayMillis, NULL, 0, 0, NULL)")
                db.execSQL("INSERT INTO tasks (title, category, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate) VALUES ('Read for 20 minutes', 'Learning', 0, $todayMillis, NULL, 0, 0, NULL)")
                db.execSQL("INSERT INTO tasks (title, category, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate) VALUES ('Daily Exercise', 'Health', 0, NULL, NULL, 0, 1, NULL)")
                db.execSQL("INSERT INTO tasks (title, category, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate) VALUES ('Take Daily Medicine', 'Health', 0, NULL, NULL, 0, 1, NULL)")
            }
        }
    }
}
