package com.siroco.hotel.models

enum class FoodCategory {
    APPETIZER, MAIN_COURSE, DESSERT, BEVERAGE, BREAKFAST
}

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: FoodCategory,
    val imageUrl: String,
    val isVegetarian: Boolean = false,
    val isSpicy: Boolean = false,
    val preparationTime: String
)