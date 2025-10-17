package com.example.wellnessapp.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodTrackerFragment : Fragment() {

    private lateinit var happyButton: Button
    private lateinit var neutralButton: Button
    private lateinit var sadButton: Button
    private lateinit var angryButton: Button
    private lateinit var excitedButton: Button
    private lateinit var timeOfDayGroup: RadioGroup
    private lateinit var submitMoodButton: Button
    private lateinit var moodChartButton: Button // ADD THIS
    private lateinit var todayMoodsContainer: LinearLayout
    private lateinit var recentEntriesContainer: LinearLayout
    private lateinit var emptyTodayMoods: TextView
    private lateinit var emptyRecentEntries: TextView

    // Navigation bar views
    private lateinit var navHome: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navWater: LinearLayout

    private var selectedMood: String = ""
    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
    }

    // Mood emoji mapping
    private val moodEmojis = mapOf(
        "Happy" to "😊",
        "Neutral" to "😐",
        "Sad" to "😔",
        "Angry" to "😡",
        "Excited" to "🤩"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood_tracker, container, false)

        initializeViews(view)
        setupClickListeners()
        setupNavigationListeners()
        loadMoodData()

        return view
    }

    private fun initializeViews(view: View) {
        happyButton = view.findViewById(R.id.happyButton)
        neutralButton = view.findViewById(R.id.neutralButton)
        sadButton = view.findViewById(R.id.sadButton)
        angryButton = view.findViewById(R.id.angryButton)
        excitedButton = view.findViewById(R.id.excitedButton)
        timeOfDayGroup = view.findViewById(R.id.timeOfDayGroup)
        submitMoodButton = view.findViewById(R.id.submitMoodButton)
        moodChartButton = view.findViewById(R.id.moodChartButton)
        todayMoodsContainer = view.findViewById(R.id.todayMoodsContainer)
        recentEntriesContainer = view.findViewById(R.id.recentEntriesContainer)
        emptyTodayMoods = view.findViewById(R.id.emptyTodayMoods)
        emptyRecentEntries = view.findViewById(R.id.emptyRecentEntries)

        // Initialize navigation bar views
        navHome = view.findViewById(R.id.nav_home)
        navMood = view.findViewById(R.id.nav_mood)
        navHabits = view.findViewById(R.id.nav_habits)
        navWater = view.findViewById(R.id.nav_water)
    }

    private fun setupClickListeners() {
        happyButton.setOnClickListener { setSelectedMood("Happy", happyButton) }
        neutralButton.setOnClickListener { setSelectedMood("Neutral", neutralButton) }
        sadButton.setOnClickListener { setSelectedMood("Sad", sadButton) }
        angryButton.setOnClickListener { setSelectedMood("Angry", angryButton) }
        excitedButton.setOnClickListener { setSelectedMood("Excited", excitedButton) }

        submitMoodButton.setOnClickListener {
            submitMood()
        }

        // ADD THIS CLICK LISTENER
        moodChartButton.setOnClickListener {
            navigateToFragment(MoodChartFragment())
        }
    }

    private fun setupNavigationListeners() {
        navHome.setOnClickListener {
            navigateToFragment(HomeFragment())
        }

        navHabits.setOnClickListener {
            navigateToFragment(HabitTrackerFragment())
        }

        navWater.setOnClickListener {

            navigateToFragment(WaterTrackerFragment())
        }
    }

    private fun navigateToFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment) // Use your actual container ID
            .addToBackStack(null)
            .commit()
    }

    private fun setSelectedMood(mood: String, selectedButton: Button) {
        selectedMood = mood

        // Reset all buttons alpha
        val moodButtons = listOf(happyButton, neutralButton, sadButton, angryButton, excitedButton)
        moodButtons.forEach { it.alpha = 0.6f }

        // Highlight selected button
        selectedButton.alpha = 1.0f
    }

    private fun submitMood() {
        if (selectedMood.isEmpty()) {
            Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioId = timeOfDayGroup.checkedRadioButtonId
        if (selectedRadioId == -1) {
            Toast.makeText(requireContext(), "Please select time of day", Toast.LENGTH_SHORT).show()
            return
        }

        val timeOfDay = when (selectedRadioId) {
            R.id.morningRadio -> "Morning"
            R.id.afternoonRadio -> "Afternoon"
            R.id.eveningRadio -> "Evening"
            else -> ""
        }

        val currentTime = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("EEE MMM dd yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        val date = dateFormat.format(Date(currentTime))
        val time = timeFormat.format(Date(currentTime))

        // Save mood entry
        saveMoodEntry(selectedMood, timeOfDay, date, time, currentTime)

        // Update UI
        loadMoodData()

        // Reset selection
        resetSelection()

        Toast.makeText(requireContext(), "Mood recorded!", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodEntry(mood: String, timeOfDay: String, date: String, time: String, timestamp: Long) {
        val editor = sharedPreferences.edit()

        val entriesCount = sharedPreferences.getInt("mood_entries_count", 0)

        editor.putString("mood_$entriesCount", mood)
        editor.putString("timeOfDay_$entriesCount", timeOfDay)
        editor.putString("date_$entriesCount", date)
        editor.putString("time_$entriesCount", time)
        editor.putLong("timestamp_$entriesCount", timestamp)

        editor.putInt("mood_entries_count", entriesCount + 1)

        // Also save current mood for home fragment
        editor.putString("current_mood", mood)
        editor.apply()
    }

    private fun loadMoodData() {
        val entriesCount = sharedPreferences.getInt("mood_entries_count", 0)
        val moodEntries = mutableListOf<MoodEntry>()

        for (i in 0 until entriesCount) {
            val mood = sharedPreferences.getString("mood_$i", "") ?: ""
            val timeOfDay = sharedPreferences.getString("timeOfDay_$i", "") ?: ""
            val date = sharedPreferences.getString("date_$i", "") ?: ""
            val time = sharedPreferences.getString("time_$i", "") ?: ""
            val timestamp = sharedPreferences.getLong("timestamp_$i", 0)

            if (mood.isNotEmpty()) {
                moodEntries.add(MoodEntry(mood, timeOfDay, date, time, timestamp))
            }
        }

        // Sort newest first
        moodEntries.sortByDescending { it.timestamp }

        updateTodayMoods(moodEntries)
        updateRecentEntries(moodEntries)
    }

    private fun updateTodayMoods(entries: List<MoodEntry>) {
        todayMoodsContainer.removeAllViews()

        val today = SimpleDateFormat("EEE MMM dd yyyy", Locale.getDefault()).format(Date())
        val todayEntries = entries.filter { it.date == today }

        if (todayEntries.isEmpty()) {
            todayMoodsContainer.addView(emptyTodayMoods)
            emptyTodayMoods.visibility = View.VISIBLE
            return
        }

        emptyTodayMoods.visibility = View.GONE

        todayEntries.forEach { entry ->
            addMoodEntry(todayMoodsContainer, entry.mood, entry.timeOfDay, entry.time)
        }
    }

    private fun updateRecentEntries(entries: List<MoodEntry>) {
        recentEntriesContainer.removeAllViews()

        if (entries.isEmpty()) {
            recentEntriesContainer.addView(emptyRecentEntries)
            emptyRecentEntries.visibility = View.VISIBLE
            return
        }

        emptyRecentEntries.visibility = View.GONE

        val recentEntries = entries.take(7) // Show last 7 entries

        recentEntries.forEach { entry ->
            addRecentEntry(recentEntriesContainer, entry.mood, entry.timeOfDay, entry.date, entry.time)
        }
    }

    private fun addMoodEntry(container: LinearLayout, mood: String, timeOfDay: String, time: String) {
        val moodEntry = TextView(requireContext()).apply {
            text = "${moodEmojis[mood]} $timeOfDay - $time"
            textSize = 16f
            setPadding(16.dpToPx(), 12.dpToPx(), 16.dpToPx(), 12.dpToPx())
            setBackgroundResource(R.drawable.card_background)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8.dpToPx()
            }
        }

        container.addView(moodEntry)
    }

    private fun addRecentEntry(container: LinearLayout, mood: String, timeOfDay: String, date: String, time: String) {
        val entryView = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dpToPx(), 12.dpToPx(), 16.dpToPx(), 12.dpToPx())
            setBackgroundResource(R.drawable.card_background)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8.dpToPx()
            }
        }

        val dateText = TextView(requireContext()).apply {
            text = date
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.black, null))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 4.dpToPx()
            }
        }

        val moodText = TextView(requireContext()).apply {
            text = "${moodEmojis[mood]} $mood - $timeOfDay at $time"
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.darker_gray, null))
        }

        entryView.addView(dateText)
        entryView.addView(moodText)
        container.addView(entryView)
    }

    private fun resetSelection() {
        selectedMood = ""
        val moodButtons = listOf(happyButton, neutralButton, sadButton, angryButton, excitedButton)
        moodButtons.forEach { it.alpha = 0.6f }
        timeOfDayGroup.clearCheck()
    }

    // Helper extension for dp to pixels
    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()
}