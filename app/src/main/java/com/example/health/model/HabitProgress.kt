package com.example.health.model

import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

data class HabitProgress(
    val habitId: String = "",
    val date: Date = Date(),
    val todayTotal: Double = 0.0,
    val goalProgress: Double = 0.0,
    val isGoalAchieved: Boolean = false
) : Serializable {
    fun getFormattedDate(): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return dateFormat.format(date)
    }
}
