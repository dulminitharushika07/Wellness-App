package com.example.wellnessapp.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.wellnessapp.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val WATER_REMINDER_CHANNEL_ID = "water_reminder_channel"
        const val WATER_REMINDER_NOTIFICATION_ID = 1
        const val HABIT_REMINDER_CHANNEL_ID = "habit_reminder_channel"
        const val HABIT_REMINDER_NOTIFICATION_ID = 2
        const val MOOD_REMINDER_CHANNEL_ID = "mood_reminder_channel"
        const val MOOD_REMINDER_NOTIFICATION_ID = 3
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Water Reminder Channel - IMPORTANT for showing notifications
            val waterChannel = NotificationChannel(
                WATER_REMINDER_CHANNEL_ID,
                "Water Reminders",
                NotificationManager.IMPORTANCE_HIGH  // Changed to HIGH
            ).apply {
                description = "Reminders to drink water regularly"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                setSound(null, null)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }

            // Habit Reminder Channel
            val habitChannel = NotificationChannel(
                HABIT_REMINDER_CHANNEL_ID,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for your daily habits"
                enableVibration(true)
            }

            // Mood Reminder Channel
            val moodChannel = NotificationChannel(
                MOOD_REMINDER_CHANNEL_ID,
                "Mood Check-ins",
                NotificationManager.IMPORTANCE_DEFAULT  // Changed from LOW
            ).apply {
                description = "Gentle reminders to log your mood"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300)
            }

            notificationManager.createNotificationChannels(
                listOf(waterChannel, habitChannel, moodChannel)
            )
        }
    }

    fun showWaterReminder() {
        val notification = NotificationCompat.Builder(context, WATER_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("Your body needs water. Drink a glass now!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Stay hydrated for better health. Drinking water helps with energy, focus, and overall wellness."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)  // Changed to HIGH
            .setAutoCancel(true)
            .setOngoing(false)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        notificationManager.notify(WATER_REMINDER_NOTIFICATION_ID, notification)
    }

    fun showHabitReminder(habitName: String, habitTime: String) {
        val notification = NotificationCompat.Builder(context, HABIT_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_habits) // Using your existing ic_habits.xml
            .setContentTitle("📝 Habit Reminder: $habitName")
            .setContentText("Scheduled for $habitTime - Time to complete your habit!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Don't forget to complete '$habitName' that you scheduled for $habitTime. Consistency is key to building good habits!"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        notificationManager.notify(HABIT_REMINDER_NOTIFICATION_ID, notification)
    }

    fun showMoodReminder() {
        val notification = NotificationCompat.Builder(context, MOOD_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_mood) // Using your existing ic_mood.xml
            .setContentTitle("😊 How are you feeling?")
            .setContentText("Take a moment to log your current mood")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Tracking your mood helps you understand patterns and improve your mental wellness."))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        notificationManager.notify(MOOD_REMINDER_NOTIFICATION_ID, notification)
    }

    fun showGoalAchievedNotification(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, WATER_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water) // Using ic_water for goal achievements
            .setContentTitle("🎉 $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Congratulations on achieving your goal! Your consistency is paying off."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    fun showCustomReminder(title: String, message: String, channelId: String = WATER_REMINDER_CHANNEL_ID) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Using launcher icon as fallback
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }

    fun cancelWaterReminders() {
        notificationManager.cancel(WATER_REMINDER_NOTIFICATION_ID)
    }

    fun cancelHabitReminders() {
        notificationManager.cancel(HABIT_REMINDER_NOTIFICATION_ID)
    }

    fun cancelMoodReminders() {
        notificationManager.cancel(MOOD_REMINDER_NOTIFICATION_ID)
    }
}