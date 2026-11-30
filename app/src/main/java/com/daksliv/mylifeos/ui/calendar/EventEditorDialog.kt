package com.daksliv.mylifeos.ui.calendar

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.CalendarEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorDialog(
    initial: CalendarEvent?,
    defaultDate: String,
    isSeriesMaster: Boolean,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: defaultDate) }
    var startMinutes by remember { mutableStateOf(initial?.startMinutes ?: 540) }
    var endMinutes by remember { mutableStateOf(initial?.endMinutes ?: 600) }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var mask by remember { mutableStateOf(initial?.daysOfWeekMask ?: 0) }

    var alarmAtStart by remember { mutableStateOf(initial?.alarmAtStart ?: true) }
    var alarmAtEnd by remember { mutableStateOf(initial?.alarmAtEnd ?: false) }
    var notifyAdvance by remember { mutableStateOf(initial?.notifyAdvanceMinutes ?: 10) }
    var nagIfPending by remember { mutableStateOf(initial?.nagIfPending ?: false) }
    var remindersMuted by remember { mutableStateOf(initial?.remindersMuted ?: false) }
    var soundUri by remember { mutableStateOf(initial?.soundUri ?: "") }
    var snoozeMinutes by remember { mutableStateOf(initial?.snoozeMinutes ?: 5) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33)
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            else @Suppress("DEPRECATION") result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            soundUri = uri?.toString() ?: ""
        }
    }

    val buildEvent = {
        (initial ?: CalendarEvent(
            title = "", date = date, startMinutes = startMinutes, endMinutes = endMinutes
        )).copy(
            title = title.trim(),
            date = date,
            startMinutes = startMinutes,
            endMinutes = endMinutes,
            location = location.trim(),
            description = description.trim(),
            daysOfWeekMask = mask,
            alarmAtStart = alarmAtStart,
            alarmAtEnd = alarmAtEnd,
            notifyAdvanceMinutes = notifyAdvance,
            nagIfPending = nagIfPending,
            remindersMuted = remindersMuted,
            soundUri = soundUri,
            snoozeMinutes = snoozeMinutes
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && endMinutes > startMinutes,
                onClick = { onSave(buildEvent()) }
            ) { Text(if (initial == null) "Add" else "Save") }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (initial == null) "New event" else "Edit event") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isSeriesMaster) {
                    Text(
                        "Editing series master. Changes affect future occurrences; past occurrences are preserved.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                } else if (initial?.parentEventId != null) {
                    Text(
                        "Editing one occurrence. The series is unchanged.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Title") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date, onValueChange = { date = it },
                    label = { Text("Date (yyyy-MM-dd)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedCard(onClick = { showStartPicker = true }, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Start", style = MaterialTheme.typography.labelSmall)
                            Text(formatTimeShort(startMinutes), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    OutlinedCard(onClick = { showEndPicker = true }, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("End", style = MaterialTheme.typography.labelSmall)
                            Text(formatTimeShort(endMinutes), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                OutlinedTextField(
                    value = location, onValueChange = { location = it },
                    label = { Text("Location") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Description") }, maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Repeat weekly", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("M","T","W","T","F","S","S").forEachIndexed { i, d ->
                        FilterChip(
                            selected = (mask and (1 shl i)) != 0,
                            onClick = { mask = mask xor (1 shl i) },
                            label = { Text(d) }
                        )
                    }
                }

                HorizontalDivider()
                Text("Reminders & alarm", style = MaterialTheme.typography.titleSmall)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarm at start", modifier = Modifier.weight(1f))
                    Switch(checked = alarmAtStart, onCheckedChange = { alarmAtStart = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarm at end", modifier = Modifier.weight(1f))
                    Switch(checked = alarmAtEnd, onCheckedChange = { alarmAtEnd = it })
                }

                Text("Advance notification", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0 to "Off", 5 to "5", 10 to "10", 15 to "15", 20 to "20", 30 to "30").forEach { (m, l) ->
                        FilterChip(selected = notifyAdvance == m, onClick = { notifyAdvance = m }, label = { Text(l) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nag if pending", modifier = Modifier.weight(1f))
                    Switch(checked = nagIfPending, onCheckedChange = { nagIfPending = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Mute notifications", modifier = Modifier.weight(1f))
                    Switch(checked = remindersMuted, onCheckedChange = { remindersMuted = it })
                }

                Text("Snooze: $snoozeMinutes min", style = MaterialTheme.typography.labelSmall)
                Slider(value = snoozeMinutes.toFloat(), onValueChange = { snoozeMinutes = it.toInt() },
                    valueRange = 1f..30f, steps = 28)

                Text("Sound", style = MaterialTheme.typography.labelSmall)
                Text(
                    if (soundUri.isEmpty()) "System default alarm"
                    else Uri.parse(soundUri).lastPathSegment ?: soundUri,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                            if (soundUri.isEmpty()) null else Uri.parse(soundUri))
                    }
                    ringtoneLauncher.launch(intent)
                }) { Text("Choose sound") }
            }
        }
    )

    if (showStartPicker) {
        EventTimePicker(startMinutes, "Start time",
            onDismiss = { showStartPicker = false },
            onConfirm = { startMinutes = it; if (endMinutes <= startMinutes) endMinutes = (startMinutes + 60).coerceAtMost(1439); showStartPicker = false })
    }
    if (showEndPicker) {
        EventTimePicker(endMinutes, "End time",
            onDismiss = { showEndPicker = false },
            onConfirm = { endMinutes = it; showEndPicker = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventTimePicker(initialMinutes: Int, title: String, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val state = rememberTimePickerState(initialMinutes / 60, initialMinutes % 60, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(title) },
        text = { Column(horizontalAlignment = Alignment.CenterHorizontally) { TimePicker(state = state) } }
    )
}

private fun formatTimeShort(m: Int): String {
    val h = m / 60; val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format("%d:%02d %s", h12, mm, ampm)
}