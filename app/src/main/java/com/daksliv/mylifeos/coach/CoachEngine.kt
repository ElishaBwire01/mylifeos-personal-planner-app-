package com.daksliv.mylifeos.coach

import com.daksliv.mylifeos.ui.analytics.DailySnapshot

object CoachEngine {

    fun generate(
        today: DailySnapshot,
        last7: List<DailySnapshot>,
        tasksOpen: Int,
        tasksTotal: Int,
        habitsActive: Int,
        goalsIdleCount: Int,
        projectsStalledCount: Int,
        repeatedPostponements: Int
    ): List<CoachMessage> {
        val out = mutableListOf<CoachMessage>()

        // 1. No plan yet
        if (today.activitiesPlanned == 0) {
            out += CoachMessage(
                type = CoachType.SUGGESTION,
                title = "No plan for today",
                body = "Open My Day and load your programme, or add one activity to start.",
                evidence = "0 activities planned today",
                priority = 8
            )
        }

        // 2. Overloaded day
        if (today.activitiesPlanned > 10) {
            out += CoachMessage(
                type = CoachType.WARNING,
                title = "Schedule is very full",
                body = "You have more activities than usual. Consider moving one optional task to tomorrow.",
                evidence = "${today.activitiesPlanned} activities planned today",
                priority = 7
            )
        }

        // 3. Strong day
        if (today.activitiesPlanned >= 3 && today.completionRate >= 0.8f) {
            out += CoachMessage(
                type = CoachType.ENCOURAGEMENT,
                title = "Strong progress today",
                body = "You completed most of what you planned. Keep the momentum.",
                evidence = "${today.activitiesCompleted} of ${today.activitiesPlanned} completed (${(today.completionRate * 100).toInt()}%)",
                priority = 6
            )
        }

        // 4. Missed yesterday
        if (last7.size >= 2) {
            val yesterday = last7[last7.size - 2]
            if (yesterday.activitiesPlanned >= 2 && yesterday.completionRate < 0.5f) {
                out += CoachMessage(
                    type = CoachType.ENCOURAGEMENT,
                    title = "Yesterday did not go as planned",
                    body = "That is okay. Choose one important activity today and start there.",
                    evidence = "Yesterday: ${yesterday.activitiesCompleted} of ${yesterday.activitiesPlanned} completed",
                    priority = 5
                )
            }
        }

        // 5. Habit drift
        if (habitsActive > 0) {
            val weekHabitTotal = last7.sumOf { it.habitsDone }
            val expected = habitsActive * 7
            val consistency = if (expected == 0) 1f else weekHabitTotal.toFloat() / expected
            if (consistency < 0.3f) {
                out += CoachMessage(
                    type = CoachType.SUGGESTION,
                    title = "Habits have slipped",
                    body = "Pick one habit to restart today. Consistency builds from a single repeat.",
                    evidence = "${weekHabitTotal} completions out of ${expected} expected this week",
                    priority = 6
                )
            } else if (consistency >= 0.7f) {
                out += CoachMessage(
                    type = CoachType.ENCOURAGEMENT,
                    title = "Habits are consistent",
                    body = "You have kept your habits mostly on track this week.",
                    evidence = "${weekHabitTotal} of ${expected} habit completions this week",
                    priority = 4
                )
            }
        }

        // 6. Task backlog
        if (tasksOpen > 15) {
            out += CoachMessage(
                type = CoachType.WARNING,
                title = "Task list is large",
                body = "Archive or delete stale tasks to keep focus. Not every task needs to survive.",
                evidence = "${tasksOpen} open tasks",
                priority = 5
            )
        }

        // 7. Repeated postponement
        if (repeatedPostponements > 0) {
            out += CoachMessage(
                type = CoachType.SUGGESTION,
                title = "Some activities keep slipping",
                body = "Would a shorter, more realistic session help you restart?",
                evidence = "${repeatedPostponements} activity title(s) postponed 3+ times this week",
                priority = 5
            )
        }

        // 8. Idle goals
        if (goalsIdleCount > 0) {
            out += CoachMessage(
                type = CoachType.REFLECTION,
                title = "Goal(s) not started",
                body = "Review idle goals. Either break them into a first step, or archive them.",
                evidence = "${goalsIdleCount} goal(s) at 0% progress",
                priority = 3
            )
        }

        // 9. Stalled projects
        if (projectsStalledCount > 0) {
            out += CoachMessage(
                type = CoachType.REFLECTION,
                title = "Project(s) not moving",
                body = "Some projects have not progressed recently. Revisit or pause them.",
                evidence = "${projectsStalledCount} project(s) stalled",
                priority = 3
            )
        }

        // 10. No data at all
        if (tasksTotal == 0 && habitsActive == 0 && today.activitiesPlanned == 0) {
            out += CoachMessage(
                type = CoachType.SUGGESTION,
                title = "Start small",
                body = "Add one task, one habit, or one activity for today. Everything else grows from there.",
                evidence = "No tasks, habits or activities recorded yet",
                priority = 9
            )
        }

        return out.sortedByDescending { it.priority }
    }
}