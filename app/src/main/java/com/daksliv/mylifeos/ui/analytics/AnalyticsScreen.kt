package com.daksliv.mylifeos.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel) {
    val daily by vm.daily.collectAsState()
    val weekly by vm.weekly.collectAsState()
    val categories by vm.categories.collectAsState()
    val loading by vm.loading.collectAsState()
    val stats by vm.stats.collectAsState()

    var tab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Analytics", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.refresh() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }
        Text("Daily, weekly and monthly performance",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

        Spacer(Modifier.height(12.dp))

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Daily") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Weekly") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Discipline") })
        }

        Spacer(Modifier.height(12.dp))

        if (loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            when (tab) {
                0 -> DailyTab(daily)
                1 -> WeeklyTab(weekly, categories)
                2 -> DisciplineTab(stats)
            }
        }
    }
}

@Composable
private fun DailyTab(s: DailySnapshot) {
    StatRow("Activities planned", s.activitiesPlanned.toString())
    StatRow("Completed", s.activitiesCompleted.toString())
    StatRow("Partial", s.activitiesPartial.toString())
    StatRow("Skipped", s.activitiesSkipped.toString())
    CompletionBar("Completion rate", s.completionRate)
    Spacer(Modifier.height(8.dp))
    StatRow("Habits done today", s.habitsDone.toString())
    StatRow("Tasks completed today", s.tasksCompleted.toString())
}

@Composable
private fun StatRow(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CompletionBar(label: String, rate: Float) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { rate.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(MaterialTheme.shapes.small)
            )
            Text("${(rate * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun WeeklyTab(days: List<DailySnapshot>, categories: List<CategoryStat>) {
    if (days.isEmpty()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text("No data yet. Plan your day from My Day.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Text("Last 7 days", style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))

    // Hand-rolled bar chart: one bar per day, height = completionRate
    Row(
        modifier = Modifier.fillMaxWidth().height(160.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val primary = MaterialTheme.colorScheme.primary
        val surfaceVar = MaterialTheme.colorScheme.surfaceVariant
        days.forEach { d ->
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                val fraction = d.completionRate.coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .fillMaxHeight(fraction.coerceAtLeast(0.02f))
                        .clip(MaterialTheme.shapes.small)
                        .background(if (fraction > 0f) primary else surfaceVar)
                )
                Spacer(Modifier.height(4.dp))
                Text(d.date.takeLast(2), style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    Spacer(Modifier.height(16.dp))

    val totalPlanned = days.sumOf { it.activitiesPlanned }
    val totalDone = days.sumOf { it.activitiesCompleted }
    val overallRate = if (totalPlanned == 0) 0f else totalDone.toFloat() / totalPlanned
    StatRow("Total planned", totalPlanned.toString())
    StatRow("Total completed", totalDone.toString())
    CompletionBar("Weekly completion", overallRate)

    if (categories.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        Text("Top categories", style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        categories.forEach { c ->
            StatRow(c.categoryName, c.count.toString())
        }
    }
}
@Composable
private fun DisciplineTab(s: DisciplineStats) {
    StatRow("Tracked activities (30 days)", s.totalTracked.toString())
    StatRow("Average response delay", if (s.averageDelayMinutes == 0) "0 min" else "${s.averageDelayMinutes} min")
    CompletionBar("On-time response rate", s.onTimePercent / 100f)
    Spacer(Modifier.height(8.dp))
    StatRow("Missed today (still pending)", s.missedToday.toString())
    StatRow("Skipped this week", s.skippedThisWeek.toString())
}