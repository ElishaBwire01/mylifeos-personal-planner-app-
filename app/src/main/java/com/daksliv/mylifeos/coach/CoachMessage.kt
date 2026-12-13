package com.daksliv.mylifeos.coach

enum class CoachType { ENCOURAGEMENT, SUGGESTION, WARNING, REFLECTION }

data class CoachMessage(
    val type: CoachType,
    val title: String,
    val body: String,
    val evidence: String,
    val priority: Int = 0
)