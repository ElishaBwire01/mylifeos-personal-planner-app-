package com.daksliv.mylifeos.util

data class Countdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val overdue: Boolean
) {
    fun formatted(secondsThresholdMillis: Long = 3600000L): String {
        val totalSeconds = days * 86400L + hours * 3600L + minutes * 60L + seconds
        val showSeconds = totalSeconds * 1000L <= secondsThresholdMillis
        return if (overdue) {
            val parts = mutableListOf<String>()
            if (days > 0) parts.add(days.toString() + "d")
            if (hours > 0 && days == 0L) parts.add(hours.toString() + "h")
            if (minutes > 0 && days == 0L && hours == 0L) parts.add(minutes.toString() + "m")
            if (showSeconds || parts.isEmpty()) parts.add(seconds.toString() + "s")
            "Overdue " + parts.joinToString(" ")
        } else {
            val parts = mutableListOf<String>()
            if (days > 0) parts.add(days.toString() + "d")
            if (hours > 0 && days < 30) parts.add(hours.toString() + "h")
            if (minutes > 0 && days == 0L) parts.add(minutes.toString() + "m")
            if (showSeconds || parts.isEmpty()) parts.add(seconds.toString() + "s")
            if (parts.isEmpty()) "Due now" else parts.joinToString(" ")
        }
    }

    fun pastDayLabel(daysAgo: Long): String {
        return when {
            daysAgo <= 0L -> "Today"
            daysAgo == 1L -> "Past - yesterday"
            daysAgo < 30L -> "Past - " + daysAgo + "d ago"
            daysAgo < 365L -> "Past - " + (daysAgo / 30L) + "mo ago"
            else -> "Past - " + (daysAgo / 365L) + "y ago"
        }
    }
}

object CountdownEngine {

    fun until(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): Countdown {
        val diff = targetMillis - nowMillis
        val overdue = diff < 0
        val abs = if (overdue) -diff else diff
        val totalSeconds = abs / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return Countdown(days, hours, minutes, seconds, overdue)
    }
}