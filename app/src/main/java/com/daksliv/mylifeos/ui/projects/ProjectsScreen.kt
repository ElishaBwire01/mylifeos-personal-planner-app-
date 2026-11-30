package com.daksliv.mylifeos.ui.projects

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
import com.daksliv.mylifeos.data.entities.Project

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(vm: ProjectViewModel) {
    val projects by vm.projects.collectAsState()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Project?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "New project")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Projects", style = MaterialTheme.typography.headlineSmall)
            Text("Active work areas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))
            if (projects.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No projects. Tap + to add one.", modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(projects, key = { it.id }) { p ->
                        ProjectCard(p,
                            onEdit = { editing = p; showEditor = true },
                            onProgress = { pct -> vm.setProgress(p.id, pct) },
                            onDelete = { vm.delete(p) })
                    }
                }
            }
        }
    }
    if (showEditor) {
        ProjectEditorDialog(initial = editing, onDismiss = { showEditor = false },
            onSave = { vm.save(it); showEditor = false })
    }
}

@Composable
private fun ProjectCard(project: Project, onEdit: () -> Unit, onProgress: (Int) -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(project.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(project.priority, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = onEdit) { Text("Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
            }
            if (project.description.isNotBlank()) {
                Text(project.description, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { project.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
            Text("${project.progressPercent}% complete", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = project.progressPercent.toFloat(),
                onValueChange = { onProgress(it.toInt()) },
                valueRange = 0f..100f
            )
        }
    }
}