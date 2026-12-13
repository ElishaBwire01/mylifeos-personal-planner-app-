package com.daksliv.mylifeos.ui.onboarding

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSetupScreen(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mylifeos_prefs", Context.MODE_PRIVATE) }
    var notificationsEnabled by remember { mutableStateOf(false) }
    var batteryUnrestricted by remember { mutableStateOf(false) }
    var exactAlarmsEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        notificationsEnabled = if (Build.VERSION.SDK_INT >= 33) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        batteryUnrestricted = pm.isIgnoringBatteryOptimizations(context.packageName)
        exactAlarmsEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Keep MyLifeOS Running", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("For alarms and reminders to work reliably, enable these settings.",
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        PermissionCard("Allow Notifications",
            "Needed for the background service and all reminders.", notificationsEnabled,
            onRequest = {
                if (Build.VERSION.SDK_INT >= 33) {
                    (context as? android.app.Activity)?.requestPermissions(
                        arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
                }
            })
        Spacer(Modifier.height(12.dp))

        PermissionCard("Disable Battery Optimization",
            "Prevents the system from killing the service when idle.", batteryUnrestricted,
            onRequest = {
                try {
                    context.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    })
                } catch (e: Exception) { }
            })
        Spacer(Modifier.height(12.dp))

        PermissionCard("Allow Exact Alarms",
            "Ensures alarms fire at the precise time.", exactAlarmsEnabled,
            onRequest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${context.packageName}")
                        })
                    } catch (e: Exception) { }
                }
            })

        Spacer(Modifier.height(32.dp))
        Button(onClick = {
            prefs.edit().putBoolean("background_setup_done", true).apply()
            onDismiss()
        }, modifier = Modifier.fillMaxWidth()) { Text("Done") }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = {
            prefs.edit().putBoolean("background_setup_done", true).apply()
            onDismiss()
        }, modifier = Modifier.fillMaxWidth()) { Text("Skip for Now") }

        Spacer(Modifier.height(16.dp))
        Text("Tip: On Unisoc/Xiaomi devices, also enable Autostart and lock MyLifeOS in recent apps.",
            style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PermissionCard(title: String, description: String, granted: Boolean, onRequest: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(description, style = MaterialTheme.typography.bodySmall)
                Text(if (granted) "Enabled" else "Not enabled",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
            if (!granted) Button(onClick = onRequest) { Text("Enable") }
        }
    }
}