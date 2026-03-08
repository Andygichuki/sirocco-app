package com.siroco.hotel.ui.booking

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.MainActivity
import com.siroco.hotel.databinding.ActivityBookingConfirmationBinding
import com.siroco.hotel.ui.dashboard.UserDashboardActivity
import java.text.SimpleDateFormat
import java.util.*

class BookingConfirmationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingConfirmationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingConfirmationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadBookingDetails()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Booking Confirmed"
        binding.toolbar.setNavigationOnClickListener {
            navigateToDashboard()
        }
    }

    private fun loadBookingDetails() {
        intent?.let {
            binding.tvBookingId.text = "Booking ID: ${it.getStringExtra("booking_id")}"
            binding.tvRoomInfo.text = "${it.getStringExtra("room_type")} - Room ${it.getStringExtra("room_number")}"

            val checkIn = it.getLongExtra("check_in", 0)
            val checkOut = it.getLongExtra("check_out", 0)
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            binding.tvCheckIn.text = "Check-in: ${dateFormat.format(Date(checkIn))}"
            binding.tvCheckOut.text = "Check-out: ${dateFormat.format(Date(checkOut))}"
            binding.tvGuests.text = "Guests: ${it.getIntExtra("guests", 1)}"
            binding.tvTotalPrice.text = String.format("Total Paid: $%.2f", it.getDoubleExtra("total_price", 0.0))
        }
    }

    private fun setupClickListeners() {
        binding.btnViewBookings.setOnClickListener {
            navigateToDashboard()
        }

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, UserDashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}