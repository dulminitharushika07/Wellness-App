package com.example.wellnessapp.fragments

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.receivers.WaterReminderReceiver
import java.util.*

class WaterTrackerFragment : Fragment() {

    private lateinit var circularWaterProgress: ProgressBar
    private lateinit var waterProgressText: TextView
    private lateinit var waterPercentage: TextView
    private lateinit var nextReminderText: TextView
    private lateinit var reminderStatusText: TextView
    private lateinit var addFullGlass: Button
    private lateinit var addHalfGlass: Button
    private lateinit var undoButton: Button
    private lateinit var resetButton: Button
    private lateinit var reminderSwitch: Switch
    private lateinit var reminderIntervalSpinner: Spinner

    // Navigation bar views
    private lateinit var navHome: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navWater: LinearLayout

    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
    }

    private var currentWaterIntake: Float = 0f
    private val waterGoal: Int = 8
    private var remindersEnabled: Boolean = false
    private var reminderInterval: Int = 2 // Default 1 hour
    private var isFirstLoad: Boolean = true
    private var isSwitchProgrammaticChange: Boolean = false

    companion object {
        const val REMINDER_REQUEST_CODE = 123
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_water_tracker, container, false)

        initializeViews(view)
        loadWaterData()
        setupSpinner()
        setupClickListeners()
        setupNavigationListeners()
        updateUI()

        // Set up switch without triggering change listener initially
        isSwitchProgrammaticChange = true
        reminderSwitch.isChecked = remindersEnabled
        isSwitchProgrammaticChange = false

        updateReminderUI()

        return view
    }

    private fun initializeViews(view: View) {
        circularWaterProgress = view.findViewById(R.id.circularWaterProgress)
        waterProgressText = view.findViewById(R.id.waterProgressText)
        waterPercentage = view.findViewById(R.id.waterPercentage)
        nextReminderText = view.findViewById(R.id.nextReminderText)
        reminderStatusText = view.findViewById(R.id.reminderStatusText)
        addFullGlass = view.findViewById(R.id.addFullGlass)
        addHalfGlass = view.findViewById(R.id.addHalfGlass)
        undoButton = view.findViewById(R.id.undoButton)
        resetButton = view.findViewById(R.id.resetButton)
        reminderSwitch = view.findViewById(R.id.reminderSwitch)
        reminderIntervalSpinner = view.findViewById(R.id.reminderIntervalSpinner)

        // Initialize navigation bar views
        navHome = view.findViewById(R.id.nav_home)
        navMood = view.findViewById(R.id.nav_mood)
        navHabits = view.findViewById(R.id.nav_habits)
        navWater = view.findViewById(R.id.nav_water)
    }

    private fun setupSpinner() {
        val intervals = arrayOf("1 minute", "30 minutes", "1 hour", "2 hours", "3 hours")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, intervals)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        reminderIntervalSpinner.adapter = adapter

        reminderIntervalSpinner.setSelection(reminderInterval)
    }

    private fun setupClickListeners() {
        addFullGlass.setOnClickListener {
            addWater(1.0f)
            showWaterAddedAnimation()
        }

        addHalfGlass.setOnClickListener {
            addWater(0.5f)
            showWaterAddedAnimation()
        }

        undoButton.setOnClickListener {
            undoLastAddition()
        }

        resetButton.setOnClickListener {
            resetDailyProgress()
        }

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Prevent triggering during programmatic changes
            if (isSwitchProgrammaticChange) return@setOnCheckedChangeListener

            remindersEnabled = isChecked
            if (isChecked) {
                checkExactAlarmPermission(requireContext())
                startWaterReminders()
                val intervalText = getIntervalText(reminderInterval)
                Toast.makeText(requireContext(), "Reminders enabled every $intervalText", Toast.LENGTH_SHORT).show()
            } else {
                cancelWaterReminders()
                Toast.makeText(requireContext(), "Reminders disabled", Toast.LENGTH_SHORT).show()
            }
            saveReminderSettings()
            updateReminderUI()
        }

        reminderIntervalSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val oldInterval = reminderInterval
                reminderInterval = position

                if (remindersEnabled && oldInterval != position && !isFirstLoad) {
                    restartRemindersWithNewInterval()
                    val intervalText = getIntervalText(reminderInterval)
                    Toast.makeText(requireContext(), "Reminder interval updated to $intervalText", Toast.LENGTH_SHORT).show()
                }
                saveReminderSettings()
                updateReminderUI()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupNavigationListeners() {
        navHome.setOnClickListener {
            navigateToFragment(HomeFragment())
        }

        navMood.setOnClickListener {
            navigateToFragment(MoodTrackerFragment())
        }

        navHabits.setOnClickListener {
            navigateToFragment(HabitTrackerFragment())
        }

        // Water is already selected, so we don't need to navigate for navWater
    }

    private fun navigateToFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun addWater(amount: Float) {
        currentWaterIntake += amount

        if (currentWaterIntake > waterGoal) {
            currentWaterIntake = waterGoal.toFloat()
            showGoalAchievedMessage()
        }

        saveWaterData()
        updateUI()
    }

    private fun undoLastAddition() {
        if (currentWaterIntake >= 0.5f) {
            currentWaterIntake -= 0.5f
            saveWaterData()
            updateUI()
            Toast.makeText(requireContext(), "Removed ½ glass", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetDailyProgress() {
        currentWaterIntake = 0f
        saveWaterData()
        updateUI()
        Toast.makeText(requireContext(), "Daily progress reset", Toast.LENGTH_SHORT).show()
    }

    private fun startWaterReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val intervalMillis = getIntervalMillis(reminderInterval)

        val nextTriggerTime = System.currentTimeMillis() + intervalMillis

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerTime,
                    pendingIntent
                )
            } else {
                // Fallback to inexact repeating alarm
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis(),
                    intervalMillis,
                    pendingIntent
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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

    private fun cancelWaterReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun restartRemindersWithNewInterval() {
        cancelWaterReminders()
        startWaterReminders()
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

    private fun showWaterAddedAnimation() {
        addFullGlass.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction {
            addFullGlass.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start()
        }
        Toast.makeText(requireContext(), "Water added! 💧", Toast.LENGTH_SHORT).show()
    }

    private fun showGoalAchievedMessage() {
        Toast.makeText(requireContext(), "🎉 Daily water goal achieved!", Toast.LENGTH_LONG).show()
    }

    private fun saveWaterData() {
        val editor = sharedPreferences.edit()
        editor.putFloat("water_intake", currentWaterIntake)
        editor.apply()
    }

    private fun saveReminderSettings() {
        val editor = sharedPreferences.edit()
        editor.putBoolean("water_reminders_enabled", remindersEnabled)
        editor.putInt("water_reminder_interval", reminderInterval)
        editor.apply()
    }

    private fun updateUI() {
        val progressText = "${currentWaterIntake.toInt()} / $waterGoal"
        waterProgressText.text = progressText

        val progressPercentage = (currentWaterIntake / waterGoal * 100).toInt()
        circularWaterProgress.progress = progressPercentage
        waterPercentage.text = "$progressPercentage% Complete"

        undoButton.isEnabled = currentWaterIntake > 0
        resetButton.isEnabled = currentWaterIntake > 0
    }

    private fun getIntervalText(interval: Int): String {
        return when (interval) {
            0 -> "1 minute"
            1 -> "30 minutes"
            2 -> "1 hour"
            3 -> "2 hours"
            4 -> "3 hours"
            else -> "1 hour"
        }
    }

    private fun updateReminderUI() {
        val intervalText = getIntervalText(reminderInterval)

        if (remindersEnabled) {
            nextReminderText.text = "Next reminder: Every $intervalText"
            reminderStatusText.text = "Reminders active ✅"
            reminderStatusText.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark))
        } else {
            nextReminderText.text = "Next reminder: Not set"
            reminderStatusText.text = "Reminders are off"
            reminderStatusText.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
        }

        reminderIntervalSpinner.setSelection(reminderInterval)
    }

    override fun onResume() {
        super.onResume()
        // Load current settings to ensure UI is up to date
        loadWaterData()
        updateUI()
        updateReminderUI()
        isFirstLoad = false
    }

    override fun onPause() {
        super.onPause()
        saveWaterData()
        saveReminderSettings()
    }

    private fun checkExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(context, "Exact alarm permission required for reminders", Toast.LENGTH_LONG).show()
                val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }

    private fun loadWaterData() {
        currentWaterIntake = sharedPreferences.getFloat("water_intake", 0f)
        remindersEnabled = sharedPreferences.getBoolean("water_reminders_enabled", false)
        reminderInterval = sharedPreferences.getInt("water_reminder_interval", 2)
    }
}