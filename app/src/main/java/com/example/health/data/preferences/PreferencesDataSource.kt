package com.example.health.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferencesDataSource(context: Context) {

    private val settingsPrefs: SharedPreferences =
        context.getSharedPreferences("settings_preferences", Context.MODE_PRIVATE)
    private val habitsPrefs: SharedPreferences =
        context.getSharedPreferences("habits_prefs", Context.MODE_PRIVATE)
    private val moodPrefs: SharedPreferences =
        context.getSharedPreferences("mood_preferences", Context.MODE_PRIVATE)

    private val gson = Gson()

    // Generic helpers
    private fun <T> readList(prefs: SharedPreferences, key: String, typeToken: TypeToken<List<T>>): List<T> {
        val json = prefs.getString(key, null) ?: return emptyList()
        return try {
            gson.fromJson(json, typeToken.type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeList(prefs: SharedPreferences, key: String, list: Any) {
        prefs.edit().putString(key, gson.toJson(list)).apply()
    }

    // Settings
    fun getUserName(default: String = "Health Tracker!"): String =
        settingsPrefs.getString("user_name", default) ?: default

    fun setUserName(name: String) {
        settingsPrefs.edit().putString("user_name", name).apply()
    }

    fun isHydrationReminderEnabled(): Boolean =
        settingsPrefs.getBoolean("hydration_reminder", false)

    fun setHydrationReminderEnabled(enabled: Boolean) {
        settingsPrefs.edit().putBoolean("hydration_reminder", enabled).apply()
    }

    fun getHydrationIntervalHours(default: Int = 2): Int =
        settingsPrefs.getInt("hydration_interval_hours", default)

    fun setHydrationIntervalHours(hours: Int) {
        settingsPrefs.edit().putInt("hydration_interval_hours", hours).apply()
    }

    // Habits
    fun <T> readHabitsList(key: String, typeToken: TypeToken<List<T>>): List<T> =
        readList(habitsPrefs, key, typeToken)

    fun writeHabitsList(key: String, list: Any) =
        writeList(habitsPrefs, key, list)

    // Mood
    fun <T> readMoodList(key: String, typeToken: TypeToken<List<T>>): List<T> =
        readList(moodPrefs, key, typeToken)

    fun writeMoodList(key: String, list: Any) =
        writeList(moodPrefs, key, list)
}


