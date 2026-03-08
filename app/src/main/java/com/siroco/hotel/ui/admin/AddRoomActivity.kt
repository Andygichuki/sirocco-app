package com.siroco.hotel.ui.admin

import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.siroco.hotel.databinding.ActivityAddRoomBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AddRoomActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddRoomBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var storage: FirebaseStorage
    private val amenitiesList = mutableListOf<String>()
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivRoomImage.setImageURI(uri)
            binding.layoutPlaceholder.visibility = View.GONE
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        firestore = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()
        
        setupToolbar()
        setupSpinners()
        setupClickListeners()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Add New Room"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupSpinners() {
        val roomTypes = arrayOf("STANDARD", "DELUXE", "SUITE", "FAMILY")
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roomTypes)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRoomType.adapter = typeAdapter
        
        val capacities = arrayOf("1", "2", "3", "4", "5", "6")
        val capacityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, capacities)
        capacityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCapacity.adapter = capacityAdapter
    }
    
    private fun setupClickListeners() {
        binding.cardSelectImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnAddAmenity.setOnClickListener {
            addAmenity()
        }
        
        binding.btnSaveRoom.setOnClickListener {
            validateAndSave()
        }
    }
    
    private fun addAmenity() {
        val amenity = binding.etAmenity.text.toString().trim()
        if (amenity.isNotEmpty()) {
            amenitiesList.add(amenity)
            updateAmenitiesDisplay()
            binding.etAmenity.text?.clear()
        }
    }
    
    private fun updateAmenitiesDisplay() {
        binding.tvAmenitiesList.text = if (amenitiesList.isEmpty()) {
            "No amenities added"
        } else {
            "Amenities: ${amenitiesList.joinToString(", ")}"
        }
        binding.tvAmenitiesList.visibility = View.VISIBLE
    }

    private fun validateAndSave() {
        val roomNumber = binding.etRoomNumber.text.toString().trim()
        val priceText = binding.etPrice.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select a room image", Toast.LENGTH_SHORT).show()
            return
        }

        if (TextUtils.isEmpty(roomNumber)) {
            binding.tilRoomNumber.error = "Required"
            return
        }
        
        if (TextUtils.isEmpty(priceText)) {
            binding.tilPrice.error = "Required"
            return
        }
        
        if (TextUtils.isEmpty(description)) {
            binding.tilDescription.error = "Required"
            return
        }

        uploadImageAndSaveRoom()
    }

    private fun uploadImageAndSaveRoom() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSaveRoom.isEnabled = false

        val fileName = "rooms/${UUID.randomUUID()}.jpg"
        val imageRef = storage.reference.child(fileName)
        
        lifecycleScope.launch {
            try {
                // Perform upload
                imageRef.putFile(selectedImageUri!!).await()
                
                // Get download URL
                val downloadUrl = imageRef.downloadUrl.await().toString()
                
                saveRoomToFirestore(downloadUrl)
            } catch (e: Exception) {
                Log.e("FirebaseStorage", "Error: ${e.message}")
                binding.progressBar.visibility = View.GONE
                binding.btnSaveRoom.isEnabled = true
                
                val msg = if (e.message?.contains("Object not found") == true) {
                    "Storage Error: Please enable 'Storage' in Firebase Console and click 'Get Started'."
                } else {
                    "Upload failed: ${e.message}"
                }
                Toast.makeText(this@AddRoomActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun saveRoomToFirestore(imageUrl: String) {
        val roomNumber = binding.etRoomNumber.text.toString().trim()
        val price = binding.etPrice.text.toString().toDoubleOrNull() ?: 0.0
        val description = binding.etDescription.text.toString().trim()
        val roomId = UUID.randomUUID().toString()
        
        val roomData = hashMapOf(
            "id" to roomId, // Matches model field
            "roomNumber" to roomNumber,
            "type" to binding.spinnerRoomType.selectedItem.toString(),
            "pricePerNight" to price,
            "capacity" to binding.spinnerCapacity.selectedItem.toString().toInt(),
            "description" to description,
            "amenities" to amenitiesList,
            "isAvailable" to binding.switchAvailable.isChecked,
            "createdAt" to com.google.firebase.Timestamp.now(),
            "imageUrls" to listOf(imageUrl)
        )
        
        lifecycleScope.launch {
            try {
                firestore.collection("rooms")
                    .document(roomId)
                    .set(roomData)
                    .await()
                
                Toast.makeText(this@AddRoomActivity, "✅ Room added successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Log.e("Firestore", "Error: ${e.message}")
                binding.progressBar.visibility = View.GONE
                binding.btnSaveRoom.isEnabled = true
                Toast.makeText(this@AddRoomActivity, "Data save failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
