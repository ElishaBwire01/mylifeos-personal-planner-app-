package com.daksliv.mylifeos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.room.Room
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON") return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "mylifeos.db"
                ).addMigrations(
                    AppDatabase.MIGRATION_6_7,
                    AppDatabase.MIGRATION_2_3,
                    AppDatabase.MIGRATION_3_4,
                    AppDatabase.MIGRATION_4_5
                ).build()

                // 1. Standalone alarms (Block 3)
                AlarmScheduler.rescheduleAll(context, db.alarmDao().getEnabled())

                // 2. Outstanding activities (Block 3.5)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                for (a in db.scheduledActivityDao().getOutstandingFrom(today)) {
                    ReminderScheduler.syncActivity(context, db, a)
                }

                // 3. Upcoming calendar events (Block 4a)
                for (e in db.calendarEventDao().getUpcoming(today, 200)) {
                    ReminderScheduler.syncEvent(context, db, e)
                }
            } finally {
                pending.finish()
            }
        }
    }
}