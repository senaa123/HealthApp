package com.example.health.model

import java.io.Serializable

data class Habit(
    val id: String = "",
    val name: String = "",
    val icon: String = "",
    val unit: String = "",
    val dailyGoal: Double = 0.0,
    val type: HabitType = HabitType.HYDRATION
) : Serializable

enum class HabitType : Serializable {
    HYDRATION,
    STEPS,
    EXERCISE,
    SLEEP,
    CUSTOM
}
