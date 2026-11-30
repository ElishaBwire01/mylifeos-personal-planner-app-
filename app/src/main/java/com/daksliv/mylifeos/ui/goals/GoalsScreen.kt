package com.daksliv.mylifeos.ui.goals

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.Goal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(vm: GoalViewModel) {
    val goals by vm.goals.collectAsState()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Goal?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "New goal")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Goals", style = MaterialTheme.typography.headlineSmall)
            Text("Long-term ambitions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))
            if (goals.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No goals. Tap + to add one.", modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(goals, key = { it.id }) { g ->
                        GoalCard(g,
                            onEdit = { editing = g; showEditor = true },
                            onProgress = { pct -> vm.setProgress(g.id, pct) },
                            onDelete = { vm.delete(g) })
                    }
                }
            }
        }
    }
    if (showEditor) {
        GoalEditorDialog(initial = editing, onDismiss = { showEditor = false },
            onSave = { vm.save(it); showEditor = false })
    }
}

@Composable
private fun GoalCard(goal: Goal, onEdit: () -> Unit, onProgress: (Int) -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(goal.priority, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = onEdit) { Text("Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { goal.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
            Text("${goal.progressPercent}% complete", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = goal.progressPercent.toFloat(),
                onValueChange = { onProgress(it.toInt()) },
                valueRange = 0f..100f
            )
        }
    }
}