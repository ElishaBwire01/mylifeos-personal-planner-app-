package com.daksliv.mylifeos.ui.progress

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    vm: ProgressViewModel,
    onOpenAnalytics: () -> Unit = {}
) {
    val s by vm.snapshot.collectAsState()
    val tasks by vm.tasksDetail.collectAsState()
    val habits by vm.habitsDetail.collectAsState()
    val goals by vm.goalsDetail.collectAsState()
    val projects by vm.projectsDetail.collectAsState()
    val todayActivities by vm.todayActivitiesDetail.collectAsState()
    val diary by vm.diaryDetail.collectAsState()

    var showTasks by remember { mutableStateOf(false) }
    var showHabits by remember { mutableStateOf(false) }
    var showGoals by remember { mutableStateOf(false) }
    var showProjects by remember { mutableStateOf(false) }
    var showTodayActivities by remember { mutableStateOf(false) }
    var showDiary by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Progress", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.refresh() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }

        Button(
            onClick = onOpenAnalytics,
            modifier = Modifier.fillMaxWidth()
        ) { Text("View full analytics") }

        Spacer(Modifier.height(8.dp))

        Text("Snapshot of your current work",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

        Spacer(Modifier.height(16.dp))

        StatCard(
            title = "Tasks",
            primary = s.tasksDone.toString() + " done / " + s.tasksOpen + " open",
            secondary = s.tasksTotal.toString() + " total",
            onClick = { vm.loadTasks(); showTasks = true }
        )
        StatCard(
            title = "Habits",
            primary = s.habitsActive.toString() + " active",
            secondary = "Tap to view all",
            onClick = { vm.loadHabits(); showHabits = true }
        )
        StatCard(
            title = "Goals",
            primary = s.goalsActive.toString() + " active",
            secondary = "Tap to view all",
            onClick = { vm.loadGoals(); showGoals = true }
        )
        StatCard(
            title = "Projects",
            primary = s.projectsActive.toString() + " active",
            secondary = "Tap to view all",
            onClick = { vm.loadProjects(); showProjects = true }
        )
        StatCard(
            title = "Today activities",
            primary = s.activitiesCompletedToday.toString() + " / " + s.activitiesToday,
            secondary = "Tap to view all",
            onClick = { vm.loadTodayActivities(); showTodayActivities = true }
        )
        StatCard(
            title = "Diary this week",
            primary = s.diaryEntriesThisWeek.toString() + " entries",
            secondary = "Dates and moods only",
            onClick = { vm.loadRecentDiary(); showDiary = true }
        )
    }

    if (showTasks) TasksDetailSheet(tasks) { showTasks = false }
    if (showHabits) HabitsDetailSheet(habits) { showHabits = false }
    if (showGoals) GoalsDetailSheet(goals) { showGoals = false }
    if (showProjects) ProjectsDetailSheet(projects) { showProjects = false }
    if (showTodayActivities) TodayActivitiesDetailSheet(todayActivities) { showTodayActivities = false }
    if (showDiary) DiaryDetailSheet(diary) { showDiary = false }
}

@Composable
private fun StatCard(
    title: String,
    primary: String,
    secondary: String,
    onClick: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() }) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(primary, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Text(secondary, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
        }
    }
}