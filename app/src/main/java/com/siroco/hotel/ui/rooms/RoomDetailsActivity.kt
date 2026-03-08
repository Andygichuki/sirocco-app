package com.siroco.hotel.ui.rooms

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.databinding.ActivityRoomDetailsBinding
import com.siroco.hotel.ui.booking.BookingFormActivity

class RoomDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoomDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadRoomDetails()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Room Details"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun loadRoomDetails() {
        intent?.let {
            binding.tvRoomType.text = "Room Type: ${it.getStringExtra("room_type")}"
            binding.tvRoomNumber.text = "Room Number: ${it.getStringExtra("room_number")}"
            binding.tvPrice.text = "Price: $${it.getDoubleExtra("price_per_night", 0.0)} / night"
            binding.tvCapacity.text = "Max Guests: ${it.getIntExtra("capacity", 2)}"
            binding.tvDescription.text = it.getStringExtra("description")

            val amenities = it.getStringArrayListExtra("amenities")
            if (amenities != null) {
                binding.tvAmenities.text = "Amenities: ${amenities.joinToString(", ")}"
            }

            val isAvailable = it.getBooleanExtra("is_available", true)
            if (!isAvailable) {
                binding.btnBook.isEnabled = false
                binding.btnBook.text = "Not Available"
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBook.setOnClickListener {
            val intent = Intent(this, BookingFormActivity::class.java).apply {
                putExtra("room_id", intent.getStringExtra("room_id"))
                putExtra("room_type", intent.getStringExtra("room_type"))
                putExtra("room_number", intent.getStringExtra("room_number"))
                putExtra("price_per_night", intent.getDoubleExtra("price_per_night", 0.0))
                putExtra("capacity", intent.getIntExtra("capacity", 2))
            }
            startActivity(intent)
        }

        binding.btnBackToList.setOnClickListener {
            finish()
        }
    }
}