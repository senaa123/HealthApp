package com.example.health.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.health.utils.HydrationNotificationManager

class HydrationReminderReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = HydrationNotificationManager(context)
        
        // Show notification if goal not met
        if (notificationManager.shouldShowNotification()) {
            notificationManager.showNotification()
        }
        
        // Schedule next reminder
        notificationManager.scheduleNextReminder()
    }
}
