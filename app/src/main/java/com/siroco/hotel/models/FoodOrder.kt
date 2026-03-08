package com.siroco.hotel.models

data class FoodOrder(
    val id: String = "",
    val userId: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val status: String = "PENDING",
    val deliveryRoom: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class OrderItem(
    val foodItemId: String = "",
    val foodName: String = "",
    val quantity: Int = 1,
    val price: Double = 0.0
)
