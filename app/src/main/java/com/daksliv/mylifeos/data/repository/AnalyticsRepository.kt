package com.daksliv.mylifeos.data.repository

import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.reminders.ReminderScheduler
import com.daksliv.mylifeos.ui.analytics.CategoryStat
import com.daksliv.mylifeos.ui.analytics.DailySnapshot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AnalyticsRepository(private val db: AppDatabase) {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun snapshotForDate(dateIso: String): DailySnapshot {
        val activities = db.analyticsDao().activitiesInRange(dateIso, dateIso)
        val completed = activities.count { it.status == "COMPLETED" }
        val partial = activities.count { it.status == "PARTIAL" }
        val skipped = activities.count { it.status == "SKIPPED" }
        val habitsDone = db.analyticsDao().countHabitCompletionsInRange(dateIso, dateIso)
        val startOfDay = Calendar.getInstance().apply {
            time = iso.parse(dateIso) ?: Date()
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endOfDay = startOfDay + 24L * 60L * 60L * 1000L
        val tasksDone = db.analyticsDao().countTasksCompletedBetween(startOfDay, endOfDay)
        val rate = if (activities.isEmpty()) 0f else completed.toFloat() / activities.size.toFloat()
        return DailySnapshot(
            date = dateIso,
            activitiesPlanned = activities.size,
            activitiesCompleted = completed,
            activitiesPartial = partial,
            activitiesSkipped = skipped,
            completionRate = rate,
            habitsDone = habitsDone,
            tasksCompleted = tasksDone
        )
    }

    suspend fun last7Days(): List<DailySnapshot> {
        val out = mutableListOf<DailySnapshot>()
        for (offset in 6 downTo 0) {
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            out += snapshotForDate(iso.format(c.time))
        }
        return out
    }

    suspend fun topCategories(fromIso: String, toIso: String, limit: Int = 5): List<CategoryStat> {
        val raw = db.analyticsDao().countByCategory(fromIso, toIso)
        val cats = db.categoryDao().getAllOnce().associateBy { it.id }
        return raw.sortedByDescending { it.cnt }.take(limit).map {
            CategoryStat(
                categoryId = it.categoryId,
                categoryName = cats[it.categoryId]?.name ?: "Unknown",
                count = it.cnt
            )
        }
    }
    suspend fun disciplineStats(): com.daksliv.mylifeos.ui.analytics.DisciplineStats {
        val todayIso = iso.format(Date())
        val weekAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
        val weekAgoIso = iso.format(weekAgo.time)
        val monthAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -30) }
        val monthAgoIso = iso.format(monthAgo.time)

        val recent = db.analyticsDao().getRecentActivities(monthAgoIso)
        val withStart = recent.filter { it.startedAtMillis > 0 }
        val delays = withStart.map { act ->
            val sched = ReminderScheduler.dateMinutesToMillis(act.date, act.startMinutes)
            ((act.startedAtMillis - sched) / 60000L).toInt()
        }
        val avgDelay = if (delays.isEmpty()) 0 else delays.average().toInt()
        val onTime = delays.count { it <= 0 }
        val onTimePct = if (delays.isEmpty()) 0 else (onTime * 100 / delays.size)

        val todayActivities = db.scheduledActivityDao().getForDate(todayIso)
        val missedToday = todayActivities.count { it.status == "PENDING" }

        val weekActivities = db.scheduledActivityDao().getForDate(todayIso)
        val skippedWeek = weekActivities.count { it.status == "SKIPPED" }

        return com.daksliv.mylifeos.ui.analytics.DisciplineStats(
            averageDelayMinutes = avgDelay,
            onTimePercent = onTimePct,
            missedToday = missedToday,
            skippedThisWeek = skippedWeek,
            totalTracked = withStart.size
        )
    }
}