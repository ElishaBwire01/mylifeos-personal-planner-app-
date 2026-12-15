package com.daksliv.mylifeos.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.daksliv.mylifeos.data.entities.ScheduledActivity

@Dao
interface AnalyticsDao {

    // ----- Scheduled activity analytics -----

    @Query("SELECT * FROM scheduled_activity WHERE date BETWEEN :from AND :to ORDER BY date, startMinutes")
    suspend fun activitiesInRange(from: String, to: String): List<ScheduledActivity>

    @Query("SELECT COUNT(*) FROM scheduled_activity WHERE date BETWEEN :from AND :to")
    suspend fun countActivitiesInRange(from: String, to: String): Int

    @Query("SELECT COUNT(*) FROM scheduled_activity WHERE date BETWEEN :from AND :to AND status = :status")
    suspend fun countActivitiesByStatus(from: String, to: String, status: String): Int

    @Query("SELECT COALESCE(SUM(endMinutes - startMinutes), 0) FROM scheduled_activity WHERE date BETWEEN :from AND :to AND status = 'COMPLETED'")
    suspend fun completedMinutesInRange(from: String, to: String): Int

    @Query("SELECT categoryId, COUNT(*) as cnt FROM scheduled_activity WHERE date BETWEEN :from AND :to GROUP BY categoryId")
    suspend fun countByCategory(from: String, to: String): List<CategoryCount>

    // ----- Task analytics -----

    @Query("SELECT COUNT(*) FROM task")
    suspend fun countTasksTotal(): Int

    @Query("SELECT COUNT(*) FROM task WHERE status = :status")
    suspend fun countTasksByStatus(status: String): Int

    @Query("SELECT COUNT(*) FROM task WHERE status = 'DONE' AND completedAtMillis BETWEEN :fromMillis AND :toMillis")
    suspend fun countTasksCompletedBetween(fromMillis: Long, toMillis: Long): Int

    // ----- Habit analytics -----

    @Query("SELECT COUNT(*) FROM habit WHERE active = 1")
    suspend fun countActiveHabits(): Int

    @Query("SELECT COUNT(*) FROM habit_completion WHERE date BETWEEN :from AND :to AND done = 1")
    suspend fun countHabitCompletionsInRange(from: String, to: String): Int

    // ----- Diary analytics -----

    @Query("SELECT COUNT(*) FROM diary_entry WHERE date BETWEEN :from AND :to")
    suspend fun countDiaryEntriesInRange(from: String, to: String): Int

    // ----- Goals / Projects snapshot -----

    @Query("SELECT COUNT(*) FROM goal")
    suspend fun countGoalsTotal(): Int

    @Query("SELECT COUNT(*) FROM project")
    suspend fun countProjectsTotal(): Int
    @Query("SELECT * FROM scheduled_activity WHERE date >= :fromDate AND startedAtMillis > 0 ORDER BY startedAtMillis DESC")
    suspend fun getRecentActivities(fromDate: String): List<com.daksliv.mylifeos.data.entities.ScheduledActivity>
    @Query("SELECT COUNT(*) FROM scheduled_activity WHERE date BETWEEN :from AND :to AND status = :status")
    suspend fun countActivitiesByStatusInRange(from: String, to: String, status: String): Int
    @Query("SELECT COUNT(DISTINCT date) FROM scheduled_activity WHERE date BETWEEN :from AND :to AND status = 'COMPLETED'")
    suspend fun countActiveDaysInRange(from: String, to: String): Int
}

data class CategoryCount(val categoryId: Long, val cnt: Int)