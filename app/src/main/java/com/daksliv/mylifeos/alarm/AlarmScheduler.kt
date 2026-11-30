package com.daksliv.mylifeos.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.daksliv.mylifeos.data.entities.Alarm
import java.util.Calendar

object AlarmScheduler {

    /** Returns the next trigger time in ms for this alarm, or null if no day matches. */
    fun nextTriggerFor(alarm: Alarm): Long? {
        if (!alarm.enabled) return null
        val now = Calendar.getInstance()
        for (offset in 0..7) {
            val c = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            // dayIndex: Mon=0 .. Sun=6
            val dayIndex = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val bit = 1 shl dayIndex
            if ((alarm.daysOfWeekMask and bit) != 0 && c.timeInMillis > now.timeInMillis) {
                return c.timeInMillis
            }
        }
        return null
    }

    fun schedule(context: Context, alarm: Alarm) {
        android.util.Log.d("AlarmScheduler", "schedule() id=" + alarm.id + " hour=" + alarm.hour + " min=" + alarm.minute + " mask=" + alarm.daysOfWeekMask + " enabled=" + alarm.enabled)
        val trigger = nextTriggerFor(alarm)
        if (trigger == null) {
            android.util.Log.w("AlarmScheduler", "ABORTED: nextTriggerFor null (mask=" + alarm.daysOfWeekMask + ")")
            return
        }
        android.util.Log.d("AlarmScheduler", "trigger=" + trigger + " in " + ((trigger - System.currentTimeMillis()) / 1000) + "s")
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, alarm, trigger)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        android.util.Log.d("AlarmScheduler", "canExact=" + canExact)
        try {
            if (!canExact) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                android.util.Log.w("AlarmScheduler", "used INEXACT setAndAllowWhileIdle")
            } else {
                val info = AlarmManager.AlarmClockInfo(trigger, pi)
                am.setAlarmClock(info, pi)
                android.util.Log.d("AlarmScheduler", "setAlarmClock OK fireAt=" + trigger)
            }
        } catch (e: Exception) {
            android.util.Log.e("AlarmScheduler", "THREW: " + e.javaClass.simpleName + ": " + e.message, e)
            throw e
        }
    }

    fun cancel(context: Context, alarm: Alarm) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, alarm, 0))
    }

    fun rescheduleAll(context: Context, alarms: List<Alarm>) {
        alarms.forEach { if (it.enabled) schedule(context, it) }
    }

    private fun pendingIntent(context: Context, alarm: Alarm, trigger: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarm.id)
            putExtra("label", alarm.label)
            putExtra("soundUri", alarm.soundUri)
            putExtra("vibrate", alarm.vibrate)
            putExtra("volumeRamp", alarm.volumeRampSeconds)
            putExtra("snoozeMinutes", alarm.snoozeMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            alarm.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun requestExactPermissionIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:" + context.packageName))
}
