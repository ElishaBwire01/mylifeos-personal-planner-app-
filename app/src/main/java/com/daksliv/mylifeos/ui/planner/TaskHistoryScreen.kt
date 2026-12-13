package com.daksliv.mylifeos.ui.planner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.ActivityLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val logFmt = SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskHistoryScreen(vm: TaskHistoryViewModel, onBack: () -> Unit) {
    val activity by vm.activity.collectAsState()
    val logs by vm.logs.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(activity?.title ?: "Activity history",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                if (activity != null) {
                    Text("Scheduled: " + activity!!.date + " " + formatMin(activity!!.startMinutes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (activity != null) {
            val act = activity!!
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Current status: " + act.status,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold)
                    if (act.startedAtMillis > 0) {
                        Text("Started: " + logFmt.format(Date(act.startedAtMillis)),
                            style = MaterialTheme.typography.labelSmall)
                    }
                    if (act.completedAtMillis > 0) {
                        Text("Completed: " + logFmt.format(Date(act.completedAtMillis)),
                            style = MaterialTheme.typography.labelSmall)
                    }
                    if (act.startedAtMillis > 0) {
                        val scheduledMillis = parseScheduledMillis(act.date, act.startMinutes)
                        val delayMinutes = ((act.startedAtMillis - scheduledMillis) / 60000L).toInt()
                        val delayLabel = when {
                            delayMinutes > 0 -> "Response delay: " + delayMinutes + " min late"
                            delayMinutes < 0 -> "Response delay: " + (-delayMinutes) + " min early"
                            else -> "On time"
                        }
                        Text(delayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Chronological log",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            if (logs.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No log entries yet. Change the status to record your first response.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(logs) { log -> LogRow(log) }
                }
            }
        } else {
            Text("Activity not found.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LogRow(log: ActivityLog) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(logFmt.format(Date(log.atMillis)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                val label = if (log.fromStatus.isEmpty()) log.toStatus
                    else log.fromStatus + " → " + log.toStatus
                Text(label, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold)
                if (log.note.isNotBlank()) {
                    Text(log.note, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

private fun formatMin(m: Int): String {
    val h = m / 60; val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format("%d:%02d %s", h12, mm, ampm)
}

private fun parseScheduledMillis(date: String, minutes: Int): Long {
    try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val base = sdf.parse(date) ?: return 0L
        val cal = java.util.Calendar.getInstance().apply {
            time = base
            set(java.util.Calendar.HOUR_OF_DAY, minutes / 60)
            set(java.util.Calendar.MINUTE, minutes % 60)
            set(java.util.Calendar.SECOND, 0)
        }
        return cal.timeInMillis
    } catch (e: Exception) { return 0L }
}