package com.example.health.model

import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

data class HabitEntry(
    val id: String = UUID.randomUUID().toString(),
    val habitId: String = "",
    val value: Double = 0.0,
    val note: String = "",
    val date: Date = Date()
) : Serializable {
    fun getFormattedDate(): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return dateFormat.format(date)
    }
    
    fun getFormattedTime(): String {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return timeFormat.format(date)
    }


}
