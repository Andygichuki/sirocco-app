package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.siroco.hotel.databinding.ActivityAddFoodBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AddFoodActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddFoodBinding
    private lateinit var firestore: FirebaseFirestore
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        firestore = FirebaseFirestore.getInstance()
        
        setupToolbar()
        setupSpinners()
        setupClickListeners()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Add Menu Item"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun setupSpinners() {
        val categories = arrayOf("APPETIZER", "MAIN_COURSE", "DESSERT", "BEVERAGE", "BREAKFAST")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }
    
    private fun setupClickListeners() {
        binding.btnSaveFood.setOnClickListener {
            saveFoodToFirestore()
        }
    }
    
    private fun saveFoodToFirestore() {
        // Validate inputs
        val name = binding.etName.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val priceText = binding.etPrice.text.toString().trim()
        val prepTime = binding.etPrepTime.text.toString().trim()
        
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
        
        if (TextUtils.isEmpty(prepTime)) {
            binding.tilPrepTime.error = "Preparation time required"
            return
        }
        
        // Show loading
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSaveFood.isEnabled = false
        
        // Create food data
        val foodData = hashMapOf(
            "name" to name,
            "description" to description,
            "price" to price,
            "category" to binding.spinnerCategory.selectedItem.toString(),
            "isVegetarian" to binding.switchVegetarian.isChecked,
            "isSpicy" to binding.switchSpicy.isChecked,
            "preparationTime" to prepTime,
            "imageUrl" to "" // Placeholder
        )
        
        // Save to Firestore
        lifecycleScope.launch {
            try {
                firestore.collection("food")
                    .add(foodData)
                    .await()
                
                Toast.makeText(this@AddFoodActivity, 
                    "Food item added successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.btnSaveFood.isEnabled = true
                Toast.makeText(this@AddFoodActivity, 
                    "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
