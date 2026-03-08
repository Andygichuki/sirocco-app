package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.siroco.hotel.databinding.ActivityAddActivityBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AddActivityActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddActivityBinding
    private lateinit var firestore: FirebaseFirestore
    private val availableTimes = mutableListOf<String>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        firestore = FirebaseFirestore.getInstance()
        
        setupToolbar()
        setupClickListeners()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Add New Activity"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupClickListeners() {
        binding.btnAddTime.setOnClickListener {
            addTimeSlot()
        }
        
        binding.btnSaveActivity.setOnClickListener {
            saveActivityToFirestore()
        }
    }
    
    private fun addTimeSlot() {
        val time = binding.etTimeSlot.text.toString().trim()
        if (time.isNotEmpty()) {
            availableTimes.add(time)
            updateTimeSlotsDisplay()
            binding.etTimeSlot.text?.clear()
        }
    }
    
    private fun updateTimeSlotsDisplay() {
        binding.tvTimeSlots.text = if (availableTimes.isEmpty()) {
            "No time slots added"
        } else {
            "Available times: ${availableTimes.joinToString(", ")}"
        }
        binding.tvTimeSlots.visibility = View.VISIBLE
    }
    
    private fun saveActivityToFirestore() {
        // Validate inputs
        val name = binding.etName.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val priceText = binding.etPrice.text.toString().trim()
        val duration = binding.etDuration.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val maxParticipantsText = binding.etMaxParticipants.text.toString().trim()
        
        if (TextUtils.isEmpty(name)) {
            binding.tilName.error = "Name required"
            return
        }
        
        if (TextUtils.isEmpty(description)) {
            binding.tilDescription.error = "Description required"
            return
        }
        
        if (TextUtils.isEmpty(priceText)) {
            binding.tilPrice.error = "Price required"
            return
        }
        
        val price = priceText.toDoubleOrNull()
        if (price == null || price <= 0) {
            binding.tilPrice.error = "Invalid price"
            return
        }
        
        if (TextUtils.isEmpty(duration)) {
            binding.tilDuration.error = "Duration required"
            return
        }
        
        if (TextUtils.isEmpty(location)) {
            binding.tilLocation.error = "Location required"
            return
        }
        
        val maxParticipants = if (TextUtils.isEmpty(maxParticipantsText)) 10 else maxParticipantsText.toInt()
        
        if (availableTimes.isEmpty()) {
            Toast.makeText(this, "Add at least one time slot", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Show loading
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSaveActivity.isEnabled = false
        
        // Create activity data
        val activityId = UUID.randomUUID().toString()
        val activityData = hashMapOf(
            "activityId" to activityId,
            "name" to name,
            "description" to description,
            "price" to price,
            "duration" to duration,
            "location" to location,
            "availableTimes" to availableTimes,
            "includesPickup" to binding.switchPickup.isChecked,
            "maxParticipants" to maxParticipants,
            "imageUrl" to "placeholder.jpg",
            "createdAt" to com.google.firebase.Timestamp.now()
        )
        
        // THIS AUTOMATICALLY CREATES THE "activities" COLLECTION
        lifecycleScope.launch {
            try {
                firestore.collection("activities")
                    .document(activityId)
                    .set(activityData)
                    .await()
                
                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@AddActivityActivity, 
                        "✅ Activity added successfully! 'activities' collection created automatically.", 
                        Toast.LENGTH_LONG).show()
                    finish()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSaveActivity.isEnabled = true
                    Toast.makeText(this@AddActivityActivity, 
                        "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
