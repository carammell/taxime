package com.example.taxime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.airbnb.lottie.LottieAnimationView
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var userLocation: GeoPoint? = null
    private lateinit var loadingLayout: LinearLayout
    private lateinit var lottieAnimation: LottieAnimationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        if (!sharedPref.contains("userName")) {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
            return
        }

        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        setContentView(R.layout.activity_main)

        loadingLayout = findViewById(R.id.loadingLayout)
        lottieAnimation = findViewById(R.id.lottieAnimation)
        map = findViewById(R.id.mapview)

        val btnOrder = findViewById<Button>(R.id.btnOrder)
        val etPickup = findViewById<EditText>(R.id.etPickup)
        val etDestination = findViewById<EditText>(R.id.etDestination)
        val btnProfile = findViewById<View>(R.id.btnProfile)
        val rgCarType = findViewById<RadioGroup>(R.id.rgCarType)

        map.setMultiTouchControls(true)
        val mapController = map.controller
        mapController.setZoom(16.0)
        val defaultPoint = GeoPoint(42.6977, 23.3219)
        mapController.setCenter(defaultPoint)

        setupLocation(defaultPoint)

        Handler(Looper.getMainLooper()).postDelayed({ hideLoadingScreen() }, 3500)

        // Клавиатура и фокус
        etPickup.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { hideKeyboard(); etPickup.clearFocus(); true } else false
        }
        etDestination.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { hideKeyboard(); etDestination.clearFocus(); true } else false
        }
        map.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) { hideKeyboard(); etPickup.clearFocus(); etDestination.clearFocus() }
            false
        }

        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        btnOrder.setOnClickListener {
            val from = etPickup.text.toString().ifEmpty { "Current Location" }
            val to = etDestination.text.toString()

            if (to.isEmpty()) {
                Toast.makeText(this, "Please enter a destination!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            hideKeyboard()

            val progress = AlertDialog.Builder(this)
                .setTitle("Searching for Taxi...")
                .setMessage("Finding the nearest driver for you...")
                .setCancelable(false)
                .show()

            Handler(Looper.getMainLooper()).postDelayed({
                progress.dismiss()
                val selectedCarId = rgCarType.checkedRadioButtonId
                val radioButton = findViewById<RadioButton>(selectedCarId)
                val carType = radioButton?.text?.toString() ?: "Standard"
                val distanceKm = Random.nextDouble(2.0, 15.0)

                showDriverDetails(from, to, carType, distanceKm)
            }, 2000)
        }
    }

    private fun showDriverDetails(from: String, to: String, carType: String, distance: Double) {
        val driverName = arrayOf("Ivan Petrov", "Stefan Nikolov", "Dimitar Kolev").random()
        val plate = "CB ${Random.nextInt(1000, 9999)} TX"
        val driverPhone = "+359888${Random.nextInt(100000, 999999)}"

        val basePrice = if (carType == "Premium") 4.50 else 2.50
        val pricePerKm = if (carType == "Premium") 2.00 else 1.30
        val totalPrice = basePrice + (distance * pricePerKm)

        val summary = """
            🚕 Driver Details:
            Driver: $driverName
            Plate: $plate
            Distance: ${String.format("%.1f", distance)} km
            
            Estimated Price: ${String.format("%.2f", totalPrice)} EUR
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Taxi Driver Found")
            .setMessage(summary)
            .setPositiveButton("Confirm & Finish") { _, _ ->
                // 1. ФОРМАТИРАНЕ НА ЗАПИСА ЗА ИСТОРИЯТА
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val currentDate = sdf.format(Date())

                val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                val existingHistory = sharedPref.getString("ride_history", "")

                val newEntry = "--------------------------\n" +
                        "📅 $currentDate\n" +
                        "🚕 From: $from\n" +
                        "📍 To: $to\n" +
                        "💰 Price: ${String.format("%.2f", totalPrice)} EUR\n"

                // 2. ЗАПИСВАНЕ
                sharedPref.edit()
                    .putString("ride_history", newEntry + existingHistory) // Новите са най-отгоре
                    .apply()

                // 3. ПРЕНАСОЧВАНЕ КЪМ ЗВЕЗДИЧКИТЕ
                val intent = Intent(this, ReviewActivity::class.java)
                startActivity(intent)
            }
            .setNeutralButton("Call Driver") { _, _ ->
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:$driverPhone")
                startActivity(intent)
            }
            .setNegativeButton("Cancel Ride", null)
            .show()
    }

    // --- Помощни методи ---
    private fun hideLoadingScreen() {
        loadingLayout.animate().alpha(0f).setDuration(500).withEndAction {
            loadingLayout.visibility = View.GONE
            lottieAnimation.cancelAnimation()
        }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private fun setupLocation(defaultPoint: GeoPoint) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
            return
        }
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val lastLocation: Location? = try { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Exception) { null }
        val point = if (lastLocation != null) GeoPoint(lastLocation.latitude, lastLocation.longitude) else defaultPoint
        userLocation = point
        map.controller.setCenter(point)
        val marker = Marker(map)
        marker.position = point
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = "You are here"
        map.overlays.add(marker)
        showAvailableTaxis(point)
    }

    private fun showAvailableTaxis(center: GeoPoint) {
        for (i in 1..4) {
            val marker = Marker(map)
            marker.position = GeoPoint(center.latitude + Random.nextDouble(-0.005, 0.005), center.longitude + Random.nextDouble(-0.005, 0.005))
            marker.icon = resources.getDrawable(android.R.drawable.ic_menu_directions, null)
            map.overlays.add(marker)
        }
        map.invalidate()
    }

    override fun onResume() { super.onResume(); map.onResume() }
    override fun onPause() { super.onPause(); map.onPause() }
}