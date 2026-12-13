package com.daksliv.mylifeos.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.ui.*
import com.daksliv.mylifeos.ui.alarms.AlarmsScreen
import com.daksliv.mylifeos.ui.calendar.CalendarScreen
import com.daksliv.mylifeos.ui.calendar.CalendarViewModel
import com.daksliv.mylifeos.ui.analytics.AnalyticsScreen
import com.daksliv.mylifeos.ui.analytics.AnalyticsViewModel
import com.daksliv.mylifeos.ui.coach.CoachScreen
import com.daksliv.mylifeos.ui.coach.CoachViewModel
import com.daksliv.mylifeos.ui.settings.SettingsScreen
import com.daksliv.mylifeos.ui.settings.SettingsViewModel
import com.daksliv.mylifeos.ui.dashboard.DashboardScreen
import com.daksliv.mylifeos.ui.diary.DiaryScreen
import com.daksliv.mylifeos.ui.diary.DiaryViewModel
import com.daksliv.mylifeos.ui.goals.GoalsScreen
import com.daksliv.mylifeos.ui.goals.GoalViewModel
import com.daksliv.mylifeos.ui.habits.HabitsScreen
import com.daksliv.mylifeos.ui.habits.HabitViewModel
import com.daksliv.mylifeos.ui.more.MoreScreen
import com.daksliv.mylifeos.ui.planner.MyDayScreen
import com.daksliv.mylifeos.ui.planner.TaskHistoryScreen
import com.daksliv.mylifeos.ui.planner.TaskHistoryViewModel
import com.daksliv.mylifeos.ui.progress.ProgressScreen
import com.daksliv.mylifeos.ui.progress.ProgressViewModel
import com.daksliv.mylifeos.ui.projects.ProjectsScreen
import com.daksliv.mylifeos.ui.projects.ProjectViewModel
import com.daksliv.mylifeos.ui.tasks.TasksScreen
import com.daksliv.mylifeos.ui.tasks.TaskViewModel

sealed class Dest(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Dest("home", "Home", Icons.Default.Home)
    object Calendar : Dest("calendar", "Calendar", Icons.Default.DateRange)
    object MyDay : Dest("myday", "My Day", Icons.Default.CheckCircle)
    object Progress : Dest("progress", "Progress", Icons.Default.BarChart)
    object More : Dest("more", "More", Icons.Default.MoreHoriz)
}

@Composable
fun AppNav(
    vm: DashboardViewModel,
    db: AppDatabase,
    alarmsVm: AlarmsViewModel,
    calendarVm: CalendarViewModel,
    diaryVm: DiaryViewModel,
    taskVm: TaskViewModel,
    habitVm: HabitViewModel,
    goalVm: GoalViewModel,
    projectVm: ProjectViewModel,
    progressVm: ProgressViewModel,
    analyticsVm: AnalyticsViewModel,
    coachVm: CoachViewModel,
    settingsVm: SettingsViewModel
) {
    val nav = rememberNavController()
    val items = listOf(Dest.Home, Dest.Calendar, Dest.MyDay, Dest.Progress, Dest.More)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val current = nav.currentBackStackEntryAsState().value?.destination?.route
                items.forEach { d ->
                    NavigationBarItem(
                        selected = current == d.route,
                        onClick = { nav.navigate(d.route) { popUpTo(nav.graph.startDestinationId); launchSingleTop = true } },
                        icon = { Icon(d.icon, contentDescription = d.label) },
                        label = { Text(d.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Dest.Home.route) { DashboardScreen(vm) }
            composable(Dest.Calendar.route) { CalendarScreen(calendarVm) }
            composable(Dest.MyDay.route) { MyDayScreen(vm, onOpenHistory = { id -> nav.navigate("taskhistory/" + id) }) }
            composable(Dest.Progress.route) {
                var showAnalytics by remember { mutableStateOf(false) }
                if (showAnalytics) AnalyticsScreen(analyticsVm)
                else ProgressScreen(progressVm, onOpenAnalytics = { showAnalytics = true })
            }
            composable(Dest.More.route) {
                MoreScreen(
                    onOpenAlarms = { nav.navigate("alarms") },
                    onOpenDiary = { nav.navigate("diary") },
                    onOpenTasks = { nav.navigate("tasks") },
                    onOpenHabits = { nav.navigate("habits") },
                    onOpenGoals = { nav.navigate("goals") },
                    onOpenProjects = { nav.navigate("projects") },
                    onOpenCoach = { nav.navigate("coach") },
                    onOpenSettings = { nav.navigate("settings") }
                )
            }
            composable("alarms") {
                val alarms by alarmsVm.alarms.collectAsState()
                AlarmsScreen(alarms = alarms, onSave = { alarmsVm.save(it) }, onDelete = { alarmsVm.delete(it) })
            }
            composable("diary") { DiaryScreen(diaryVm) }
            composable("coach") { CoachScreen(coachVm) }
            composable("settings") { SettingsScreen(settingsVm) }
            composable("taskhistory/{activityId}") { backStackEntry ->
                val activityId = backStackEntry.arguments?.getString("activityId")?.toLongOrNull() ?: 0L
                val historyVm: TaskHistoryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                            TaskHistoryViewModel(db, activityId) as T
                    }
                )
                TaskHistoryScreen(historyVm, onBack = { nav.popBackStack() })
            }
            composable("tasks") { TasksScreen(taskVm) }
            composable("habits") { HabitsScreen(habitVm) }
            composable("goals") { GoalsScreen(goalVm) }
            composable("projects") { ProjectsScreen(projectVm) }
        }
    }
}