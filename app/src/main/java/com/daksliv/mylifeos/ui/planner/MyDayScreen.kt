package com.daksliv.mylifeos.ui.planner

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.ui.DashboardViewModel
import com.daksliv.mylifeos.ui.dashboard.formatMinutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDayScreen(vm: DashboardViewModel) {
    val activities by vm.activities.collectAsState()
    val categories by vm.categories.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ScheduledActivity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add activity")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("My Day", style = MaterialTheme.typography.headlineSmall)
            Text("Plan and confirm what you actually did",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))

            if (activities.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Nothing planned yet.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { vm.planToday() }) { Text("Load today's programme") }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(activities, key = { it.id }) { a ->
                        MyDayCard(a, vm, onEdit = { editing = a })
                    }
                }
            }
        }
    }

    if (showAdd) {
        ActivityEditorDialog(
            initial = null,
            categories = categories.map { it.id to it.name },
            onDismiss = { showAdd = false },
            onSave = { activity ->
                vm.addActivity(activity.copy(date = vm.selectedDate.value))
                showAdd = false
            },
            onNewCategory = { name -> vm.addCategory(name) { } }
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
private fun MyDayCard(a: ScheduledActivity, vm: DashboardViewModel, onEdit: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(a.title, style = MaterialTheme.typography.bodyLarge)
                    Text("${formatMinutes(a.startMinutes)} - ${formatMinutes(a.endMinutes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                IconButton(onClick = { vm.delete(a) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip("Done", a.status == "COMPLETED") { vm.setStatus(a.id, "COMPLETED") }
                StatusChip("Partial", a.status == "PARTIAL") { vm.setStatus(a.id, "PARTIAL") }
                StatusChip("Skip", a.status == "SKIPPED") { vm.setStatus(a.id, "SKIPPED") }
                StatusChip("Pending", a.status == "PENDING") { vm.setStatus(a.id, "PENDING") }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, active: Boolean, onClick: () -> Unit) {
    if (active) {
        FilterChip(selected = true, onClick = onClick, label = { Text(label) })
    } else {
        AssistChip(onClick = onClick, label = { Text(label) })
    }
}
