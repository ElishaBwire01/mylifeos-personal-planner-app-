package com.daksliv.mylifeos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlaceholderScreen(title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
    }
}

@Composable fun CalendarScreen() = PlaceholderScreen("Calendar", "Coming in Block 4")
@Composable fun ProgressScreen() = PlaceholderScreen("Progress", "Coming in Block 6")
@Composable fun MoreScreen() = PlaceholderScreen("More", "Diary, Projects, Goals, Habits, Alarms, Settings — Blocks 3-8")