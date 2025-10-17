package com.example.wellnessapp.fragments

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.models.Habit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HabitTrackerFragment : Fragment() {

    private lateinit var habitsContainer: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var emptyStateText: TextView
    private lateinit var addHabitButton: Button

    // Navigation bar views
    private lateinit var navHome: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navWater: LinearLayout

    private val habitsList = mutableListOf<Habit>()
    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habit_tracker, container, false)

        habitsContainer = view.findViewById(R.id.habitsContainer)
        progressBar = view.findViewById(R.id.progressBar)
        progressText = view.findViewById(R.id.progressText)
        emptyStateText = view.findViewById(R.id.emptyStateText)
        addHabitButton = view.findViewById(R.id.addHabitButton)

        // Initialize navigation bar views
        navHome = view.findViewById(R.id.nav_home)
        navMood = view.findViewById(R.id.nav_mood)
        navHabits = view.findViewById(R.id.nav_habits)
        navWater = view.findViewById(R.id.nav_water)

        // Check if it's a new day and reset if needed
        checkAndResetForNewDay()
        loadHabits()
        updateProgress()
        setupClickListeners()
        setupNavigationListeners()

        return view
    }

    private fun checkAndResetForNewDay() {
        val lastSavedDate = sharedPreferences.getString("last_habit_date", "")
        val currentDate = getCurrentDate()

        if (lastSavedDate != currentDate) {
            // It's a new day, reset all completion status but keep the habits
            resetHabitsCompletion()
            // Save the new date
            sharedPreferences.edit().putString("last_habit_date", currentDate).apply()
            Toast.makeText(requireContext(), "New day! Habit progress reset.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private fun resetHabitsCompletion() {
        // Load habits first to get the current list
        val habitsCount = sharedPreferences.getInt("habits_count", 0)
        val editor = sharedPreferences.edit()

        // Reset completion status for all habits
        for (i in 0 until habitsCount) {
            editor.putBoolean("habit_completed_$i", false)
        }

        editor.apply()

        // Also update the local list
        habitsList.forEachIndexed { index, habit ->
            habitsList[index] = habit.copy(completed = false)
        }

        // Refresh the UI
        refreshHabitsList()
        updateProgress()
    }

    private fun setupClickListeners() {
        addHabitButton.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun setupNavigationListeners() {
        navHome.setOnClickListener {
            navigateToFragment(HomeFragment())
        }

        navMood.setOnClickListener {
            navigateToFragment(MoodTrackerFragment())
        }

        navWater.setOnClickListener {
            navigateToFragment(WaterTrackerFragment())
        }

        // Habits is already selected, so we don't need to navigate for navHabits
    }

    private fun navigateToFragment(fragment: Fragment) {
        try {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            // Replace with your actual container ID (commonly R.id.fragment_container, R.id.nav_host_fragment, etc.)
            transaction.replace(R.id.fragment_container, fragment)
            transaction.addToBackStack(null)
            transaction.commit()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Navigation error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val habitNameEditText = dialogView.findViewById<EditText>(R.id.habitNameEditText)
        val habitTimeButton = dialogView.findViewById<Button>(R.id.habitTimeButton)

        var selectedTime = Calendar.getInstance()

        // Set initial time button text
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        habitTimeButton.text = timeFormat.format(selectedTime.time)

        habitTimeButton.setOnClickListener {
            val timePicker = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedTime.set(Calendar.MINUTE, minute)
                    habitTimeButton.text = timeFormat.format(selectedTime.time)
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                false
            )
            timePicker.show()
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val habitName = habitNameEditText.text.toString().trim()
                if (habitName.isNotEmpty()) {
                    val habitTime = habitTimeButton.text.toString()
                    addHabit(habitName, habitTime)
                } else {
                    Toast.makeText(requireContext(), "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    @SuppressLint("MissingInflatedId")
    private fun showEditHabitDialog(index: Int, habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_habit, null)
        val habitNameEditText = dialogView.findViewById<EditText>(R.id.habitNameEditText)
        val habitTimeButton = dialogView.findViewById<Button>(R.id.habitTimeButton)

        var selectedTime = Calendar.getInstance()

        // Set current habit data
        habitNameEditText.setText(habit.name)
        habitTimeButton.text = habit.time

        // Parse the current time from habit
        try {
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val date = timeFormat.parse(habit.time)
            if (date != null) {
                selectedTime.time = date
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        habitTimeButton.setOnClickListener {
            val timePicker = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedTime.set(Calendar.MINUTE, minute)
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    habitTimeButton.text = timeFormat.format(selectedTime.time)
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                false
            )
            timePicker.show()
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val habitName = habitNameEditText.text.toString().trim()
                if (habitName.isNotEmpty()) {
                    val habitTime = habitTimeButton.text.toString()
                    updateHabit(index, habitName, habitTime)
                } else {
                    Toast.makeText(requireContext(), "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun addHabit(name: String, time: String) {
        val habit = Habit(name, time, false)
        habitsList.add(habit)
        saveHabits()
        refreshHabitsList()
        updateProgress()
    }

    private fun updateHabit(index: Int, name: String, time: String) {
        if (index in 0 until habitsList.size) {
            val habit = habitsList[index]
            habitsList[index] = habit.copy(name = name, time = time)
            saveHabits()
            refreshHabitsList()
            updateProgress()
        }
    }

    private fun refreshHabitsList() {
        habitsContainer.removeAllViews()

        if (habitsList.isEmpty()) {
            emptyStateText.visibility = View.VISIBLE
            return
        }

        emptyStateText.visibility = View.GONE

        habitsList.forEachIndexed { index, habit ->
            val habitView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_habit, habitsContainer, false)

            val habitName = habitView.findViewById<TextView>(R.id.habitName)
            val habitTime = habitView.findViewById<TextView>(R.id.habitTime)
            val habitCheckbox = habitView.findViewById<CheckBox>(R.id.habitCheckbox)
            val deleteButton = habitView.findViewById<ImageButton>(R.id.deleteButton)
            val editButton = habitView.findViewById<ImageButton>(R.id.editButton)

            habitName.text = habit.name
            habitTime.text = habit.time
            habitCheckbox.isChecked = habit.completed

            habitCheckbox.setOnCheckedChangeListener { _, isChecked ->
                habitsList[index] = habit.copy(completed = isChecked)
                saveHabits()
                updateProgress()
            }

            deleteButton.setOnClickListener {
                habitsList.removeAt(index)
                saveHabits()
                refreshHabitsList()
                updateProgress()
            }

            editButton.setOnClickListener {
                showEditHabitDialog(index, habit)
            }

            habitsContainer.addView(habitView)
        }
    }

    private fun updateProgress() {
        val completedCount = habitsList.count { it.completed }
        val totalCount = habitsList.size

        if (totalCount > 0) {
            val progress = (completedCount.toFloat() / totalCount.toFloat() * 100).toInt()
            progressBar.progress = progress
            progressText.text = "$completedCount/$totalCount habits completed"
        } else {
            progressBar.progress = 0
            progressText.text = "0/0 habits completed"
        }
    }

    private fun saveHabits() {
        val editor = sharedPreferences.edit()

        // Save the number of habits first
        editor.putInt("habits_count", habitsList.size)

        // Save each habit individually
        habitsList.forEachIndexed { index, habit ->
            editor.putString("habit_name_$index", habit.name)
            editor.putString("habit_time_$index", habit.time)
            editor.putBoolean("habit_completed_$index", habit.completed)
        }

        editor.apply()
    }

    private fun loadHabits() {
        habitsList.clear()

        val habitsCount = sharedPreferences.getInt("habits_count", 0)

        for (i in 0 until habitsCount) {
            val name = sharedPreferences.getString("habit_name_$i", "") ?: ""
            val time = sharedPreferences.getString("habit_time_$i", "") ?: ""
            val completed = sharedPreferences.getBoolean("habit_completed_$i", false)

            if (name.isNotEmpty()) {
                habitsList.add(Habit(name, time, completed))
            }
        }

        refreshHabitsList()
    }
}