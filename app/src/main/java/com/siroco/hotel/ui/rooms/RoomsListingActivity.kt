package com.siroco.hotel.ui.rooms

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityRoomsListingBinding
import com.siroco.hotel.models.Room
import com.siroco.hotel.models.RoomType
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RoomsListingActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRoomsListingBinding
    private lateinit var roomsAdapter: RoomsAdapter
    private val firestoreService = FirestoreService()
    private var allRooms = listOf<Room>()
    private var currentFilter: RoomType? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomsListingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupFilterChips()
        observeRooms()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Available Rooms"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        roomsAdapter = RoomsAdapter { room ->
            val intent = Intent(this, RoomDetailsActivity::class.java).apply {
                putExtra("room_id", room.id)
                putExtra("room_type", room.type.name)
                putExtra("room_number", room.roomNumber)
                putExtra("price_per_night", room.pricePerNight)
                putExtra("capacity", room.capacity)
                putExtra("description", room.description)
                putStringArrayListExtra("amenities", ArrayList(room.amenities))
                putExtra("is_available", room.isAvailable)
            }
            startActivity(intent)
        }
        
        binding.recyclerViewRooms.apply {
            layoutManager = LinearLayoutManager(this@RoomsListingActivity)
            adapter = roomsAdapter
        }
    }
    
    private fun setupFilterChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChip = group.findViewById<Chip>(checkedIds.firstOrNull() ?: R.id.chipAll)
            currentFilter = when (selectedChip.id) {
                R.id.chipStandard -> RoomType.STANDARD
                R.id.chipDeluxe -> RoomType.DELUXE
                R.id.chipSuite -> RoomType.SUITE
                R.id.chipFamily -> RoomType.FAMILY
                else -> null
            }
            filterRooms()
        }
    }
    
    private fun filterRooms() {
        val filteredRooms = if (currentFilter == null) {
            allRooms.filter { it.isAvailable }
        } else {
            allRooms.filter { it.type == currentFilter && it.isAvailable }
        }
        roomsAdapter.submitList(filteredRooms)
        
        binding.tvNoResults.visibility = if (filteredRooms.isEmpty()) View.VISIBLE else View.GONE
        binding.progressBar.visibility = View.GONE
    }
    
    private fun observeRooms() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            firestoreService.getAllRoomsRealtime().collectLatest { rooms ->
                allRooms = rooms
                filterRooms()
            }
        }
    }
}