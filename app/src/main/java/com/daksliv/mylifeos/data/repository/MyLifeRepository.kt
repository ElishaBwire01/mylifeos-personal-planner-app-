package com.daksliv.mylifeos.data.repository

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.*
import com.daksliv.mylifeos.reminders.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class MyLifeRepository(private val db: AppDatabase, private val appContext: Context) {

    fun profile(): Flow<PersonalProfile?> = db.profileDao().observe()
    fun categories(): Flow<List<ActivityCategory>> = db.categoryDao().observeAll()
    fun templates(): Flow<List<ActivityTemplate>> = db.templateDao().observeAll()
    fun projects(): Flow<List<Project>> = db.projectDao().observeActive()
    fun goals(): Flow<List<Goal>> = db.goalDao().observeActive()

    suspend fun upcomingActivities(from: String, to: String): List<ScheduledActivity> =
        db.scheduledActivityDao().getForDateRange(from, to)

    fun activitiesForDate(date: String): Flow<List<ScheduledActivity>> =
        db.scheduledActivityDao().observeForDate(date)

    suspend fun addActivity(a: ScheduledActivity) {
        val id = db.scheduledActivityDao().insert(a)
        val stored = a.copy(id = id)
        ReminderScheduler.syncActivity(appContext, db, stored)
    }

    suspend fun updateActivity(a: ScheduledActivity) {
        db.scheduledActivityDao().update(a)
        ReminderScheduler.syncActivity(appContext, db, a)
    }

    suspend fun deleteActivity(a: ScheduledActivity) {
        ReminderScheduler.cancelSystemActivityReminders(appContext, a.id)
        db.reminderDao().cancelForActivity(a.id)
        db.scheduledActivityDao().delete(a)
    }

    fun activityHistory(id: Long) = db.activityLogDao().observeForActivity(id)

    suspend fun setStatus(id: Long, status: String) {
        val before = db.scheduledActivityDao().getByIdOnce(id) ?: return
        val oldStatus = before.status
        val now = System.currentTimeMillis()
        val originalDate = if (before.originalDate.isEmpty()) before.date else before.originalDate
        val originalStart = if (before.originalStartMinutes < 0) before.startMinutes else before.originalStartMinutes
        val originalEnd = if (before.originalEndMinutes < 0) before.endMinutes else before.originalEndMinutes
        val startedAt = if (before.startedAtMillis == 0L && status != "PENDING" && oldStatus == "PENDING") now else before.startedAtMillis
        val completedAt = if (status == "COMPLETED") now else before.completedAtMillis
        val updated = before.copy(status = status, startedAtMillis = startedAt, completedAtMillis = completedAt, originalDate = originalDate, originalStartMinutes = originalStart, originalEndMinutes = originalEnd)
        db.scheduledActivityDao().update(updated)
        if (oldStatus != status) {
            db.activityLogDao().insert(com.daksliv.mylifeos.data.entities.ActivityLog(activityId = id, fromStatus = oldStatus, toStatus = status, atMillis = now, note = ""))
        }
        ReminderScheduler.syncActivity(appContext, db, updated)
    }

    suspend fun ensureSeeded() {
        if (db.profileDao().count() > 0) return
        db.profileDao().upsert(PersonalProfile())
        val seedCategories = listOf(
            "Personal Care", "Health", "Software Development", "Learning",
            "Church", "Church Media", "Family", "Planning", "Projects"
        )
        runCatching { db.categoryDao().cleanupDuplicates() }
        seedCategories.forEach { name ->
            runCatching { db.categoryDao().insert(ActivityCategory(name = name)) }
        }
        val projects = listOf(
            Project(name = "EduGrade", description = "Kenyan CBC/CBE school management platform", priority = "CRITICAL"),
            Project(name = "Dakesliv", description = "Organization project", priority = "NORMAL"),
            Project(name = "Kazi 24/7", priority = "NORMAL"),
            Project(name = "Intelligent School Discipline Management", priority = "NORMAL"),
            Project(name = "Church Media Responsibilities", priority = "HIGH"),
            Project(name = "Personal Learning", priority = "HIGH")
        )
        db.projectDao().insertAll(projects)
        val goals = listOf(
            Goal(title = "Develop EduGrade into a reliable CBC/CBE platform", priority = "CRITICAL"),
            Goal(title = "Improve software engineering skills", priority = "HIGH"),
            Goal(title = "Build professional portfolio", priority = "HIGH"),
            Goal(title = "Develop sustainable income opportunities", priority = "HIGH"),
            Goal(title = "Fulfil church responsibilities reliably", priority = "HIGH"),
            Goal(title = "Improve personal organization and discipline", priority = "CRITICAL"),
            Goal(title = "Maintain balance between development, church, family and rest", priority = "HIGH")
        )
        db.goalDao().insertAll(goals)
    }

    companion object {
        fun todayIso(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    suspend fun addCategory(name: String): Long {
        return db.categoryDao().insert(com.daksliv.mylifeos.data.entities.ActivityCategory(name = name.trim()))
    }
}
