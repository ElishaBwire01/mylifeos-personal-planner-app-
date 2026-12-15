package com.daksliv.mylifeos.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.ui.DashboardViewModel
import com.daksliv.mylifeos.ui.planner.ActivityEditorDialog
import java.text.SimpleDateFormat
import java.util.*
import com.daksliv.mylifeos.reminders.ReminderScheduler
import com.daksliv.mylifeos.util.Countdown
import com.daksliv.mylifeos.util.CountdownEngine
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(vm: DashboardViewModel) {
    val profile by vm.profile.collectAsState()
    val activities by vm.activities.collectAsState()
    val planResult by vm.planResult.collectAsState()
    val categories by vm.categories.collectAsState()

    val upcoming by vm.upcomingActivities.collectAsState()
    var nowTick by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            vm.refreshUpcoming()
            delay(30000L)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowTick = System.currentTimeMillis()
        }
    }

    var editing by remember { mutableStateOf<ScheduledActivity?>(null) }
    var statusPicker by remember { mutableStateOf<ScheduledActivity?>(null) }

    val selectedDate by vm.selectedDate.collectAsState()
val isoFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
val displayFmt = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()) }
val todayIso = remember { isoFmt.format(Date()) }
val isToday = selectedDate == todayIso
val selectedDateObj = remember(selectedDate) { isoFmt.parse(selectedDate) ?: Date() }
val today = displayFmt.format(selectedDateObj)
    val completed = activities.count { it.status == "COMPLETED" }
    val total = activities.size
    val pct = if (total == 0) 0 else (100 * completed / total)

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("${profile?.greetingPreference ?: "Good morning"}, ${profile?.displayName ?: "Friend"}",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(today, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        Spacer(Modifier.height(16.dp))

        if (planResult != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(planResult!!, modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { vm.clearPlanResult() }) { Text("OK") }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$pct%", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    val progressLabel = if (isToday) "Today's progress" else "Progress for " + displayFmt.format(selectedDateObj)
                    Text(progressLabel, style = MaterialTheme.typography.titleMedium)
                    Text("$completed of $total activities completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (activities.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    val emptyLabel = if (isToday) "Today hasn't been planned yet." else "This day hasn't been planned yet."
                    Text(emptyLabel,
                        style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Load your weekly programme and roll over unfinished tasks from yesterday.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.planToday() }) { Text("Plan my day") }
                }
            }
        } else {
            if (upcoming.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Upcoming", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                upcoming.forEach { a ->
                    val millis = ReminderScheduler.dateMinutesToMillis(a.date, a.startMinutes)
                    val cd = CountdownEngine.until(millis, nowTick)
                    UpcomingCard(a, cd)
                }
            }

            val timelineLabel = if (isToday) "Today's timeline" else "Timeline for " + displayFmt.format(selectedDateObj)
            Text(timelineLabel, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activities, key = { it.id }) { a ->
                    ActivityRow(a, onClick = { statusPicker = a })
                }
            }
        }
    }

    statusPicker?.let { a ->
        StatusPickerDialog(
            activity = a,
            onDismiss = { statusPicker = null },
            onPick = { newStatus -> vm.setStatus(a.id, newStatus); statusPicker = null }
        )
    }

    editing?.let { a ->
        ActivityEditorDialog(
            initial = a,
            categories = categories.map { it.id to it.name },
            onDismiss = { editing = null },
            onSave = { activity ->
                vm.updateActivity(activity)
                editing = null
            },
            onNewCategory = { name -> vm.addCategory(name) { } }
        )
    }
}

@Composable
private fun ActivityRow(a: ScheduledActivity, onClick: () -> Unit) {
    val statusColor = when (a.status) {
        "COMPLETED" -> Color(0xFF2E7D32)
        "PARTIAL" -> Color(0xFFF9A825)
        "SKIPPED" -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.primary
    }
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.width(64.dp)) {
                Text(formatMinutes(a.startMinutes), style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold)
                Text(formatMinutes(a.endMinutes), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(a.title, style = MaterialTheme.typography.bodyLarge)
                if (a.description.startsWith("[Rolled")) {
                    Text("Rolled over", style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF9A825))
                } else {
                    Text(a.status, style = MaterialTheme.typography.labelSmall, color = statusColor)
                }
            }
        }
    }
}

fun formatMinutes(m: Int): String {
    val h = m / 60
    val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format("%d:%02d %s", h12, mm, ampm)
}
@Composable
private fun StatusPickerDialog(
    activity: ScheduledActivity,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(activity.title, style = MaterialTheme.typography.titleMedium) },
        text = {
            Column {
                Text("What happened with this plan?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Spacer(Modifier.height(12.dp))
                StatusOption("Completed", "COMPLETED", activity.status, onPick)
                StatusOption("Partial",   "PARTIAL",   activity.status, onPick)
                StatusOption("Skipped",   "SKIPPED",   activity.status, onPick)
                StatusOption("Pending",   "PENDING",   activity.status, onPick)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StatusOption(label: String, value: String, current: String, onPick: (String) -> Unit) {
    val selected = value == current
    OutlinedButton(
        onClick = { onPick(value) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        val display = if (selected) "[x] " + label else label
        Text(
            display,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun UpcomingCard(a: ScheduledActivity, cd: Countdown) {
    val accent = if (cd.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(a.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(scheduledLabel(a), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Text(cd.formatted(), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

private fun scheduledLabel(a: ScheduledActivity): String {
    val fmt = SimpleDateFormat("EEE d MMM, h:mm a", Locale.getDefault())
    val millis = ReminderScheduler.dateMinutesToMillis(a.date, a.startMinutes)
    return fmt.format(Date(millis))
}
