package com.example.wellnessapp.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import java.util.Calendar
import com.example.wellnessapp.utils.WidgetUpdateHelper

class HomeFragment : Fragment() {

    private lateinit var greetingText: TextView
    private lateinit var progressPercentage: TextView
    private lateinit var homeProgressBar: ProgressBar
    private lateinit var habitsCount: TextView
    private lateinit var waterCount: TextView
    private lateinit var moodText: TextView

    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        greetingText = view.findViewById(R.id.greetingText)
        progressPercentage = view.findViewById(R.id.progressPercentage)
        homeProgressBar = view.findViewById(R.id.homeProgressBar)
        habitsCount = view.findViewById(R.id.habitsCount)
        waterCount = view.findViewById(R.id.waterCount)
        moodText = view.findViewById(R.id.moodText)

        setupGreeting()
        updateProgress()
        setupClickListeners(view)

        return view
    }

    override fun onResume() {
        super.onResume()
        updateProgress()
    }

    private fun setupGreeting() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        val greeting = when (hour) {
            in 5..11 -> getString(R.string.good_morning)
            in 12..17 -> getString(R.string.good_afternoon)
            in 18..21 -> getString(R.string.good_evening)
            else -> getString(R.string.good_night)
        }
        greetingText.text = greeting
    }

    private fun updateProgress() {
        // Load habits progress
        val habitsCountValue = sharedPreferences.getInt("habits_count", 0)
        var completedHabits = 0
        for (i in 0 until habitsCountValue) {
            if (sharedPreferences.getBoolean("habit_completed_$i", false)) {
                completedHabits++
            }
            WidgetUpdateHelper.updateWidget(requireContext())
        }

        // Load water intake
        val waterIntake = sharedPreferences.getFloat("water_intake", 0f).toInt()

        // Load current mood
        val currentMood = sharedPreferences.getString("current_mood", "Excited") ?: "Excited"

        // Update UI
        habitsCount.text =
            getString(R.string.habits_completed_format, completedHabits, habitsCountValue)
        waterCount.text = "$waterIntake/8"
        moodText.text = currentMood

        // Calculate overall progress (simplified)
        val totalPossible = habitsCountValue + 8 + 1 // habits + water + mood
        val totalCompleted = completedHabits + waterIntake + 1 // mood always "completed"

        val progress = if (totalPossible > 0) {
            (totalCompleted.toFloat() / totalPossible.toFloat() * 100).toInt()
        } else {
            0
        }

        progressPercentage.text = "$progress%"
        homeProgressBar.progress = progress
    }

    private fun setupClickListeners(view: View) {
        // Navigate to Habit Tracker
        view.findViewById<View>(R.id.habitsQuickAccess).setOnClickListener {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container, HabitTrackerFragment())
            transaction.addToBackStack(null)
            transaction.commit()
        }

        // Navigate to Mood Tracker
        view.findViewById<View>(R.id.moodQuickAccess).setOnClickListener {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container, MoodTrackerFragment())
            transaction.addToBackStack(null)
            transaction.commit()
        }

        // Navigate to Water Tracker
        view.findViewById<View>(R.id.waterQuickAccess).setOnClickListener {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container, WaterTrackerFragment())
            transaction.addToBackStack(null)
            transaction.commit()
        }


    }
}