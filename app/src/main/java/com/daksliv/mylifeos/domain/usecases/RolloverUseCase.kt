package com.daksliv.mylifeos.domain.usecases

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.reminders.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.*

class RolloverUseCase(private val db: AppDatabase, private val appContext: Context) {

    suspend fun run(todayIso: String): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = sdf.parse(todayIso) ?: Date()
        val cal = Calendar.getInstance().apply {
            time = today
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayIso = sdf.format(cal.time)

        val yesterday = db.scheduledActivityDao().getForDate(yesterdayIso)
        val incomplete = yesterday.filter { it.status == "PENDING" || it.status == "PARTIAL" }
        if (incomplete.isEmpty()) return 0

        val todayExisting = db.scheduledActivityDao().getForDate(todayIso)
        val todayTitles = todayExisting.map { it.title }.toSet()

        val rolledOver = incomplete
            .filter { it.title !in todayTitles }
            .map { a ->
                ScheduledActivity(
                    title = a.title,
                    categoryId = a.categoryId,
                    templateId = null,
                    date = todayIso,
                    startMinutes = a.startMinutes,
                    endMinutes = a.endMinutes,
                    priority = a.priority,
                    description = "[Rolled over from yesterday] ${a.description}".trim()
                )
            }

        for (a in rolledOver) {
            val id = db.scheduledActivityDao().insert(a)
            ReminderScheduler.syncActivity(appContext, db, a.copy(id = id))
        }
        return rolledOver.size
    }
}