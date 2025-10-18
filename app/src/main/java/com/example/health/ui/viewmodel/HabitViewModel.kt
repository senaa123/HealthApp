package com.example.health.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.health.data.preferences.PreferencesDataSource
import com.example.health.data.repository.HealthRepository
import com.example.health.model.Habit
import com.example.health.model.HabitEntry
import com.example.health.model.HabitProgress
import com.example.health.model.HabitType
import java.text.SimpleDateFormat
import java.util.*

class HabitViewModel : ViewModel() {
    
    private lateinit var repository: HealthRepository
    
    private val _habits = MutableLiveData<List<Habit>>()
    val habits: LiveData<List<Habit>> = _habits
    
    private val _habitEntries = MutableLiveData<List<HabitEntry>>()
    val habitEntries: LiveData<List<HabitEntry>> = _habitEntries
    
    private val _selectedHabit = MutableLiveData<Habit?>()
    val selectedHabit: LiveData<Habit?> = _selectedHabit
    
    fun initialize(context: Context) {
        repository = HealthRepository(PreferencesDataSource(context))
        loadHabits()
        loadHabitEntries()
        ensureHabitIds()
    }
    
    private fun loadHabits() {
        val habitsList = repository.getHabits()
        if (habitsList.isEmpty()) {
            // Create default habits
            createDefaultHabits()
        } else {
            _habits.value = habitsList
        }
    }
    
    private fun createDefaultHabits() {
        val defaultHabits = listOf(
            Habit(
                id = "hydration",
                name = "Hydration",
                icon = "💧",
                unit = "glasses",
                dailyGoal = 8.0,
                type = HabitType.HYDRATION
            ),
            Habit(
                id = "steps",
                name = "Steps",
                icon = "🚶",
                unit = "steps",
                dailyGoal = 10000.0,
                type = HabitType.STEPS
            ),
            Habit(
                id = "exercise",
                name = "Exercise",
                icon = "🏋️",
                unit = "minutes",
                dailyGoal = 30.0,
                type = HabitType.EXERCISE
            ),
            Habit(
                id = "sleep",
                name = "Sleep",
                icon = "😴",
                unit = "hours",
                dailyGoal = 8.0,
                type = HabitType.SLEEP
            )
        )
        _habits.value = defaultHabits
        saveHabits()
    }
    
    private fun saveHabits() {
        repository.saveHabits(_habits.value ?: emptyList())
    }

    private fun ensureHabitIds() {
        val current = _habits.value?.toMutableList() ?: return
        var changed = false
        for (i in current.indices) {
            if (current[i].id.isBlank()) {
                current[i] = current[i].copy(id = java.util.UUID.randomUUID().toString())
                changed = true
            }
        }
        if (changed) {
            _habits.value = current
            saveHabits()
        }
    }
    
    fun addHabit(habit: Habit) {
        val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
        val habitToAdd = if (habit.id.isBlank()) habit.copy(id = java.util.UUID.randomUUID().toString()) else habit
        currentHabits.add(habitToAdd)
        _habits.value = currentHabits
        saveHabits()
    }
    
    fun updateHabit(habit: Habit) {
        val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
        val index = currentHabits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            currentHabits[index] = habit
            _habits.value = currentHabits
            saveHabits()
        }
    }
    
    fun deleteHabit(habitId: String) {
        val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
        currentHabits.removeAll { it.id == habitId }
        _habits.value = currentHabits
        saveHabits()
        
        // Also delete associated entries
        val currentEntries = _habitEntries.value?.toMutableList() ?: mutableListOf()
        currentEntries.removeAll { it.habitId == habitId }
        _habitEntries.value = currentEntries
        saveHabitEntries()
    }
    
    fun getHabitById(id: String): Habit? {
        return _habits.value?.find { it.id == id }
    }
    
    private fun loadHabitEntries() {
        val entriesList = repository.getHabitEntries()
        _habitEntries.value = entriesList
    }
    
    private fun saveHabitEntries() {
        repository.saveHabitEntries(_habitEntries.value ?: emptyList())
    }
    
    fun selectHabit(habit: Habit) {
        _selectedHabit.value = habit
    }
    
    fun getHabitProgress(habitId: String): HabitProgress? {
        val habit = getHabitById(habitId) ?: return null
        val today = getTodayDateString()
        val todayEntries = _habitEntries.value?.filter { 
            it.habitId == habitId && getDateString(it.date) == today 
        } ?: emptyList()
        
        val todayTotal = todayEntries.sumOf { it.value }
        val goalProgress = if (habit.dailyGoal > 0) (todayTotal / habit.dailyGoal) * 100 else 0.0
        val isGoalAchieved = todayTotal >= habit.dailyGoal
        
        return HabitProgress(
            habitId = habitId,
            todayTotal = todayTotal,
            goalProgress = goalProgress,
            isGoalAchieved = isGoalAchieved
        )
    }
    
    fun getTodayEntries(habitId: String): List<HabitEntry> {
        val today = getTodayDateString()
        return _habitEntries.value?.filter { 
            it.habitId == habitId && getDateString(it.date) == today 
        } ?: emptyList()
    }
    
    fun addEntry(entry: HabitEntry) {
        val currentEntries = _habitEntries.value?.toMutableList() ?: mutableListOf()
        currentEntries.add(entry)
        _habitEntries.value = currentEntries
        saveHabitEntries()
    }
    
    fun updateEntry(entry: HabitEntry) {
        val currentEntries = _habitEntries.value?.toMutableList() ?: mutableListOf()
        val index = currentEntries.indexOfFirst { it.id == entry.id }
        if (index != -1) {
            currentEntries[index] = entry
            _habitEntries.value = currentEntries
            saveHabitEntries()
        }
    }
    
    fun deleteEntry(entryId: String) {
        val currentEntries = _habitEntries.value?.toMutableList() ?: mutableListOf()
        currentEntries.removeAll { it.id == entryId }
        _habitEntries.value = currentEntries
        saveHabitEntries()
    }
    
    private fun getTodayDateString(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }
    
    private fun getDateString(date: Date): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(date)
    }
    
    fun get30DayProgress(habitId: String): List<Float> {
        val habit = getHabitById(habitId) ?: return emptyList()
        val progressData = mutableListOf<Float>()
        
        // Get last 30 days
        val calendar = Calendar.getInstance()
        for (i in 29 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateString = getDateString(calendar.time)
            
            // Get entries for this date
            val dayEntries = _habitEntries.value?.filter { 
                it.habitId == habitId && getDateString(it.date) == dateString 
            } ?: emptyList()
            
            val dayTotal = dayEntries.sumOf { it.value }
            val progressPercent = if (habit.dailyGoal > 0) (dayTotal / habit.dailyGoal) * 100 else 0f
            progressData.add(progressPercent.toFloat())
        }
        
        return progressData
    }
}
