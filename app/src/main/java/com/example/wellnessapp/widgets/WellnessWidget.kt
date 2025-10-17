package com.example.wellnessapp.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.wellnessapp.MainActivity
import com.example.wellnessapp.R

class WellnessWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is deleted
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val sharedPreferences = context.getSharedPreferences("WellnessApp", Context.MODE_PRIVATE)
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        // Reuse the same logic from your HomeFragment
        val habitsCountValue = sharedPreferences.getInt("habits_count", 0)
        var completedHabits = 0
        for (i in 0 until habitsCountValue) {
            if (sharedPreferences.getBoolean("habit_completed_$i", false)) {
                completedHabits++
            }
        }

        // Calculate progress percentage
        val progress = if (habitsCountValue > 0) {
            (completedHabits.toFloat() / habitsCountValue.toFloat() * 100).toInt()
        } else {
            0
        }

        // Update widget views
        views.setTextViewText(R.id.widget_percentage, "$progress%")
        views.setProgressBar(R.id.widget_progress_bar, 100, progress, false)
        views.setTextViewText(R.id.widget_habits_text, "$completedHabits/$habitsCountValue habits")

        // Set click intent to open your app
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(android.R.id.content, pendingIntent)

        // Instruct the widget manager to update the widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}