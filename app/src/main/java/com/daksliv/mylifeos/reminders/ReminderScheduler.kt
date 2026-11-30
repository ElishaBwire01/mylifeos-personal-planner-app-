package com.daksliv.mylifeos.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.entities.CalendarEvent
import com.daksliv.mylifeos.data.entities.Reminder
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ReminderScheduler {

    fun dateMinutesToMillis(dateIso: String, minutes: Int): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val base = sdf.parse(dateIso) ?: return 0L
        val cal = Calendar.getInstance().apply {
            time = base
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    // ---------- activities (unchanged behaviour) ----------

    suspend fun syncActivity(context: Context, db: AppDatabase, a: ScheduledActivity) {
        db.reminderDao().cancelForActivity(a.id)
        cancelSystemActivityReminders(context, a.id)

        if (a.status != "PENDING" && a.status != "PARTIAL") return
        if (a.remindersMuted && !a.alarmAtStart && !a.alarmAtEnd && a.notifyAdvanceMinutes == 0 && !a.nagIfPending) return

        val startMs = dateMinutesToMillis(a.date, a.startMinutes)
        val endMs = dateMinutesToMillis(a.date, a.endMinutes)
        val now = System.currentTimeMillis()

        val toSchedule = mutableListOf<Reminder>()
        if (a.alarmAtStart && startMs > now) {
            toSchedule += Reminder(activityId = a.id, type = "ALARM_START", triggerAtMillis = startMs)
        }
        if (a.alarmAtEnd && endMs > now) {
            toSchedule += Reminder(activityId = a.id, type = "ALARM_END", triggerAtMillis = endMs)
        }
        if (a.notifyAdvanceMinutes > 0) {
            val advanceMs = startMs - a.notifyAdvanceMinutes * 60_000L
            if (advanceMs > now) {
                toSchedule += Reminder(activityId = a.id, type = "NOTIFY_ADVANCE", triggerAtMillis = advanceMs)
            }
        }
        if (a.nagIfPending) {
            toSchedule += Reminder(activityId = a.id, type = "NAG_PENDING", triggerAtMillis = maxOf(startMs, now + 30_000L))
        }

        for (r in toSchedule) {
            val id = db.reminderDao().insert(r)
            registerActivityAlarm(context, r.copy(id = id), a)
        }
    }

    suspend fun syncEvent(context: Context, db: AppDatabase, e: CalendarEvent) {
        db.reminderDao().cancelForEvent(e.id)
        cancelSystemEventReminders(context, e.id)

        if (e.cancelled) return

        val startMs = dateMinutesToMillis(e.date, e.startMinutes)
        val endMs = dateMinutesToMillis(e.date, e.endMinutes)
        val now = System.currentTimeMillis()

        val toSchedule = mutableListOf<Reminder>()
        if (e.alarmAtStart && startMs > now) {
            toSchedule += Reminder(eventId = e.id, type = "ALARM_START", triggerAtMillis = startMs)
        }
        if (e.alarmAtEnd && endMs > now) {
            toSchedule += Reminder(eventId = e.id, type = "ALARM_END", triggerAtMillis = endMs)
        }
        if (e.notifyAdvanceMinutes > 0) {
            val advanceMs = startMs - e.notifyAdvanceMinutes * 60_000L
            if (advanceMs > now) {
                toSchedule += Reminder(eventId = e.id, type = "NOTIFY_ADVANCE", triggerAtMillis = advanceMs)
            }
        }
        // Nag only if explicitly enabled for the event (default off)
        if (e.nagIfPending) {
            toSchedule += Reminder(eventId = e.id, type = "NAG_PENDING", triggerAtMillis = maxOf(startMs, now + 30_000L))
        }

        for (r in toSchedule) {
            val id = db.reminderDao().insert(r)
            registerEventAlarm(context, r.copy(id = id), e)
        }
    }

    // ---------- system alarm registration ----------

    private fun registerActivityAlarm(context: Context, r: Reminder, a: ScheduledActivity) {
        val pi = activityPendingIntent(context, r, a)
        schedule(context, r.type, r.triggerAtMillis, pi)
    }

    private fun registerEventAlarm(context: Context, r: Reminder, e: CalendarEvent) {
        val pi = eventPendingIntent(context, r, e)
        schedule(context, r.type, r.triggerAtMillis, pi)
    }

    private fun schedule(context: Context, type: String, trigger: Long, pi: PendingIntent) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } else {
                if (type.startsWith("ALARM_")) {
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(trigger, pi), pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                }
            }
        } catch (_: SecurityException) { }
    }

    private fun activityPendingIntent(context: Context, r: Reminder, a: ScheduledActivity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("reminderType", r.type)
            putExtra("activityId", a.id)
            putExtra("title", a.title)
            putExtra("soundUri", a.soundUri)
            putExtra("snoozeMinutes", a.snoozeMinutes)
        }
        val reqCode = (a.id.toInt() * 10) + when (r.type) {
            "ALARM_START" -> 1
            "ALARM_END" -> 2
            "NOTIFY_ADVANCE" -> 3
            "NAG_PENDING" -> 4
            else -> 0
        }
        return PendingIntent.getBroadcast(context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun eventPendingIntent(context: Context, r: Reminder, e: CalendarEvent): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("reminderType", r.type)
            putExtra("eventId", e.id)
            putExtra("title", e.title)
            putExtra("soundUri", e.soundUri)
            putExtra("snoozeMinutes", e.snoozeMinutes)
        }
        // Event request codes are offset by +100 to keep them disjoint from activities.
        val reqCode = (e.id.toInt() * 10) + 100 + when (r.type) {
            "ALARM_START" -> 1
            "ALARM_END" -> 2
            "NOTIFY_ADVANCE" -> 3
            "NAG_PENDING" -> 4
            else -> 0
        }
        return PendingIntent.getBroadcast(context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancelSystemActivityReminders(context: Context, activityId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (typeOff in 1..4) {
            val pi = PendingIntent.getBroadcast(
                context, (activityId.toInt() * 10) + typeOff,
                Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pi?.let { am.cancel(it) }
        }
    }

    fun cancelSystemEventReminders(context: Context, eventId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (typeOff in 1..4) {
            val pi = PendingIntent.getBroadcast(
                context, (eventId.toInt() * 10) + 100 + typeOff,
                Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pi?.let { am.cancel(it) }
        }
    }
}