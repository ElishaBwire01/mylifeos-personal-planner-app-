package com.daksliv.mylifeos.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.daksliv.mylifeos.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("label") ?: "Alarm"
        val soundUri = intent.getStringExtra("soundUri") ?: ""
        val vibrate = intent.getBooleanExtra("vibrate", true)
        val ramp = intent.getIntExtra("volumeRamp", 30)
        val snooze = intent.getIntExtra("snoozeMinutes", 10)
        val id = intent.getLongExtra("alarmId", 0L)

        val fullScreen = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("label", label)
            putExtra("soundUri", soundUri)
            putExtra("vibrate", vibrate)
            putExtra("volumeRamp", ramp)
            putExtra("snoozeMinutes", snooze)
            putExtra("alarmId", id)
        }

        // Full-screen intent (requires USE_FULL_SCREEN_INTENT on API 34+)
        val fsPi = PendingIntent.getActivity(
            context, id.toInt(), fullScreen,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "alarm_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Alarms", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                setBypassDnd(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(label)
            .setContentText("Tap to dismiss")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fsPi, true)
            .setAutoCancel(false)
            .setOngoing(true)
            .build()

        nm.notify(id.toInt(), notif)

        // Also launch the activity directly as a fallback if full-screen is blocked
        try {
            context.startActivity(fullScreen)
        } catch (_: Exception) { }
    }
}