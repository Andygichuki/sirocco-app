package com.siroco.hotel.ui.food

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityFoodMenuBinding
import com.siroco.hotel.models.FoodCategory
import com.siroco.hotel.models.FoodItem

class FoodMenuSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFoodMenuBinding
    private lateinit var foodAdapter: FoodMenuAdapter
    private val cartItems = mutableListOf<FoodItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFoodMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupCategoryChips()
        loadFoodMenu()
        setupCartButton()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Food Menu"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        foodAdapter = FoodMenuAdapter(
            onItemClick = { foodItem ->
                showFoodItemDetails(foodItem)
            },
            onAddToCart = { foodItem ->
                addToCart(foodItem)
            }
        )

        binding.recyclerViewFood.apply {
            layoutManager = LinearLayoutManager(this@FoodMenuSelectionActivity)
            adapter = foodAdapter
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChip = group.findViewById<Chip>(checkedIds.firstOrNull() ?: R.id.chipAll)
            val filterType = when (selectedChip.id) {
                R.id.chipAppetizers -> FoodCategory.APPETIZER
                R.id.chipMainCourse -> FoodCategory.MAIN_COURSE
                R.id.chipDesserts -> FoodCategory.DESSERT
                R.id.chipBeverages -> FoodCategory.BEVERAGE
                R.id.chipBreakfast -> FoodCategory.BREAKFAST
                else -> null
            }
            filterMenu(filterType)
        }
    }

    private fun filterMenu(category: FoodCategory?) {
        val filteredItems = if (category == null) {
            getSampleFoodItems()
        } else {
            getSampleFoodItems().filter { it.category == category }
        }
        foodAdapter.submitList(filteredItems)
        binding.tvNoResults.visibility = if (filteredItems.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadFoodMenu() {
        foodAdapter.submitList(getSampleFoodItems())
    }

    private fun setupCartButton() {
        binding.fabCart.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            } else {
                // Navigate to cart
                val intent = Intent(this, CartActivity::class.java)
                // Pass cart items
                startActivity(intent)
            }
        }
    }

    private fun addToCart(foodItem: FoodItem) {
        cartItems.add(foodItem)
        binding.fabCart.setImageResource(R.drawable.ic_cart_full)
        Toast.makeText(this, "${foodItem.name} added to cart", Toast.LENGTH_SHORT).show()
    }

    private fun showFoodItemDetails(foodItem: FoodItem) {
        val intent = Intent(this, FoodItemDetailsActivity::class.java).apply {
            putExtra("food_id", foodItem.id)
            putExtra("food_name", foodItem.name)
            putExtra("food_description", foodItem.description)
            putExtra("food_price", foodItem.price)
            putExtra("food_category", foodItem.category.name)
            putExtra("preparation_time", foodItem.preparationTime)
            putExtra("is_vegetarian", foodItem.isVegetarian)
            putExtra("is_spicy", foodItem.isSpicy)
        }
        startActivity(intent)
    }

    private fun getSampleFoodItems(): List<FoodItem> {
        return listOf(
            FoodItem(
                id = "1",
                name = "Caesar Salad",
                description = "Fresh romaine lettuce with Caesar dressing, croutons, and parmesan",
                price = 12.99,
                category = FoodCategory.APPETIZER,
                imageUrl = "salad.jpg",
                isVegetarian = true,
                preparationTime = "10 mins"
            ),
            FoodItem(
                id = "2",
                name = "Grilled Salmon",
                description = "Fresh Atlantic salmon with lemon butter sauce and vegetables",
                price = 24.99,
                category = FoodCategory.MAIN_COURSE,
                imageUrl = "salmon.jpg",
                preparationTime = "20 mins"
            ),
            FoodItem(
                id = "3",
                name = "Chocolate Lava Cake",
                description = "Warm chocolate cake with molten center, served with vanilla ice cream",
                price = 8.99,
                category = FoodCategory.DESSERT,
                imageUrl = "cake.jpg",
                isVegetarian = true,
                preparationTime = "15 mins"
            ),
            FoodItem(
                id = "4",
                name = "Fresh Orange Juice",
                description = "Freshly squeezed orange juice",
                price = 4.99,
                category = FoodCategory.BEVERAGE,
                imageUrl = "juice.jpg",
                isVegetarian = true,
                preparationTime = "5 mins"
            ),
            FoodItem(
                id = "5",
                name = "Continental Breakfast",
                description = "Pastries, fresh fruits, yogurt, and coffee/tea",
                price = 15.99,
                category = FoodCategory.BREAKFAST,
                imageUrl = "breakfast.jpg",
                isVegetarian = true,
                preparationTime = "15 mins"
            )
        )
    }
}