package com.daksliv.mylifeos.domain.usecases

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.reminders.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.*

class MaterializeDayUseCase(private val db: AppDatabase, private val appContext: Context) {

    suspend fun run(dateIso: String): Int {
        val calendar = Calendar.getInstance().apply {
            time = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateIso) ?: Date()
        }
        val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val dayBit = 1 shl dayIndex

        val templates = db.templateDao().getAllOnce()
            .filter { (it.daysOfWeekMask and dayBit) != 0 }

        val existing = db.scheduledActivityDao().getForDate(dateIso)
        val existingTemplateIds = existing.mapNotNull { it.templateId }.toSet()

        val newActivities = templates
            .filter { it.id !in existingTemplateIds }
            .map { t ->
                ScheduledActivity(
                    title = t.title,
                    categoryId = t.categoryId,
                    templateId = t.id,
                    date = dateIso,
                    startMinutes = t.startMinutes,
                    endMinutes = t.endMinutes,
                    priority = t.priority,
                    description = t.notes
                )
            }

        for (a in newActivities) {
            val id = db.scheduledActivityDao().insert(a)
            ReminderScheduler.syncActivity(appContext, db, a.copy(id = id))
        }
        return newActivities.size
    }
}