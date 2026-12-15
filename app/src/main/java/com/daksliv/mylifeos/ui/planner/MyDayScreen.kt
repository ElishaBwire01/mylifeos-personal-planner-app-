package com.daksliv.mylifeos.ui.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.ui.DashboardViewModel
import com.daksliv.mylifeos.ui.dashboard.formatMinutes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDayScreen(vm: DashboardViewModel, onOpenHistory: (Long) -> Unit = {}) {
    val activities by vm.activities.collectAsState()
    val categories by vm.categories.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ScheduledActivity?>(null) }

    val selectedDateTop by vm.selectedDate.collectAsState()
    val todayIsoTop = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()) }
    val isPast = selectedDateTop < todayIsoTop
    val isFuture = selectedDateTop > todayIsoTop

    Scaffold(
        floatingActionButton = {
            if (!isPast) {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add activity")
            }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            val selectedDate by vm.selectedDate.collectAsState()
            val isoFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
            val displayFmt = remember { SimpleDateFormat("EEEE, d MMM", Locale.getDefault()) }
            val selectedDateObj = remember(selectedDate) { isoFmt.parse(selectedDate) ?: Date() }
            val todayIso = remember { isoFmt.format(Date()) }
            val isToday = selectedDate == todayIso

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val c = Calendar.getInstance().apply { time = selectedDateObj; add(Calendar.DAY_OF_YEAR, -1) }
                    vm.setSelectedDate(isoFmt.format(c.time))
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous day")
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isToday) "Today" else displayFmt.format(selectedDateObj),
                        style = MaterialTheme.typography.headlineSmall)
                    val subtitleText = when {
                        isToday -> displayFmt.format(selectedDateObj)
                        isPast -> "Past day - read only"
                        else -> "Planning ahead"
                    }
                    Text(subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPast) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
                IconButton(onClick = {
                    val c = Calendar.getInstance().apply { time = selectedDateObj; add(Calendar.DAY_OF_YEAR, 1) }
                    vm.setSelectedDate(isoFmt.format(c.time))
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next day")
                }
            }
            Spacer(Modifier.height(12.dp))

            if (activities.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Nothing planned yet.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { vm.planToday() }) { Text("Load today programme") }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(activities, key = { it.id }) { a ->
                        MyDayCard(a, vm, onEdit = { editing = a }, onOpenHistory = { onOpenHistory(a.id) }, readOnly = isPast, canCheckIn = !isFuture)
                    }
                }
            }
        }
    }

    if (showAdd) {
        ActivityEditorDialog(
            initial = null,
            categories = categories.map { it.id to it.name },
            defaultDate = vm.selectedDate.value,
            onDismiss = { showAdd = false },
            onSave = { activity -> vm.addActivity(activity.copy(date = vm.selectedDate.value)); showAdd = false },
            onNewCategory = { name -> vm.addCategory(name) { } }
        )
    }

    editing?.let { a ->
        ActivityEditorDialog(
            initial = a,
            categories = categories.map { it.id to it.name },
            onDismiss = { editing = null },
            onSave = { activity -> vm.updateActivity(activity); editing = null },
            onNewCategory = { name -> vm.addCategory(name) { } }
        )
    }
}

@Composable
private fun MyDayCard(a: ScheduledActivity, vm: DashboardViewModel, onEdit: () -> Unit, onOpenHistory: () -> Unit = {}, readOnly: Boolean = false, canCheckIn: Boolean = true) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpenHistory() }) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(a.title, style = MaterialTheme.typography.bodyLarge)
                    Text("${formatMinutes(a.startMinutes)} - ${formatMinutes(a.endMinutes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = { vm.delete(a) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
            Spacer(Modifier.height(6.dp))
                        if (!readOnly && canCheckIn) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusButton("Done", a.status == "COMPLETED") { vm.setStatus(a.id, "COMPLETED") }
                    StatusButton("Partial", a.status == "PARTIAL") { vm.setStatus(a.id, "PARTIAL") }
                    StatusButton("Skip", a.status == "SKIPPED") { vm.setStatus(a.id, "SKIPPED") }
                    StatusButton("Pending", a.status == "PENDING") { vm.setStatus(a.id, "PENDING") }
                }
            } else if (readOnly) {
                Text("View only - past day", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            } else {
                Text("Not due yet - cannot check in", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun StatusButton(label: String, active: Boolean, onClick: () -> Unit) {
    val pad = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    if (active) {
        Button(onClick = onClick, contentPadding = pad) { Text(label, style = MaterialTheme.typography.labelSmall) }
    } else {
        OutlinedButton(onClick = onClick, contentPadding = pad) { Text(label, style = MaterialTheme.typography.labelSmall) }
    }
}