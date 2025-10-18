package com.example.health.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.health.MainActivity
import com.example.health.R
import com.example.health.receiver.HydrationReminderReceiver
import com.example.health.data.repository.HealthRepository
import com.example.health.data.preferences.PreferencesDataSource
import java.util.*

class HydrationNotificationManager(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID = "hydration_reminders"
        private const val CHANNEL_NAME = "Hydration Reminders"
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_CODE = 2001
    }
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val repository = HealthRepository(PreferencesDataSource(context))
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to drink water throughout the day"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun enableReminders() {
        //  notify if goal not met
        if (shouldShowNotification()) {
            showNotification()
        }
        
        // Schedule recurring reminders
        scheduleNextReminder()
    }
    
    fun disableReminders() {
        cancelAllReminders()
    }
    
    fun updateInterval(hours: Int) {
        // Cancel existing and reschedule with new interval
        if (isReminderEnabled()) {
            cancelAllReminders()
            scheduleNextReminder()
        }
    }
    
    fun shouldShowNotification(): Boolean {
        val hydrationHabit = getHydrationHabit() ?: return false
        val todayTotal = getTodayTotal()
        return todayTotal < hydrationHabit.dailyGoal
    }
    
    private fun getHydrationHabit() = repository.getHabits().find { it.id == "hydration" }
    
    private fun getTodayTotal(): Double {
        val hydrationHabit = getHydrationHabit() ?: return 0.0
        val today = getTodayDateString()
        return repository.getHabitEntries()
            .filter { it.habitId == hydrationHabit.id && getDateString(it.date) == today }
            .sumOf { it.value }
    }
    
    private fun getTodayDateString(): String {
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(Date())
    }
    
    private fun getDateString(date: Date): String {
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(date)
    }
    
    private fun isReminderEnabled(): Boolean {
        return repository.isHydrationReminderEnabled()
    }
    
    private fun getReminderInterval(): Int {
        return repository.getHydrationIntervalHours()
    }
    
    fun showNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_reminder)
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("Don't forget to drink water! Stay hydrated and healthy.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        
        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }
    
    fun scheduleNextReminder() {
        if (!isReminderEnabled()) return
        
        cancelAllReminders()
        
        val intervalHours = getReminderInterval()
        val nextTriggerTime = System.currentTimeMillis() + (intervalHours * 60 * 60 * 1000L)
        
        val intent = Intent(context, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                nextTriggerTime,
                pendingIntent
            )
        }
    }
    
    private fun cancelAllReminders() {
        val intent = Intent(context, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
