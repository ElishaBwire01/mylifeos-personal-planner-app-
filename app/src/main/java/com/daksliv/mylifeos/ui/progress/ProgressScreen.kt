package com.daksliv.mylifeos.ui.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(vm: ProgressViewModel) {
    val s by vm.snapshot.collectAsState()

    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Progress", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.refresh() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }
        Text("Snapshot of your current work",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        Spacer(Modifier.height(16.dp))

        StatCard("Tasks", "${s.tasksDone} done / ${s.tasksOpen} open", "${s.tasksTotal} total")
        StatCard("Habits", "${s.habitsActive} active", "Streaks per habit on Habits screen")
        StatCard("Goals", "${s.goalsActive} active", "Progress per goal on Goals screen")
        StatCard("Projects", "${s.projectsActive} active", "Progress per project on Projects screen")
        StatCard("Today's activities", "${s.activitiesCompletedToday} / ${s.activitiesToday}", "From My Day")
        StatCard("Diary this week", "${s.diaryEntriesThisWeek} entries", "Last 7 days")
    }
}

@Composable
private fun StatCard(title: String, primary: String, secondary: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            Text(primary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(secondary, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}