package com.daksliv.mylifeos.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.daksliv.mylifeos.data.dao.*
import com.daksliv.mylifeos.data.entities.*

@Database(
    entities = [
        PersonalProfile::class,
        ActivityCategory::class,
        ActivityTemplate::class,
        ScheduledActivity::class,
        ActivityCompletion::class,
        Goal::class,
        Project::class,
        AppSetting::class,
        Alarm::class,
        Reminder::class,
        CalendarEvent::class,
        DiaryEntry::class,
        Task::class,
        Habit::class,
        HabitCompletion::class,
        ActivityLog::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun templateDao(): TemplateDao
    abstract fun scheduledActivityDao(): ScheduledActivityDao
    abstract fun completionDao(): CompletionDao
    abstract fun goalDao(): GoalDao
    abstract fun projectDao(): ProjectDao
    abstract fun settingDao(): SettingDao
    abstract fun alarmDao(): AlarmDao
    abstract fun reminderDao(): ReminderDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun diaryEntryDao(): DiaryEntryDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS reminder (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        activityId INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        triggerAtMillis INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        snoozeUntilMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reminder_activityId ON reminder(activityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reminder_status ON reminder(status)")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN alarmAtStart INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN alarmAtEnd INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN notifyAdvanceMinutes INTEGER NOT NULL DEFAULT 10")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN nagIfPending INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN remindersMuted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN soundUri TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scheduled_activity ADD COLUMN snoozeMinutes INTEGER NOT NULL DEFAULT 5")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS reminder_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        activityId INTEGER,
                        eventId INTEGER,
                        type TEXT NOT NULL,
                        triggerAtMillis INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        snoozeUntilMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("INSERT INTO reminder_new (id, activityId, eventId, type, triggerAtMillis, status, snoozeUntilMillis) " +
                        "SELECT id, activityId, NULL, type, triggerAtMillis, status, snoozeUntilMillis FROM reminder")
                db.execSQL("DROP TABLE reminder")
                db.execSQL("ALTER TABLE reminder_new RENAME TO reminder")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reminder_activityId ON reminder(activityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reminder_eventId ON reminder(eventId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reminder_status ON reminder(status)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS calendar_event (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        date TEXT NOT NULL,
                        startMinutes INTEGER NOT NULL,
                        endMinutes INTEGER NOT NULL,
                        location TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        allDay INTEGER NOT NULL,
                        daysOfWeekMask INTEGER NOT NULL,
                        parentEventId INTEGER,
                        alarmAtStart INTEGER NOT NULL,
                        alarmAtEnd INTEGER NOT NULL,
                        notifyAdvanceMinutes INTEGER NOT NULL,
                        nagIfPending INTEGER NOT NULL,
                        remindersMuted INTEGER NOT NULL,
                        soundUri TEXT NOT NULL,
                        snoozeMinutes INTEGER NOT NULL,
                        cancelled INTEGER NOT NULL,
                        notes TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_event_date ON calendar_event(date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_event_parentEventId ON calendar_event(parentEventId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_event_cancelled ON calendar_event(cancelled)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS diary_entry (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        date TEXT NOT NULL,
                        whatHappened TEXT NOT NULL,
                        whatAccomplished TEXT NOT NULL,
                        whatChallenged TEXT NOT NULL,
                        whatLearned TEXT NOT NULL,
                        whatGrateful TEXT NOT NULL,
                        disciplineNotes TEXT NOT NULL,
                        improveTomorrow TEXT NOT NULL,
                        freeText TEXT NOT NULL,
                        mood TEXT NOT NULL,
                        tags TEXT NOT NULL,
                        isImportant INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diary_entry_isImportant ON diary_entry(isImportant)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS task (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        dueDate TEXT NOT NULL,
                        status TEXT NOT NULL,
                        projectId INTEGER,
                        goalId INTEGER,
                        createdAtMillis INTEGER NOT NULL,
                        completedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_status ON task(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_projectId ON task(projectId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_goalId ON task(goalId)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS habit (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        targetFrequency TEXT NOT NULL,
                        active INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS habit_completion (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        habitId INTEGER NOT NULL,
                        date TEXT NOT NULL,
                        done INTEGER NOT NULL,
                        notes TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_habit_completion_date ON habit_completion(date)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DELETE FROM activity_category WHERE id NOT IN (SELECT MIN(id) FROM activity_category GROUP BY name)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_activity_category_name ON activity_category(name)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE scheduled_activity ADD COLUMN startedAtMillis INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE scheduled_activity ADD COLUMN completedAtMillis INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE scheduled_activity ADD COLUMN originalDate TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE scheduled_activity ADD COLUMN originalStartMinutes INTEGER NOT NULL DEFAULT -1")
                database.execSQL("ALTER TABLE scheduled_activity ADD COLUMN originalEndMinutes INTEGER NOT NULL DEFAULT -1")
                database.execSQL("CREATE TABLE IF NOT EXISTS activity_log (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityId INTEGER NOT NULL, fromStatus TEXT NOT NULL, toStatus TEXT NOT NULL, atMillis INTEGER NOT NULL, note TEXT NOT NULL, FOREIGN KEY(activityId) REFERENCES scheduled_activity(id) ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_activity_log_activityId ON activity_log(activityId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_activity_log_atMillis ON activity_log(atMillis)")
            }
        }
    }
}
