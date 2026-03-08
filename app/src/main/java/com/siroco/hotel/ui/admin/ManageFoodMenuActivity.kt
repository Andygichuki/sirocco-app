package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityManageFoodMenuBinding
import com.siroco.hotel.models.FoodCategory
import com.siroco.hotel.models.FoodItem
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.launch

class ManageFoodMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageFoodMenuBinding
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageFoodMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Manage Menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupFab() {
        binding.fabAddFood.setOnClickListener {
            showAddFoodDialog()
        }
    }

    private fun showAddFoodDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_food, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val etName = dialogView.findViewById<TextInputEditText>(R.id.etName)
        val spinnerCategory = dialogView.findViewById<AutoCompleteTextView>(R.id.spinnerCategory)
        val etPrice = dialogView.findViewById<TextInputEditText>(R.id.etPrice)
        val etPrepTime = dialogView.findViewById<TextInputEditText>(R.id.etPrepTime)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etDescription)
        val cbVegetarian = dialogView.findViewById<MaterialCheckBox>(R.id.cbVegetarian)
        val cbSpicy = dialogView.findViewById<MaterialCheckBox>(R.id.cbSpicy)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAddFood)

        // Setup Category Spinner
        val categories = FoodCategory.values().map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        spinnerCategory.setAdapter(adapter)
        spinnerCategory.setText(categories[0], false)

        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val category = FoodCategory.valueOf(spinnerCategory.text.toString())
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val prepTime = etPrepTime.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val isVegetarian = cbVegetarian.isChecked
            val isSpicy = cbSpicy.isChecked

            if (name.isEmpty()) {
                etName.error = "Required"
                return@setOnClickListener
            }

            val newItem = FoodItem(
                id = "",
                name = name,
                description = description,
                price = price,
                category = category,
                imageUrl = "https://images.unsplash.com/photo-1485921325833-c519f76c4927",
                isVegetarian = isVegetarian,
                isSpicy = isSpicy,
                preparationTime = prepTime
            )

            lifecycleScope.launch {
                val success = firestoreService.addFoodItem(newItem)
                if (success) {
                    Toast.makeText(this@ManageFoodMenuActivity, "Item added to menu", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@ManageFoodMenuActivity, "Failed to add item", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}
