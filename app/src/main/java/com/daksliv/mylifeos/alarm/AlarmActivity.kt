package com.daksliv.mylifeos.alarm

import android.app.KeyguardManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.ui.theme.MyLifeOSTheme
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class AlarmActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val label = intent.getStringExtra("label") ?: "Alarm"
        val soundUriStr = intent.getStringExtra("soundUri") ?: ""
        val vibrate = intent.getBooleanExtra("vibrate", true)
        val ramp = intent.getIntExtra("volumeRamp", 30)
        val snoozeMin = intent.getIntExtra("snoozeMinutes", 10)
        val alarmId = intent.getLongExtra("alarmId", 0L)

        startRinging(soundUriStr, vibrate, ramp)

        setContent {
            MyLifeOSTheme(dark = true) {
                AlarmRingingScreen(
                    label = label,
                    snoozeMin = snoozeMin,
                    onSnooze = {
                        stopRinging()
                        snooze(alarmId, snoozeMin)
                        finish()
                    },
                    onDismiss = {
                        stopRinging()
                        cancelNotification(alarmId)
                        finish()
                    }
                )
            }
        }
    }

    private fun startRinging(soundUriStr: String, vibrate: Boolean, rampSeconds: Int) {
        val uri: Uri = if (soundUriStr.isNotEmpty()) Uri.parse(soundUriStr)
        else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@AlarmActivity, uri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                if (rampSeconds > 0) {
                    setVolume(0.1f, 0.1f)
                    start()
                    rampVolume(rampSeconds)
                } else {
                    setVolume(1f, 1f)
                    start()
                }
            }
        } catch (_: Exception) { }

        if (vibrate) {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val pattern = longArrayOf(0, 800, 400)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        }
    }

    private fun rampVolume(seconds: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            val steps = 30
            val intervalMs = (seconds * 1000L) / steps
            for (i in 1..steps) {
                mediaPlayer?.let {
                    val v = (i.toFloat() / steps).coerceIn(0.1f, 1f)
                    try { it.setVolume(v, v) } catch (_: Exception) { }
                }
                delay(intervalMs)
            }
        }
    }

    private fun stopRinging() {
        try { mediaPlayer?.stop(); mediaPlayer?.release() } catch (_: Exception) { }
        mediaPlayer = null
        vibrator?.cancel()
    }

    private fun snooze(alarmId: Long, minutes: Int) {
        val trigger = System.currentTimeMillis() + minutes * 60_000L
        val am = getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val pi = android.app.PendingIntent.getBroadcast(
            this, alarmId.toInt() + 1000,
            android.content.Intent(this, AlarmReceiver::class.java).apply {
                putExtra("alarmId", alarmId)
                putExtra("label", "Snoozed alarm")
                putExtra("snoozeMinutes", minutes)
            },
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        val info = android.app.AlarmManager.AlarmClockInfo(trigger, pi)
        am.setAlarmClock(info, pi)
    }

    private fun cancelNotification(alarmId: Long) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.cancel(alarmId.toInt())
    }

    override fun onDestroy() {
        stopRinging()
        super.onDestroy()
    }
}

@Composable
private fun AlarmRingingScreen(
    label: String,
    snoozeMin: Int,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1147))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(now, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(16.dp))
        Text(label, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(64.dp))
        Button(
            onClick = onSnooze,
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Text("Snooze $snoozeMin min", fontSize = 18.sp)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
        ) {
            Text("Dismiss", fontSize = 18.sp)
        }
    }
}