package com.example.wellnessapp.fragments

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.models.MoodEntry
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodChartFragment : Fragment() {

    private lateinit var moodLineChart: LineChart

    // Bottom Navigation Views
    private lateinit var navHome: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navWater: LinearLayout

    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
    }

    // Mood to numeric value mapping for the chart
    private val moodValues = mapOf(
        "Angry" to 1f,
        "Sad" to 2f,
        "Neutral" to 3f,
        "Excited" to 4f,
        "Happy" to 5f
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood_chart, container, false)

        initializeViews(view)
        setupNavigationListeners()
        loadMoodData()

        return view
    }

    private fun initializeViews(view: View) {
        moodLineChart = view.findViewById(R.id.moodLineChart)

        // Initialize bottom nav views
        navHome = view.findViewById(R.id.nav_home)
        navMood = view.findViewById(R.id.nav_mood)
        navHabits = view.findViewById(R.id.nav_habits)
        navWater = view.findViewById(R.id.nav_water)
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

        // Mood is current page, so no navigation needed
    }

    private fun navigateToFragment(fragment: Fragment) {
        try {
            val transaction = requireActivity().supportFragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container, fragment)
            transaction.addToBackStack(null)
            transaction.commit()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Navigation error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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

        // Sort by timestamp
        moodEntries.sortBy { it.timestamp }

        updateLineChart(moodEntries)
    }

    private fun updateLineChart(entries: List<MoodEntry>) {
        if (entries.isEmpty()) {
            moodLineChart.clear()
            moodLineChart.setNoDataText("No mood data available\nRecord some moods first!")
            moodLineChart.setNoDataTextColor(Color.WHITE)
            return
        }

        val chartEntries = mutableListOf<Entry>()
        val xAxisLabels = mutableListOf<String>()

        entries.forEachIndexed { index, entry ->
            val moodValue = moodValues[entry.mood] ?: 3f
            chartEntries.add(Entry(index.toFloat(), moodValue))
            val label = "${formatDateForChart(entry.date)}\n${formatTimeForChart(entry.time)}"
            xAxisLabels.add(label)
        }

        val dataSet = LineDataSet(chartEntries, "Mood Trend")
        dataSet.color = Color.parseColor("#1E88E5")
        dataSet.valueTextColor = Color.WHITE
        dataSet.lineWidth = 3f
        dataSet.setCircleColor(Color.WHITE)
        dataSet.circleRadius = 12f
        dataSet.setDrawCircleHole(false)
        dataSet.valueTextSize = 16f

        // Emoji formatter
        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return when (value) {
                    1f -> "😠"
                    2f -> "😢"
                    3f -> "😐"
                    4f -> "🤩"
                    5f -> "😊"
                    else -> "😐"
                }
            }
        }

        dataSet.setDrawValues(true)

        val lineData = LineData(dataSet)
        moodLineChart.data = lineData
        setupChartAppearance(xAxisLabels)
        moodLineChart.invalidate()
    }

    private fun setupChartAppearance(xAxisLabels: List<String>) {
        moodLineChart.setBackgroundColor(Color.parseColor("#0F0F0F"))
        moodLineChart.description.isEnabled = false
        moodLineChart.legend.isEnabled = false
        moodLineChart.setTouchEnabled(true)
        moodLineChart.isDragEnabled = true
        moodLineChart.setScaleEnabled(true)
        moodLineChart.setPinchZoom(true)

        val xAxis = moodLineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.textColor = Color.WHITE
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.labelCount = minOf(6, xAxisLabels.size)
        xAxis.valueFormatter = IndexAxisValueFormatter(xAxisLabels)
        xAxis.textSize = 10f
        xAxis.setLabelCount(xAxisLabels.size, true)

        val leftAxis = moodLineChart.axisLeft
        leftAxis.textColor = Color.WHITE
        leftAxis.setDrawGridLines(true)
        leftAxis.gridColor = Color.parseColor("#333333")
        leftAxis.axisMinimum = 0.5f
        leftAxis.axisMaximum = 5.5f
        leftAxis.granularity = 1f
        leftAxis.setDrawLabels(true)
        leftAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return when (value) {
                    1f -> "Angry"
                    2f -> "Sad"
                    3f -> "Neutral"
                    4f -> "Excited"
                    5f -> "Happy"
                    else -> ""
                }
            }
        }

        moodLineChart.axisRight.isEnabled = false
        moodLineChart.setVisibleXRangeMaximum(6f)
        moodLineChart.moveViewToX((xAxisLabels.size - 1).toFloat())
        moodLineChart.animateXY(1000, 1000)
    }

    private fun formatDateForChart(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("EEE MMM dd yyyy", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    private fun formatTimeForChart(timeString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val outputFormat = SimpleDateFormat("h.mma", Locale.getDefault())
            val time = inputFormat.parse(timeString)
            outputFormat.format(time).lowercase()
        } catch (e: Exception) {
            timeString
        }
    }
}
