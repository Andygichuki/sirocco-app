package com.siroco.hotel.models

data class Activity(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val duration: String,
    val location: String,
    val imageUrl: String,
    val availableTimes: List<String>,
    val includesPickup: Boolean = false,
    val maxParticipants: Int
)