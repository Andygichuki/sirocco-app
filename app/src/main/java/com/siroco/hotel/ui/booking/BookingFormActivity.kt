package com.siroco.hotel.ui.booking

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.databinding.ActivityBookingFormBinding
import com.siroco.hotel.models.Booking
import com.siroco.hotel.models.BookingStatus
import com.siroco.hotel.utils.DatabaseMock
import java.text.SimpleDateFormat
import java.util.*

class BookingFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingFormBinding
    private var checkInDate: Long? = null
    private var checkOutDate: Long? = null
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDatePickers()
        setupGuestSpinner()
        setupSubmitButton()
        loadRoomDetails()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Book Room"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupDatePickers() {
        binding.layoutCheckIn.setOnClickListener {
            showDatePicker { year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                checkInDate = calendar.timeInMillis
                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.tvCheckInDate.text = format.format(calendar.time)
                calculateTotalPrice()
            }
        }

        binding.layoutCheckOut.setOnClickListener {
            if (checkInDate == null) {
                Toast.makeText(this, "Please select check-in date first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showDatePicker { year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                if (calendar.timeInMillis <= checkInDate!!) {
                    Toast.makeText(this, "Check-out must be after check-in", Toast.LENGTH_SHORT).show()
                    return@showDatePicker
                }
                checkOutDate = calendar.timeInMillis
                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.tvCheckOutDate.text = format.format(calendar.time)
                calculateTotalPrice()
            }
        }
    }

    private fun showDatePicker(onDateSet: (year: Int, month: Int, dayOfMonth: Int) -> Unit) {
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                onDateSet(year, month, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
        datePicker.show()
    }

    private fun setupGuestSpinner() {
        val guests = Array(10) { (it + 1).toString() }
        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            guests
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGuests.adapter = adapter
    }

    private fun setupSubmitButton() {
        binding.btnSubmitBooking.setOnClickListener {
            if (validateBooking()) {
                submitBooking()
            }
        }
    }

    private fun validateBooking(): Boolean {
        if (checkInDate == null) {
            Toast.makeText(this, "Please select check-in date", Toast.LENGTH_SHORT).show()
            return false
        } else if (checkOutDate == null) {
            Toast.makeText(this, "Please select check-out date", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun calculateTotalPrice() {
        if (checkInDate != null && checkOutDate != null) {
            val nights = ((checkOutDate!! - checkInDate!!) / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(1)
            val pricePerNight = intent.getDoubleExtra("price_per_night", 150.0)
            val total = nights * pricePerNight

            binding.tvTotalPrice.text = String.format("Total: $%.2f for %d nights", total, nights)
            binding.tvTotalPrice.visibility = android.view.View.VISIBLE
        }
    }

    private fun loadRoomDetails() {
        val roomType = intent.getStringExtra("room_type") ?: "Standard Room"
        val roomNumber = intent.getStringExtra("room_number") ?: "N/A"
        val price = intent.getDoubleExtra("price_per_night", 150.0)

        binding.tvRoomInfo.text = "$roomType - Room $roomNumber"
        binding.tvPricePerNight.text = String.format("$%.2f / night", price)
    }

    private fun submitBooking() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnSubmitBooking.isEnabled = false

        binding.root.postDelayed({
            binding.progressBar.visibility = android.view.View.GONE

            val bookingId = "BOOK" + System.currentTimeMillis()
            val userId = HotelApplication.prefs.getUserId() ?: "unknown_user"
            val user = DatabaseMock.users.find { it.id == userId }
            val userName = user?.fullName ?: "A User"

            val booking = Booking(
                id = bookingId,
                userId = userId,
                roomId = intent.getStringExtra("room_number") ?: "N/A",
                checkInDate = checkInDate!!,
                checkOutDate = checkOutDate!!,
                guests = binding.spinnerGuests.selectedItem.toString().toInt(),
                totalPrice = extractTotalPrice(binding.tvTotalPrice.text.toString()),
                status = BookingStatus.CONFIRMED
            )

            // Persist and alert admin
            DatabaseMock.addBooking(booking, userName)

            val intent = Intent(this, BookingConfirmationActivity::class.java).apply {
                putExtra("booking_id", bookingId)
                putExtra("room_type", intent.getStringExtra("room_type"))
                putExtra("room_number", intent.getStringExtra("room_number"))
                putExtra("check_in", checkInDate)
                putExtra("check_out", checkOutDate)
                putExtra("guests", booking.guests)
                putExtra("total_price", booking.totalPrice)
            }
            startActivity(intent)
            finish()
        }, 1500)
    }

    private fun extractTotalPrice(priceText: String): Double {
        return try {
            val regex = "\\$([0-9.]+)".toRegex()
            val match = regex.find(priceText)
            match?.groupValues?.get(1)?.toDouble() ?: 0.0
        } catch (e: Exception) {
            0.0
        }
    }
}