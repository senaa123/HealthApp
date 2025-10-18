package com.example.health.data.repository

import com.example.health.data.preferences.PreferencesDataSource
import com.example.health.model.Habit
import com.example.health.model.HabitEntry
import com.google.gson.reflect.TypeToken

class HealthRepository(private val prefs: PreferencesDataSource) {

    // Settings
    fun getUserName(): String = prefs.getUserName()
    fun setUserName(name: String) = prefs.setUserName(name)
    fun isHydrationReminderEnabled(): Boolean = prefs.isHydrationReminderEnabled()
    fun setHydrationReminderEnabled(enabled: Boolean) = prefs.setHydrationReminderEnabled(enabled)
    fun getHydrationIntervalHours(): Int = prefs.getHydrationIntervalHours()
    fun setHydrationIntervalHours(hours: Int) = prefs.setHydrationIntervalHours(hours)

    // Habits
    fun getHabits(): List<Habit> {
        val type = object : TypeToken<List<Habit>>() {}
        return prefs.readHabitsList("habits", type)
    }

    fun saveHabits(list: List<Habit>) = prefs.writeHabitsList("habits", list)

    fun getHabitEntries(): List<HabitEntry> {
        val type = object : TypeToken<List<HabitEntry>>() {}
        return prefs.readHabitsList("habit_entries", type)
    }

    fun saveHabitEntries(list: List<HabitEntry>) = prefs.writeHabitsList("habit_entries", list)

    // Mood
    fun <T> getMoodEntries(): List<T> {
        val type = object : TypeToken<List<T>>() {}
        return prefs.readMoodList("mood_entries", type)
    }

    fun saveMoodEntries(list: Any) = prefs.writeMoodList("mood_entries", list)
}


