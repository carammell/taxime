package com.example.taxime

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)


        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Client Profile"

        // 2. Инициализация на SharedPreferences
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)


        val tvName = findViewById<TextView>(R.id.tvUserName)
        val tvPhone = findViewById<TextView>(R.id.tvUserPhone)
        val btnViewHistory = findViewById<Button>(R.id.btnViewHistory)
        val btnBack = findViewById<Button>(R.id.btnBackToMap)
        val btnLogout = findViewById<Button>(R.id.btnLogout)


        val name = sharedPref.getString("userName", "User")
        val phone = sharedPref.getString("userPhone", "No phone set")

        tvName?.text = "Name: $name"
        tvPhone?.text = "Phone: $phone"




        btnViewHistory?.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }


        btnBack?.setOnClickListener {
            finish()
        }


        btnLogout?.setOnClickListener {
            val editor = sharedPref.edit()
            editor.clear() // Изчистваме всичко
            editor.apply()

            val intent = Intent(this, RegisterActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }


    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}