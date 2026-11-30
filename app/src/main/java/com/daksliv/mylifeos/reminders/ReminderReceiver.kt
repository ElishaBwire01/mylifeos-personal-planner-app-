package com.daksliv.mylifeos.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.room.Room
import com.daksliv.mylifeos.MainActivity
import com.daksliv.mylifeos.alarm.AlarmActivity
import com.daksliv.mylifeos.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra("reminderType") ?: return
        val activityId = intent.getLongExtra("activityId", 0L)
        val eventId = intent.getLongExtra("eventId", 0L)
        val title = intent.getStringExtra("title") ?: "Reminder"
        val soundUri = intent.getStringExtra("soundUri") ?: ""
        val snooze = intent.getIntExtra("snoozeMinutes", 5)

        when (type) {
            "ALARM_START", "ALARM_END" ->
                launchAlarm(context, activityId, eventId, title, soundUri, type, snooze)
            "NOTIFY_ADVANCE" ->
                notifyAdvance(context, activityId, eventId, title)
            "NAG_PENDING" ->
                nagPending(context, activityId, eventId, title)
            "ACTION_DONE", "ACTION_PARTIAL", "ACTION_SKIP" -> {
                val newStatus = when (type) {
                    "ACTION_DONE" -> "COMPLETED"
                    "ACTION_PARTIAL" -> "PARTIAL"
                    else -> "SKIPPED"
                }
                markResolved(context, activityId, eventId, newStatus)
            }
        }
    }

    private fun launchAlarm(context: Context, activityId: Long, eventId: Long,
                            title: String, soundUri: String, type: String, snooze: Int) {
        val label = if (type == "ALARM_START") "Starting: $title" else "Ending: $title"
        val intent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("label", label)
            putExtra("soundUri", soundUri)
            putExtra("vibrate", true)
            putExtra("volumeRamp", 10)
            putExtra("snoozeMinutes", snooze)
            putExtra("alarmId", if (activityId > 0) activityId + (if (type == "ALARM_START") 200000 else 300000)
                                 else eventId + (if (type == "ALARM_START") 400000 else 500000))
        }
        try { context.startActivity(intent) } catch (_: Exception) { }
        markFired(context, activityId, eventId, type)
    }

    private fun notifyAdvance(context: Context, activityId: Long, eventId: Long, title: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(context, "activity_advance", "Upcoming activities & events", NotificationManager.IMPORTANCE_DEFAULT)

        val notifId = if (activityId > 0) (activityId * 10 + 3).toInt() else (eventId * 10 + 103).toInt()
        val openApp = PendingIntent.getActivity(
            context, notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, "activity_advance")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Coming up: $title")
            .setContentText("Tap to open MyLifeOS")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        nm.notify(notifId, notif)
        markFired(context, activityId, eventId, "NOTIFY_ADVANCE")
    }

    private fun nagPending(context: Context, activityId: Long, eventId: Long, title: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(context, "activity_nag", "Pending reminders", NotificationManager.IMPORTANCE_HIGH)

        val notifId = if (activityId > 0) (activityId * 10 + 4).toInt() else (eventId * 10 + 104).toInt()
        val openApp = PendingIntent.getActivity(
            context, notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun actionPi(actionType: String, reqOff: Int): PendingIntent {
            val i = Intent(context, ReminderReceiver::class.java).apply {
                putExtra("reminderType", actionType)
                if (activityId > 0) putExtra("activityId", activityId) else putExtra("eventId", eventId)
            }
            val req = if (activityId > 0) (activityId.toInt() * 10) + 4 + reqOff
                      else (eventId.toInt() * 10) + 104 + reqOff
            return PendingIntent.getBroadcast(context, req, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        val notif = NotificationCompat.Builder(context, "activity_nag")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Still pending: $title")
            .setContentText("Mark it done, partial, or skipped")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(openApp)
            .addAction(0, "Done", actionPi("ACTION_DONE", 10))
            .addAction(0, "Partial", actionPi("ACTION_PARTIAL", 20))
            .addAction(0, "Skip", actionPi("ACTION_SKIP", 30))
            .build()
        nm.notify(notifId, notif)

        // Escalation check (Option B) \u2014 activities only; events have nag off by default
        if (activityId <= 0) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = openDb(context)
                val a = db.scheduledActivityDao().getByIdOnce(activityId)
                if (a != null && (a.status == "PENDING" || a.status == "PARTIAL")) {
                    val deadlineMs = ReminderScheduler.dateMinutesToMillis(a.date, a.startMinutes)
                    val elapsedMs = System.currentTimeMillis() - deadlineMs
                    val nextDelayMs = when {
                        elapsedMs < 5 * 60_000L -> 30_000L
                        elapsedMs < 20 * 60_000L -> 2 * 60_000L
                        else -> 10 * 60_000L
                    }
                    val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    val pi = PendingIntent.getBroadcast(
                        context, (activityId.toInt() * 10) + 4,
                        Intent(context, ReminderReceiver::class.java).apply {
                            putExtra("reminderType", "NAG_PENDING")
                            putExtra("activityId", activityId)
                            putExtra("title", a.title)
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val next = System.currentTimeMillis() + nextDelayMs
                    try {
                        val exactOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
                        if (exactOk) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
                        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
                    } catch (_: SecurityException) { }
                } else {
                    nm.cancel(notifId)
                }
            } finally { pending.finish() }
        }
    }

    private fun markResolved(context: Context, activityId: Long, eventId: Long, status: String) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = openDb(context)
                if (activityId > 0) {
                    db.scheduledActivityDao().setStatus(activityId, status)
                    val a = db.scheduledActivityDao().getByIdOnce(activityId)
                    if (a != null) ReminderScheduler.syncActivity(context, db, a)
                    (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                        .cancel((activityId * 10 + 4).toInt())
                } else if (eventId > 0) {
                    // Events are not marked pending; Done/Skip cancel the event
                    val e = db.calendarEventDao().getById(eventId)
                    if (e != null) {
                        db.calendarEventDao().cancel(eventId)
                        ReminderScheduler.syncEvent(context, db, e.copy(cancelled = true))
                    }
                    (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                        .cancel((eventId * 10 + 104).toInt())
                }
            } finally { pending.finish() }
        }
    }

    private fun openDb(context: Context): AppDatabase =
        Room.databaseBuilder(
            context.applicationContext, AppDatabase::class.java, "mylifeos.db"
        ).addMigrations(
                    AppDatabase.MIGRATION_6_7,
            AppDatabase.MIGRATION_2_3,
            AppDatabase.MIGRATION_3_4,
            AppDatabase.MIGRATION_4_5
        ).build()

    private fun ensureChannel(context: Context, id: String, name: String, importance: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(NotificationChannel(id, name, importance))
        }
    }

    private fun markFired(context: Context, activityId: Long, eventId: Long, type: String) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = openDb(context)
                val r = if (activityId > 0) db.reminderDao().findScheduledForActivity(activityId, type)
                        else db.reminderDao().findScheduledForEvent(eventId, type)
                if (r != null) db.reminderDao().update(r.copy(status = "FIRED"))
            } finally { pending.finish() }
        }
    }
}