package com.siroco.hotel.ui.food

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.siroco.hotel.databinding.ActivityFoodItemDetailsBinding

class FoodItemDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFoodItemDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFoodItemDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadFoodDetails()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Food Details"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun loadFoodDetails() {
        intent?.let {
            binding.tvFoodName.text = it.getStringExtra("food_name")
            binding.tvDescription.text = it.getStringExtra("food_description")
            binding.tvPrice.text = String.format("Price: $%.2f", it.getDoubleExtra("food_price", 0.0))
            binding.tvCategory.text = "Category: ${it.getStringExtra("food_category")}"
            binding.tvPreparationTime.text = "Preparation time: ${it.getStringExtra("preparation_time")}"

            if (it.getBooleanExtra("is_vegetarian", false)) {
                binding.tvVegetarian.visibility = android.view.View.VISIBLE
            }

            if (it.getBooleanExtra("is_spicy", false)) {
                binding.tvSpicy.visibility = android.view.View.VISIBLE
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnAddToCart.setOnClickListener {
            Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnOrderNow.setOnClickListener {
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}