package com.daksliv.mylifeos.ui.diary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.DiaryEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEntryDialog(
    initial: DiaryEntry?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (DiaryEntry) -> Unit,
    onDelete: (() -> Unit)?
) {
    var date by remember { mutableStateOf(initial?.date ?: defaultDate) }
    var whatHappened by remember { mutableStateOf(initial?.whatHappened ?: "") }
    var whatAccomplished by remember { mutableStateOf(initial?.whatAccomplished ?: "") }
    var whatChallenged by remember { mutableStateOf(initial?.whatChallenged ?: "") }
    var whatLearned by remember { mutableStateOf(initial?.whatLearned ?: "") }
    var whatGrateful by remember { mutableStateOf(initial?.whatGrateful ?: "") }
    var disciplineNotes by remember { mutableStateOf(initial?.disciplineNotes ?: "") }
    var improveTomorrow by remember { mutableStateOf(initial?.improveTomorrow ?: "") }
    var freeText by remember { mutableStateOf(initial?.freeText ?: "") }
    var mood by remember { mutableStateOf(initial?.mood ?: "") }
    var tags by remember { mutableStateOf(initial?.tags ?: "") }
    var isImportant by remember { mutableStateOf(initial?.isImportant ?: false) }

    val build = {
        (initial ?: DiaryEntry(date = date)).copy(
            date = date,
            whatHappened = whatHappened.trim(),
            whatAccomplished = whatAccomplished.trim(),
            whatChallenged = whatChallenged.trim(),
            whatLearned = whatLearned.trim(),
            whatGrateful = whatGrateful.trim(),
            disciplineNotes = disciplineNotes.trim(),
            improveTomorrow = improveTomorrow.trim(),
            freeText = freeText.trim(),
            mood = mood,
            tags = tags.trim(),
            isImportant = isImportant
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onSave(build()) }) { Text(if (initial == null) "Save" else "Update") }
        },
        dismissButton = {
            Row {
                if (initial != null && onDelete != null) TextButton(onClick = onDelete) { Text("Delete") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text(if (initial == null) "New diary entry" else "Edit entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = date, onValueChange = { date = it },
                    label = { Text("Date (yyyy-MM-dd)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                PromptField("What happened today?", whatHappened) { whatHappened = it }
                PromptField("What did I accomplish?", whatAccomplished) { whatAccomplished = it }
                PromptField("What challenged me?", whatChallenged) { whatChallenged = it }
                PromptField("What did I learn?", whatLearned) { whatLearned = it }
                PromptField("What am I grateful for?", whatGrateful) { whatGrateful = it }
                PromptField("How was my discipline?", disciplineNotes) { disciplineNotes = it }
                PromptField("What should I improve tomorrow?", improveTomorrow) { improveTomorrow = it }
                PromptField("Free notes", freeText) { freeText = it }

                Text("Mood (optional)", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("GREAT","GOOD","NEUTRAL","LOW","BAD").forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = if (mood == m) "" else m },
                            label = { Text(m.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }

                OutlinedTextField(
                    value = tags, onValueChange = { tags = it },
                    label = { Text("Tags (comma-separated)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Mark as important", modifier = Modifier.weight(1f))
                    Switch(checked = isImportant, onCheckedChange = { isImportant = it })
                }
            }
        }
    )
}

@Composable
private fun PromptField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label) }, minLines = 2, maxLines = 5,
        modifier = Modifier.fillMaxWidth()
    )
}