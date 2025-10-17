package com.example.wellnessapp.receivers

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.wellnessapp.fragments.WaterTrackerFragment
import com.example.wellnessapp.utils.NotificationHelper

class WaterReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "WaterReminderReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Water reminder received at ${System.currentTimeMillis()}")

        // Check if water reminders are still enabled
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)

        val remindersEnabled = sharedPreferences.getBoolean("water_reminders_enabled", false)
        val reminderInterval = sharedPreferences.getInt("water_reminder_interval", 2)

        Log.d(TAG, "Reminders enabled: $remindersEnabled, Interval: $reminderInterval")

        if (remindersEnabled) {
            // Show water reminder notification
            showWaterReminderNotification(context)

            // Schedule the next reminder
            scheduleNextReminder(context, reminderInterval)

            // Log the reminder time for tracking
            logReminderTime(context)
        } else {
            // Reminders were disabled, cancel any pending reminders
            Log.d(TAG, "Reminders disabled, cancelling future reminders")
            cancelReminder(context)
        }
    }

    private fun showWaterReminderNotification(context: Context) {
        try {
            val notificationHelper = NotificationHelper(context)
            notificationHelper.showWaterReminder()
            Log.d(TAG, "Water reminder notification shown successfully")

            // Verify notification was actually posted
            val notificationManager = NotificationManagerCompat.from(context)
            if (notificationManager.areNotificationsEnabled()) {
                Log.d(TAG, "Notifications are enabled for the app")
            } else {
                Log.w(TAG, "Notifications are disabled for the app")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error showing water reminder notification", e)
        }
    }

    private fun scheduleNextReminder(context: Context, reminderInterval: Int) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val nextIntent = Intent(context, WaterReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                WaterTrackerFragment.REMINDER_REQUEST_CODE,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Convert interval to milliseconds
            val intervalMillis = getIntervalMillis(reminderInterval)
            val nextTriggerTime = System.currentTimeMillis() + intervalMillis

            Log.d(TAG, "Scheduling next reminder in ${intervalMillis / (60 * 1000)} minutes")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextTriggerTime,
                        pendingIntent
                    )
                    Log.d(TAG, "Exact alarm scheduled successfully")
                } else {
                    // Fallback to inexact repeating
                    alarmManager.setInexactRepeating(
                        AlarmManager.RTC_WAKEUP,
                        System.currentTimeMillis() + intervalMillis,
                        intervalMillis,
                        pendingIntent
                    )
                    Log.d(TAG, "Inexact repeating alarm scheduled (no exact alarm permission)")
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerTime,
                    pendingIntent
                )
                Log.d(TAG, "Exact alarm scheduled (Android M+)")
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerTime,
                    pendingIntent
                )
                Log.d(TAG, "Exact alarm scheduled (pre-Android M)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling next reminder", e)
        }
    }

    private fun getIntervalMillis(interval: Int): Long {
        return when (interval) {
            0 -> 1 * 60 * 1000L      // 1 minute (for testing)
            1 -> 30 * 60 * 1000L     // 30 minutes
            2 -> 60 * 60 * 1000L     // 1 hour
            3 -> 2 * 60 * 60 * 1000L // 2 hours
            4 -> 3 * 60 * 60 * 1000L // 3 hours
            else -> 60 * 60 * 1000L  // default to 1 hour
        }
    }

    private fun logReminderTime(context: Context) {
        try {
            val sharedPreferences = context.getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
            val reminderCount = sharedPreferences.getInt("water_reminder_count", 0) + 1
            val lastReminderTime = System.currentTimeMillis()

            sharedPreferences.edit()
                .putInt("water_reminder_count", reminderCount)
                .putLong("last_water_reminder_time", lastReminderTime)
                .apply()

            Log.d(TAG, "Reminder logged. Total reminders: $reminderCount")
        } catch (e: Exception) {
            Log.e(TAG, "Error logging reminder time", e)
        }
    }

    private fun cancelReminder(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WaterReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                WaterTrackerFragment.REMINDER_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Water reminders cancelled successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling water reminders", e)
        }
    }
}