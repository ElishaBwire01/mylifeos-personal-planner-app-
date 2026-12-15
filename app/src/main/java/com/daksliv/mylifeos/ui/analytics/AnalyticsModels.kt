package com.daksliv.mylifeos.ui.analytics

data class DailySnapshot(
    val date: String = "",
    val activitiesPlanned: Int = 0,
    val activitiesCompleted: Int = 0,
    val activitiesPartial: Int = 0,
    val activitiesSkipped: Int = 0,
    val completionRate: Float = 0f,
    val habitsDone: Int = 0,
    val tasksCompleted: Int = 0
)

data class WeeklySnapshot(
    val weekLabel: String = "",
    val days: List<DailySnapshot> = emptyList(),
    val totalActivities: Int = 0,
    val totalCompleted: Int = 0,
    val completionRate: Float = 0f,
    val habitConsistency: Float = 0f
)

data class MonthlySnapshot(
    val monthLabel: String = "",
    val weeks: List<WeeklySnapshot> = emptyList(),
    val totalActivities: Int = 0,
    val totalCompleted: Int = 0,
    val completionRate: Float = 0f,
    val topCategories: List<CategoryStat> = emptyList()
)

data class CategoryStat(
    val categoryId: Long = 0,
    val categoryName: String = "",
    val count: Int = 0
)
data class DisciplineStats(
    val averageDelayMinutes: Int = 0,
    val onTimePercent: Int = 0,
    val missedToday: Int = 0,
    val skippedThisWeek: Int = 0,
    val totalTracked: Int = 0
)
data class WeeklyDelay(
    val weekLabel: String = "",
    val avgDelayMinutes: Int = 0,
    val count: Int = 0
)
data class CategoryProblem(
    val categoryId: Long = 0,
    val categoryName: String = "",
    val skippedCount: Int = 0,
    val totalCount: Int = 0,
    val skipRate: Float = 0f
)