package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.siroco.hotel.databinding.ActivitySimpleAdminBinding
import java.util.UUID

class SimpleAdminActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySimpleAdminBinding
    private lateinit var firestore: FirebaseFirestore
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        firestore = FirebaseFirestore.getInstance()
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnAddSampleRoom.setOnClickListener {
            addSampleRoom()
        }
        
        binding.btnAddSampleActivity.setOnClickListener {
            addSampleActivity()
        }
        
        binding.btnAddSampleFood.setOnClickListener {
            addSampleFood()
        }
        
        binding.btnCheckConsole.setOnClickListener {
            Toast.makeText(this, 
                "Go to Firebase Console → Firestore Database → Refresh to see your collections!", 
                Toast.LENGTH_LONG).show()
        }
    }
    
    private fun addSampleRoom() {
        val roomData = hashMapOf(
            "roomId" to UUID.randomUUID().toString(),
            "roomNumber" to "1" + (1..9).random(),
            "type" to "STANDARD",
            "pricePerNight" to 150.0,
            "capacity" to 2,
            "description" to "Sample room added from app",
            "amenities" to listOf("WiFi", "TV"),
            "isAvailable" to true,
            "createdAt" to com.google.firebase.Timestamp.now()
        )
        
        // THIS CREATES THE COLLECTION AUTOMATICALLY
        firestore.collection("rooms")
            .add(roomData)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Room added! 'rooms' collection created", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun addSampleActivity() {
        val activityData = hashMapOf(
            "activityId" to UUID.randomUUID().toString(),
            "name" to "Sample Activity",
            "description" to "Automatically created",
            "price" to 50.0,
            "duration" to "2 hours",
            "location" to "Hotel",
            "availableTimes" to listOf("10:00 AM", "2:00 PM"),
            "includesPickup" to false,
            "maxParticipants" to 10,
            "createdAt" to com.google.firebase.Timestamp.now()
        )
        
        // THIS CREATES THE COLLECTION AUTOMATICALLY
        firestore.collection("activities")
            .add(activityData)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Activity added! 'activities' collection created", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun addSampleFood() {
        val foodData = hashMapOf(
            "foodId" to UUID.randomUUID().toString(),
            "name" to "Sample Food",
            "description" to "Delicious sample item",
            "price" to 15.99,
            "category" to "MAIN_COURSE",
            "isVegetarian" to false,
            "isSpicy" to false,
            "preparationTime" to "15 mins",
            "createdAt" to com.google.firebase.Timestamp.now()
        )
        
        // THIS CREATES THE COLLECTION AUTOMATICALLY
        firestore.collection("food")
            .add(foodData)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Food added! 'food' collection created", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
