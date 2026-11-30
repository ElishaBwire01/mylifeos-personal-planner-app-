package com.daksliv.mylifeos.ui.diary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.DiaryEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(vm: DiaryViewModel) {
    val entries by vm.entries.collectAsState()
    val query by vm.query.collectAsState()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<DiaryEntry?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "New diary entry")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Diary", style = MaterialTheme.typography.headlineSmall)
            Text("Private reflections. Plaintext for now \u2014 encryption in Block 8.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { vm.setQuery(it) },
                placeholder = { Text("Search entries") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            if (entries.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (query.isBlank()) "No entries yet. Tap + to write today's reflection."
                        else "No entries match \"$query\".",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(entries, key = { it.id }) { e ->
                        DiaryCard(e,
                            onClick = { editing = e; showEditor = true },
                            onToggleStar = { vm.save(e.copy(isImportant = !e.isImportant)) }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        DiaryEntryDialog(
            initial = editing,
            defaultDate = vm.todayIso(),
            onDismiss = { showEditor = false },
            onSave = { e -> vm.save(e); showEditor = false },
            onDelete = editing?.let { e -> { vm.delete(e); showEditor = false } }
        )
    }
}

@Composable
private fun DiaryCard(e: DiaryEntry, onClick: () -> Unit, onToggleStar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(e.date, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    if (e.whatHappened.isNotBlank()) {
                        Text(e.whatHappened.take(80) + if (e.whatHappened.length > 80) "..." else "",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)
                    } else if (e.whatAccomplished.isNotBlank()) {
                        Text(e.whatAccomplished.take(80), style = MaterialTheme.typography.bodyMedium)
                    } else if (e.freeText.isNotBlank()) {
                        Text(e.freeText.take(80), style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("(empty entry)", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                    if (e.mood.isNotBlank()) {
                        Text("Mood: ${e.mood}", style = MaterialTheme.typography.labelSmall)
                    }
                }
                IconButton(onClick = onToggleStar) {
                    Icon(
                        if (e.isImportant) Icons.Default.Star else Icons.Outlined.StarOutline,
                        contentDescription = "Mark important"
                    )
                }
            }
        }
    }
}