package com.example.taxime

import android.content.Context
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)


        supportActionBar?.title = "Ride History"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        val tvHistoryList = findViewById<TextView>(R.id.tvHistoryList)


        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)


        val history = sharedPref.getString("ride_history", "")


        if (history.isNullOrEmpty()) {
            tvHistoryList.text = "You haven't traveled yet. Start your first journey now!"
        } else {
            tvHistoryList.text = history
        }
    }

    // Логика за стрелката горе вляво, за да те върне в Профила
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}