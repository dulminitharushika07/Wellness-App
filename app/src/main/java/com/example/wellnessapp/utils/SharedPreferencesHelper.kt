package com.example.wellnessapp.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesHelper(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "WellnessAppPrefs"

        // Keys for different data types
        private const val KEY_WATER_INTAKE = "water_intake"
        private const val KEY_WATER_REMINDERS_ENABLED = "water_reminders_enabled"
        private const val KEY_WATER_REMINDER_INTERVAL = "water_reminder_interval"
        private const val KEY_WATER_REMINDER_COUNT = "water_reminder_count"
        private const val KEY_LAST_WATER_REMINDER_TIME = "last_water_reminder_time"

        private const val KEY_HABITS_COUNT = "habits_count"
        private const val KEY_HABIT_NAME_PREFIX = "habit_name_"
        private const val KEY_HABIT_TIME_PREFIX = "habit_time_"
        private const val KEY_HABIT_COMPLETED_PREFIX = "habit_completed_"

        private const val KEY_MOOD_ENTRIES_COUNT = "mood_entries_count"
        private const val KEY_MOOD_PREFIX = "mood_"
        private const val KEY_TIMEOFDAY_PREFIX = "timeOfDay_"
        private const val KEY_DATE_PREFIX = "date_"
        private const val KEY_TIME_PREFIX = "time_"
        private const val KEY_TIMESTAMP_PREFIX = "timestamp_"
        private const val KEY_CURRENT_MOOD = "current_mood"

        private const val KEY_APP_FIRST_LAUNCH = "app_first_launch"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_DAILY_GOAL = "daily_goal"
    }

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Water Tracking Methods
    fun saveWaterIntake(intake: Float) {
        sharedPreferences.edit().putFloat(KEY_WATER_INTAKE, intake).apply()
    }

    fun getWaterIntake(): Float {
        return sharedPreferences.getFloat(KEY_WATER_INTAKE, 0f)
    }

    fun saveWaterReminderSettings(enabled: Boolean, interval: Int) {
        sharedPreferences.edit()
            .putBoolean(KEY_WATER_REMINDERS_ENABLED, enabled)
            .putInt(KEY_WATER_REMINDER_INTERVAL, interval)
            .apply()
    }

    fun getWaterReminderEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_WATER_REMINDERS_ENABLED, false)
    }

    fun getWaterReminderInterval(): Int {
        return sharedPreferences.getInt(KEY_WATER_REMINDER_INTERVAL, 2)
    }

    fun incrementWaterReminderCount() {
        val currentCount = sharedPreferences.getInt(KEY_WATER_REMINDER_COUNT, 0)
        sharedPreferences.edit().putInt(KEY_WATER_REMINDER_COUNT, currentCount + 1).apply()
    }

    fun getWaterReminderCount(): Int {
        return sharedPreferences.getInt(KEY_WATER_REMINDER_COUNT, 0)
    }

    // Habit Tracking Methods
    fun saveHabits(habits: List<Habit>) {
        val editor = sharedPreferences.edit()
        editor.putInt(KEY_HABITS_COUNT, habits.size)

        habits.forEachIndexed { index, habit ->
            editor.putString("$KEY_HABIT_NAME_PREFIX$index", habit.name)
            editor.putString("$KEY_HABIT_TIME_PREFIX$index", habit.time)
            editor.putBoolean("$KEY_HABIT_COMPLETED_PREFIX$index", habit.completed)
        }

        editor.apply()
    }

    fun getHabits(): List<Habit> {
        val habits = mutableListOf<Habit>()
        val habitsCount = sharedPreferences.getInt(KEY_HABITS_COUNT, 0)

        for (i in 0 until habitsCount) {
            val name = sharedPreferences.getString("$KEY_HABIT_NAME_PREFIX$i", "") ?: ""
            val time = sharedPreferences.getString("$KEY_HABIT_TIME_PREFIX$i", "") ?: ""
            val completed = sharedPreferences.getBoolean("$KEY_HABIT_COMPLETED_PREFIX$i", false)

            if (name.isNotEmpty()) {
                habits.add(Habit(name, time, completed))
            }
        }

        return habits
    }

    // Mood Tracking Methods
    fun saveMoodEntry(mood: String, timeOfDay: String, date: String, time: String, timestamp: Long) {
        val editor = sharedPreferences.edit()
        val entriesCount = sharedPreferences.getInt(KEY_MOOD_ENTRIES_COUNT, 0)

        editor.putString("$KEY_MOOD_PREFIX$entriesCount", mood)
        editor.putString("$KEY_TIMEOFDAY_PREFIX$entriesCount", timeOfDay)
        editor.putString("$KEY_DATE_PREFIX$entriesCount", date)
        editor.putString("$KEY_TIME_PREFIX$entriesCount", time)
        editor.putLong("$KEY_TIMESTAMP_PREFIX$entriesCount", timestamp)
        editor.putInt(KEY_MOOD_ENTRIES_COUNT, entriesCount + 1)
        editor.putString(KEY_CURRENT_MOOD, mood)

        editor.apply()
    }

    fun getMoodEntries(): List<MoodEntry> {
        val moodEntries = mutableListOf<MoodEntry>()
        val entriesCount = sharedPreferences.getInt(KEY_MOOD_ENTRIES_COUNT, 0)

        for (i in 0 until entriesCount) {
            val mood = sharedPreferences.getString("$KEY_MOOD_PREFIX$i", "") ?: ""
            val timeOfDay = sharedPreferences.getString("$KEY_TIMEOFDAY_PREFIX$i", "") ?: ""
            val date = sharedPreferences.getString("$KEY_DATE_PREFIX$i", "") ?: ""
            val time = sharedPreferences.getString("$KEY_TIME_PREFIX$i", "") ?: ""
            val timestamp = sharedPreferences.getLong("$KEY_TIMESTAMP_PREFIX$i", 0)

            if (mood.isNotEmpty()) {
                moodEntries.add(MoodEntry(mood, timeOfDay, date, time, timestamp))
            }
        }

        return moodEntries.sortedByDescending { it.timestamp }
    }

    fun getCurrentMood(): String {
        return sharedPreferences.getString(KEY_CURRENT_MOOD, "") ?: ""
    }

    // User Settings Methods
    fun saveUserName(name: String) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "User") ?: "User"
    }

    fun saveDailyGoal(goal: Int) {
        sharedPreferences.edit().putInt(KEY_DAILY_GOAL, goal).apply()
    }

    fun getDailyGoal(): Int {
        return sharedPreferences.getInt(KEY_DAILY_GOAL, 8) // Default to 8 glasses
    }

    fun isFirstLaunch(): Boolean {
        val firstLaunch = sharedPreferences.getBoolean(KEY_APP_FIRST_LAUNCH, true)
        if (firstLaunch) {
            sharedPreferences.edit().putBoolean(KEY_APP_FIRST_LAUNCH, false).apply()
        }
        return firstLaunch
    }

    // Clear Data Methods
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    fun clearWaterData() {
        sharedPreferences.edit()
            .remove(KEY_WATER_INTAKE)
            .remove(KEY_WATER_REMINDER_COUNT)
            .remove(KEY_LAST_WATER_REMINDER_TIME)
            .apply()
    }

    fun clearHabitsData() {
        val habitsCount = sharedPreferences.getInt(KEY_HABITS_COUNT, 0)
        val editor = sharedPreferences.edit()

        for (i in 0 until habitsCount) {
            editor.remove("$KEY_HABIT_NAME_PREFIX$i")
            editor.remove("$KEY_HABIT_TIME_PREFIX$i")
            editor.remove("$KEY_HABIT_COMPLETED_PREFIX$i")
        }

        editor.remove(KEY_HABITS_COUNT)
        editor.apply()
    }

    fun clearMoodData() {
        val entriesCount = sharedPreferences.getInt(KEY_MOOD_ENTRIES_COUNT, 0)
        val editor = sharedPreferences.edit()

        for (i in 0 until entriesCount) {
            editor.remove("$KEY_MOOD_PREFIX$i")
            editor.remove("$KEY_TIMEOFDAY_PREFIX$i")
            editor.remove("$KEY_DATE_PREFIX$i")
            editor.remove("$KEY_TIME_PREFIX$i")
            editor.remove("$KEY_TIMESTAMP_PREFIX$i")
        }

        editor.remove(KEY_MOOD_ENTRIES_COUNT)
        editor.remove(KEY_CURRENT_MOOD)
        editor.apply()
    }

    // Data class definitions for type safety
    data class Habit(
        val name: String,
        val time: String,
        val completed: Boolean
    )

    data class MoodEntry(
        val mood: String,
        val timeOfDay: String,
        val date: String,
        val time: String,
        val timestamp: Long
    )
}