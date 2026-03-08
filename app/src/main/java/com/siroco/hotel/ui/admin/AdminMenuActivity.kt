package com.siroco.hotel.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.databinding.ActivityAdminMenuBinding

class AdminMenuActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAdminMenuBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupClickListeners()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Admin Management"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupClickListeners() {
        binding.cardAddRoom.setOnClickListener {
            startActivity(Intent(this, AddRoomActivity::class.java))
        }
        
        binding.cardAddActivity.setOnClickListener {
            startActivity(Intent(this, AddActivityActivity::class.java))
        }
        
        binding.cardAddFood.setOnClickListener {
            startActivity(Intent(this, AddFoodActivity::class.java))
        }
        
        binding.cardViewRooms.setOnClickListener {
            Toast.makeText(this, "View Rooms clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.cardViewActivities.setOnClickListener {
            Toast.makeText(this, "View Activities clicked", Toast.LENGTH_SHORT).show()
        }
        
        binding.cardViewFood.setOnClickListener {
            Toast.makeText(this, "View Food Menu clicked", Toast.LENGTH_SHORT).show()
        }
    }
}
