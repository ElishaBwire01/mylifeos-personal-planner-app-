package com.daksliv.mylifeos.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MoreScreen(
    onOpenAlarms: () -> Unit,
    onOpenDiary: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenHabits: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Icon(Icons.Default.ChevronRight, contentDescription = null)
        Spacer(Modifier.height(16.dp))

        MoreItem(Icons.Default.CheckCircle, "Tasks", "Unscheduled work, stays open until done", onOpenTasks)
        MoreItem(Icons.Default.Repeat, "Habits", "Daily routines and streaks", onOpenHabits)
        MoreItem(Icons.Default.Flag, "Goals", "Long-term ambitions with progress", onOpenGoals)
        MoreItem(Icons.Default.Folder, "Projects", "Active work areas", onOpenProjects)
        MoreItem(Icons.Default.Person, "Coach", "Evidence-based daily guidance", onOpenCoach)
        MoreItem(Icons.Default.Alarm, "Alarms", "Real alarm clock with sound and snooze", onOpenAlarms)
        MoreItem(Icons.Default.Book, "Diary", "Private daily reflections", onOpenDiary)
        MoreItem(Icons.Default.Settings, "Settings", "Backup, privacy and data", onOpenSettings)
    }
}

@Composable
private fun MoreItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}
