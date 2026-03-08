package com.siroco.hotel.ui.activities

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.databinding.ActivityActivityScheduleBinding
import com.siroco.hotel.utils.DatabaseMock

class ActivityScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivityScheduleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivityScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadActivityDetails()
        setupTimeSlots()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Schedule Activity"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun loadActivityDetails() {
        intent?.let {
            binding.tvActivityName.text = it.getStringExtra("activity_name")
            binding.tvDescription.text = it.getStringExtra("activity_description")
            binding.tvDuration.text = "Duration: ${it.getStringExtra("activity_duration")}"
            binding.tvLocation.text = "Location: ${it.getStringExtra("activity_location")}"
            binding.tvPrice.text = String.format("Price: $%.2f", it.getDoubleExtra("activity_price", 0.0))

            val includesPickup = it.getBooleanExtra("includes_pickup", false)
            if (includesPickup) {
                binding.pickupOptions.visibility = View.VISIBLE
            }
        }
    }

    private fun setupTimeSlots() {
        val availableTimes = intent.getStringArrayListExtra("available_times") ?: arrayListOf()

        if (availableTimes.isNotEmpty()) {
            binding.timeSlotGroup.removeAllViews()
            for (time in availableTimes) {
                val radioButton = RadioButton(this).apply {
                    text = time
                    id = View.generateViewId()
                }
                binding.timeSlotGroup.addView(radioButton)
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBookActivity.setOnClickListener {
            bookActivity()
        }
    }

    private fun bookActivity() {
        val selectedTimeId = binding.timeSlotGroup.checkedRadioButtonId
        if (selectedTimeId == -1) {
            Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedTime = findViewById<RadioButton>(selectedTimeId).text.toString()
        val activityName = intent.getStringExtra("activity_name") ?: "Activity"
        
        // Get current user
        val userId = HotelApplication.prefs.getUserId() ?: "unknown_user"
        val user = DatabaseMock.users.find { it.id == userId }
        val userName = user?.fullName ?: "A User"

        // Record in mock database and alert admin
        DatabaseMock.addActivityBooking(userName, "$activityName at $selectedTime")

        // Show booking confirmation
        Toast.makeText(this,
            "Activity booked successfully for $selectedTime. Admin notified.",
            Toast.LENGTH_LONG).show()

        finish()
    }
}