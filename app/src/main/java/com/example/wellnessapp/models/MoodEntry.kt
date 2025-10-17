package com.example.wellnessapp.models

data class MoodEntry(
    val mood: String,
    val timeOfDay: String,
    val date: String,
    val time: String,
    val timestamp: Long
)