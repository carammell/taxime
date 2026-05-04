package com.example.taxime

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        if (sharedPref.contains("userName") && sharedPref.contains("userPhone")) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_register)

        val etName = findViewById<EditText>(R.id.etRegisterName)
        val etPhone = findViewById<EditText>(R.id.etRegisterPhone)
        val btnRegister = findViewById<Button>(R.id.btnRegister)


        val btnLangBg = findViewById<ImageButton>(R.id.btnLangBg)
        val btnLangEn = findViewById<ImageButton>(R.id.btnLangEn)

        btnLangBg?.setOnClickListener { setLocale("bg") }
        btnLangEn?.setOnClickListener { setLocale("en") }


        btnRegister?.setOnClickListener {
            val name = etName?.text.toString().trim()
            val phone = etPhone?.text.toString().trim()

            if (name.isNotEmpty() && phone.isNotEmpty()) {
                sharedPref.edit().apply {
                    putString("userName", name)
                    putString("userPhone", phone)
                    apply()
                }
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                // Използваме getString, за да може и това съобщение да се превежда
                Toast.makeText(this, "Моля, попълнете всички полета", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setLocale(langCode: String) {
        val locale = Locale(langCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)


        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)


        val refresh = Intent(this, RegisterActivity::class.java)
        startActivity(refresh)
        finish()
    }
}