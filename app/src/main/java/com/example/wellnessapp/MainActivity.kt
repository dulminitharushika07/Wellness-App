package com.example.wellnessapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnessapp.fragments.HomeFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Hide the action bar - ADD THIS LINE
        supportActionBar?.hide()

        // Load the HomeFragment as the first screen
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }

    }

}