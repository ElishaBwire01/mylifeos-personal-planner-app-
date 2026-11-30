package com.daksliv.mylifeos.ui.alarms

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.alarm.AlarmScheduler
import com.daksliv.mylifeos.data.entities.Alarm
import com.daksliv.mylifeos.ui.planner.formatTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmsScreen(
    alarms: List<Alarm>,
    onSave: (Alarm) -> Unit,
    onDelete: (Alarm) -> Unit
) {
    val context = LocalContext.current
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Alarm?>(null) }
    var exactOk by remember { mutableStateOf(AlarmScheduler.canScheduleExact(context)) }

    val exactLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { exactOk = AlarmScheduler.canScheduleExact(context) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add alarm")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Alarms", style = MaterialTheme.typography.headlineSmall)
            Text("Real alarm clock — fires even when app is closed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))

            if (!exactOk) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Exact alarms are not permitted.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)
                        Text("Your alarms may fire late. Grant \"Alarms & reminders\" to fix this.",
                            style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            exactLauncher.launch(AlarmScheduler.requestExactPermissionIntent(context))
                        }) { Text("Grant permission") }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (alarms.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No alarms yet. Tap + to add one.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(alarms, key = { it.id }) { a ->
                        AlarmCard(a,
                            onClick = { editing = a; showEditor = true },
                            onDelete = {
                                AlarmScheduler.cancel(context, a)
                                onDelete(a)
                            })
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlarmEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { a ->
                onSave(a)
                if (a.enabled) AlarmScheduler.schedule(context, a)
                else AlarmScheduler.cancel(context, a)
                showEditor = false
            }
        )
    }
}

@Composable
private fun AlarmCard(a: Alarm, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(formatTime(a.hour * 60 + a.minute),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text(a.label, style = MaterialTheme.typography.bodySmall)
                Text(repeatLabel(a.daysOfWeekMask),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Switch(checked = a.enabled, onCheckedChange = null)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

private fun repeatLabel(mask: Int): String {
    if (mask == 127) return "Every day"
    val days = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
    val picked = days.filterIndexed { i, _ -> (mask and (1 shl i)) != 0 }
    return if (picked.isEmpty()) "Never" else picked.joinToString(" ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmEditorDialog(
    initial: Alarm?,
    onDismiss: () -> Unit,
    onSave: (Alarm) -> Unit
) {
    val context = LocalContext.current
    var hour by remember { mutableStateOf(initial?.hour ?: 7) }
    var minute by remember { mutableStateOf(initial?.minute ?: 0) }
    var mask by remember { mutableStateOf(initial?.daysOfWeekMask ?: 127) }
    var label by remember { mutableStateOf(initial?.label ?: "Wake up") }
    var enabled by remember { mutableStateOf(initial?.enabled ?: true) }
    var vibrate by remember { mutableStateOf(initial?.vibrate ?: true) }
    var ramp by remember { mutableStateOf((initial?.volumeRampSeconds ?: 30).toFloat()) }
    var soundUri by remember { mutableStateOf(initial?.soundUri ?: "") }
    var showTimePicker by remember { mutableStateOf(false) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33)
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            else
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            soundUri = uri?.toString() ?: ""
        }
    }

    val docLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            soundUri = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    Alarm(
                        id = initial?.id ?: 0,
                        hour = hour, minute = minute, daysOfWeekMask = mask,
                        label = label, enabled = enabled, soundUri = soundUri,
                        vibrate = vibrate, volumeRampSeconds = ramp.toInt(),
                        snoozeMinutes = initial?.snoozeMinutes ?: 10
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (initial == null) "New alarm" else "Edit alarm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedCard(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Time", style = MaterialTheme.typography.labelSmall)
                        Text(formatTime(hour * 60 + minute),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(value = label, onValueChange = { label = it },
                    label = { Text("Label") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())

                Text("Repeat", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("M","T","W","T","F","S","S").forEachIndexed { i, d ->
                        FilterChip(
                            selected = (mask and (1 shl i)) != 0,
                            onClick = { mask = mask xor (1 shl i) },
                            label = { Text(d) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enabled", modifier = Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibrate", modifier = Modifier.weight(1f))
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }

                Text("Volume ramp: ${ramp.toInt()}s", style = MaterialTheme.typography.labelSmall)
                Slider(value = ramp, onValueChange = { ramp = it },
                    valueRange = 0f..60f, steps = 11)

                Text("Sound", style = MaterialTheme.typography.labelSmall)
                Text(
                    if (soundUri.isEmpty()) "System default alarm"
                    else Uri.parse(soundUri).lastPathSegment ?: soundUri,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                if (soundUri.isEmpty()) null else Uri.parse(soundUri))
                        }
                        ringtoneLauncher.launch(intent)
                    }) { Text("System tone") }
                    OutlinedButton(onClick = { docLauncher.launch(arrayOf("audio/*")) }) {
                        Text("Custom file")
                    }
                }
            }
        }
    )

    if (showTimePicker) {
        val state = rememberTimePickerState(hour, minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    hour = state.hour; minute = state.minute; showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
            title = { Text("Alarm time") },
            text = { TimePicker(state = state) }
        )
    }
}