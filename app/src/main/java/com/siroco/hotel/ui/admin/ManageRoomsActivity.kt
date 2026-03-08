package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityManageRoomsBinding
import com.siroco.hotel.models.Room
import com.siroco.hotel.models.RoomType
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ManageRoomsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageRoomsBinding
    private lateinit var manageAdapter: ManageRoomsAdapter
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageRoomsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeRooms()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Manage Rooms"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        manageAdapter = ManageRoomsAdapter(
            onAvailabilityChanged = { room, isAvailable ->
                updateRoomStatus(room.id, isAvailable)
            },
            onDeleteClicked = { room ->
                confirmDeleteRoom(room)
            }
        )
        binding.recyclerViewManageRooms.apply {
            layoutManager = LinearLayoutManager(this@ManageRoomsActivity)
            adapter = manageAdapter
        }
    }

    private fun observeRooms() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            firestoreService.getAllRoomsRealtime().collectLatest { rooms ->
                binding.progressBar.visibility = View.GONE
                binding.tvEmptyState.visibility = if (rooms.isEmpty()) View.VISIBLE else View.GONE
                manageAdapter.submitList(rooms)
            }
        }
    }

    private fun updateRoomStatus(roomId: String, isAvailable: Boolean) {
        lifecycleScope.launch {
            val success = firestoreService.updateRoomAvailability(roomId, isAvailable)
            if (success) {
                Toast.makeText(this@ManageRoomsActivity, "Room status updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@ManageRoomsActivity, "Failed to update status", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDeleteRoom(room: Room) {
        AlertDialog.Builder(this)
            .setTitle("Delete Room")
            .setMessage("Are you sure you want to delete Room ${room.roomNumber}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteRoom(room.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteRoom(roomId: String) {
        lifecycleScope.launch {
            val success = firestoreService.deleteRoom(roomId)
            if (success) {
                Toast.makeText(this@ManageRoomsActivity, "Room deleted successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@ManageRoomsActivity, "Failed to delete room", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFab() {
        binding.fabAddRoom.setOnClickListener {
            showAddRoomDialog()
        }
    }

    private fun showAddRoomDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_room, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val etRoomNumber = dialogView.findViewById<TextInputEditText>(R.id.etRoomNumber)
        val spinnerRoomType = dialogView.findViewById<AutoCompleteTextView>(R.id.spinnerRoomType)
        val etPrice = dialogView.findViewById<TextInputEditText>(R.id.etPrice)
        val etCapacity = dialogView.findViewById<TextInputEditText>(R.id.etCapacity)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etDescription)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAddRoom)

        // Setup Room Type Spinner
        val types = RoomType.values().map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        spinnerRoomType.setAdapter(adapter)
        spinnerRoomType.setText(types[0], false)

        btnAdd.setOnClickListener {
            val roomNumber = etRoomNumber.text.toString().trim()
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val capacity = etCapacity.text.toString().toIntOrNull() ?: 2
            val description = etDescription.text.toString().trim()
            val type = RoomType.valueOf(spinnerRoomType.text.toString())

            if (roomNumber.isEmpty()) {
                etRoomNumber.error = "Required"
                return@setOnClickListener
            }

            val newRoom = Room(
                id = "", // Firestore will generate
                roomNumber = roomNumber,
                type = type,
                pricePerNight = price,
                capacity = capacity,
                description = description,
                amenities = emptyList(),
                imageUrls = listOf("https://images.unsplash.com/photo-1611892440504-42a792e24d32"),
                isAvailable = true
            )

            lifecycleScope.launch {
                val success = firestoreService.addRoom(newRoom)
                if (success) {
                    Toast.makeText(this@ManageRoomsActivity, "Room added successfully", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@ManageRoomsActivity, "Failed to add room", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}
