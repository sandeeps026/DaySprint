package com.pkg.daysprint.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class], version = 6, exportSchema = false)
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

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'Medium'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN repeatInterval TEXT NOT NULL DEFAULT 'None'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN streakCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN subtasks TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daysprint_database",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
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
                db.execSQL("INSERT INTO tasks (title, description, category, priority, repeatInterval, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate, streakCount, subtasks) VALUES ('Go to market', 'Buy fresh groceries', 'Personal', 'High', 'None', 0, $todayMillis, NULL, 0, 0, NULL, 0, 'Buy milk|Buy vegetables')")
                db.execSQL("INSERT INTO tasks (title, description, category, priority, repeatInterval, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate, streakCount, subtasks) VALUES ('Read', '20 pages of book', 'Personal', 'Medium', 'Daily', 0, $todayMillis, NULL, 0, 1, NULL, 1, '')")
                db.execSQL("INSERT INTO tasks (title, description, category, priority, repeatInterval, isDone, dueDate, reminderTime, isReminderEnabled, isDaily, lastCompletedDate, streakCount, subtasks) VALUES ('30 pushups', 'Morning workout routine', 'Personal', 'High', 'Daily', 0, $todayMillis, NULL, 0, 1, NULL, 3, '')")
            }
        }
    }
}


