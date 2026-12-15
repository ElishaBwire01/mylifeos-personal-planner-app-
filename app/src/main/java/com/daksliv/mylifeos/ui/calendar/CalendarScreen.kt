package com.daksliv.mylifeos.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daksliv.mylifeos.data.entities.CalendarEvent
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.ui.planner.ActivityEditorDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.daksliv.mylifeos.reminders.ReminderScheduler
import com.daksliv.mylifeos.util.CountdownEngine
import kotlinx.coroutines.delay

private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(vm: CalendarViewModel) {
    LaunchedEffect(Unit) { vm.ensureMaterialized() }

    var nowTick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowTick = System.currentTimeMillis()
        }
    }

    val month by vm.visibleMonth.collectAsState()
    val selectedDate by vm.selectedDate.collectAsState()
    val monthEvents by vm.monthEvents.collectAsState()
    val dayEvents by vm.selectedDayEvents.collectAsState()

    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CalendarEvent?>(null) }
    var editingActivity by remember { mutableStateOf<ScheduledActivity?>(null) }

    val monthEventsByDate = remember(monthEvents) { monthEvents.groupBy { it.date } }
    val gridDates = remember(month) { gridDatesFor(month) }
    val todayIso = remember { iso.format(Date()) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add event")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.goToPreviousMonth() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
                }
                Text(
                    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(month),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = { vm.goToNextMonth() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("S","M","T","W","T","F","S").forEach { d ->
                    Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Spacer(Modifier.height(4.dp))

            val primaryColor = MaterialTheme.colorScheme.primary
            val primaryContainer = MaterialTheme.colorScheme.primaryContainer
            val onPrimary = MaterialTheme.colorScheme.onPrimary
            val onSurface = MaterialTheme.colorScheme.onSurface

            Column(modifier = Modifier.fillMaxWidth()) {
                for (week in 0 until 6) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (day in 0 until 7) {
                            val idx = week * 7 + day
                            if (idx < gridDates.size) {
                                val d = gridDates[idx]
                                val cellIso = d.iso
                                val isToday = cellIso == todayIso
                                val isSelected = cellIso == selectedDate
                                val hasEvents = monthEventsByDate[cellIso]?.isNotEmpty() == true
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .drawBehind {
                                            if (isSelected || isToday) {
                                                drawCircle(
                                                    color = if (isSelected) primaryColor else primaryContainer,
                                                    radius = size.minDimension * 0.4f,
                                                    center = Offset(size.width / 2f, size.height / 2f)
                                                )
                                            }
                                            if (hasEvents) {
                                                drawCircle(
                                                    color = if (isSelected) onPrimary else primaryColor,
                                                    radius = 3.dp.toPx(),
                                                    center = Offset(size.width / 2f, size.height * 0.85f)
                                                )
                                            }
                                        }
                                        .clickable { vm.selectDate(cellIso) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        d.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            isSelected -> onPrimary
                                            !d.inMonth -> onSurface.copy(alpha = 0.35f)
                                            else -> onSurface
                                        },
                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
                    .format(iso.parse(selectedDate) ?: Date()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            if (dayEvents.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No events on this day. Tap + to add one.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dayEvents, key = { (if (it.isActivity) "a_" else "e_") + it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val todayIsoLocal = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                                val isPastDay = item.date < todayIsoLocal
                                if (isPastDay) {
                                    // Past day - read only, no editor
                                } else if (item.isActivity) {
                                    item.activity?.let { editingActivity = it }
                                } else {
                                    item.event?.let { editing = it; showEditor = true }
                                }
                            }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (item.isActivity) {
                                            Text("\u2022 ", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        }
                                        Text(item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(formatEventTime(item.startMinutes) + " - " + formatEventTime(item.endMinutes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    if (item.isActivity && item.status.isNotEmpty()) {
                                        Text("Status: " + item.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary)
                                    } else if (item.location.isNotBlank()) {
                                        Text(item.location, style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                }
                                if (item.isActivity) {
                                    val todayIsoLocal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    if (item.date < todayIsoLocal) {
                                        val daysAgo = ((SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(todayIsoLocal)?.time ?: 0L) - (SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.date)?.time ?: 0L)) / (24L * 60L * 60L * 1000L)
                                        Text(CountdownEngine.until(0L).pastDayLabel(daysAgo), style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    } else {
                                        val millisItem = ReminderScheduler.dateMinutesToMillis(item.date, item.startMinutes)
                                        val cdItem = CountdownEngine.until(millisItem, nowTick)
                                        val accent = if (cdItem.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        Text(cdItem.formatted(), style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold, color = accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        EventEditorDialog(
            initial = editing,
            defaultDate = selectedDate,
            isSeriesMaster = editing?.parentEventId == null && (editing?.daysOfWeekMask ?: 0) != 0,
            onDismiss = { showEditor = false },
            onSave = { e -> vm.save(e); showEditor = false },
            onDelete = editing?.let { e -> { vm.delete(e); showEditor = false } }
        )
    }

    editingActivity?.let { act ->
        ActivityEditorDialog(
            initial = act,
            categories = emptyList(),
            defaultDate = act.date,
            onDismiss = { editingActivity = null },
            onSave = { editingActivity = null }
        )
    }
}

private fun formatEventTime(m: Int): String {
    val h = m / 60; val mm = m % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format("%d:%02d %s", h12, mm, ampm)
}

private data class GridDate(val iso: String, val dayOfMonth: Int, val inMonth: Boolean)

private fun gridDatesFor(month: Date): List<GridDate> {
    val c = Calendar.getInstance().apply { time = month; set(Calendar.DAY_OF_MONTH, 1) }
    val monthInt = c.get(Calendar.MONTH)
    val dow = c.get(Calendar.DAY_OF_WEEK)
    c.add(Calendar.DAY_OF_YEAR, -(dow - 1))
    val list = mutableListOf<GridDate>()
    for (i in 0 until 42) {
        list += GridDate(iso.format(c.time), c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) == monthInt)
        c.add(Calendar.DAY_OF_YEAR, 1)
    }
    return list
}
