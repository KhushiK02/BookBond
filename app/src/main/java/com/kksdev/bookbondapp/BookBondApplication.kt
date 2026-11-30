package com.kksdev.bookbondapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class BookBondApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Read the saved choice (same file and key the Profile screen uses)
        val isDarkMode = getSharedPreferences("Mode", MODE_PRIVATE)
            .getBoolean("night", false)

        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}