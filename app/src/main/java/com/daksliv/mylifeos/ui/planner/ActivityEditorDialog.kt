package com.daksliv.mylifeos.ui.planner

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityEditorDialog(
    onNewCategory: ((String) -> Unit)? = null,
    initial: ScheduledActivity?,
    categories: List<Pair<Long, String>>,
    defaultDate: String = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    onDismiss: () -> Unit,
    onSave: (ScheduledActivity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: defaultDate) }
    var selectedCat by remember {
        mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.first ?: 0L)
    }
    var startMinutes by remember { mutableStateOf(initial?.startMinutes ?: 540) }
    var endMinutes by remember { mutableStateOf(initial?.endMinutes ?: 600) }

    // Reminder state
    var alarmAtStart by remember { mutableStateOf(initial?.alarmAtStart ?: true) }
    var alarmAtEnd by remember { mutableStateOf(initial?.alarmAtEnd ?: true) }
    var notifyAdvance by remember { mutableStateOf(initial?.notifyAdvanceMinutes ?: 10) }
    var nagIfPending by remember { mutableStateOf(initial?.nagIfPending ?: true) }
    var remindersMuted by remember { mutableStateOf(initial?.remindersMuted ?: false) }
    var soundUri by remember { mutableStateOf(initial?.soundUri ?: "") }
    var snoozeMinutes by remember { mutableStateOf(initial?.snoozeMinutes ?: 5) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33)
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            else
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            soundUri = uri?.toString() ?: ""
        }
    }

    val buildActivity = {
        (initial ?: ScheduledActivity(
            title = "", categoryId = selectedCat,
            date = date, startMinutes = startMinutes, endMinutes = endMinutes
        )).copy(
            title = title.trim(),
            categoryId = selectedCat,
            date = date, startMinutes = startMinutes,
            endMinutes = endMinutes,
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
                enabled = title.isNotBlank() && selectedCat != 0L && endMinutes > startMinutes,
                onClick = { onSave(buildActivity()) }
            ) { Text(if (initial == null) "Add" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (initial == null) "New activity" else "Edit activity") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category dropdown
                var catMenuOpen by remember { mutableStateOf(false) }
                var showCustomCatDialog by remember { mutableStateOf(false) }
                var customCatName by remember { mutableStateOf("") }
                val currentName = categories.firstOrNull { it.first == selectedCat }?.second ?: "Select category"
                Box {
                    OutlinedCard(
                        onClick = { catMenuOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Category", style = MaterialTheme.typography.labelSmall)
                                Text(currentName, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    DropdownMenu(expanded = catMenuOpen, onDismissRequest = { catMenuOpen = false }) {
                        categories.forEach { (id, name) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = { selectedCat = id; catMenuOpen = false }
                            )
                        }
                        androidx.compose.material3.HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("+ Add custom category") },
                            onClick = { showCustomCatDialog = true; catMenuOpen = false }
                        )
                    }
                }

                if (showCustomCatDialog) {
                    var newCatName by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showCustomCatDialog = false },
                        title = { Text("New category") },
                        text = {
                            OutlinedTextField(
                                value = newCatName,
                                onValueChange = { newCatName = it },
                                label = { Text("Category name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val nm = newCatName.trim()
                                if (nm.isNotEmpty()) {
                                    // Caller can pass an onNewCategory lambda; fall back to selected by name
                                    onNewCategory?.invoke(nm)
                                }
                                showCustomCatDialog = false
                            }) { Text("Add") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCustomCatDialog = false }) { Text("Cancel") }
                        }
                    )
                }

                // Date picker chip
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Date", style = MaterialTheme.typography.labelSmall)
                            Text(date, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                // Start / End time cards
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField(
                        label = "Start",
                        minutes = startMinutes,
                        modifier = Modifier.weight(1f),
                        onClick = { showStartPicker = true }
                    )
                    TimeField(
                        label = "End",
                        minutes = endMinutes,
                        modifier = Modifier.weight(1f),
                        onClick = { showEndPicker = true }
                    )
                }

                if (endMinutes <= startMinutes) {
                    Text(
                        "End time must be after start time.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                HorizontalDivider()
                Text("Reminders & alarm", style = MaterialTheme.typography.titleSmall)

                // Alarm toggles
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarm at start", modifier = Modifier.weight(1f))
                    Switch(checked = alarmAtStart, onCheckedChange = { alarmAtStart = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarm at end", modifier = Modifier.weight(1f))
                    Switch(checked = alarmAtEnd, onCheckedChange = { alarmAtEnd = it })
                }

                // Advance notification
                Text("Advance notification", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val options = listOf(0 to "Off", 5 to "5", 10 to "10", 15 to "15", 20 to "20", 30 to "30")
                    options.forEach { (mins, label) ->
                        FilterChip(
                            selected = notifyAdvance == mins,
                            onClick = { notifyAdvance = mins },
                            label = { Text(label) }
                        )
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

                // Snooze
                Text("Snooze: $snoozeMinutes min", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = snoozeMinutes.toFloat(),
                    onValueChange = { snoozeMinutes = it.toInt() },
                    valueRange = 1f..30f,
                    steps = 28
                )

                // Sound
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
        TimePickerDialog(
            initialMinutes = startMinutes,
            title = "Start time",
            onDismiss = { showStartPicker = false },
            onConfirm = { picked ->
                startMinutes = picked
                if (endMinutes <= startMinutes) {
                    endMinutes = (startMinutes + 60).coerceAtMost(23 * 60 + 59)
                }
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        TimePickerDialog(
            initialMinutes = endMinutes,
            title = "End time",
            onDismiss = { showEndPicker = false },
            onConfirm = { picked -> endMinutes = picked; showEndPicker = false }
        )
    }
    if (showDatePicker) {
        val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
        val initialMillis = remember(date) {
            try { dateFmt.parse(date)?.time ?: System.currentTimeMillis() } catch (e: Exception) { System.currentTimeMillis() }
        }
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        date = dateFmt.format(Date(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = dateState)
        }
    }
}

@Composable
private fun TimeField(label: String, minutes: Int, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                formatTime(minutes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    initialMinutes: Int,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(title) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = state)
            }
        }
    )
}

fun formatTime(m: Int): String {
    val h = m / 60
    val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format("%d:%02d %s", h12, mm, ampm)
}
