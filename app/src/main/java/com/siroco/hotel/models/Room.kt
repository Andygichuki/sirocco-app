package com.siroco.hotel.models

enum class RoomType {
    STANDARD, DELUXE, SUITE, FAMILY
}

data class Room(
    val id: String,
    val roomNumber: String,
    val type: RoomType,
    val pricePerNight: Double,
    val capacity: Int,
    val description: String,
    val amenities: List<String>,
    val imageUrls: List<String>,
    val isAvailable: Boolean = true
)