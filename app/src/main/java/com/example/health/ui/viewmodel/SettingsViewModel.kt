package com.example.health.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.health.data.preferences.PreferencesDataSource
import com.example.health.data.repository.HealthRepository
import com.example.health.utils.HydrationNotificationManager

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = HealthRepository(PreferencesDataSource(application))
    
    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName
    
    private val _hydrationReminderEnabled = MutableLiveData<Boolean>()
    val hydrationReminderEnabled: LiveData<Boolean> = _hydrationReminderEnabled
    
    private val _hydrationIntervalHours = MutableLiveData<Int>()
    val hydrationIntervalHours: LiveData<Int> = _hydrationIntervalHours
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        _userName.value = repository.getUserName()
        _hydrationReminderEnabled.value = repository.isHydrationReminderEnabled()
        _hydrationIntervalHours.value = repository.getHydrationIntervalHours()
    }
    
    fun updateUserName(newName: String) {
        if (newName.isNotBlank()) {
            _userName.value = newName
            repository.setUserName(newName)
        }
    }
    
    fun setHydrationReminder(enabled: Boolean) {
        _hydrationReminderEnabled.value = enabled
        repository.setHydrationReminderEnabled(enabled)
        
        val notificationManager = HydrationNotificationManager(getApplication())
        if (enabled) {
            notificationManager.enableReminders()
        } else {
            notificationManager.disableReminders()
        }
    }
    
    fun updateHydrationIntervalHours(hours: Int) {
        val clamped = hours.coerceIn(1, 12)
        _hydrationIntervalHours.value = clamped
        repository.setHydrationIntervalHours(clamped)
        
        // Apply immediately if reminders are enabled
        if (_hydrationReminderEnabled.value == true) {
            val notificationManager = HydrationNotificationManager(getApplication())
            notificationManager.updateInterval(clamped)
        }
    }
    
    fun getAppVersion(): String {
        return try {
            val packageInfo = getApplication<Application>().packageManager
                .getPackageInfo(getApplication<Application>().packageName, 0)
            "Version ${packageInfo.versionName}"
        } catch (e: Exception) {
            "Version 1.0.0"
        }
    }
}
