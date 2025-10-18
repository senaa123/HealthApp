package com.example.health.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.health.data.preferences.PreferencesDataSource
import com.example.health.data.repository.HealthRepository
import com.example.health.model.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date
import java.util.UUID

class MoodViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = HealthRepository(PreferencesDataSource(application))
    private val gson = Gson()
    private val moodListKey = "mood_entries"
    
    private val _moodEntries = MutableLiveData<List<MoodEntry>>()
    val moodEntries: LiveData<List<MoodEntry>> = _moodEntries
    
    private val _latestMood = MutableLiveData<MoodEntry?>()
    val latestMood: LiveData<MoodEntry?> = _latestMood
    
    init {
        loadMoodEntries()
    }
    
    fun addMoodEntry(emoji: String, note: String = "") {
        val newEntry = MoodEntry(
            id = UUID.randomUUID().toString(),
            emoji = emoji,
            date = Date(),
            note = note
        )
        
        val currentList = _moodEntries.value?.toMutableList() ?: mutableListOf()
        currentList.add(0, newEntry) // Add to beginning for newest first
        
        saveMoodEntries(currentList)
        _moodEntries.value = currentList
        _latestMood.value = newEntry
    }
    
    fun updateMoodEntry(entry: MoodEntry) {
        val currentList = _moodEntries.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.id == entry.id }
        
        if (index != -1) {
            currentList[index] = entry
            saveMoodEntries(currentList)
            _moodEntries.value = currentList
            
            // Update latest mood if this was the most recent entry
            if (index == 0) {
                _latestMood.value = entry
            }
        }
    }
    
    fun deleteMoodEntry(entryId: String) {
        val currentList = _moodEntries.value?.toMutableList() ?: mutableListOf()
        val entryToDelete = currentList.find { it.id == entryId }
        
        if (entryToDelete != null) {
            currentList.remove(entryToDelete)
            saveMoodEntries(currentList)
            _moodEntries.value = currentList
            
            // Update latest mood if we deleted the most recent entry
            if (currentList.isNotEmpty()) {
                _latestMood.value = currentList[0]
            } else {
                _latestMood.value = null
            }
        }
    }
    
    fun getMoodEntryById(id: String): MoodEntry? {
        return _moodEntries.value?.find { it.id == id }
    }
    
    private fun loadMoodEntries() {
        val jsonString = run {
            val list: List<MoodEntry> = repository.getMoodEntries()
            if (list.isEmpty()) null else gson.toJson(list)
        }
        if (jsonString != null) {
            try {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val entries: List<MoodEntry> = gson.fromJson(jsonString, type)
                _moodEntries.value = entries
                
                // Set latest mood
                if (entries.isNotEmpty()) {
                    _latestMood.value = entries[0]
                }
            } catch (e: Exception) {
                _moodEntries.value = emptyList()
                _latestMood.value = null
            }
        } else {
            _moodEntries.value = emptyList()
            _latestMood.value = null
        }
    }
    
    private fun saveMoodEntries(entries: List<MoodEntry>) {
        repository.saveMoodEntries(entries)
    }
}

