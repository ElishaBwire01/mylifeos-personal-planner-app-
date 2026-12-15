package com.daksliv.mylifeos.ui.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.DiaryEntry
import com.daksliv.mylifeos.data.entities.Goal
import com.daksliv.mylifeos.data.entities.Habit
import com.daksliv.mylifeos.data.entities.Project
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.data.entities.Task
import androidx.compose.runtime.*
import com.daksliv.mylifeos.reminders.ReminderScheduler
import com.daksliv.mylifeos.util.CountdownEngine
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksDetailSheet(items: List<Task>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Tasks (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No tasks yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { t ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text("Status: " + t.status + "  Priority: " + t.priority, style = MaterialTheme.typography.labelSmall)
                                    if (t.dueDate.isNotBlank()) Text("Due: " + t.dueDate, style = MaterialTheme.typography.labelSmall)
                                }
                                Text(if (t.status == "DONE") "[x]" else "[ ]", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsDetailSheet(items: List<Habit>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Habits (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No habits yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { h ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(h.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text("Frequency: " + h.targetFrequency + "  Active: " + (if (h.active) "Yes" else "No"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsDetailSheet(items: List<Goal>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Goals (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No goals yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { g ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(g.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text("Priority: " + g.priority, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(progress = { g.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                Text(g.progressPercent.toString() + "% complete", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsDetailSheet(items: List<Project>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Projects (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No projects yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { p ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text("Priority: " + p.priority, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(progress = { p.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                Text(p.progressPercent.toString() + "% complete", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayActivitiesDetailSheet(items: List<ScheduledActivity>, onDismiss: () -> Unit) {
    var nowTick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowTick = System.currentTimeMillis()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Activities today (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No activities scheduled today.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { a ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(a.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text("Time: " + formatMin(a.startMinutes) + " - " + formatMin(a.endMinutes), style = MaterialTheme.typography.labelSmall)
                                    Text("Status: " + a.status, style = MaterialTheme.typography.labelSmall)
                                }
                                val millis = ReminderScheduler.dateMinutesToMillis(a.date, a.startMinutes)
                                val cd = CountdownEngine.until(millis, nowTick)
                                val accent = if (cd.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                Text(cd.formatted(), style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryDetailSheet(items: List<DiaryEntry>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Diary entries (" + items.size + ")", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Dates and moods only", style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                Text("No diary entries yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items) { d ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(d.date, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    if (d.mood.isNotBlank()) Text("Mood: " + d.mood, style = MaterialTheme.typography.labelSmall)
                                    if (d.isImportant) Text("[important]", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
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
