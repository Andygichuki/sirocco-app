package com.siroco.hotel.ui.dashboard

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.databinding.ActivityMyHistoryBinding
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.launch

class MyHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyHistoryBinding
    private val firestoreService = FirestoreService()
    private val userId by lazy { HotelApplication.prefs.getUserId() ?: "" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupTabs()
        loadRoomBookings() // Default tab
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "My History"
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadRoomBookings()
                    1 -> loadActivityBookings()
                    2 -> loadFoodOrders()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadRoomBookings() {
        showLoading(true)
        lifecycleScope.launch {
            val bookings = firestoreService.getUserBookings(userId)
            val historyItems = bookings.map {
                HistoryItem.RoomBooking(
                    title = "Room Booking",
                    date = it.createdAt,
                    details = "Check-in: ${it.checkInDate} - Check-out: ${it.checkOutDate}",
                    price = it.totalPrice,
                    status = it.status.name
                )
            }
            updateRecyclerView(historyItems)
        }
    }

    private fun loadActivityBookings() {
        showLoading(true)
        lifecycleScope.launch {
            val bookings = firestoreService.getUserActivityBookings(userId)
            val historyItems = bookings.map {
                HistoryItem.Activity(
                    title = it.activityName,
                    date = it.bookingDate,
                    details = "Time: ${it.timeSlot} | Participants: ${it.participants}",
                    price = it.totalPrice,
                    status = it.status
                )
            }
            updateRecyclerView(historyItems)
        }
    }

    private fun loadFoodOrders() {
        showLoading(true)
        lifecycleScope.launch {
            val orders = firestoreService.getUserFoodOrders(userId)
            val historyItems = orders.map {
                HistoryItem.FoodOrder(
                    title = "Food Order",
                    date = it.createdAt,
                    details = it.items.joinToString { item -> "${item.foodName} (x${item.quantity})" },
                    price = it.totalPrice,
                    status = it.status
                )
            }
            updateRecyclerView(historyItems)
        }
    }

    private fun updateRecyclerView(items: List<HistoryItem>) {
        showLoading(false)
        if (items.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvHistory.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvHistory.visibility = View.VISIBLE
            binding.rvHistory.apply {
                layoutManager = LinearLayoutManager(this@MyHistoryActivity)
                adapter = HistoryAdapter(items)
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvHistory.visibility = View.GONE
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
