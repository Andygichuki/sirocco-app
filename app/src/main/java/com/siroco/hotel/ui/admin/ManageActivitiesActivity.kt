package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityManageActivitiesBinding
import com.siroco.hotel.models.Activity
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.launch

class ManageActivitiesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageActivitiesBinding
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageActivitiesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupFab()
        // Note: You might want to implement a real adapter here to list activities
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Manage Activities"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupFab() {
        binding.fabAddActivity.setOnClickListener {
            showAddActivityDialog()
        }
    }

    private fun showAddActivityDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_activity, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val etName = dialogView.findViewById<TextInputEditText>(R.id.etName)
        val etPrice = dialogView.findViewById<TextInputEditText>(R.id.etPrice)
        val etDuration = dialogView.findViewById<TextInputEditText>(R.id.etDuration)
        val etLocation = dialogView.findViewById<TextInputEditText>(R.id.etLocation)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etDescription)
        val cbPickup = dialogView.findViewById<MaterialCheckBox>(R.id.cbPickup)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAddActivity)

        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val duration = etDuration.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val includesPickup = cbPickup.isChecked

            if (name.isEmpty()) {
                etName.error = "Required"
                return@setOnClickListener
            }

            val newActivity = Activity(
                id = "",
                name = name,
                description = description,
                price = price,
                duration = duration,
                location = location,
                imageUrl = "https://images.unsplash.com/photo-1544551763-47a0159f963f",
                availableTimes = listOf("9:00 AM", "2:00 PM"),
                includesPickup = includesPickup,
                maxParticipants = 10
            )

            lifecycleScope.launch {
                val success = firestoreService.addActivity(newActivity)
                if (success) {
                    Toast.makeText(this@ManageActivitiesActivity, "Activity added", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@ManageActivitiesActivity, "Failed to add activity", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}
