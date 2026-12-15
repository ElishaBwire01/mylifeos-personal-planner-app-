package com.daksliv.mylifeos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.data.repository.*
import com.daksliv.mylifeos.navigation.AppNav
import com.daksliv.mylifeos.service.PersistentService
import com.daksliv.mylifeos.ui.AlarmsViewModel
import com.daksliv.mylifeos.ui.DashboardViewModel
import com.daksliv.mylifeos.ui.analytics.AnalyticsViewModel
import com.daksliv.mylifeos.ui.calendar.CalendarViewModel
import com.daksliv.mylifeos.ui.coach.CoachViewModel
import com.daksliv.mylifeos.ui.diary.DiaryViewModel
import com.daksliv.mylifeos.ui.goals.GoalViewModel
import com.daksliv.mylifeos.ui.habits.HabitViewModel
import com.daksliv.mylifeos.ui.onboarding.BackgroundSetupScreen
import com.daksliv.mylifeos.ui.progress.ProgressViewModel
import com.daksliv.mylifeos.ui.projects.ProjectViewModel
import com.daksliv.mylifeos.ui.settings.SettingsViewModel
import com.daksliv.mylifeos.ui.tasks.TaskViewModel
import com.daksliv.mylifeos.ui.theme.MyLifeOSTheme
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    private lateinit var db: AppDatabase
    private lateinit var repo: MyLifeRepository
    private lateinit var planner: PlanningRepository
    private lateinit var calendarRepo: CalendarRepository
    private lateinit var diaryRepo: DiaryRepository
    private lateinit var taskRepo: TaskRepository
    private lateinit var habitRepo: HabitRepository
    private lateinit var goalRepo: GoalRepository
    private lateinit var projectRepo: ProjectRepository
    private lateinit var analyticsRepo: AnalyticsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Start the persistent background service
        try {
            val svcIntent = Intent(this, PersistentService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(svcIntent)
            } else {
                startService(svcIntent)
            }
        } catch (e: Exception) { }

        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "mylifeos.db")
            .addMigrations(
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6,
                AppDatabase.MIGRATION_6_7,
                AppDatabase.MIGRATION_7_8
            ).build()
        repo = MyLifeRepository(db, applicationContext)
        planner = PlanningRepository(db, applicationContext)
        calendarRepo = CalendarRepository(db, applicationContext)
        diaryRepo = DiaryRepository(db, applicationContext)
        taskRepo = TaskRepository(db)
        habitRepo = HabitRepository(db)
        goalRepo = GoalRepository(db)
        projectRepo = ProjectRepository(db)
        analyticsRepo = AnalyticsRepository(db)

        CoroutineScope(Dispatchers.IO).launch {
            repo.ensureSeeded()
            repo.autoMissPastPending()
            seedWeeklyProgramme(db)
        }

        setContent {
            MyLifeOSTheme {
                val prefs = remember { getSharedPreferences("mylifeos_prefs", MODE_PRIVATE) }
                var showSetup by remember { mutableStateOf(!prefs.getBoolean("background_setup_done", false)) }

                if (showSetup) {
                    BackgroundSetupScreen(onDismiss = { showSetup = false })
                } else {
                    var notifPermitted by remember { mutableStateOf(hasNotifPermission()) }
                    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted -> notifPermitted = granted }

                    val vm: DashboardViewModel = viewModel(factory = vmf { DashboardViewModel(repo, planner) })
                    val alarmsVm: AlarmsViewModel = viewModel(factory = vmf { AlarmsViewModel(db) })
                    val calendarVm: CalendarViewModel = viewModel(factory = vmf { CalendarViewModel(calendarRepo) })
                    val diaryVm: DiaryViewModel = viewModel(factory = vmf { DiaryViewModel(diaryRepo) })
                    val taskVm: TaskViewModel = viewModel(factory = vmf { TaskViewModel(taskRepo) })
                    val habitVm: HabitViewModel = viewModel(factory = vmf { HabitViewModel(habitRepo) })
                    val goalVm: GoalViewModel = viewModel(factory = vmf { GoalViewModel(goalRepo) })
                    val projectVm: ProjectViewModel = viewModel(factory = vmf { ProjectViewModel(projectRepo, taskRepo) })
                    val progressVm: ProgressViewModel = viewModel(factory = vmf { ProgressViewModel(db) })
                    val analyticsVm: AnalyticsViewModel = viewModel(factory = vmf { AnalyticsViewModel(analyticsRepo) })
                    val coachVm: CoachViewModel = viewModel(factory = vmf { CoachViewModel(db, analyticsRepo) })
                    val settingsVm: SettingsViewModel = viewModel(factory = vmf { SettingsViewModel(applicationContext, db) })

                    Column(modifier = Modifier.fillMaxSize()) {
                        if (!notifPermitted) {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Notifications are disabled. Reminders will not appear.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer)
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            if (Build.VERSION.SDK_INT >= 33) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            else startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
                                        }) { Text("Enable") }
                                        OutlinedButton(onClick = {
                                            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
                                        }) { Text("Settings") }
                                    }
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppNav(vm, db, alarmsVm, calendarVm, diaryVm, taskVm, habitVm, goalVm, projectVm, progressVm, analyticsVm, coachVm, settingsVm)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-check for past-day pending activities
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try { repo.autoMissPastPending() } catch (e: Exception) { }
        }
    }

    private fun hasNotifPermission(): Boolean {
        if (Build.VERSION.SDK_INT < 33) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
            return nm.areNotificationsEnabled()
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }
}

private fun <T : ViewModel> vmf(factory: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <V : ViewModel> create(modelClass: Class<V>): V = factory() as V
    }